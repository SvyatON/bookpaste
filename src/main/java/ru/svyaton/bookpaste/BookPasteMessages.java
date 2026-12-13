package ru.svyaton.bookpaste;
//? if >=26.1 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;*/
//?}
//? if >=1.19 {
//? if <26.1 {
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.toast.SystemToast;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;
//?}
//?}
//? if <1.19 {
/*import net.minecraft.client.MinecraftClient;
import net.minecraft.client.toast.SystemToast;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;
import net.minecraft.text.LiteralText;*/
//?}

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

    //? if >=26.2 {
    /*public static void warn(Minecraft client, Component message) {
        if (client == null || client.player == null || repeatWarning(message.getString())) return;
        SystemToast.SystemToastId id = new SystemToast.SystemToastId(3000L);
        client.gui.toastManager().addToast(new SystemToast(id, Component.literal("BookPaste"), message));
    }*/
    //?} else if >=26.1 {
    /*public static void warn(Minecraft client, Component message) {
        if (client == null || client.player == null || repeatWarning(message.getString())) return;
        SystemToast.SystemToastId id = new SystemToast.SystemToastId(3000L);
        client.getToastManager().addToast(SystemToast.multiline(client, id, Component.literal("BookPaste"), message));
    }*/
    //?} else {
    public static void warn(MinecraftClient client, Text message) {
        if (client == null || client.player == null || repeatWarning(message.getString())) return;
        //? if >=1.19 {
        Text title = Text.literal("BookPaste");
        //?} else {
        /*Text title = new LiteralText("BookPaste");*/
        //?}
        //? if >=1.20.5 {
        client.getToastManager().add(SystemToast.create(client, new SystemToast.Type(3000L), title, message));
        //?} else if >=1.20.2 {
        /*if (!tryBookToast(client, title, message)) show(client, message);*/
        //?} else if >=1.16.5 {
        /*client.getToastManager().add(SystemToast.create(client, SystemToast.Type.TUTORIAL_HINT, title, message));*/
        //?} else {
        /*client.getToastManager().add(SystemToast.method_29047(client, SystemToast.Type.TUTORIAL_HINT, title, message));*/
        //?}
    }

    //? if >=1.20.2 {
    //? if <1.20.5 {
    /*private static boolean tryBookToast(MinecraftClient client, Text title, Text message) {
        try {
            for (java.lang.reflect.Method method : SystemToast.class.getDeclaredMethods()) {
                int flags = method.getModifiers();
                if (!java.lang.reflect.Modifier.isPublic(flags) || !java.lang.reflect.Modifier.isStatic(flags)
                        || method.getReturnType() != SystemToast.class) continue;
                Class<?>[] args = method.getParameterTypes();
                if (args.length != 4 || args[0] != MinecraftClient.class || args[2] != Text.class
                        || args[3] != Text.class || args[1].getDeclaringClass() != SystemToast.class) continue;
                Object type = args[1].isEnum() ? args[1].getEnumConstants()[0]
                        : args[1].getConstructor(long.class).newInstance(3000L);
                SystemToast toast = (SystemToast) method.invoke(null, client, type, title, message);
                client.getToastManager().add(toast);
                return true;
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
        }
        return false;
    }*/
    //?}
    //?}
    //?}

    public static boolean checkBookLimits(java.util.List<String> pages) {
        return checkBookPageLimit(BookPagePolicy.effectiveCount(pages)) && checkBookPageLengths(pages);
    }

    public static boolean checkBookPageLengths(java.util.List<String> pages) {
        int limit = BookPasteBookLimits.pageLengthLimit();
        int page = BookPasteBookLimits.firstLongPage(pages, limit);
        if (page == 0) return true;
        //? if >=26.1 {
        /*warn(Minecraft.getInstance(), Component.translatable("text.bookpaste.limit.page_length", page, limit));*/
        //?} else if >=1.19 {
        warn(MinecraftClient.getInstance(), Text.translatable("text.bookpaste.limit.page_length", page, limit));
        //?} else {
        /*warn(MinecraftClient.getInstance(), new net.minecraft.text.TranslatableText("text.bookpaste.limit.page_length", page, limit));*/
        //?}
        return false;
    }

    public static boolean checkBookPageLimit(int pages) {
        return checkBookPageLimit(pages, BookPasteBookLimits.pageLimit());
    }

    public static boolean checkBookPageLimit(int pages, int limit) {
        if (pages <= limit) {
            return true;
        }
        //? if >=26.1 {
        /*warn(Minecraft.getInstance(), Component.translatable("text.bookpaste.limit.changed", limit));*/
        //?} else if >=1.19 {
        warn(MinecraftClient.getInstance(), Text.translatable("text.bookpaste.limit.changed", limit));
        //?} else {
        /*warn(MinecraftClient.getInstance(), new net.minecraft.text.TranslatableText("text.bookpaste.limit.changed", limit));*/
        //?}
        return false;
    }

    //? if >=26.1 {
    /*public static void show(Minecraft client, Component message) {
        if (client == null || client.player == null) {
            return;
        }
        client.player.sendOverlayMessage(message);
    }*/
    //?} else {
    public static void show(MinecraftClient client, Text message) {
        if (client == null || client.player == null) {
            return;
        }
        client.player.sendMessage(message, true);
    }
    //?}
    //? if >=26.1 {
    /*public static void showModeChanged(Minecraft client, PasteFormatMode mode) {
        if (client.player == null) {
            return;
        }
        show(client, Component.literal(I18n.get(
                "text.bookpaste.mode.changed",
                I18n.get("text.bookpaste.config.mode." + mode.id())
        )));
    }*/
    //?}
    //? if >=1.19 {
    //? if <26.1 {
    public static void showModeChanged(MinecraftClient client, PasteFormatMode mode) {
        if (client.player == null) {
            return;
        }

        show(client, Text.literal(I18n.translate(
                "text.bookpaste.mode.changed",
                I18n.translate("text.bookpaste.config.mode." + mode.id())
        )));
    }
    //?}
    //?}
    //? if <1.19 {
    /*public static void showModeChanged(MinecraftClient client, PasteFormatMode mode) {
        if (client.player == null) {
            return;
        }

        show(client, new LiteralText(I18n.translate(
                "text.bookpaste.mode.changed",
                I18n.translate("text.bookpaste.config.mode." + mode.id())
        )));
    }*/
    //?}
}
