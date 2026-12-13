package ru.svyaton.bookpaste;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class ScribblePageAccess {
    private ScribblePageAccess() {
    }

    public static String continueFormatting(String page, String remaining) {
        return PasteHelper.continueFormatting(page, remaining);
    }

    public static Object parseFormattedText(String text) {
        for (String name : new String[]{"me.chrr.scribble.text.StyledText", "me.chrr.scribble.book.RichText"}) {
            try {
                Class<?> type = Class.forName(name, false, ScribblePageAccess.class.getClassLoader());
                return type.getMethod("fromFormattedString", String.class).invoke(null, text);
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return null;
    }

    public static String formattedText(Object text) throws ReflectiveOperationException {
        if (text == null) return "";
        if (text instanceof String) return (String) text;
        for (String name : new String[]{"getAsFormattedStringLossy", "getAsFormattedString"}) {
            try {
                return (String) invoke(text, name);
            } catch (NoSuchMethodException ignored) {
            }
        }
        throw new NoSuchMethodException("Cannot read formatted Scribble text: " + text.getClass().getName());
    }

    public static List<String> readPages(Object screen) throws ReflectiveOperationException {
        Object value = field(screen.getClass(), "pages").get(screen);
        if (!(value instanceof List<?>)) throw new IllegalStateException("Missing Scribble pages");
        List<String> result = new ArrayList<>();
        for (Object page : (List<?>) value) result.add(formattedText(page));
        return result;
    }

    public static int focusedPage(Object screen, Predicate<Object> isFocused) throws ReflectiveOperationException {
        int current = (int) field(screen.getClass(), "currentPage").get(screen);
        Object value = field(screen.getClass(), "textAreas").get(screen);
        if (value instanceof List<?>) {
            List<?> areas = (List<?>) value;
            for (int i = 0; i < areas.size(); i++) {
                if (isFocused.test(areas.get(i))) return current + i;
            }
        }
        return current;
    }

    @SuppressWarnings("unchecked")
    public static List<String> pagesForSave(Object screen) {
        try {
            return (List<String>) invoke(screen, "getPagesAsStrings", new Class<?>[]{boolean.class}, true);
        } catch (ReflectiveOperationException | ClassCastException incompatible) {
            return null;
        }
    }

    public static int pageCount(Object screen) {
        List<String> pages = pagesForSave(screen);
        return pages == null ? 0 : pages.size();
    }

    static final class Draft {
        private final List<?> pages;
        private final boolean dirty;

        Draft(Object screen) throws ReflectiveOperationException {
            pages = new ArrayList<>((List<?>) field(screen.getClass(), "pages").get(screen));
            dirty = field(screen.getClass(), "dirty").getBoolean(screen);
        }

        boolean matches(Object screen) throws ReflectiveOperationException {
            List<?> current = (List<?>) field(screen.getClass(), "pages").get(screen);
            if (current.size() < pages.size() || !pages.equals(current.subList(0, pages.size()))) return false;
            for (int i = pages.size(); i < current.size(); i++) {
                if (!formattedText(current.get(i)).isEmpty()) return false;
            }
            return true;
        }

        void restore(Object screen, int currentPage) throws ReflectiveOperationException {
            updateDraft(screen, pages, currentPage, dirty);
        }

        void insert(Object screen, List<String> before, List<String> text, int start, int count, int target)
                throws ReflectiveOperationException {
            Class<?> type = pageType(field(screen.getClass(), "pages"), pages);
            Method convert = type.getMethod("fromFormattedString", String.class);
            List<Object> replacement = new ArrayList<>(text.size());
            int shift = Math.max(0, count - 1 - CursorPaste.emptyPagesAfter(before, start));
            for (int i = 0; i < text.size(); i++) {
                int old = i < start ? i : i - shift;
                if ((i < start || i >= start + count) && old >= 0 && old < pages.size()) {
                    replacement.add(pages.get(old));
                } else {
                    replacement.add(convert.invoke(null, text.get(i)));
                }
            }
            updateDraft(screen, replacement, target, true);
        }
    }

    @SuppressWarnings("unchecked")
    private static void updateDraft(Object screen, List<?> replacement, int currentPage, boolean modified)
            throws ReflectiveOperationException {
        List<Object> pages = (List<Object>) field(screen.getClass(), "pages").get(screen);
        List<Object> previous = new ArrayList<>(pages);
        Field current = field(screen.getClass(), "currentPage");
        Field dirty = field(screen.getClass(), "dirty");
        int previousPage = current.getInt(screen);
        boolean previousDirty = dirty.getBoolean(screen);
        try {
            pages.clear();
            pages.addAll(replacement);
            invoke(screen, "showPage", new Class<?>[]{int.class, boolean.class}, currentPage, false);
            invoke(screen, "updateCurrentPages");
            dirty.setBoolean(screen, modified);
        } catch (ReflectiveOperationException | RuntimeException exception) {
            pages.clear();
            pages.addAll(previous);
            current.setInt(screen, previousPage);
            dirty.setBoolean(screen, previousDirty);
            try {
                invoke(screen, "updateCurrentPages");
            } catch (ReflectiveOperationException | RuntimeException restoreFailure) {
                exception.addSuppressed(restoreFailure);
            }
            throw exception;
        }
    }

    private static final ClassValue<Field> INSERT_BUTTON = new ClassValue<Field>() {
        @Override protected Field computeValue(Class<?> type) {
            for (String name : new String[]{"insertPageButton", "scribble$insertPageButton"}) {
                try {
                    Field button = field(type, name);
                    if (button.getType().getName().startsWith("me.chrr.scribble.")) return button;
                } catch (NoSuchFieldException ignored) {
                }
            }
            return null;
        }
    };

    public static BooleanConsumer onLegacyDiscard(Object editor, BooleanConsumer action, Supplier<Object> current) {
        if (current.get() != editor || !(editor instanceof BookPasteBookEditAccess)) return action;
        BookPasteBookEditAccess access = (BookPasteBookEditAccess) editor;
        EditorSelection selection = access.bookpaste$selection();
        int cursor = selection == null ? 0 : selection.bookpaste$cursor();
        int anchor = selection == null ? 0 : selection.bookpaste$anchor();
        return confirmed -> {
            boolean discard = ScribbleCompat.isDiscardScreen(current.get());
            action.accept(confirmed);
            if (!discard) return;
            if (confirmed && current.get() == null) {
                PasteUndo.cancelDraft(editor);
            } else if (!confirmed && current.get() == editor && selection != null) {
                EditorSelection.move(access::bookpaste$selection, cursor, anchor);
            }
        };
    }

    public static Object legacyInsertButton(Object screen) {
        Field button = INSERT_BUTTON.get(screen.getClass());
        try {
            return button == null ? null : button.get(screen);
        } catch (IllegalAccessException incompatible) {
            return null;
        }
    }

    public static List<String> readLegacyCache(Object screen, int pageCount) throws ReflectiveOperationException {
        Object cache = optionalField(screen, "richPages");
        if (cache == null) cache = optionalField(screen, "synchronizedPages");
        if (cache == null) return null;
        List<String> result = new ArrayList<>();
        if (cache instanceof List<?>) {
            for (Object page : (List<?>) cache) result.add(formattedText(page));
        } else {
            for (int i = 0; i < pageCount; i++) {
                result.add(formattedText(invoke(cache, "get", new Class<?>[]{int.class}, i)));
            }
        }
        return result;
    }

    public static LegacyReplacement stageLegacy(Object screen, List<String> text, List<String> original) throws ReflectiveOperationException {
        return stageLegacy(screen, text, original, null);
    }

    public static LegacyReplacement stageLegacy(Object screen, List<String> text, List<String> original, List<String> backing) throws ReflectiveOperationException {
        Object cache = optionalField(screen, "richPages");
        if (cache == null) cache = optionalField(screen, "synchronizedPages");
        if (cache == null) return new LegacyReplacement(null, null, null, null);
        Class<?> richText = screen.getClass().getClassLoader().loadClass("me.chrr.scribble.book.RichText");
        Method converter = richText.getMethod("fromFormattedString", String.class);
        List<Object> replacement = new ArrayList<>();
        for (String page : text) replacement.add(converter.invoke(null, page));
        List<?> previous = cache instanceof List<?> ? new ArrayList<>((List<?>) cache) : new ArrayList<>(original);
        LegacyReplacement result = new LegacyReplacement(cache, replacement, new ArrayList<>(text), previous);
        result.backing = backing;
        return result;
    }

    public static final class LegacyReplacement {
        private List<String> backing;
        private final Object cache;
        private final List<?> richText;
        private final List<String> text;
        private final List<?> previous;

        private LegacyReplacement(Object cache, List<?> richText, List<String> text, List<?> previous) {
            this.cache = cache;
            this.richText = richText;
            this.text = text;
            this.previous = previous;
        }

        @SuppressWarnings("unchecked")
        public void commit() throws ReflectiveOperationException {
            if (cache instanceof List<?>) {
                List<Object> pages = (List<Object>) cache;
                pages.clear();
                pages.addAll(richText);
            } else if (cache != null) {
                if (backing != null) {
                    backing.clear();
                    backing.addAll(text);
                }
                invoke(cache, "populate", new Class<?>[]{List.class}, backing == null ? text : backing);
            }
        }

        @SuppressWarnings("unchecked")
        public void rollback() throws ReflectiveOperationException {
            if (cache instanceof List<?>) {
                List<Object> pages = (List<Object>) cache;
                pages.clear();
                pages.addAll(previous);
            } else if (cache != null) {
                if (backing != null) {
                    backing.clear();
                    for (Object page : previous) backing.add((String) page);
                }
                invoke(cache, "populate", new Class<?>[]{List.class}, backing == null ? previous : backing);
            }
        }
    }

    private static Object optionalField(Object target, String name) throws IllegalAccessException {
        try {
            return field(target.getClass(), name).get(target);
        } catch (NoSuchFieldException ignored) {
            return null;
        }
    }

    private static Class<?> pageType(Field pagesField, List<?> pages) throws NoSuchMethodException {
        java.lang.reflect.Type generic = pagesField.getGenericType();
        if (generic instanceof java.lang.reflect.ParameterizedType) {
            java.lang.reflect.Type page = ((java.lang.reflect.ParameterizedType) generic).getActualTypeArguments()[0];
            if (page instanceof Class<?>) return (Class<?>) page;
        }
        for (Object page : pages) {
            if (page != null) return page.getClass();
        }
        throw new NoSuchMethodException("Cannot determine Scribble page text type");
    }

    private static Field field(Class<?> type, String name) throws NoSuchFieldException {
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

    private static Object invoke(Object target, String name) throws ReflectiveOperationException {
        return invoke(target, name, new Class<?>[0]);
    }

    private static Object invoke(Object target, String name, Class<?>[] types, Object... arguments) throws ReflectiveOperationException {
        for (Class<?> current = target.getClass(); current != null; current = current.getSuperclass()) {
            try {
                Method method = current.getDeclaredMethod(name, types);
                method.setAccessible(true);
                return method.invoke(target, arguments);
            } catch (NoSuchMethodException ignored) {
            }
        }
        throw new NoSuchMethodException(name);
    }
}
