package server.logic.commands;

import common.model.StudyGroup;
import server.logic.CommandManager;

/**
 * Команда execute_script — выполнение скрипта.
 * В клиент-серверной архитектуре скрипты исполняются на стороне клиента.
 */
public class ExecuteScriptCommand implements Command {
    private final CommandManager cm;
    public ExecuteScriptCommand(CommandManager cm) { this.cm = cm; }

    @Override
    public Object execute(String[] args, StudyGroup payload, String ownerLogin) {
        return "Команда execute_script выполняется на стороне клиента.";
    }

    @Override
    public String getDescription() { return "выполнить скрипт (на стороне клиента)"; }
}
