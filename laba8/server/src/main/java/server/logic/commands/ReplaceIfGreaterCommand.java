package server.logic.commands;

import common.model.StudyGroup;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import server.logic.CommandManager;

import java.time.ZonedDateTime;

/** Заменяет элемент по ключу, если новый больше старого (только свои). */
public class ReplaceIfGreaterCommand implements Command {
    private static final Logger logger = LogManager.getLogger(ReplaceIfGreaterCommand.class);
    private final CommandManager cm;

    public ReplaceIfGreaterCommand(CommandManager cm) { this.cm = cm; }

    @Override
    public Object execute(String[] args, StudyGroup payload, String ownerLogin) {
        if (args.length < 3) return "Ошибка: использование: replace_if_greater null <ID>";
        long key;
        try { key = Long.parseLong(args[2]); }
        catch (NumberFormatException e) { return "Ошибка: некорректный ID."; }
        if (payload == null) return "Ошибка: не переданы данные.";

        StudyGroup existing = cm.getCollection().get(key);
        if (existing == null) return "Элемент с ключом " + key + " не найден.";

        if (payload.compareTo(existing) > 0) {
            ZonedDateTime date = existing.getCreationDate();
            StudyGroup updated = new StudyGroup(key, payload.getName(), payload.getCoordinates(),
                    date, payload.getStudentsCount(), payload.getShouldBeExpelled(),
                    payload.getFormOfEducation(), payload.getSemesterEnum(), payload.getGroupAdmin());

            boolean ok = cm.getDatabaseManager().updateGroup(updated, ownerLogin);
            if (!ok) return "Отказано: элемент вам не принадлежит.";
            cm.getCollection().put(key, updated);
            return "Элемент успешно заменён (новое значение больше).";
        }
        return "Замена не выполнена: новое значение не превышает существующее.";
    }

    @Override
    public String getDescription() { return "заменить элемент по ключу, если новое > старого (только свои)"; }
}
