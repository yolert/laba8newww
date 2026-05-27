package server.logic.commands;

import common.model.StudyGroup;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import server.logic.CommandManager;

/** Удаляет элемент по ключу. Только владелец может удалять свои объекты. */
public class RemoveKeyCommand implements Command {
    private static final Logger logger = LogManager.getLogger(RemoveKeyCommand.class);
    private final CommandManager cm;

    public RemoveKeyCommand(CommandManager cm) { this.cm = cm; }

    @Override
    public Object execute(String[] args, StudyGroup payload, String ownerLogin) {
        if (args.length < 3) return "Ошибка: использование: remove_key null <ID>";
        long id;
        try {
            id = Long.parseLong(args[2]);
            if (id <= 0) return "Ошибка: ID должен быть положительным числом.";
        } catch (NumberFormatException e) {
            return "Ошибка: некорректный ID.";
        }

        if (!cm.getCollection().containsKey(id)) {
            return "Элемент с id=" + id + " не найден.";
        }

        boolean ok = cm.getDatabaseManager().deleteGroup(id, ownerLogin);
        if (!ok) {
            return "Отказано: элемент с id=" + id + " вам не принадлежит.";
        }

        cm.getCollection().remove(id);
        logger.info("Группа id=" + id + " удалена пользователем " + ownerLogin);
        return "Элемент с id=" + id + " успешно удалён.";
    }

    @Override
    public String getDescription() { return "удалить элемент по ключу (только свои)"; }
}
