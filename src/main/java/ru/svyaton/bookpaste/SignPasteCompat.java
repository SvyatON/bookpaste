package ru.svyaton.bookpaste;
//? if >=26.1 {
/*import net.minecraft.client.Minecraft;*/
//?} else {
import net.minecraft.client.MinecraftClient;
//?}

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class SignPasteCompat {
    private static final int SIGN_LINE_COUNT = 4;

    private SignPasteCompat() {
    }

    public static boolean handlePaste(Object screen, int lineWidth, EditorSelection selection) {
        //? if >=26.1 {
        /*Minecraft client = Minecraft.getInstance();*/
        //?} else {
        MinecraftClient client = MinecraftClient.getInstance();
        //?}
        if (client == null) {
            return false;
        }
        //? if >=26.1 {
        /*if (client.keyboardHandler == null) {
            return false;
        }
        String clipboard = client.keyboardHandler.getClipboard();*/
        //?} else {
        if (client.keyboard == null) {
            return false;
        }
        String clipboard = client.keyboard.getClipboard();
        //?}
        if (clipboard == null || clipboard.trim().isEmpty()) {
            return false;
        }

        try {
            Field rowField = findField(screen.getClass(), "currentRow", "line", "field_3029", "field_40428");
            Field messagesField = findField(screen.getClass(), "messages", "text", "field_24285", "field_40425");
            String[] messages = (String[]) messagesField.get(screen);
            if (messages == null || messages.length == 0) {
                return false;
            }

            Method setter = findMethod(screen.getClass(), String.class,
                    "setCurrentRowMessage", "setMessage", "method_49913", "method_45660", "method_16205");

            String input = PasteHelper.normalizeClipboard(clipboard);
            int limit = Math.min(SIGN_LINE_COUNT, messages.length);
            int startRow = clamp(rowField.getInt(screen), 0, limit - 1);
            String[] beforeRows = messages.clone();
            int cursor = selection.bookpaste$cursor();
            int anchor = selection.bookpaste$anchor();
            int end = startRow + 1;
            while (end < limit && (messages[end] == null || messages[end].isEmpty())) end++;
            //? if >=26.1 {
            /*PasteHelper.PageFitter fitter = text -> text.length() <= PasteHelper.MAX_SIGN_LENGTH
                    && text.indexOf('\n') < 0 && client.font.width(text) <= lineWidth;*/
            //?} else {
            PasteHelper.PageFitter fitter = text -> text.length() <= PasteHelper.MAX_SIGN_LENGTH
                    && text.indexOf('\n') < 0 && client.textRenderer.getWidth(text) <= lineWidth;
            //?}
            String original = messages[startRow] == null ? "" : messages[startRow];
            CursorPaste.Result result = CursorPaste.insert(original, cursor, anchor, input,
                    end - startRow, fitter, PasteHelper::buildSignLine);
            int linesUsed = result.used;
            String remaining = linesUsed == 0 ? clipboard : result.remaining;
            if (linesUsed > 0) {
                for (int index = 0; index < result.parts.size(); index++) {
                    setRow(screen, rowField, setter, messages, startRow + index, result.parts.get(index));
                }
                rowField.setInt(screen, startRow + result.cursorPart);
                selection.bookpaste$setSelection(result.offset, result.offset);
                String[] afterRows = messages.clone();
                PasteUndo.Restore undo = () -> {
                    if (!java.util.Arrays.equals(afterRows, messages)) return false;
                    for (int row = 0; row < beforeRows.length; row++) {
                        if (!java.util.Objects.equals(beforeRows[row], afterRows[row])) {
                            setRow(screen, rowField, setter, messages, row, beforeRows[row]);
                        }
                    }
                    rowField.setInt(screen, startRow);
                    selection.bookpaste$setSelection(cursor, anchor);
                    return true;
                };
                //? if >=26.1 {
                /*boolean updated = PasteUndo.completePaste(screen, clipboard, remaining,
                        client.keyboardHandler::getClipboard, client.keyboardHandler::setClipboard, undo);*/
                //?} else {
                boolean updated = PasteUndo.completePaste(screen, clipboard, remaining,
                        client.keyboard::getClipboard, client.keyboard::setClipboard, undo);
                //?}
                if (!updated) return true;
            }

            if (client.player != null) {
                //? if >=26.1 {
                /*BookPasteMessages.show(client, PasteHelper.createSignStatusMessage(linesUsed, remaining, fitter));*/
                //?} else {
                BookPasteMessages.show(client, PasteHelper.createSignStatusMessage(linesUsed, remaining, fitter));
                //?}
            }
            return true;
        } catch (ReflectiveOperationException | ClassCastException ex) {
            return false;
        }
    }

    private static void setRow(Object screen, Field rowField, Method setter, String[] messages, int row, String text)
            throws ReflectiveOperationException {
        rowField.setInt(screen, row);
        if (setter != null) setter.invoke(screen, text);
        else messages[row] = text;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static Field findField(Class<?> type, String... names) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null) {
            for (String name : names) {
                try {
                    Field field = current.getDeclaredField(name);
                    field.setAccessible(true);
                    return field;
                } catch (NoSuchFieldException ignored) {
                }
            }
            current = current.getSuperclass();
        }
        throw new NoSuchFieldException(String.join(", ", names));
    }

    private static Method findMethod(Class<?> type, Class<?> argument, String... names) {
        Class<?> current = type;
        while (current != null) {
            for (String name : names) {
                try {
                    Method method = current.getDeclaredMethod(name, argument);
                    method.setAccessible(true);
                    return method;
                } catch (NoSuchMethodException ignored) {
                }
            }
            current = current.getSuperclass();
        }
        return null;
    }
}
