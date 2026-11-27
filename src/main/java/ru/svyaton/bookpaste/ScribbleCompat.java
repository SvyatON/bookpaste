package ru.svyaton.bookpaste;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

//? if >=26.1 {
/*import net.minecraft.client.Minecraft;*/
//?} else {
import net.minecraft.client.MinecraftClient;
//?}
//? if >=26.1 {
/*import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.events.GuiEventListener;*/
//?} else {
import net.minecraft.client.gui.screen.Screen;
//? if >=1.20 {
import net.minecraft.client.gui.Element;
//?}
//?}
//? if >=26.1 {
/*import net.minecraft.network.chat.Component;*/
//?}
//? if >=1.19 {
//? if <26.1 {
import net.minecraft.text.Text;
//?}
//?}
//? if <1.19 {
/*import net.minecraft.text.Text;
import net.minecraft.text.LiteralText;*/
//?}

public final class ScribbleCompat {
    private static final int PAGE_WIDTH = 114;
    private static final int PAGE_HEIGHT = 128;

    private ScribbleCompat() {
    }

    public static boolean handlePaste() {
        //? if >=26.1 {
        /*Minecraft client = Minecraft.getInstance();*/
        //?} else {
        MinecraftClient client = MinecraftClient.getInstance();
        //?}
        //? if >=26.2 {
        /*Screen screen = client.gui.screen();*/
        //?} else if >=26.1 {
        /*Screen screen = client.screen;*/
        //?} else {
        Screen screen = client.currentScreen;
        //?}
        if (!isScribbleScreen(screen)) {
            return false;
        }

        //? if >=26.1 {
        /*String clipboard = client.keyboardHandler.getClipboard();*/
        //?} else {
        String clipboard = client.keyboard.getClipboard();
        //?}
        if (clipboard == null || clipboard.trim().isEmpty()) {
            return false;
        }

        boolean committed = false;
        try {
            BookPasteBookEditAccess access = (screen instanceof BookPasteBookEditAccess) ? (BookPasteBookEditAccess) screen : null;
            List<String> workingPages;
            int currentPage;

            if (access != null) {
                List<String> cachedPages = ScribblePageAccess.readLegacyCache(screen, access.bookpaste$getPages().size());
                workingPages = cachedPages != null ? cachedPages : new ArrayList<>(access.bookpaste$getPages());
                currentPage = access.bookpaste$getCurrentPage();
            } else {
                workingPages = getScribblePages(screen);
                currentPage = ScribblePageAccess.focusedPage(screen, ScribbleCompat::isPageFocused);
            }

            if (access != null && access.bookpaste$isSigning()) return false;
            if (!BookPasteMessages.checkBookPageLimit(workingPages.size())) {
                return true;
            }

            while (workingPages.size() <= currentPage) {
                workingPages.add("");
            }

            String currentPageContent = getCurrentPageContent(screen, currentPage);
            if (currentPageContent != null) {
                workingPages.set(currentPage, currentPageContent);
            }

            List<String> before = new ArrayList<>(workingPages);
            EditorSelection selection = selection(screen, access, currentPage);
            if (selection == null) return false;
            int caret = selection.bookpaste$cursor();
            int anchor = selection.bookpaste$anchor();
            int emptyAfter = CursorPaste.emptyPagesAfter(workingPages, currentPage);
            int slots = BookPasteBookLimits.pageLimit() - (workingPages.size() - 1 - emptyAfter);
            CursorPaste.Result result = CursorPaste.insertFormatted(workingPages.get(currentPage), caret, anchor,
                    PasteHelper.normalizeClipboard(clipboard), slots, text -> fitsOnPage(text, client));
            String remaining = result.used == 0 ? clipboard : result.remaining;
            if (result.used > 0) {
                CursorPaste.replacePage(workingPages, currentPage, emptyAfter, result.parts);
                int target = currentPage + result.cursorPart;
                if (!before.equals(workingPages)) {
                    applyPages(screen, access, workingPages, target);
                }
                committed = true;
                int offset = CursorPaste.visibleOffset(result.parts.get(result.cursorPart), result.offset);
                EditorSelection.move(() -> selection(screen, access, target), offset, offset);
                List<String> after = snapshotPages(screen, access);
                PasteUndo.Restore undo = () -> {
                    if ((access != null && access.bookpaste$isSigning()) || before.size() > BookPasteBookLimits.pageLimit()
                            || !after.equals(snapshotPages(screen, access))) return false;
                    applyPages(screen, access, before, currentPage);
                    EditorSelection.move(() -> selection(screen, access, currentPage), caret, anchor);
                    return true;
                };
                //? if >=26.1 {
                /*PasteUndo.completePaste(screen, clipboard, remaining,
                        client.keyboardHandler::getClipboard, client.keyboardHandler::setClipboard, undo);*/
                //?} else {
                PasteUndo.completePaste(screen, clipboard, remaining,
                        client.keyboard::getClipboard, client.keyboard::setClipboard, undo);
                //?}
            }
            sendStatus(client, result.used, remaining);
            return true;
        } catch (ReflectiveOperationException | RuntimeException exception) {
            java.util.logging.Logger.getLogger("BookPaste").log(java.util.logging.Level.WARNING, "Could not paste into Scribble", exception);
            return committed;
        }
    }

    private static EditorSelection selection(Screen screen, BookPasteBookEditAccess access, int index)
            throws ReflectiveOperationException {
        if (access != null) return access.bookpaste$selection();
        Field current = findField(screen.getClass(), "currentPage");
        current.setAccessible(true);
        Field areas = findField(screen.getClass(), "textAreas");
        areas.setAccessible(true);
        List<?> visible = (List<?>) areas.get(screen);
        int offset = index - current.getInt(screen);
        if (offset < 0 || offset >= visible.size()) return null;
        Object area = visible.get(offset);
        if (area == null) return null;
        return FabricEditorSelection.multiline(invokeMethodWithReturn(area, "getRichTextField"));
    }

    private static List<String> snapshotPages(Screen screen, BookPasteBookEditAccess access) throws ReflectiveOperationException {
        if (access == null) return getScribblePages(screen);
        List<String> pages = ScribblePageAccess.readLegacyCache(screen, access.bookpaste$getPages().size());
        if (pages == null) pages = new ArrayList<>(access.bookpaste$getPages());
        int current = access.bookpaste$getCurrentPage();
        if (current >= 0 && current < pages.size()) {
            String text = getCurrentPageContent(screen, current);
            if (text != null) pages.set(current, text);
        }
        return pages;
    }

    private static void applyPages(Screen screen, BookPasteBookEditAccess access, List<String> pages, int targetPage)
            throws ReflectiveOperationException {
        if (access != null) {
            List<String> originalPages = new ArrayList<>(access.bookpaste$getPages());
            int originalPage = access.bookpaste$getCurrentPage();
            ScribblePageAccess.LegacyReplacement replacement = ScribblePageAccess.stageLegacy(screen, pages,
                    originalPages, access.bookpaste$getPages());
            try {
                replacement.commit();
                setOptionalFieldValue(screen, "scribble$dirty", true);
                access.bookpaste$setPagesAndCurrentPage(pages, targetPage);
                if (hasMethod(screen.getClass(), "scribble$history$switchPage", int.class)) {
                    Method switchPage = findMethod(screen.getClass(), "scribble$history$switchPage", int.class);
                    switchPage.setAccessible(true);
                    switchPage.invoke(screen, targetPage);
                }
            } catch (ReflectiveOperationException | RuntimeException exception) {
                try {
                    replacement.rollback();
                    access.bookpaste$setPagesAndCurrentPage(originalPages, originalPage);
                } catch (ReflectiveOperationException | RuntimeException restoreFailure) {
                    exception.addSuppressed(restoreFailure);
                }
                throw exception;
            }
        } else {
            ScribblePageAccess.replacePages(screen, pages, targetPage);
        }
    }

    private static List<String> getScribblePages(Screen screen) throws ReflectiveOperationException {
        return ScribblePageAccess.readPages(screen);
    }

    //? if >=26.1 {
    /*private static void sendStatus(Minecraft client, int pagesUsed, String remaining) {*/
    //?} else {
    private static void sendStatus(MinecraftClient client, int pagesUsed, String remaining) {
    //?}
        if (client.player == null) {
            return;
        }
        BookPasteMessages.show(client, PasteHelper.createStatusMessage(pagesUsed, remaining,
                candidate -> fitsOnPage(candidate, client)));
    }

    static boolean isScribbleScreen(Screen screen) {
        if (screen == null || !net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("scribble")) {
            return false;
        }
        if (screen.getClass().getName().contains("ScribbleBookEditScreen")) {
            return true;
        }
        try {
            findField(screen.getClass(), "pages");
            if (screen.getClass().getName().contains("me.chrr.scribble")) {
                return true;
            }
        } catch (NoSuchFieldException ignored) {
        }
        try {
            findField(screen.getClass(), "richPages");
            return true;
        } catch (NoSuchFieldException ignored) {
        }
        try {
            findField(screen.getClass(), "synchronizedPages");
            return true;
        } catch (NoSuchFieldException e) {
            return hasMethod(screen.getClass(), "scribble$history$getRichEditBox");
        }
    }

    private static boolean isPageFocused(Object area) {
        //? if >=26.1 {
        /*return area instanceof GuiEventListener && ((GuiEventListener) area).isFocused();*/
        //?} else if >=1.20 {
        return area instanceof Element && ((Element) area).isFocused();
        //?} else {
        /*return false;*/
        //?}
    }

    //? if >=26.1 {
    /*private static boolean fitsOnPage(String candidate, Minecraft client) {*/
    //?} else {
    private static boolean fitsOnPage(String candidate, MinecraftClient client) {
    //?}
        if (candidate.length() > 1024) {
            return false;
        }

        if (candidate.isEmpty()) {
            return true;
        }

        String visibleText = stripFormattingCodes(candidate);
        Object formatted = candidate.indexOf('\u00a7') >= 0 ? ScribblePageAccess.parseFormattedText(candidate) : null;
        //? if >=26.1 {
        /*net.minecraft.network.chat.FormattedText text = formatted instanceof net.minecraft.network.chat.FormattedText
                ? (net.minecraft.network.chat.FormattedText) formatted : Component.literal(visibleText);
        int lineCount = client.font.split(text, PAGE_WIDTH).size();
        return lineCount * client.font.lineHeight <= PAGE_HEIGHT;*/
    //?}
    //? if >=1.19 {
    //? if <26.1 {
    net.minecraft.text.StringVisitable text = formatted instanceof net.minecraft.text.StringVisitable
            ? (net.minecraft.text.StringVisitable) formatted : Text.literal(visibleText);
    int lineCount = client.textRenderer.wrapLines(text, PAGE_WIDTH).size();
    return lineCount * client.textRenderer.fontHeight <= PAGE_HEIGHT;
    //?}
    //?}
    //? if >=1.16.5 && <1.19 {
    /*net.minecraft.text.StringVisitable text = formatted instanceof net.minecraft.text.StringVisitable
            ? (net.minecraft.text.StringVisitable) formatted : new LiteralText(visibleText);
    int lineCount = client.textRenderer.wrapLines(text, PAGE_WIDTH).size();
    return lineCount * client.textRenderer.fontHeight <= PAGE_HEIGHT;*/
    //?}
    //? if <1.16.5 {
    /*net.minecraft.text.StringRenderable text = formatted instanceof net.minecraft.text.StringRenderable
            ? (net.minecraft.text.StringRenderable) formatted : new LiteralText(visibleText);
    int lineCount = client.textRenderer.wrapLines(text, PAGE_WIDTH).size();
    return lineCount * client.textRenderer.fontHeight <= PAGE_HEIGHT;*/
    //?}
    }

    private static String stripFormattingCodes(String text) {
        StringBuilder builder = new StringBuilder(text.length());

        for (int i = 0; i < text.length(); i++) {
            char current = text.charAt(i);
            if (current == '\u00A7' && i + 1 < text.length()) {
                i++;
                continue;
            }
            builder.append(current);
        }

        return builder.toString();
    }

    private static String getCurrentPageContent(Object screen, int currentPage) throws ReflectiveOperationException {
        if (hasMethod(screen.getClass(), "scribble$history$getRichEditBox")) {
            Object editBox = invokeMethodWithReturn(screen, "scribble$history$getRichEditBox");
            if (editBox != null) {
                return ScribblePageAccess.formattedText(invokeMethodWithReturn(editBox, "getRichText"));
            }
        }
        if (screen instanceof BookPasteBookEditAccess) {
            List<String> cached = ScribblePageAccess.readLegacyCache(screen,
                    ((BookPasteBookEditAccess) screen).bookpaste$getPages().size());
            if (cached != null && currentPage < cached.size()) return cached.get(currentPage);
        }
        if (screen.getClass().getName().contains("ScribbleBookEditScreen")) {
            List<String> pages = ScribblePageAccess.readPages(screen);
            if (currentPage < pages.size()) return pages.get(currentPage);
        }
        return null;
    }

    private static void setFieldValue(Object target, String name, Object value) throws ReflectiveOperationException {
        Field field = findField(target.getClass(), name);
        field.setAccessible(true);
        field.set(target, value);
    }

    private static void setOptionalFieldValue(Object target, String name, Object value) {
        try {
            setFieldValue(target, name, value);
        } catch (ReflectiveOperationException ignored) {
        }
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

    private static void invokeMethod(Object target, String name) throws ReflectiveOperationException {
        Method method = findMethod(target.getClass(), name);
        method.setAccessible(true);
        method.invoke(target);
    }

    private static Object invokeMethodWithReturn(Object target, String name) throws ReflectiveOperationException {
        Method method = findMethod(target.getClass(), name);
        method.setAccessible(true);
        return method.invoke(target);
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

    private static boolean hasMethod(Class<?> type, String name, Class<?>... parameterTypes) {
        try {
            findMethod(type, name, parameterTypes);
            return true;
        } catch (NoSuchMethodException exception) {
            return false;
        }
    }
}
