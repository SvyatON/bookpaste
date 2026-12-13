package ru.svyaton.bookpaste;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;

public final class BookPasteMessages {
    private BookPasteMessages() {
    }

    private static String previousWarning;
    private static long previousWarningTime;

    private static boolean repeatWarning(String text) {
        long now = System.nanoTime();
        boolean repeated = text.equals(previousWarning) && now - previousWarningTime < 3_000_000_000L;
        previousWarning = text;
        previousWarningTime = now;
        return repeated;
    }

    public static void warn(Minecraft client, Component message) {
        if (client == null || client.player == null || repeatWarning(message.getString())) return;
        BookPasteClient.showWarning(client, message);
    }

    public static boolean checkBookPageLimit(int pages) {
        return checkBookPageLimit(pages, BookPasteBookLimits.pageLimit());
    }

    public static boolean checkBookPageLimit(int pages, int limit) {
        if (pages <= limit) {
            return true;
        }
        warn(Minecraft.getInstance(), Component.translatable("text.bookpaste.limit.changed", limit));
        return false;
    }

    public static void show(Minecraft client, Component message) {
        if (client == null || client.player == null) {
            return;
        }
        client.player.displayClientMessage(message, true);
    }

    public static void showModeChanged(Minecraft client, PasteFormatMode mode) {
        if (client.player == null) {
            return;
        }

        show(client, Component.literal(I18n.get(
                "text.bookpaste.mode.changed",
                I18n.get("text.bookpaste.config.mode." + mode.id())
        )));
    }

}
