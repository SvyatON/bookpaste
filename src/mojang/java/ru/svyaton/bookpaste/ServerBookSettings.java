package ru.svyaton.bookpaste;

public final class ServerBookSettings {
    private static volatile boolean loaded;

    private ServerBookSettings() {
    }

    public static synchronized void load() {
        if (BookPaste.isDedicatedServer()) {
            BookPasteConfigManager.loadForServer();
        } else {
            BookPasteConfigManager.load();
        }
        loaded = true;
    }

    public static int pageLimit() {
        if (!loaded) load();
        BookPasteConfig current = BookPasteConfigManager.getConfig();
        if (!current.customBookPages()) return 100;
        int value = current.maxPages();
        return value == 0 ? Integer.MAX_VALUE : value;
    }
}
