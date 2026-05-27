package client.gui;

import java.util.Locale;
import java.util.ResourceBundle;
import java.util.ArrayList;
import java.util.List;

/**
 * Синглтон для управления локализацией.
 * Хранит текущую локаль и ResourceBundle, уведомляет слушателей при смене языка.
 */
public class LocaleManager {
    private static LocaleManager instance;
    private ResourceBundle bundle;
    private Locale currentLocale;
    private final List<Runnable> listeners = new ArrayList<>();

    public static final Locale[] SUPPORTED = {
        new Locale("ru"),
        new Locale("de"),
        new Locale("hr"),
        new Locale("es", "CR")
    };
    public static final String[] LANG_NAMES = {"Русский", "Deutsch", "Hrvatski", "Español (CR)"};

    private LocaleManager() {
        setLocale(new Locale("ru"));
    }

    public static LocaleManager getInstance() {
        if (instance == null) instance = new LocaleManager();
        return instance;
    }

    public void setLocale(Locale locale) {
        this.currentLocale = locale;
        this.bundle = ResourceBundle.getBundle("i18n/messages", locale);
        listeners.forEach(Runnable::run);
    }

    public String get(String key) {
        try { return bundle.getString(key); }
        catch (Exception e) { return key; }
    }

    public Locale getLocale() { return currentLocale; }

    public void addListener(Runnable r) { listeners.add(r); }
}
