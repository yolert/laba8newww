package server.logic.commands;

import common.model.StudyGroup;
import server.logic.CommandManager;

public class ExitCommand implements Command {
    private final CommandManager cm;
    public ExitCommand(CommandManager cm) { this.cm = cm; }

    @Override
    public Object execute(String[] args, StudyGroup payload, String ownerLogin) {
        return "__EXIT__";
    }

    @Override
    public String getDescription() { return "завершить работу клиента"; }
}
