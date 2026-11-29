package ru.svyaton.bookpaste;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.function.Predicate;
//? if >=26.1 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;*/
//?}
//? if >=1.19 {
//? if <26.1 {
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
//?}
//?}
//? if <1.19 {
/*import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.text.LiteralText;*/
//?}

public final class ScholarCompat {
    private static final String SCHOLAR_SCREEN = "io.github.mortuusars.scholar.client.gui.screen.edit.SpreadBookEditScreen";
    private static final String SCHOLAR_VALIDATOR = "io.github.mortuusars.scholar.client.gui.widget.textbox.text.FormattedStringEditor$Validator";
    private static final int PAGE_WIDTH = 114;
    private static final int PAGE_HEIGHT = 128;

    private ScholarCompat() {
    }

    public static int pageLimit(Object screen, int original) {
        return isScholarScreen(screen.getClass()) ? BookPasteBookLimits.pageLimit() : original;
    }
    //? if >=26.2 {
    /*public static boolean handlePaste(Object editor, boolean keepFormatting) {
        Minecraft client = Minecraft.getInstance();
        if (!(client.gui.screen() instanceof Screen)) {
            return false;
        }

        Screen screen = (Screen)client.gui.screen();
        if (!isScholarScreen(screen.getClass())) {
            return false;
        }

        String clipboard = client.keyboardHandler.getClipboard();
        if (clipboard == null || clipboard.trim().isEmpty()) {
            return false;
        }

        boolean committed = false;
        try {
            Object focused = screen.getFocused();
            Object leftTextBox = getFieldValue(screen, "leftPageTextBox");
            Object rightTextBox = getFieldValue(screen, "rightPageTextBox");

            int sideOffset;
            if (focused == rightTextBox) {
                sideOffset = 1;
            } else if (focused == leftTextBox) {
                sideOffset = 0;
            } else {
                return false;
            }

            @SuppressWarnings("unchecked")
            List<String> pages = new java.util.ArrayList<>((List<String>)getFieldValue(screen, "pages"));
            if (!BookPasteMessages.checkBookPageLimit(pages.size())) {
                return true;
            }
            List<String> before = new java.util.ArrayList<>(pages);
            int currentSpread = (int)getFieldValue(screen, "currentSpread");
            int startPageIndex = currentSpread * 2 + sideOffset;

            while (pages.size() <= startPageIndex) {
                pages.add("");
            }

            EditorSelection selection = EditorSelection.scholar(editor);
            int caret = selection.bookpaste$cursor();
            int anchor = selection.bookpaste$anchor();
            int emptyAfter = CursorPaste.emptyPagesAfter(pages, startPageIndex);
            int slots = BookPasteBookLimits.pageLimit() - (pages.size() - 1 - emptyAfter);
            CursorPaste.Result result = CursorPaste.insertFormatted(pages.get(startPageIndex), caret, anchor,
                    PasteHelper.normalizeClipboard(keepFormatting ? clipboard : net.minecraft.ChatFormatting.stripFormatting(clipboard)), slots, candidate -> fitsOnPage(candidate, client));
            String remaining = result.used == 0 ? clipboard : result.remaining;
            if (result.used > 0) {
                CursorPaste.replacePage(pages, startPageIndex, emptyAfter, result.parts);
                int target = startPageIndex + result.cursorPart;
                if (!before.equals(pages)) {
                    ScholarPageAccess.replacePages(screen, pages, target / 2);
                }
                committed = true;
                Object destination = target % 2 == 0 ? leftTextBox : rightTextBox;
                int offset = CursorPaste.visibleOffset(result.parts.get(result.cursorPart), result.offset);
                EditorSelection.move(() -> {
                    Object nextEditor = destination.getClass().getMethod("getEditor").invoke(destination);
                    return EditorSelection.scholar(nextEditor);
                }, offset, offset);
                List<?> after = new java.util.ArrayList<>((List<?>)getFieldValue(screen, "pages"));
                PasteUndo.completePaste(screen, clipboard, remaining, client.keyboardHandler::getClipboard,
                        client.keyboardHandler::setClipboard, () -> {
                    if (before.size() > BookPasteBookLimits.pageLimit() || !after.equals(getFieldValue(screen, "pages"))) return false;
                    ScholarPageAccess.replacePages(screen, before, currentSpread);
                    EditorSelection.move(() -> EditorSelection.scholar(editor), caret, anchor);
                    return true;
                });
            }
            sendStatus(client, result.used, remaining);
            return true;
        } catch (ReflectiveOperationException | RuntimeException exception) {
            java.util.logging.Logger.getLogger("BookPaste").log(java.util.logging.Level.WARNING, "Could not paste into Scholar", exception);
            return committed;
        }
    }

    private static void sendStatus(Minecraft client, int pagesUsed, String remaining) {
        if (client.player == null) {
            return;
        }

        BookPasteMessages.show(client, PasteHelper.createStatusMessage(pagesUsed, remaining,
                candidate -> fitsOnPage(candidate, client)));
    }

    private static boolean fitsOnPage(String candidate, Minecraft client) {
        if (candidate.length() > 1024) {
            return false;
        }

        try {
            Class<?> validator = Class.forName(SCHOLAR_VALIDATOR);
            for (Method method : validator.getDeclaredMethods()) {
                if (method.getName().equals("fitInDimensions") && Modifier.isStatic(method.getModifiers()) && method.getParameterCount() == 3) {
                    method.setAccessible(true);
                    @SuppressWarnings("unchecked")
                    Predicate<String> predicate = (Predicate<String>)method.invoke(null, client.font, PAGE_WIDTH, PAGE_HEIGHT);
                    return predicate.test(candidate);
                }
            }
        } catch (ReflectiveOperationException ignored) {
        }

        int lineCount = client.font.split(Component.literal(candidate), PAGE_WIDTH).size();
        return lineCount * client.font.lineHeight <= PAGE_HEIGHT;
    }*/
    //?}
    //? if >=26.1 {
//? if <26.2 {
    /*public static boolean handlePaste(Object editor, boolean keepFormatting) {
        Minecraft client = Minecraft.getInstance();
        if (!(client.screen instanceof Screen)) {
            return false;
        }

        Screen screen = (Screen)client.screen;
        if (!isScholarScreen(screen.getClass())) {
            return false;
        }

        String clipboard = client.keyboardHandler.getClipboard();
        if (clipboard == null || clipboard.trim().isEmpty()) {
            return false;
        }

        boolean committed = false;
        try {
            Object focused = screen.getFocused();
            Object leftTextBox = getFieldValue(screen, "leftPageTextBox");
            Object rightTextBox = getFieldValue(screen, "rightPageTextBox");

            int sideOffset;
            if (focused == rightTextBox) {
                sideOffset = 1;
            } else if (focused == leftTextBox) {
                sideOffset = 0;
            } else {
                return false;
            }

            @SuppressWarnings("unchecked")
            List<String> pages = new java.util.ArrayList<>((List<String>)getFieldValue(screen, "pages"));
            if (!BookPasteMessages.checkBookPageLimit(pages.size())) {
                return true;
            }
            List<String> before = new java.util.ArrayList<>(pages);
            int currentSpread = (int)getFieldValue(screen, "currentSpread");
            int startPageIndex = currentSpread * 2 + sideOffset;

            while (pages.size() <= startPageIndex) {
                pages.add("");
            }

            EditorSelection selection = EditorSelection.scholar(editor);
            int caret = selection.bookpaste$cursor();
            int anchor = selection.bookpaste$anchor();
            int emptyAfter = CursorPaste.emptyPagesAfter(pages, startPageIndex);
            int slots = BookPasteBookLimits.pageLimit() - (pages.size() - 1 - emptyAfter);
            CursorPaste.Result result = CursorPaste.insertFormatted(pages.get(startPageIndex), caret, anchor,
                    PasteHelper.normalizeClipboard(keepFormatting ? clipboard : net.minecraft.ChatFormatting.stripFormatting(clipboard)), slots, candidate -> fitsOnPage(candidate, client));
            String remaining = result.used == 0 ? clipboard : result.remaining;
            if (result.used > 0) {
                CursorPaste.replacePage(pages, startPageIndex, emptyAfter, result.parts);
                int target = startPageIndex + result.cursorPart;
                if (!before.equals(pages)) {
                    ScholarPageAccess.replacePages(screen, pages, target / 2);
                }
                committed = true;
                Object destination = target % 2 == 0 ? leftTextBox : rightTextBox;
                int offset = CursorPaste.visibleOffset(result.parts.get(result.cursorPart), result.offset);
                EditorSelection.move(() -> {
                    Object nextEditor = destination.getClass().getMethod("getEditor").invoke(destination);
                    return EditorSelection.scholar(nextEditor);
                }, offset, offset);
                List<?> after = new java.util.ArrayList<>((List<?>)getFieldValue(screen, "pages"));
                PasteUndo.completePaste(screen, clipboard, remaining, client.keyboardHandler::getClipboard,
                        client.keyboardHandler::setClipboard, () -> {
                    if (before.size() > BookPasteBookLimits.pageLimit() || !after.equals(getFieldValue(screen, "pages"))) return false;
                    ScholarPageAccess.replacePages(screen, before, currentSpread);
                    EditorSelection.move(() -> EditorSelection.scholar(editor), caret, anchor);
                    return true;
                });
            }
            sendStatus(client, result.used, remaining);
            return true;
        } catch (ReflectiveOperationException | RuntimeException exception) {
            java.util.logging.Logger.getLogger("BookPaste").log(java.util.logging.Level.WARNING, "Could not paste into Scholar", exception);
            return committed;
        }
    }

    private static void sendStatus(Minecraft client, int pagesUsed, String remaining) {
        if (client.player == null) {
            return;
        }

        BookPasteMessages.show(client, PasteHelper.createStatusMessage(pagesUsed, remaining,
                candidate -> fitsOnPage(candidate, client)));
    }

    private static boolean fitsOnPage(String candidate, Minecraft client) {
        if (candidate.length() > 1024) {
            return false;
        }

        try {
            Class<?> validator = Class.forName(SCHOLAR_VALIDATOR);
            for (Method method : validator.getDeclaredMethods()) {
                if (method.getName().equals("fitInDimensions") && Modifier.isStatic(method.getModifiers()) && method.getParameterCount() == 3) {
                    method.setAccessible(true);
                    @SuppressWarnings("unchecked")
                    Predicate<String> predicate = (Predicate<String>)method.invoke(null, client.font, PAGE_WIDTH, PAGE_HEIGHT);
                    return predicate.test(candidate);
                }
            }
        } catch (ReflectiveOperationException ignored) {
        }

        int lineCount = client.font.split(Component.literal(candidate), PAGE_WIDTH).size();
        return lineCount * client.font.lineHeight <= PAGE_HEIGHT;
    }*/
    //?}
    //?}
    //? if <26.1 {
    public static boolean handlePaste(Object editor, boolean keepFormatting) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!(client.currentScreen instanceof Screen)) {
            return false;
        }

        Screen screen = (Screen)client.currentScreen;
        if (!isScholarScreen(screen.getClass())) {
            return false;
        }

        String clipboard = client.keyboard.getClipboard();
        if (clipboard == null || clipboard.trim().isEmpty()) {
            return false;
        }

        boolean committed = false;
        try {
            Object focused = screen.getFocused();
            Object leftTextBox = getFieldValue(screen, "leftPageTextBox");
            Object rightTextBox = getFieldValue(screen, "rightPageTextBox");

            int sideOffset;
            if (focused == rightTextBox) {
                sideOffset = 1;
            } else if (focused == leftTextBox) {
                sideOffset = 0;
            } else {
                return false;
            }

            @SuppressWarnings("unchecked")
            List<String> pages = new java.util.ArrayList<>((List<String>)getFieldValue(screen, "pages"));
            if (!BookPasteMessages.checkBookPageLimit(pages.size())) {
                return true;
            }
            List<String> before = new java.util.ArrayList<>(pages);
            int currentSpread = (int)getFieldValue(screen, "currentSpread");
            int startPageIndex = currentSpread * 2 + sideOffset;

            while (pages.size() <= startPageIndex) {
                pages.add("");
            }

            EditorSelection selection = EditorSelection.scholar(editor);
            int caret = selection.bookpaste$cursor();
            int anchor = selection.bookpaste$anchor();
            int emptyAfter = CursorPaste.emptyPagesAfter(pages, startPageIndex);
            int slots = BookPasteBookLimits.pageLimit() - (pages.size() - 1 - emptyAfter);
            CursorPaste.Result result = CursorPaste.insertFormatted(pages.get(startPageIndex), caret, anchor,
                    PasteHelper.normalizeClipboard(keepFormatting ? clipboard : net.minecraft.util.Formatting.strip(clipboard)), slots, candidate -> fitsOnPage(candidate, client));
            String remaining = result.used == 0 ? clipboard : result.remaining;
            if (result.used > 0) {
                CursorPaste.replacePage(pages, startPageIndex, emptyAfter, result.parts);
                int target = startPageIndex + result.cursorPart;
                if (!before.equals(pages)) {
                    ScholarPageAccess.replacePages(screen, pages, target / 2);
                }
                committed = true;
                Object destination = target % 2 == 0 ? leftTextBox : rightTextBox;
                int offset = CursorPaste.visibleOffset(result.parts.get(result.cursorPart), result.offset);
                EditorSelection.move(() -> {
                    Object nextEditor = destination.getClass().getMethod("getEditor").invoke(destination);
                    return EditorSelection.scholar(nextEditor);
                }, offset, offset);
                List<?> after = new java.util.ArrayList<>((List<?>)getFieldValue(screen, "pages"));
                PasteUndo.completePaste(screen, clipboard, remaining, client.keyboard::getClipboard,
                        client.keyboard::setClipboard, () -> {
                    if (before.size() > BookPasteBookLimits.pageLimit() || !after.equals(getFieldValue(screen, "pages"))) return false;
                    ScholarPageAccess.replacePages(screen, before, currentSpread);
                    EditorSelection.move(() -> EditorSelection.scholar(editor), caret, anchor);
                    return true;
                });
            }
            sendStatus(client, result.used, remaining);
            return true;
        } catch (ReflectiveOperationException | RuntimeException exception) {
            java.util.logging.Logger.getLogger("BookPaste").log(java.util.logging.Level.WARNING, "Could not paste into Scholar", exception);
            return committed;
        }
    }

    private static void sendStatus(MinecraftClient client, int pagesUsed, String remaining) {
        if (client.player == null) {
            return;
        }

        BookPasteMessages.show(client, PasteHelper.createStatusMessage(pagesUsed, remaining,
                candidate -> fitsOnPage(candidate, client)));
    }

    //? if >=1.19 {
    //? if <26.1 {
    private static boolean fitsOnPage(String candidate, MinecraftClient client) {
        if (candidate.length() > 1024) {
            return false;
        }

        try {
            Class<?> validator = Class.forName(SCHOLAR_VALIDATOR);
            for (Method method : validator.getDeclaredMethods()) {
                if (method.getName().equals("fitInDimensions") && Modifier.isStatic(method.getModifiers()) && method.getParameterCount() == 3) {
                    method.setAccessible(true);
                    @SuppressWarnings("unchecked")
                    Predicate<String> predicate = (Predicate<String>)method.invoke(null, client.textRenderer, PAGE_WIDTH, PAGE_HEIGHT);
                    return predicate.test(candidate);
                }
            }
        } catch (ReflectiveOperationException ignored) {
        }

        int lineCount = client.textRenderer.wrapLines(Text.literal(candidate), PAGE_WIDTH).size();
        return lineCount * client.textRenderer.fontHeight <= PAGE_HEIGHT;
    }
    //?}
    //?}
    //? if <1.19 {
    /*private static boolean fitsOnPage(String candidate, MinecraftClient client) {
        if (candidate.length() > 1024) {
            return false;
        }

        try {
            Class<?> validator = Class.forName(SCHOLAR_VALIDATOR);
            for (Method method : validator.getDeclaredMethods()) {
                if (method.getName().equals("fitInDimensions") && Modifier.isStatic(method.getModifiers()) && method.getParameterCount() == 3) {
                    method.setAccessible(true);
                    @SuppressWarnings("unchecked")
                    Predicate<String> predicate = (Predicate<String>)method.invoke(null, client.textRenderer, PAGE_WIDTH, PAGE_HEIGHT);
                    return predicate.test(candidate);
                }
            }
        } catch (ReflectiveOperationException ignored) {
        }

        int lineCount = client.textRenderer.wrapLines(new LiteralText(candidate), PAGE_WIDTH).size();
        return lineCount * client.textRenderer.fontHeight <= PAGE_HEIGHT;
    }    */
    //?}
    //?}

    static boolean isScholarScreen(Class<?> type) {
        Class<?> current = type;
        while (current != null) {
            if (SCHOLAR_SCREEN.equals(current.getName())) {
                return true;
            }
            current = current.getSuperclass();
        }
        return false;
    }

    private static Object getFieldValue(Object target, String name) throws ReflectiveOperationException {
        Field field = findField(target.getClass(), name);
        field.setAccessible(true);
        return field.get(target);
    }

    private static void setFieldValue(Object target, String name, Object value) throws ReflectiveOperationException {
        Field field = findField(target.getClass(), name);
        field.setAccessible(true);
        field.set(target, value);
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static void invokeMethod(Object target, String name, boolean arg) throws ReflectiveOperationException {
        Method method = findMethod(target.getClass(), name, boolean.class);
        method.setAccessible(true);
        method.invoke(target, arg);
    }

    private static Method findMethod(Class<?> type, String name, Class<?>... parameterTypes) throws NoSuchMethodException {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredMethod(name, parameterTypes);
            } catch (NoSuchMethodException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchMethodException(name);
    }
}
