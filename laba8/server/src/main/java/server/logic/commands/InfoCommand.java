package server.logic.commands;

import common.model.StudyGroup;
import server.logic.CommandManager;

/** Информация о коллекции. */
public class InfoCommand implements Command {
    private final CommandManager cm;
    public InfoCommand(CommandManager cm) { this.cm = cm; }

    @Override
    public Object execute(String[] args, StudyGroup payload, String ownerLogin) {
        return "Тип коллекции: HashMap<Long, StudyGroup>\n" +
               "Дата инициализации: " + cm.getInitializationDate() + "\n" +
               "Количество элементов: " + cm.getCollection().size();
    }

    @Override
    public String getDescription() { return "вывести информацию о коллекции"; }
}
