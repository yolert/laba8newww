package server.logic.commands;

import common.model.StudyGroup;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import server.logic.CommandManager;

/**
 * Добавляет новую учебную группу. ID генерируется sequence в БД.
 * Коллекция в памяти обновляется только после успешной вставки в БД.
 */
public class InsertCommand implements Command {
    private static final Logger logger = LogManager.getLogger(InsertCommand.class);
    private final CommandManager cm;

    public InsertCommand(CommandManager cm) { this.cm = cm; }

    @Override
    public Object execute(String[] args, StudyGroup payload, String ownerLogin) {
        if (payload == null) {
            return "Ошибка: не переданы данные учебной группы.";
        }

        try {
            // Сначала сохраняем в БД — ID генерируется sequence
            StudyGroup saved = cm.getDatabaseManager().insertGroup(payload, ownerLogin);

            // Только после успеха обновляем коллекцию в памяти
            cm.getCollection().put(saved.getId(), saved);

            logger.info("Группа добавлена с id=" + saved.getId() + " пользователем " + ownerLogin);
            return "Группа '" + saved.getName() + "' добавлена с id=" + saved.getId() + ".";
        } catch (Exception e) {
            logger.error("Ошибка вставки: " + e.getMessage(), e);
            return "Ошибка при добавлении группы: " + e.getMessage();
        }
    }

    @Override
    public String getDescription() {
        return "добавить новый элемент (id генерируется БД)";
    }
}
