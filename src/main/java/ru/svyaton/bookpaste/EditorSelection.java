package ru.svyaton.bookpaste;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.function.BiConsumer;
import java.util.function.IntSupplier;

public interface EditorSelection {
    int bookpaste$cursor();

    int bookpaste$anchor();

    void bookpaste$setSelection(int cursor, int anchor);

    static void move(Resolver resolver, int cursor, int anchor) {
        try {
            EditorSelection selection = resolver.resolve();
            if (selection != null) selection.bookpaste$setSelection(cursor, anchor);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            java.util.logging.Logger.getLogger("BookPaste").log(java.util.logging.Level.WARNING,
                    "Could not update the editor selection", failure);
        }
    }

    @FunctionalInterface
    interface Resolver {
        EditorSelection resolve() throws ReflectiveOperationException;
    }

    static EditorSelection of(IntSupplier cursor, IntSupplier anchor, BiConsumer<Integer, Integer> setter) {
        return new EditorSelection() {
            public int bookpaste$cursor() { return cursor.getAsInt(); }

            public int bookpaste$anchor() { return anchor.getAsInt(); }

            public void bookpaste$setSelection(int caret, int selection) { setter.accept(caret, selection); }
        };
    }

    static <T> T field(Object widget, Class<T> type) {
        for (Class<?> owner = widget.getClass(); owner != null; owner = owner.getSuperclass()) {
            for (Field field : owner.getDeclaredFields()) {
                if (field.getType() != type) continue;
                try {
                    field.setAccessible(true);
                    return type.cast(field.get(widget));
                } catch (IllegalAccessException failure) {
                    throw new IllegalStateException(failure);
                }
            }
        }
        throw new IllegalStateException("Missing text editor: " + type.getName());
    }

    static int readInt(Object editor, String... names) {
        for (Class<?> owner = editor.getClass(); owner != null; owner = owner.getSuperclass()) {
            for (String name : names) {
                try {
                    Field field = owner.getDeclaredField(name);
                    field.setAccessible(true);
                    return field.getInt(editor);
                } catch (NoSuchFieldException ignored) {
                } catch (IllegalAccessException failure) {
                    throw new IllegalStateException(failure);
                }
            }
        }
        throw new IllegalStateException("Missing selection anchor");
    }

    static EditorSelection scholar(Object editor) throws ReflectiveOperationException {
        Class<?> type = editor.getClass();
        Method cursor = type.getMethod("getCursorPos");
        Method anchor = type.getMethod("getSelectionAnchor");
        Method range = type.getMethod("setSelectionRange", int.class, int.class);
        return of(() -> (int) invoke(cursor, editor), () -> (int) invoke(anchor, editor),
                (caret, selection) -> invoke(range, editor, selection, caret));
    }

    static Object invoke(Method method, Object receiver, Object... args) {
        try {
            return method.invoke(receiver, args);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException(failure);
        }
    }
}
