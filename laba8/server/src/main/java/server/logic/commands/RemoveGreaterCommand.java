package server.logic.commands;

import common.model.StudyGroup;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import server.logic.CommandManager;

import java.util.ArrayList;
import java.util.List;

/** Удаляет из коллекции все элементы, превышающие заданный (только свои). */
public class RemoveGreaterCommand implements Command {
    private static final Logger logger = LogManager.getLogger(RemoveGreaterCommand.class);
    private final CommandManager cm;

    public RemoveGreaterCommand(CommandManager cm) { this.cm = cm; }

    @Override
    public Object execute(String[] args, StudyGroup payload, String ownerLogin) {
        if (payload == null) return "Ошибка: не передан эталонный элемент.";

        List<Long> toRemove = new ArrayList<>();
        cm.getCollection().forEach((id, sg) -> {
            if (sg.compareTo(payload) > 0) toRemove.add(id);
        });

        int removed = 0;
        for (Long id : toRemove) {
            boolean ok = cm.getDatabaseManager().deleteGroup(id, ownerLogin);
            if (ok) {
                cm.getCollection().remove(id);
                removed++;
            }
        }

        logger.info("remove_greater: удалено " + removed + " элементов пользователем " + ownerLogin);
        return removed == 0
                ? "Нет подходящих элементов, принадлежащих вам."
                : "Удалено " + removed + " элементов.";
    }

    @Override
    public String getDescription() { return "удалить свои элементы, превышающие заданный"; }
}
