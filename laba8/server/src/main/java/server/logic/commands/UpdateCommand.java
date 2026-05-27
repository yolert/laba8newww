package server.logic.commands;

import common.model.StudyGroup;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import server.logic.CommandManager;

import java.time.ZonedDateTime;

/**
 * Обновляет элемент коллекции по id. Только владелец может изменять свои объекты.
 */
public class UpdateCommand implements Command {
    private static final Logger logger = LogManager.getLogger(UpdateCommand.class);
    private final CommandManager cm;

    public UpdateCommand(CommandManager cm) { this.cm = cm; }

    @Override
    public Object execute(String[] args, StudyGroup payload, String ownerLogin) {
        if (args.length < 3 || !args[1].equals("id")) {
            return "Ошибка: использование: update id <ID>";
        }
        long id;
        try {
            id = Long.parseLong(args[2]);
            if (id <= 0) return "Ошибка: ID должен быть положительным числом.";
        } catch (NumberFormatException e) {
            return "Ошибка: некорректный ID.";
        }
        if (payload == null) return "Ошибка: не переданы новые данные.";

        if (!cm.getCollection().containsKey(id)) {
            return "Элемент с id=" + id + " не найден.";
        }

        ZonedDateTime originalDate = cm.getCollection().get(id).getCreationDate();
        StudyGroup updated = new StudyGroup(id, payload.getName(), payload.getCoordinates(),
                originalDate, payload.getStudentsCount(), payload.getShouldBeExpelled(),
                payload.getFormOfEducation(), payload.getSemesterEnum(), payload.getGroupAdmin());

        boolean ok = cm.getDatabaseManager().updateGroup(updated, ownerLogin);
        if (!ok) {
            return "Отказано: элемент с id=" + id + " вам не принадлежит.";
        }

        cm.getCollection().put(id, updated);
        logger.info("Группа id=" + id + " обновлена пользователем " + ownerLogin);
        return "Элемент с id=" + id + " успешно обновлён.";
    }

    @Override
    public String getDescription() { return "обновить элемент по id (только свои)"; }
}
