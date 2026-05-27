package server.logic.commands;

import common.model.StudyGroup;

/**
 * Интерфейс команды сервера.
 * ownerLogin — логин авторизованного пользователя, выполняющего команду.
 */
public interface Command {
    Object execute(String[] args, StudyGroup payload, String ownerLogin);
    String getDescription();
}
