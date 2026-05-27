package client.gui;

import client.NetworkClient;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import common.commands.CommandRequest;
import common.commands.CommandResponse;
import common.model.StudyGroup;

import java.io.IOException;
import java.lang.reflect.Type;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

public class ServerService {

    /** Gson с поддержкой ZonedDateTime */
    private static final Gson gson = new GsonBuilder()
            .registerTypeAdapter(ZonedDateTime.class,
                    (JsonDeserializer<ZonedDateTime>) (json, type, ctx) ->
                            ZonedDateTime.parse(json.getAsString()))
            .registerTypeAdapter(ZonedDateTime.class,
                    (JsonSerializer<ZonedDateTime>) (src, type, ctx) ->
                            new JsonPrimitive(src.toString()))
            .create();

    private static CommandResponse send(String cmd, String[] args, StudyGroup payload) {
        NetworkClient nc = AppContext.getNetworkClient();
        CommandRequest req = new CommandRequest(cmd, args, payload,
                AppContext.getLogin(), AppContext.getPassword());
        try {
            if (!nc.isConnected()) nc.reconnect();
            return nc.sendRequest(req);
        } catch (IOException e) {
            return CommandResponse.error("Ошибка соединения: " + e.getMessage());
        }
    }

    public static CommandResponse auth(String cmd, String login, String password) {
        NetworkClient nc = AppContext.getNetworkClient();
        CommandRequest req = new CommandRequest(cmd, new String[]{cmd}, null, login, password);
        try {
            if (!nc.isConnected()) nc.reconnect();
            return nc.sendRequest(req);
        } catch (IOException e) {
            return CommandResponse.error("Ошибка соединения: " + e.getMessage());
        }
    }

    public static List<StudyGroup> fetchAll() {
        CommandResponse r = send("show", new String[]{"show"}, null);
        if (r == null || !r.isSuccess() || r.getData() == null) return new ArrayList<>();
        try {
            String json = gson.toJson(r.getData());
            Type type = new TypeToken<List<StudyGroup>>(){}.getType();
            List<StudyGroup> result = gson.fromJson(json, type);
            return result != null ? result : new ArrayList<>();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public static List<String> fetchOwners() {
        CommandResponse r = send("get_owners", new String[]{"get_owners"}, null);
        if (r == null || !r.isSuccess() || r.getData() == null) return new ArrayList<>();
        try {
            String json = gson.toJson(r.getData());
            Type type = new TypeToken<List<String>>(){}.getType();
            List<String> result = gson.fromJson(json, type);
            return result != null ? result : new ArrayList<>();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public static CommandResponse insert(StudyGroup sg) {
        return send("insert", new String[]{"insert"}, sg);
    }

    public static CommandResponse update(long id, StudyGroup sg) {
        return send("update", new String[]{"update", "id", String.valueOf(id)}, sg);
    }

    public static CommandResponse removeKey(long id) {
        return send("remove_key", new String[]{"remove_key", "null", String.valueOf(id)}, null);
    }

    public static CommandResponse execute(String cmd, String[] args) {
        return send(cmd, args, null);
    }

    public static CommandResponse executeWithPayload(String cmd, String[] args, StudyGroup sg) {
        return send(cmd, args, sg);
    }
}
