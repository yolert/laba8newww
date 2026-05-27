package server.logic.commands;

import common.model.StudyGroup;
import server.logic.CommandManager;

import java.util.stream.Collectors;

/** Выводит уникальные значения shouldBeExpelled (из памяти). */
public class PrintUniqueShouldBeExpelledCommand implements Command {
    private final CommandManager cm;
    public PrintUniqueShouldBeExpelledCommand(CommandManager cm) { this.cm = cm; }

    @Override
    public Object execute(String[] args, StudyGroup payload, String ownerLogin) {
        String result = cm.getCollection().values().stream()
                .map(StudyGroup::getShouldBeExpelled)
                .distinct()
                .sorted()
                .map(String::valueOf)
                .collect(Collectors.joining(", "));
        return result.isBlank() ? "Коллекция пуста." : "Уникальные значения shouldBeExpelled: " + result;
    }

    @Override
    public String getDescription() { return "вывести уникальные значения поля shouldBeExpelled"; }
}
