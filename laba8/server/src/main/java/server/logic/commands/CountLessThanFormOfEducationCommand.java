package server.logic.commands;

import common.model.FormOfEducation;
import common.model.StudyGroup;
import server.logic.CommandManager;

/** Считает элементы, у которых formOfEducation меньше заданного (из памяти). */
public class CountLessThanFormOfEducationCommand implements Command {
    private final CommandManager cm;
    public CountLessThanFormOfEducationCommand(CommandManager cm) { this.cm = cm; }

    @Override
    public Object execute(String[] args, StudyGroup payload, String ownerLogin) {
        if (args.length < 2) return "Ошибка: использование: count_less_than_form_of_education <FOE>";
        FormOfEducation target;
        try { target = FormOfEducation.valueOf(args[1].toUpperCase()); }
        catch (IllegalArgumentException e) {
            return "Ошибка: неизвестная форма обучения. Варианты: " +
                   java.util.Arrays.toString(FormOfEducation.values());
        }

        long count = cm.getCollection().values().stream()
                .filter(sg -> sg.getFormOfEducation() != null &&
                              sg.getFormOfEducation().compareTo(target) < 0)
                .count();
        return "Количество элементов с formOfEducation < " + target + ": " + count;
    }

    @Override
    public String getDescription() { return "вывести количество элементов, у которых formOfEducation меньше заданного"; }
}
