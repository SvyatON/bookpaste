package ru.svyaton.bookpaste;

import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;
//? if >=26.3 {
/*import com.mojang.blaze3d.platform.InputConstants;*/
//?} else {
import org.lwjgl.glfw.GLFW;
//?}

public final class PasteUndo {
    private static final boolean MAC = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).startsWith("mac");
    private static Object screen;
    private static Restore restore;

    private PasteUndo() {
    }

    public static boolean isShortcut(int key, int modifiers) {
        //? if >=26.3 {
        /*int primary = MAC ? InputConstants.MOD_SUPER : InputConstants.MOD_CONTROL;
        int keys = InputConstants.MOD_CONTROL | InputConstants.MOD_SUPER | InputConstants.MOD_SHIFT | InputConstants.MOD_ALT;
        return key == InputConstants.KEY_Z && (modifiers & primary) != 0
                && (modifiers & (keys & ~primary)) == 0;*/
        //?} else {
        int primary = MAC ? GLFW.GLFW_MOD_SUPER : GLFW.GLFW_MOD_CONTROL;
        int keys = GLFW.GLFW_MOD_CONTROL | GLFW.GLFW_MOD_SUPER | GLFW.GLFW_MOD_SHIFT | GLFW.GLFW_MOD_ALT;
        return key == GLFW.GLFW_KEY_Z && (modifiers & keys) == primary;
        //?}
    }

    public static void completePaste(Object owner, String original, String remaining,
            Supplier<String> readClipboard, Consumer<String> writeClipboard, Restore action) {
        boolean replaced = !remaining.isEmpty() && !remaining.equals(original)
                && replaceClipboard(original, remaining, readClipboard, writeClipboard);
        screen = owner;
        restore = () -> {
            if (!action.run()) return false;
            if (replaced) replaceClipboard(remaining, original, readClipboard, writeClipboard);
            return true;
        };
    }

    private static boolean replaceClipboard(String expected, String replacement,
            Supplier<String> read, Consumer<String> write) {
        try {
            if (!expected.equals(read.get())) return false;
            write.accept(replacement);
            return true;
        } catch (RuntimeException failure) {
            Logger.getLogger("BookPaste").log(Level.WARNING, "Could not update the clipboard", failure);
            return false;
        }
    }

    public static void retainFor(Object owner) {
        if (screen != owner) {
            screen = null;
            restore = null;
        }
    }

    public static boolean undo(Object owner) {
        if (owner != screen || restore == null) return false;
        Restore action = restore;
        screen = null;
        restore = null;
        try {
            return action.run();
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Logger.getLogger("BookPaste").log(Level.WARNING, "Could not undo BookPaste insertion", failure);
            return false;
        }
    }

    @FunctionalInterface
    public interface Restore {
        boolean run() throws ReflectiveOperationException;
    }
}
