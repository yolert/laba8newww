package common.commands;

import java.io.Serializable;
import java.util.List;
import common.model.StudyGroup;

/**
 * Ответ от сервера клиенту.
 */
public class CommandResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private boolean success;
    private String message;
    private Object data;

    public CommandResponse() {}

    public CommandResponse(boolean success, String message, Object data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public static CommandResponse ok(String message) {
        return new CommandResponse(true, message, null);
    }

    public static CommandResponse ok(String message, Object data) {
        return new CommandResponse(true, message, data);
    }

    public static CommandResponse error(String message) {
        return new CommandResponse(false, message, null);
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Object getData() { return data; }
    public void setData(Object data) { this.data = data; }

    @SuppressWarnings("unchecked")
    public List<StudyGroup> getDataAsList() {
        if (data instanceof List) {
            return (List<StudyGroup>) data;
        }
        return null;
    }
}
