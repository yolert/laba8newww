package server.logic.commands;

import common.model.StudyGroup;
import server.logic.CommandManager;

/** Команда save — данные теперь всегда сохраняются в БД автоматически. */
public class SaveCommand implements Command {
    private final CommandManager cm;
    public SaveCommand(CommandManager cm) { this.cm = cm; }

    @Override
    public Object execute(String[] args, StudyGroup payload, String ownerLogin) {
        return "Данные автоматически сохраняются в БД при каждой операции. Команда save не требуется.";
    }

    @Override
    public String getDescription() { return "(устарела) данные сохраняются автоматически в БД"; }
}
