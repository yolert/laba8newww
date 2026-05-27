package server.logic;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import common.commands.CommandResponse;
import common.model.StudyGroup;
import server.db.DatabaseManager;
import server.db.PasswordUtils;
import server.logic.commands.*;

import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Менеджер команд сервера.
 * Хранит синхронизированную коллекцию в памяти, взаимодействует с БД.
 */
public class CommandManager {
    private static final Logger logger = LogManager.getLogger(CommandManager.class);

    /** Коллекция в памяти — потокобезопасная обёртка */
    private final Map<Long, StudyGroup> collection;

    private final DatabaseManager databaseManager;
    private final Map<String, Command> commands;
    private final ZonedDateTime initializationDate;

    public CommandManager(Map<Long, StudyGroup> initialCollection,
                          DatabaseManager databaseManager) {
        // требование: Collections.synchronizedXXX для синхронизации
        this.collection = Collections.synchronizedMap(new HashMap<>(initialCollection));
        this.databaseManager = databaseManager;
        this.commands = new HashMap<>();
        this.initializationDate = ZonedDateTime.now();
        registerCommands();
    }

    private void registerCommands() {
        commands.put("help",     new HelpCommand(this));
        commands.put("info",     new InfoCommand(this));
        commands.put("show",     new ShowCommand(this));
        commands.put("insert",   new InsertCommand(this));
        commands.put("update",   new UpdateCommand(this));
        commands.put("remove_key", new RemoveKeyCommand(this));
        commands.put("clear",    new ClearCommand(this));
        commands.put("execute_script", new ExecuteScriptCommand(this));
        commands.put("exit",     new ExitCommand(this));
        commands.put("remove_greater", new RemoveGreaterCommand(this));
        commands.put("replace_if_greater", new ReplaceIfGreaterCommand(this));
        commands.put("replace_if_lower",   new ReplaceIfLowerCommand(this));
        commands.put("count_less_than_form_of_education",
                new CountLessThanFormOfEducationCommand(this));
        commands.put("filter_contains_name", new FilterContainsNameCommand(this));
        commands.put("print_unique_should_be_expelled",
                new PrintUniqueShouldBeExpelledCommand(this));
        // Специальные команды авторизации (обрабатываются отдельно)
        commands.put("register", null);
        commands.put("login",    null);
        commands.put("get_owners", new GetOwnersCommand(this));
    }


    /**
     * Проверяет учётные данные пользователя.
     */
    public boolean authenticate(String login, String password) {
        if (login == null || password == null) return false;
        return databaseManager.authenticate(login, PasswordUtils.hash(password));
    }

    /**
     * Регистрирует нового пользователя.
     * @return true при успехе, false если логин занят
     */
    public boolean register(String login, String password) {
        if (login == null || login.isBlank() || password == null || password.isBlank()) {
            return false;
        }
        return databaseManager.registerUser(login, PasswordUtils.hash(password));
    }


    /**
     * Точка входа для выполнения команды.
     * Специальные команды register/login обрабатываются напрямую.
     * Остальные требуют авторизации.
     */
    public CommandResponse executeCommand(String commandName, String[] args,
                                          StudyGroup payload, String login, String password) {

        // команда регистрации — без авторизации
        if ("register".equals(commandName)) {
            if (login == null || password == null) {
                return CommandResponse.error("Логин и пароль обязательны для регистрации.");
            }
            boolean ok = register(login, password);
            if (ok) {
                logger.info("Зарегистрирован новый пользователь: " + login);
                return CommandResponse.ok("Пользователь '" + login + "' успешно зарегистрирован.");
            } else {
                return CommandResponse.error("Пользователь с логином '" + login + "' уже существует.");
            }
        }

        // команда входа — проверка учётных данных
        if ("login".equals(commandName)) {
            if (authenticate(login, password)) {
                logger.info("Пользователь вошёл: " + login);
                return CommandResponse.ok("Добро пожаловать, " + login + "!");
            } else {
                return CommandResponse.error("Неверный логин или пароль.");
            }
        }

        // остальное только для авторизованных
        if (!authenticate(login, password)) {
            return CommandResponse.error(
                    "Ошибка авторизации. Войдите с помощью команды 'login' или зарегистрируйтесь командой 'register'.");
        }

        // специальный ответ для exit
        if ("exit".equals(commandName)) {
            return new CommandResponse(true, "__EXIT__", null);
        }

        Command command = commands.get(commandName);
        if (command == null) {
            logger.warn("Неизвестная команда: " + commandName);
            return CommandResponse.error("Неизвестная команда: " + commandName);
        }

        try {
            logger.debug("Выполнение команды '" + commandName + "' пользователем " + login);
            Object result = command.execute(args, payload, login);

            if (result instanceof String) {
                return CommandResponse.ok((String) result);
            } else if (result != null) {
                return CommandResponse.ok("OK", result);
            } else {
                return CommandResponse.ok("Команда выполнена успешно.");
            }

        } catch (Exception e) {
            logger.error("Ошибка при выполнении команды '" + commandName + "': " + e.getMessage(), e);
            return CommandResponse.error("Ошибка: " + e.getMessage());
        }
    }


    public Map<Long, StudyGroup> getCollection() { return collection; }

    public DatabaseManager getDatabaseManager() { return databaseManager; }

    public ZonedDateTime getInitializationDate() { return initializationDate; }

    public Map<String, Command> getCommands() { return commands; }

    public static class ExitException extends RuntimeException {
        public ExitException(String message) { super(message); }
    }
}
