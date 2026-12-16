package ru.svyaton.bookpaste;
//? if >=26.1 {
/*import net.minecraft.client.Minecraft;*/
//?} else {
import net.minecraft.client.MinecraftClient;
//?}

import java.lang.reflect.Field;
//? if >=26.4 {
/*import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.util.StringUtil;*/
//?} else {
import java.lang.reflect.Method;
//?}

public final class SignPasteCompat {
    private static final int SIGN_LINE_COUNT = 4;

    private SignPasteCompat() {
    }

    //? if >=26.4 {
    /*public static boolean handlePaste(AbstractSignEditScreen screen, int lineWidth, String[] messages) {*/
    //?} else {
    public static boolean handlePaste(Object screen, int lineWidth, EditorSelection selection) {
    //?}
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
            //? if >=26.4 {
            /*EditBox[] lines = (EditBox[]) findField(AbstractSignEditScreen.class, "signLines").get(screen);
            int limit = Math.min(SIGN_LINE_COUNT, Math.min(lines.length, messages.length));
            int startRow = java.util.Arrays.asList(lines).indexOf(screen.getFocused());
            if (startRow < 0 || startRow >= limit || lines[startRow] == null) return false;
            int cursor = lines[startRow].getCursorPosition();
            int anchor = EditorSelection.readInt(lines[startRow], "highlightPos");
            String input = StringUtil.filterText(ChatFormatting.stripFormatting(
                    PasteHelper.normalizeClipboard(clipboard).replace('\t', ' ')), true);
            if (input.isBlank()) return true;*/
            //?} else {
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
            int cursor = selection.bookpaste$cursor();
            int anchor = selection.bookpaste$anchor();
            //?}
            String[] beforeRows = messages.clone();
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
            //? if >=26.4 {
            /*String remaining = linesUsed == 0 ? clipboard : originalRemainder(clipboard, input, result.remaining);*/
            //?} else {
            String remaining = linesUsed == 0 ? clipboard : result.remaining;
            //?}
            if (linesUsed > 0) {
                for (int index = 0; index < result.parts.size(); index++) {
                    //? if >=26.4 {
                    /*lines[startRow + index].setValue(result.parts.get(index));*/
                    //?} else {
                    setRow(screen, rowField, setter, messages, startRow + index, result.parts.get(index));
                    //?}
                }
                //? if >=26.4 {
                /*focus(screen, lines[startRow + result.cursorPart], result.offset, result.offset);*/
                //?} else {
                rowField.setInt(screen, startRow + result.cursorPart);
                selection.bookpaste$setSelection(result.offset, result.offset);
                //?}
                String[] afterRows = messages.clone();
                PasteUndo.Restore undo = () -> {
                    if (!java.util.Arrays.equals(afterRows, messages)) return false;
                    for (int row = 0; row < beforeRows.length; row++) {
                        if (!java.util.Objects.equals(beforeRows[row], afterRows[row])) {
                            //? if >=26.4 {
                            /*lines[row].setValue(beforeRows[row]);*/
                            //?} else {
                            setRow(screen, rowField, setter, messages, row, beforeRows[row]);
                            //?}
                        }
                    }
                    //? if >=26.4 {
                    /*focus(screen, lines[startRow], cursor, anchor);*/
                    //?} else {
                    rowField.setInt(screen, startRow);
                    selection.bookpaste$setSelection(cursor, anchor);
                    //?}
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
                //? if >=26.4 {
                /*BookPasteMessages.show(client, PasteHelper.createSignStatusMessage(linesUsed, remaining,
                        linesUsed == 0 ? input : result.remaining, fitter));*/
                //?} else if >=26.1 {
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

    //? if >=26.4 {
    /*private static String originalRemainder(String original, String input, String remaining) {
        if (remaining.isEmpty() || original.equals(input)) return remaining;
        int offset = 0;
        int consumed = input.length() - remaining.length();
        while (consumed > 0 && offset < original.length()) {
            char c = original.charAt(offset++);
            if (c == '\u00a7' && offset < original.length() && original.charAt(offset) < 128
                    && ChatFormatting.getByCode(original.charAt(offset)) != null) {
                offset++;
            } else if (c == '\r' || c == '\n' || c == '\t' || StringUtil.isAllowedChatCharacter(c)) {
                if (c == '\r' && offset < original.length() && original.charAt(offset) == '\n') offset++;
                consumed--;
            }
        }
        return original.substring(offset);
    }

    private static void focus(AbstractSignEditScreen screen, EditBox line, int cursor, int anchor) {
        screen.setFocused(line);
        line.moveCursorTo(cursor, false);
        line.setHighlightPos(anchor);
    }*/
    //?} else {
    private static void setRow(Object screen, Field rowField, Method setter, String[] messages, int row, String text)
            throws ReflectiveOperationException {
        rowField.setInt(screen, row);
        if (setter != null) setter.invoke(screen, text);
        else messages[row] = text;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
    //?}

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

    //? if <26.4 {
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
    //?}
}
