package ru.svyaton.bookpaste;

public final class ServerBookCapabilities {
    public static final int SCHOLAR_LECTERN = 2;
    private static volatile boolean lecternCodec;
    private static volatile Limit limit;

    public static void registerLecternCodec() {
        lecternCodec = true;
    }

    public interface LecternMenu {}

    private static final class MenuSupport {
        static final boolean PRESENT = detect();

        private static boolean detect() {
            try {
                Class<?> menu = Class.forName("io.github.mortuusars.scholar.menu.LecternSpreadBookEditMenu",
                        false, ServerBookCapabilities.class.getClassLoader());
                if (!LecternMenu.class.isAssignableFrom(menu)
                        || menu.getDeclaredMethod("getSpreadCount").getReturnType() != int.class) return false;
                for (java.lang.reflect.Method method : menu.getDeclaredMethods()) {
                    String name = method.getName();
                    if (("clickMenuButton".equals(name) || "onButtonClick".equals(name)
                            || "method_7604".equals(name) || "m_6366_".equals(name))
                            && method.getReturnType() == boolean.class && method.getParameterCount() == 2
                            && method.getParameterTypes()[1] == int.class) return true;
                }
                return false;
            } catch (ReflectiveOperationException | LinkageError unavailable) {
                return false;
            }
        }
    }

    public static boolean hasLecternCodec() {
        return lecternCodec && MenuSupport.PRESENT;
    }

    public static boolean supportsLectern(Object connection) {
        Limit current = limit;
        return hasLecternCodec() && (connection == null
                || current != null && current.connection == connection && current.lectern);
    }

    private ServerBookCapabilities() {
    }

    public static void reset() {
        limit = null;
    }

    public static void accept(Object source, int protocol, int pages) {
        if (source == null || pages < 1) return;
        Limit current = limit;
        if (protocol == 1) {
            limit = new Limit(source, pages, current != null && source == current.connection && current.lectern);
        } else if (protocol == SCHOLAR_LECTERN && current != null && source == current.connection && pages == current.pages) {
            limit = new Limit(source, current.pages, true);
        }
    }

    public static int pageLimit(Object currentConnection) {
        int confirmed = confirmedPageLimit(currentConnection);
        return confirmed == 0 ? BookPasteBookLimits.MAX_PAGE_COUNT : confirmed;
    }

    static int confirmedPageLimit(Object currentConnection) {
        Limit current = limit;
        return current != null && currentConnection == current.connection ? current.pages : 0;
    }

    private static final class Limit {
        private final Object connection;
        private final int pages;
        private final boolean lectern;

        private Limit(Object connection, int pages, boolean lectern) {
            this.connection = connection;
            this.pages = pages;
            this.lectern = lectern;
        }
    }
}
