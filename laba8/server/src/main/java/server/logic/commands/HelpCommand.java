package server.logic.commands;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import common.model.StudyGroup;
import server.logic.CommandManager;

public class HelpCommand implements Command {
    private static final Logger logger = LogManager.getLogger(HelpCommand.class);
    private final CommandManager commandManager;

    public HelpCommand(CommandManager commandManager) {
        this.commandManager = commandManager;
    }

    @Override
    public Object execute(String[] args, StudyGroup payload, String ownerLogin) {
        logger.debug("Клиент запросил справку по командам");

        StringBuilder sb = new StringBuilder();
        sb.append("\n").append("=".repeat(70)).append("\n");
        sb.append("СПРАВКА ПО ДОСТУПНЫМ КОМАНДАМ").append("\n");
        sb.append("=".repeat(70)).append("\n\n");

        sb.append(String.format("%-40s %s%n", "help",                                    "вывести справку по доступным командам"));
        sb.append(String.format("%-40s %s%n", "info",                                    "вывести информацию о коллекции"));
        sb.append(String.format("%-40s %s%n", "show",                                    "вывести все элементы коллекции"));
        sb.append(String.format("%-40s %s%n", "insert null",                             "добавить новый элемент (id генерируется БД)"));
        sb.append(String.format("%-40s %s%n", "update id <ID>",                          "обновить элемент по id (только свои)"));
        sb.append(String.format("%-40s %s%n", "remove_key null <ID>",                    "удалить элемент по ключу (только свои)"));
        sb.append(String.format("%-40s %s%n", "clear",                                   "удалить все свои элементы из коллекции"));
        sb.append(String.format("%-40s %s%n", "execute_script <имя_файла>",              "выполнить скрипт из файла"));
        sb.append(String.format("%-40s %s%n", "exit",                                    "завершить программу"));
        sb.append(String.format("%-40s %s%n", "remove_greater {element}",                "удалить свои элементы, превышающие заданный"));
        sb.append(String.format("%-40s %s%n", "replace_if_greater null <ID>",            "заменить, если новое значение больше (только свои)"));
        sb.append(String.format("%-40s %s%n", "replace_if_lower null <ID>",              "заменить, если новое значение меньше (только свои)"));
        sb.append(String.format("%-40s %s%n", "count_less_than_form_of_education <FOE>", "подсчитать элементы с меньшей формой обучения"));
        sb.append(String.format("%-40s %s%n", "filter_contains_name <name>",             "вывести элементы, содержащие подстроку в имени"));
        sb.append(String.format("%-40s %s%n", "print_unique_should_be_expelled",         "вывести уникальные значения поля shouldBeExpelled"));
        sb.append(String.format("%-40s %s%n", "register",                                "зарегистрировать нового пользователя"));
        sb.append(String.format("%-40s %s%n", "login",                                   "войти в систему"));

        sb.append("\n");
        return sb.toString();
    }

    @Override
    public String getDescription() {
        return "вывести справку по доступным командам";
    }
}
