package server;

import common.commands.CommandRequest;
import common.commands.CommandResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import server.db.DatabaseManager;
import server.logic.CommandManager;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ForkJoinPool;

public class ServerApp {
    private static final Logger logger = LogManager.getLogger(ServerApp.class);
    private static final int PORT = 50257;

    /** Чтение запросов CachedThreadPool */
    private static final ExecutorService readerPool = Executors.newCachedThreadPool();

    /** Отправка ответов ForkJoinPool */
    private static final ForkJoinPool senderPool = ForkJoinPool.commonPool();

    private static CommandManager commandManager;

    public static void main(String[] args) {
        System.out.println("=== Запуск сервера ===");
        logger.info("Запуск сервера...");

        DatabaseManager dbManager = new DatabaseManager();
        dbManager.initSchema();

        Map<Long, common.model.StudyGroup> collection = dbManager.loadCollection();
        commandManager = new CommandManager(collection, dbManager);

        logger.info("Коллекция загружена из БД. Элементов: " + collection.size());

        try (ServerSocketChannel serverChannel = ServerSocketChannel.open()) {
            serverChannel.bind(new InetSocketAddress(PORT));
            serverChannel.configureBlocking(false);
            logger.info("Сервер слушает порт " + PORT);

            while (true) {
                SocketChannel clientChannel = serverChannel.accept();
                if (clientChannel != null) {
                    logger.info("Новое подключение: " + clientChannel.getRemoteAddress());
                    // Чтение запросов в CachedThreadPool
                    readerPool.submit(() -> handleClient(clientChannel));
                }
                Thread.sleep(10);
            }
        } catch (Exception e) {
            System.err.println("КРИТИЧЕСКАЯ ОШИБКА: " + e.getMessage());
            e.printStackTrace();
            logger.error("Критическая ошибка сервера", e);
        }
    }

    private static void handleClient(SocketChannel clientChannel) {
        try {
            while (true) {
                CommandRequest request;
                try {
                    request = NetworkServer.readRequest(clientChannel);
                } catch (IOException e) {
                    logger.info("Клиент отключился (ошибка чтения).");
                    break;
                }

                if (request == null) {
                    logger.info("Клиент отключился.");
                    break;
                }

                logger.info("Команда: " + request.getCommandName() +
                            " от " + request.getLogin());

                // обработка команды
                final CommandRequest req = request;
                Thread processingThread = new Thread(() -> {
                    CommandResponse response = commandManager.executeCommand(
                            req.getCommandName(),
                            req.getArguments(),
                            req.getPayload(),
                            req.getLogin(),
                            req.getPassword()
                    );

                    if (response == null) {
                        response = CommandResponse.error("Сервер вернул пустой ответ.");
                    }

                    final CommandResponse finalResponse = response;

                    // отправка ответа ForkJoinPool
                    senderPool.submit(() -> {
                        try {
                            NetworkServer.sendResponse(clientChannel, finalResponse);
                        } catch (IOException e) {
                            logger.error("Ошибка отправки ответа: " + e.getMessage());
                        }
                    });

                    // если клиент запросил выход закрываем соединение
                    if ("__EXIT__".equals(finalResponse.getMessage())) {
                        try { clientChannel.close(); } catch (IOException ignored) {}
                    }
                });
                processingThread.start();

                // ждём завершения обработки перед чтением следующего запроса
                try { processingThread.join(); } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }

                if (!clientChannel.isOpen()) break;
            }
        } catch (Exception e) {
            logger.error("Ошибка обработки клиента: " + e.getMessage(), e);
        } finally {
            try {
                if (clientChannel.isOpen()) clientChannel.close();
                logger.info("Соединение закрыто.");
            } catch (IOException ignored) {}
        }
    }
}
