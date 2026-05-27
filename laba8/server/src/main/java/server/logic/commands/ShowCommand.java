package server.logic.commands;

import common.model.StudyGroup;
import server.logic.CommandManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Возвращает все элементы коллекции.
 * GUI-клиент получает List<StudyGroup> через getData().
 * Консольный клиент получает строку через getMessage().
 */
public class ShowCommand implements Command {
    private final CommandManager cm;
    public ShowCommand(CommandManager cm) { this.cm = cm; }

    @Override
    public Object execute(String[] args, StudyGroup payload, String ownerLogin) {
        if (cm.getCollection().isEmpty()) return "Коллекция пуста.";
        List<StudyGroup> list = new ArrayList<>(cm.getCollection().values());
        list.sort(null);
        return list; // CommandManager вернёт это как data, message = "OK"
    }

    @Override
    public String getDescription() { return "show — вывести все элементы коллекции"; }
}
