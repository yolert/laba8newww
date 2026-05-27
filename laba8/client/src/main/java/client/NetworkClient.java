package client;

import common.commands.CommandRequest;
import common.commands.CommandResponse;
import common.commands.SerializationUtils;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;

public class NetworkClient {
    private SocketChannel socketChannel;
    private static final int BUFFER_SIZE = 65536;
    private static final String HOST = "localhost";
    private static final int PORT = 50257;

    public NetworkClient() {}

    public void connect() throws IOException {
        if (socketChannel != null && socketChannel.isOpen()) return;
        socketChannel = SocketChannel.open();
        socketChannel.configureBlocking(false);
        boolean connected = socketChannel.connect(new InetSocketAddress(HOST, PORT));
        if (!connected) {
            while (!socketChannel.finishConnect()) {}
        }
    }

    public void reconnect() throws IOException {
        close();
        connect();
    }

    public boolean isConnected() {
        return socketChannel != null && socketChannel.isOpen() && socketChannel.isConnected();
    }

    public CommandResponse sendRequest(CommandRequest request) throws IOException {
        byte[] requestBytes = SerializationUtils.toBytes(request);
        ByteBuffer buffer = ByteBuffer.wrap(requestBytes);
        while (buffer.hasRemaining()) {
            socketChannel.write(buffer);
        }
        return readResponse();
    }

    private CommandResponse readResponse() throws IOException {
        ByteBuffer buffer = ByteBuffer.allocate(BUFFER_SIZE);
        StringBuilder jsonBuilder = new StringBuilder();

        while (true) {
            int bytesRead = socketChannel.read(buffer);

            if (bytesRead == 0) {
                try { Thread.sleep(10); } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
                continue;
            }

            if (bytesRead == -1) throw new IOException("Сервер закрыл соединение.");

            buffer.flip();
            byte[] bytes = new byte[buffer.remaining()];
            buffer.get(bytes);
            jsonBuilder.append(new String(bytes, StandardCharsets.UTF_8));
            buffer.clear();

            if (jsonBuilder.toString().trim().endsWith("}")) break;
        }

        return SerializationUtils.fromJson(jsonBuilder.toString().trim(), CommandResponse.class);
    }

    public void close() {
        try {
            if (socketChannel != null && socketChannel.isOpen()) socketChannel.close();
        } catch (IOException ignored) {}
    }
}
