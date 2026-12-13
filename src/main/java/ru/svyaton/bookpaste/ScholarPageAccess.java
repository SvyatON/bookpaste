package ru.svyaton.bookpaste;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class ScholarPageAccess {
    private ScholarPageAccess() {
    }

    private static final String EDIT_SCREEN = "io.github.mortuusars.scholar.client.gui.screen.edit.SpreadBookEditScreen";
    private static final String LECTERN_SCREEN = "io.github.mortuusars.scholar.client.gui.screen.edit.LecternSpreadBookEditScreen";

    static boolean isEditor(Class<?> type) {
        return hasType(type, EDIT_SCREEN);
    }

    static boolean isLectern(Object screen) {
        return hasType(screen.getClass(), LECTERN_SCREEN);
    }

    private static boolean hasType(Class<?> type, String name) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            if (name.equals(current.getName())) return true;
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    static List<String> pages(Object screen) throws ReflectiveOperationException {
        return (List<String>) field(screen.getClass(), "pages").get(screen);
    }

    public static int pageCount(Object screen) {
        try {
            return BookPagePolicy.effectiveCount(pages(screen));
        } catch (ReflectiveOperationException | ClassCastException incompatible) {
            return 0;
        }
    }

    public static int navigationLimit(Object screen, int original) {
        int limit = ScholarCompat.pageLimit(screen, original);
        return isEditor(screen.getClass()) ? Math.max(limit, pageCount(screen)) : limit;
    }

    public interface SavedDraft {
        List<String> bookpaste$savedPages();
    }

    public static List<String> snapshot(Object screen) {
        try {
            List<String> pages = pages(screen);
            return new ArrayList<>(pages.subList(0, BookPagePolicy.effectiveCount(pages)));
        } catch (ReflectiveOperationException | ClassCastException incompatible) {
            return null;
        }
    }

    static boolean cleanOrReverted(Object screen) {
        try {
            Field modified = field(screen.getClass(), "bookModified");
            int flags = modified.getModifiers();
            if (modified.getType() != boolean.class || java.lang.reflect.Modifier.isStatic(flags)) return false;
            if (!modified.getBoolean(screen)) return true;
            if (!(screen instanceof SavedDraft) || java.lang.reflect.Modifier.isFinal(flags)) return false;
            List<String> saved = ((SavedDraft) screen).bookpaste$savedPages();
            if (saved == null || !PasteUndo.samePages(saved, pages(screen))) return false;
            modified.setBoolean(screen, false);
            return true;
        } catch (ReflectiveOperationException | IllegalArgumentException | ClassCastException incompatible) {
            return false;
        }
    }

    static int visibleUtf16(String formatted, int codePoints) {
        int visible = 0;
        for (int i = 0; i < formatted.length() && codePoints > 0;) {
            if (formatted.charAt(i) == '\u00a7' && i + 1 < formatted.length()) {
                i += 2;
            } else {
                int width = Character.charCount(formatted.codePointAt(i));
                visible += width;
                i += width;
                codePoints--;
            }
        }
        return visible;
    }

    static int visibleCodePoints(String formatted, int rawOffset) {
        int visible = 0;
        for (int i = 0; i < rawOffset && i < formatted.length();) {
            if (formatted.charAt(i) == '\u00a7' && i + 1 < formatted.length()) {
                i += 2;
            } else {
                i += Character.charCount(formatted.codePointAt(i));
                visible++;
            }
        }
        return visible;
    }

    private static Object textBox(Object screen, int page) throws ReflectiveOperationException {
        return field(screen.getClass(), page % 2 == 0 ? "leftPageTextBox" : "rightPageTextBox").get(screen);
    }

    private static void move(Object screen, int page, int caret, int anchor) {
        EditorSelection.move(() -> {
            Object box = textBox(screen, page);
            //? if >=1.20 {
            if (screen instanceof LecternDraft) {
                Field modified = field(screen.getClass(), "bookModified");
                boolean pending = modified.getBoolean(screen);
                modified.setBoolean(screen, false);
                try {
                    ScholarCompat.focus(screen, box);
                } finally {
                    if (pending) modified.setBoolean(screen, true);
                }
            } else
            //?}
            ScholarCompat.focus(screen, box);
            return EditorSelection.scholar(box.getClass().getMethod("getEditor").invoke(box));
        }, caret, anchor);
    }

    public static boolean updateRightPage(Object screen, boolean previouslyDisabled) {
        try {
            int spread = field(screen.getClass(), "currentSpread").getInt(screen);
            boolean disabled = 2L * spread + 1 >= navigationLimit(screen, 100);
            if (disabled || previouslyDisabled) {
                ScholarCompat.setRightPageEnabled(screen, textBox(screen, 0), textBox(screen, 1), !disabled);
            }
            return disabled;
        } catch (ReflectiveOperationException incompatible) {
            return previouslyDisabled;
        }
    }

    @SuppressWarnings("unchecked")
    static boolean paste(Object screen, Object editor, Object focused, String clipboard, String input,
            Supplier<String> read, Consumer<String> write) {
        boolean committed = false;
        try {
            int spread = field(screen.getClass(), "currentSpread").getInt(screen);
            int side = focused == textBox(screen, 0) ? 0 : focused == textBox(screen, 1) ? 1 : -1;
            if (side < 0 || focused == null || focused.getClass().getMethod("getEditor").invoke(focused) != editor) {
                return false;
            }
            int start = spread * 2 + side;
            int limit = ScholarCompat.pageLimit(screen, 100);
            List<String> before = new ArrayList<>(pages(screen));
            int savedCount = BookPagePolicy.effectiveCount(before);
            if (!BookPasteMessages.checkBookPageLimit(Math.max(savedCount, start + 1), limit)) return true;

            List<String> working = new ArrayList<>(before.subList(0, Math.min(before.size(), limit)));
            while (working.size() <= start) working.add("");
            String page = working.get(start);
            EditorSelection selection = EditorSelection.scholar(editor);
            int caret = selection.bookpaste$cursor();
            int anchor = selection.bookpaste$anchor();
            Predicate<String> validator = (Predicate<String>) editor.getClass().getMethod("getValidator").invoke(editor);
            int pageTextLimit = BookPasteBookLimits.pageLengthLimit();
            Method parse = page.indexOf('\u00a7') < 0 && input.indexOf('\u00a7') < 0 ? null : parser(editor);
            PasteHelper.PageFitter fitter = candidate -> candidate.length() <= pageTextLimit
                    && validator.test(candidate) && fitsStoredText(candidate, pageTextLimit, parse);
            CursorPaste.Result result = CursorPaste.insertFormattedBook(working, start, visibleUtf16(page, caret),
                    visibleUtf16(page, anchor), PasteHelper.normalizeClipboard(input), limit, fitter);
            String remaining = result.used == 0 ? clipboard : result.remaining;
            if (result.used > 0) {
                int target = start + result.cursorPart;
                if (!before.equals(working) || spread != target / 2) replacePages(screen, working, target / 2);
                committed = true;
                int offset = visibleCodePoints(result.parts.get(result.cursorPart), result.offset);
                move(screen, target, offset, offset);
                List<String> after = new ArrayList<>(pages(screen));
                int source = target / 2 * 2 + side;
                String rendered = source < after.size() && after.get(source).indexOf('\u00a7') >= 0
                        ? editor.getClass().getMethod("getString").invoke(editor).toString() : null;
                if (!PasteUndo.completePaste(screen, clipboard, remaining, read, write, () -> {
                    if (!BookPagePolicy.fits(before, ScholarCompat.pageLimit(screen, 100))
                            || !sameDraft(after, pages(screen), source, rendered)) return false;
                    replacePages(screen, before, spread);
                    move(screen, start, caret, anchor);
                    return true;
                })) return true;
            }
            ScholarCompat.sendStatus(result.used, remaining, fitter);
            return true;
        } catch (ReflectiveOperationException | RuntimeException exception) {
            Logger.getLogger("BookPaste").log(Level.WARNING, "Could not paste into Scholar", exception);
            return committed;
        }
    }

    private static Method parser(Object editor) {
        try {
            Method parse = editor.getClass().getMethod("getString").getReturnType().getMethod("parse", String.class);
            return java.lang.reflect.Modifier.isStatic(parse.getModifiers()) ? parse : null;
        } catch (NoSuchMethodException incompatible) {
            return null;
        }
    }

    static boolean fitsStoredText(String candidate, int limit, Method parse) {
        if (candidate.indexOf('\u00a7') < 0) return true;
        if (parse == null) return false;
        try {
            return parse.invoke(null, candidate).toString().length() <= limit;
        } catch (ReflectiveOperationException incompatible) {
            return false;
        }
    }

    static boolean sameDraft(List<String> expected, List<String> current, int source, String rendered) {
        if (PasteUndo.samePages(expected, current)) return true;
        if (rendered == null || source >= expected.size()) return false;
        List<String> canonical = new ArrayList<>(expected);
        canonical.set(source, rendered);
        return PasteUndo.samePages(canonical, current);
    }

    //? if >=1.20 {
    public interface LecternDraft {
        void bookpaste$spreadJumped();
    }

    public static boolean turnDraft(Object screen, int direction, boolean localSpread) {
        int limit = ScholarCompat.pageLimit(screen, 100);
        int existing = pageCount(screen);
        if (!localSpread && existing <= limit) return false;
        try {
            int spread = field(screen.getClass(), "currentSpread").getInt(screen);
            if (existing <= limit) {
                Object menu = field(screen.getClass(), "menu").get(screen);
                if (menu == null || (int) lecternMethod(menu.getClass(), "getCurrentSpread").invoke(menu) == spread) return false;
            }
            long page = 2L * (spread + (long) direction);
            if (page >= 0 && (direction < 0 || page < Math.max(limit, existing))) {
                lecternMethod(screen.getClass(), "updatePage", int.class).invoke(screen, (int) page);
            }
            return true;
        } catch (java.lang.reflect.InvocationTargetException failure) {
            Logger.getLogger("BookPaste").log(Level.WARNING, "Could not turn Scholar draft page", failure.getCause());
            return true;
        } catch (ReflectiveOperationException | ClassCastException incompatible) {
            return false;
        }
    }

    private static Method lecternMethod(Class<?> type, String name, Class<?>... parameters) throws NoSuchMethodException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                Method method = current.getDeclaredMethod(name, parameters);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
            }
        }
        throw new NoSuchMethodException(name);
    }
    //?}

    public static void replacePages(Object screen, List<String> replacement, int spread) throws ReflectiveOperationException {
        List<String> pages = pages(screen);
        List<String> previous = new ArrayList<>(pages);
        Field current = field(screen.getClass(), "currentSpread");
        Field modified = field(screen.getClass(), "bookModified");
        int previousSpread = current.getInt(screen);
        boolean previousModified = modified.getBoolean(screen);
        Method refresh = method(screen.getClass());
        try {
            pages.clear();
            pages.addAll(replacement);
            current.setInt(screen, spread);
            modified.setBoolean(screen, true);
            refresh.invoke(screen, false);
            //? if >=1.20 {
            if (spread != previousSpread && screen instanceof LecternDraft) {
                ((LecternDraft) screen).bookpaste$spreadJumped();
            }
            //?}
        } catch (ReflectiveOperationException | RuntimeException failure) {
            pages.clear();
            pages.addAll(previous);
            current.setInt(screen, previousSpread);
            modified.setBoolean(screen, previousModified);
            try {
                refresh.invoke(screen, false);
            } catch (ReflectiveOperationException | RuntimeException restoreFailure) {
                failure.addSuppressed(restoreFailure);
            }
            throw failure;
        }
    }

    static Field field(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static Method method(Class<?> type) throws NoSuchMethodException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                Method method = current.getDeclaredMethod("setTextBoxes", boolean.class);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
            }
        }
        throw new NoSuchMethodException("setTextBoxes");
    }
}
