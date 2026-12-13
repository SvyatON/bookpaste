package ru.svyaton.bookpaste;

import java.util.Arrays;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.client.Minecraft;

public final class SignPasteCompat {
    private SignPasteCompat() {}

    public static boolean handlePaste(Object screen, int lineWidth, EditorSelection selection, String[] messages,
                                      int startRow, IntConsumer setCurrentRow, Consumer<String> setMessage) {
        Minecraft client = Minecraft.getInstance();
        if (client == null || client.keyboardHandler == null) return false;
        String clipboard = client.keyboardHandler.getClipboard();
        if (clipboard == null || clipboard.trim().isEmpty()) return false;

        String[] beforeRows = messages.clone();
        int cursor = selection.bookpaste$cursor();
        int anchor = selection.bookpaste$anchor();
        int end = startRow + 1;
        while (end < messages.length && (messages[end] == null || messages[end].isEmpty())) end++;
        PasteHelper.PageFitter fitter = text -> text.length() <= PasteHelper.MAX_SIGN_LENGTH
                && text.indexOf('\n') < 0 && client.font.width(text) <= lineWidth;
        String original = messages[startRow] == null ? "" : messages[startRow];
        CursorPaste.Result result = CursorPaste.insert(original, cursor, anchor, PasteHelper.normalizeClipboard(clipboard),
                end - startRow, fitter, PasteHelper::buildSignLine);
        String remaining = result.used == 0 ? clipboard : result.remaining;
        if (result.used > 0) {
            for (int index = 0; index < result.parts.size(); index++) {
                setCurrentRow.accept(startRow + index);
                setMessage.accept(result.parts.get(index));
            }
            setCurrentRow.accept(startRow + result.cursorPart);
            selection.bookpaste$setSelection(result.offset, result.offset);
            String[] afterRows = messages.clone();
            boolean updated = PasteUndo.completePaste(screen, clipboard, remaining,
                    client.keyboardHandler::getClipboard, client.keyboardHandler::setClipboard, () -> {
                        if (!Arrays.equals(afterRows, messages)) return false;
                        for (int row = 0; row < beforeRows.length; row++) {
                            if (!Objects.equals(beforeRows[row], afterRows[row])) {
                                setCurrentRow.accept(row);
                                setMessage.accept(beforeRows[row]);
                            }
                        }
                        setCurrentRow.accept(startRow);
                        selection.bookpaste$setSelection(cursor, anchor);
                        return true;
                    });
            if (!updated) return true;
        }

        if (client.player != null) {
            BookPasteMessages.show(client, PasteHelper.createSignStatusMessage(result.used, remaining, fitter));
        }
        return true;
    }
}
