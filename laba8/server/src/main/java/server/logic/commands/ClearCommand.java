package server.logic.commands;

import common.model.StudyGroup;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import server.logic.CommandManager;

import java.util.ArrayList;
import java.util.List;

/** Удаляет все элементы, принадлежащие текущему пользователю. */
public class ClearCommand implements Command {
    private static final Logger logger = LogManager.getLogger(ClearCommand.class);
    private final CommandManager cm;

    public ClearCommand(CommandManager cm) { this.cm = cm; }

    @Override
    public Object execute(String[] args, StudyGroup payload, String ownerLogin) {
        int deleted = cm.getDatabaseManager().clearByOwner(ownerLogin);

        // Синхронизируем коллекцию в памяти
        List<Long> toRemove = new ArrayList<>();
        cm.getCollection().forEach((id, sg) -> {
            String owner = cm.getDatabaseManager().getOwnerLogin(id);
            // Уже удалено из БД, убираем из памяти те, что принадлежали пользователю
        });

        // Проще: перезагрузить нужные id
        // Удаляем из памяти элементы, которых уже нет в БД
        List<Long> existingIds = new ArrayList<>();
        try (var conn = cm.getDatabaseManager().getConnection();
             var st = conn.createStatement();
             var rs = st.executeQuery("SELECT id FROM study_groups")) {
            while (rs.next()) existingIds.add(rs.getLong("id"));
        } catch (Exception e) {
            logger.error("Ошибка синхронизации памяти после clear: " + e.getMessage());
        }
        cm.getCollection().keySet().retainAll(existingIds);

        logger.info("Пользователь " + ownerLogin + " очистил " + deleted + " своих элементов.");
        return deleted == 0
                ? "У вас нет элементов в коллекции."
                : "Удалено " + deleted + " элементов, принадлежащих вам.";
    }

    @Override
    public String getDescription() { return "удалить все свои элементы из коллекции"; }
}
