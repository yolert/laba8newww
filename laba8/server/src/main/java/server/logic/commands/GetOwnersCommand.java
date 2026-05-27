package server.logic.commands;

import common.model.StudyGroup;
import server.logic.CommandManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Возвращает список владельцев для каждой группы в том же порядке что и show.
 * Используется GUI-клиентом для раскраски объектов по владельцу.
 */
public class GetOwnersCommand implements Command {
    private final CommandManager cm;
    public GetOwnersCommand(CommandManager cm) { this.cm = cm; }

    @Override
    public Object execute(String[] args, StudyGroup payload, String ownerLogin) {
        List<StudyGroup> sorted = new ArrayList<>(cm.getCollection().values());
        sorted.sort(null);
        List<String> owners = new ArrayList<>();
        for (StudyGroup sg : sorted) {
            String owner = cm.getDatabaseManager().getOwnerLogin(sg.getId());
            owners.add(owner != null ? owner : "?");
        }
        return owners;
    }

    @Override
    public String getDescription() { return "get_owners — получить список владельцев (служебная)"; }
}
