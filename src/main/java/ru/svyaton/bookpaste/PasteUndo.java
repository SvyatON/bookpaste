package ru.svyaton.bookpaste;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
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
    private static ClipboardChange draft;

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

    public static boolean completePaste(Object owner, String original, String remaining,
            Supplier<String> readClipboard, Consumer<String> writeClipboard, Restore action) {
        retainFor(owner);
        ClipboardChange previous = draft != null && draft.remaining.equals(original) ? draft : null;
        boolean partial = !remaining.isEmpty() && !remaining.equals(original);
        Change change = partial ? replaceClipboard(original, remaining, readClipboard, writeClipboard) : null;
        String written = change == null ? null : change.confirmed;
        screen = owner;
        if (written != null) {
            draft = new ClipboardChange(previous == null ? original : previous.original,
                    written, readClipboard, writeClipboard);
        } else {
            draft = !partial || change == Change.ORIGINAL ? previous : null;
        }
        restore = () -> {
            if (!action.run()) return false;
            if (written != null) {
                Change result = replaceClipboard(written, original, readClipboard, writeClipboard);
                if (result.confirmed != null) {
                    draft = previous == null ? null : new ClipboardChange(previous.original,
                            result.confirmed, previous.read, previous.write);
                } else {
                    if (result != Change.ORIGINAL) draft = null;
                    if (result.restoreFailed()) ClipboardMessages.restoreFailed();
                }
            }
            return true;
        };
        if (!partial || written != null || change == Change.ALREADY) return true;
        if (change == Change.CHANGED) ClipboardMessages.changed();
        else if (change == Change.ORIGINAL) ClipboardMessages.originalRemains();
        else ClipboardMessages.writeFailed();
        return false;
    }

    private static final class Change {
        static final Change CHANGED = new Change(null);
        static final Change EMPTY = new Change(null);
        static final Change ALREADY = new Change(null);
        static final Change ORIGINAL = new Change(null);
        static final Change UNKNOWN = new Change(null);
        final String confirmed;

        Change(String confirmed) {
            this.confirmed = confirmed;
        }

        boolean restoreFailed() {
            return this == ORIGINAL || this == UNKNOWN;
        }
    }

    private static Change replaceClipboard(String expected, String replacement,
            Supplier<String> read, Consumer<String> write) {
        try {
            String current = read.get();
            if (!expected.equals(current)) {
                if (sameText(replacement, current)) return Change.ALREADY;
                return current == null || current.isEmpty() ? Change.EMPTY : Change.CHANGED;
            }
            write.accept(replacement);
            String actual = read.get();
            if (actual == null || actual.isEmpty() || expected.equals(actual)) actual = read.get();
            if (sameText(replacement, actual)) return new Change(actual);
            return expected.equals(actual) ? Change.ORIGINAL : Change.UNKNOWN;
        } catch (RuntimeException failure) {
            Logger.getLogger("BookPaste").log(Level.WARNING, "Could not update the clipboard: {0}",
                    failure.getClass().getName());
            return Change.UNKNOWN;
        }
    }

    private static boolean sameText(String expected, String actual) {
        if (expected.equals(actual)) return true;
        if (actual == null || (expected.indexOf('\r') < 0 && actual.indexOf('\r') < 0)) return false;
        int i = 0, j = 0;
        while (i < expected.length() && j < actual.length()) {
            char a = expected.charAt(i++), b = actual.charAt(j++);
            if (a == '\r') {
                if (i < expected.length() && expected.charAt(i) == '\n') i++;
                a = '\n';
            }
            if (b == '\r') {
                if (j < actual.length() && actual.charAt(j) == '\n') j++;
                b = '\n';
            }
            if (a != b) return false;
        }
        return i == expected.length() && j == actual.length();
    }

    public static boolean samePages(List<?> expected, List<?> actual) {
        int count = expected.size();
        if (actual.size() < count) return false;
        for (int i = 0; i < count; i++) {
            if (!Objects.equals(expected.get(i), actual.get(i))) return false;
        }
        for (int i = count; i < actual.size(); i++) {
            if (!"".equals(actual.get(i))) return false;
        }
        return true;
    }

    public static void retainFor(Object owner) {
        if (screen != owner) clear();
    }

    private static void clear() {
        screen = null;
        restore = null;
        draft = null;
    }

    public static void cancelDraft(Object owner) {
        if (owner == null || owner != screen) return;
        ClipboardChange change = draft;
        clear();
        if (change != null && replaceClipboard(change.remaining, change.original, change.read, change.write).restoreFailed()) {
            ClipboardMessages.restoreFailed();
        }
    }

    public static boolean undo(Object owner) {
        if (owner != screen || restore == null) return false;
        try {
            if (!restore.run()) return false;
            restore = null;
            if (draft == null) clear();
            return true;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            restore = null;
            Logger.getLogger("BookPaste").log(Level.WARNING, "Could not undo BookPaste insertion", failure);
            return false;
        }
    }

    private static final class ClipboardChange {
        final String original;
        final String remaining;
        final Supplier<String> read;
        final Consumer<String> write;

        ClipboardChange(String original, String remaining, Supplier<String> read, Consumer<String> write) {
            this.original = original;
            this.remaining = remaining;
            this.read = read;
            this.write = write;
        }
    }

    @FunctionalInterface
    public interface Restore {
        boolean run() throws ReflectiveOperationException;
    }
}
