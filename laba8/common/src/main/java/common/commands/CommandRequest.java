package common.commands;

import common.model.StudyGroup;
import java.io.Serializable;

/**
 * Запрос от клиента к серверу.
 * Содержит имя команды, аргументы, полезные данные и учётные данные пользователя.
 */
public class CommandRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private String commandName;
    private String[] arguments;
    private StudyGroup payload;

    /** Логин пользователя — передаётся с каждым запросом */
    private String login;

    /** Пароль пользователя в открытом виде — хеширование на сервере */
    private String password;

    public CommandRequest() {}

    public CommandRequest(String commandName, String[] arguments, StudyGroup payload,
                          String login, String password) {
        this.commandName = commandName;
        this.arguments = arguments;
        this.payload = payload;
        this.login = login;
        this.password = password;
    }

    public String getCommandName() { return commandName; }
    public void setCommandName(String commandName) { this.commandName = commandName; }

    public String[] getArguments() { return arguments; }
    public void setArguments(String[] arguments) { this.arguments = arguments; }

    public StudyGroup getPayload() { return payload; }
    public void setPayload(StudyGroup payload) { this.payload = payload; }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
