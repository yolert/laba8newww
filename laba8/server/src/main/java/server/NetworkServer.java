package server;

import common.commands.CommandRequest;
import common.commands.CommandResponse;
import common.commands.SerializationUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;

public class NetworkServer {
    private static final Logger logger = LogManager.getLogger(NetworkServer.class);
    private static final int BUFFER_SIZE = 65536;

    public static CommandRequest readRequest(SocketChannel clientChannel) throws IOException {
        ByteBuffer buffer = ByteBuffer.allocate(BUFFER_SIZE);
        StringBuilder jsonBuilder = new StringBuilder();

        while (true) {
            int bytesRead = clientChannel.read(buffer);

            if (bytesRead == 0) {
                try { Thread.sleep(5); } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
                continue;
            }

            if (bytesRead == -1) return null;

            buffer.flip();
            byte[] bytes = new byte[buffer.remaining()];
            buffer.get(bytes);
            jsonBuilder.append(new String(bytes, StandardCharsets.UTF_8));
            buffer.clear();

            String json = jsonBuilder.toString().trim();
            if (!json.isEmpty() && json.endsWith("}")) break;
        }

        String json = jsonBuilder.toString().trim();
        if (json.isEmpty()) return null;
        return SerializationUtils.fromJson(json, CommandRequest.class);
    }

    public static synchronized void sendResponse(SocketChannel clientChannel,
                                                  CommandResponse response) throws IOException {
        String json = SerializationUtils.toJson(response);
        byte[] data = json.getBytes(StandardCharsets.UTF_8);
        ByteBuffer buffer = ByteBuffer.wrap(data);
        while (buffer.hasRemaining()) {
            clientChannel.write(buffer);
        }
    }
}
