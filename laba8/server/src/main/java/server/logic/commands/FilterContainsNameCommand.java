package server.logic.commands;

import common.model.StudyGroup;
import server.logic.CommandManager;

import java.util.stream.Collectors;

/** Фильтрует элементы, у которых name содержит подстроку (из памяти). */
public class FilterContainsNameCommand implements Command {
    private final CommandManager cm;
    public FilterContainsNameCommand(CommandManager cm) { this.cm = cm; }

    @Override
    public Object execute(String[] args, StudyGroup payload, String ownerLogin) {
        if (args.length < 2) return "Ошибка: использование: filter_contains_name <substring>";
        String sub = args[1];
        String result = cm.getCollection().values().stream()
                .filter(sg -> sg.getName().contains(sub))
                .sorted()
                .map(StudyGroup::toString)
                .collect(Collectors.joining("\n"));
        return result.isBlank() ? "Ничего не найдено." : result;
    }

    @Override
    public String getDescription() { return "вывести элементы, у которых name содержит заданную подстроку"; }
}
