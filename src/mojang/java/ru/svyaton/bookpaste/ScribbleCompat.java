package ru.svyaton.bookpaste;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ScribbleCompat {
    private static final int PAGE_WIDTH = 114;
    private static final int PAGE_HEIGHT = 128;

    private ScribbleCompat() {
    }

    public static boolean handlePaste() {
        Minecraft client = Minecraft.getInstance();
        Screen screen = client.screen;
        if (!isScribbleScreen(screen)) {
            return false;
        }

        String clipboard = client.keyboardHandler.getClipboard();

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
                currentPage = ScribblePageAccess.focusedPage(screen,
                        area -> area instanceof GuiEventListener widget && widget.isFocused());
            }

            if (access != null && access.bookpaste$isSigning()) return false;
            int limit = BookPasteBookLimits.pageLimit();
            int occupied = Math.max(currentPage + 1, BookPagePolicy.effectiveCount(workingPages));
            if (!BookPasteMessages.checkBookPageLimit(occupied, limit)) return true;

            while (workingPages.size() <= currentPage) {
                workingPages.add("");
            }

            String currentPageContent = access == null ? null : getCurrentPageContent(screen, currentPage);
            if (currentPageContent != null) {
                workingPages.set(currentPage, currentPageContent);
            }

            List<String> before = new ArrayList<>(workingPages);
            EditorSelection selection = selection(screen, access, currentPage);
            if (selection == null) return false;
            int caret = selection.bookpaste$cursor();
            int anchor = selection.bookpaste$anchor();
            CursorPaste.Result result = CursorPaste.insertFormattedBook(workingPages, currentPage, caret, anchor,
                    PasteHelper.normalizeClipboard(clipboard), limit, text -> fitsOnPage(text, client));
            String remaining = result.used == 0 ? clipboard : result.remaining;
            if (result.used > 0) {
                int target = currentPage + result.cursorPart;
                ScribblePageAccess.Draft draft = access == null ? new ScribblePageAccess.Draft(screen) : null;
                if (!before.equals(workingPages)) {
                    if (draft != null) draft.insert(screen, before, workingPages, currentPage, result.parts.size(), target);
                    else applyLegacyPages(screen, access, workingPages, target);
                }
                committed = true;
                int offset = CursorPaste.visibleOffset(result.parts.get(result.cursorPart), result.offset);
                EditorSelection.move(() -> selection(screen, access, target), offset, offset);
                ScribblePageAccess.Draft afterDraft = access == null ? new ScribblePageAccess.Draft(screen) : null;
                List<String> after = access == null ? null : snapshotPages(screen, access);
                PasteUndo.Restore undo = () -> {
                    if (!BookPagePolicy.fits(before, BookPasteBookLimits.pageLimit())) return false;
                    if (draft != null) {
                        if (!afterDraft.matches(screen)) return false;
                        draft.restore(screen, currentPage);
                    } else {
                        if (access.bookpaste$isSigning() || !PasteUndo.samePages(after, snapshotPages(screen, access))) return false;
                        applyLegacyPages(screen, access, before, currentPage);
                    }
                    EditorSelection.move(() -> selection(screen, access, currentPage), caret, anchor);
                    return true;
                };
                boolean updated = PasteUndo.completePaste(screen, clipboard, remaining,
                        client.keyboardHandler::getClipboard, client.keyboardHandler::setClipboard, undo);
                if (!updated) return true;
            }
            sendStatus(client, result.used, remaining);
            return true;
        } catch (ReflectiveOperationException | RuntimeException exception) {
            java.util.logging.Logger.getLogger("BookPaste").log(java.util.logging.Level.WARNING, "Could not paste into Scribble", exception);
            return committed;
        }
    }

    private static EditorSelection selection(Screen screen, BookPasteBookEditAccess access, int index) {
        return access == null ? null : access.bookpaste$selection();
    }

    private static List<String> snapshotPages(Screen screen, BookPasteBookEditAccess access) throws ReflectiveOperationException {
        List<String> pages = ScribblePageAccess.readLegacyCache(screen, access.bookpaste$getPages().size());
        if (pages == null) pages = new ArrayList<>(access.bookpaste$getPages());
        int current = access.bookpaste$getCurrentPage();
        if (current >= 0 && current < pages.size()) {
            String text = getCurrentPageContent(screen, current);
            if (text != null) pages.set(current, text);
        }
        return pages;
    }

    private static void applyLegacyPages(Screen screen, BookPasteBookEditAccess access, List<String> pages, int targetPage)
            throws ReflectiveOperationException {
        List<String> originalPages = new ArrayList<>(access.bookpaste$getPages());
        int originalPage = access.bookpaste$getCurrentPage();
        ScribblePageAccess.LegacyReplacement replacement = ScribblePageAccess.stageLegacy(screen, pages, originalPages, access.bookpaste$getPages());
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
    }

    private static List<String> getScribblePages(Screen screen) throws ReflectiveOperationException {
        return ScribblePageAccess.readPages(screen);
    }

    private static void sendStatus(Minecraft client, int pagesUsed, String remaining) {

        if (client.player == null) {
            return;
        }
        BookPasteMessages.show(client, PasteHelper.createStatusMessage(pagesUsed, remaining,
                candidate -> fitsOnPage(candidate, client)));
    }

    static boolean isDiscardScreen(Object screen) {
        return screen instanceof net.minecraft.client.gui.screens.ConfirmScreen
                && ((Screen) screen).getTitle().equals(Component.translatable("text.scribble.quit_without_saving.title"));
    }

    static boolean isScribbleScreen(Screen screen) {
        if (screen == null || !BookPaste.isModLoaded("scribble")) {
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

    private static boolean fitsOnPage(String candidate, Minecraft client) {

        if (candidate.length() > 1024) {
            return false;
        }

        if (candidate.isEmpty()) {
            return true;
        }

        Object formatted = candidate.indexOf('\u00a7') >= 0 ? ScribblePageAccess.parseFormattedText(candidate) : null;

    net.minecraft.network.chat.FormattedText text = formatted instanceof net.minecraft.network.chat.FormattedText
            ? (net.minecraft.network.chat.FormattedText) formatted : Component.literal(stripFormattingCodes(candidate));
    return client.font.wordWrapHeight(text, PAGE_WIDTH) <= PAGE_HEIGHT;
    }

    private static String stripFormattingCodes(String text) {
        if (text.indexOf('\u00a7') < 0) return text;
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
