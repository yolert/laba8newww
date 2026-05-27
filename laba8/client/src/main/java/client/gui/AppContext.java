package client.gui;

import client.NetworkClient;

/**
 * Хранит глобальное состояние сессии: логин, пароль, сетевой клиент.
 */
public class AppContext {
    private static String login;
    private static String password;
    private static NetworkClient networkClient = new NetworkClient();

    public static String getLogin() { return login; }
    public static String getPassword() { return password; }
    public static NetworkClient getNetworkClient() { return networkClient; }

    public static void setCredentials(String l, String p) {
        login = l;
        password = p;
    }

    public static void clear() {
        login = null;
        password = null;
    }
}
