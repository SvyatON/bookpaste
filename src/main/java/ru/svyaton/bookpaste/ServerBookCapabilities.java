package ru.svyaton.bookpaste;

public final class ServerBookCapabilities {
    private static volatile Limit limit;

    private ServerBookCapabilities() {
    }

    public static void reset() {
        limit = null;
    }

    public static void accept(Object source, int protocol, int pages) {
        if (source == null || protocol != 1 || pages < 1) return;
        limit = new Limit(source, pages);
    }

    public static int pageLimit(Object currentConnection) {
        Limit current = limit;
        return current != null && currentConnection == current.connection ? current.pages : BookPasteBookLimits.MAX_PAGE_COUNT;
    }

    private static final class Limit {
        private final Object connection;
        private final int pages;

        private Limit(Object connection, int pages) {
            this.connection = connection;
            this.pages = pages;
        }
    }
}
