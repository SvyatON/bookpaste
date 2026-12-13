package ru.svyaton.bookpaste;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;

public final class ScholarCompat {
    private ScholarCompat() {
    }

    static boolean isScholarScreen(Class<?> type) {
        return ScholarPageAccess.isEditor(type);
    }

    public static int pageLimit(Object screen, int original) {
        if (!isScholarScreen(screen.getClass())) return original;
        int limit = BookPasteBookLimits.pageLimit();
        if (limit <= 100 || !ScholarPageAccess.isLectern(screen)) return limit;
        Minecraft client = Minecraft.getInstance();
        return BookPaste.supportsLectern(client.isLocalServer() ? null : client.getConnection()) ? limit : 100;
    }

    public static boolean allowSave(Object screen, boolean force) {
        if (!force && ScholarPageAccess.cleanOrReverted(screen)) return true;
        return BookPasteMessages.checkBookPageLimit(ScholarPageAccess.pageCount(screen), pageLimit(screen, 100));
    }

    public static boolean allowSignature(Object signingScreen) {
        try {
            Object parent = ScholarPageAccess.field(signingScreen.getClass(), "parentScreen").get(signingScreen);
            return parent == null || !isScholarScreen(parent.getClass()) || allowSave(parent, true);
        } catch (ReflectiveOperationException incompatible) {
            return true;
        }
    }

    public static boolean handlePaste(Object editor, boolean keepFormatting) {
        Minecraft client = Minecraft.getInstance();
        Screen screen = client.screen;
        if (screen == null || !isScholarScreen(screen.getClass())) return false;
        String clipboard = client.keyboardHandler.getClipboard();
        if (clipboard == null || clipboard.trim().isEmpty()) return false;
        String input = keepFormatting ? clipboard : net.minecraft.ChatFormatting.stripFormatting(clipboard);
        return ScholarPageAccess.paste(screen, editor, screen.getFocused(), clipboard, input,
                client.keyboardHandler::getClipboard, client.keyboardHandler::setClipboard);
    }

    static void sendStatus(int pages, String remaining, PasteHelper.PageFitter fitter) {
        BookPasteMessages.show(Minecraft.getInstance(), PasteHelper.createStatusMessage(pages, remaining, fitter));
    }

    static void focus(Object screen, Object widget) {
        if (((Screen) screen).getFocused() == widget) return;
        ((Screen) screen).setFocused((GuiEventListener) widget);
    }

    static void setRightPageEnabled(Object screen, Object left, Object right, boolean enabled) {
        AbstractWidget widget = (AbstractWidget) right;
        if (!enabled && ((Screen) screen).getFocused() == right) focus(screen, left);
        widget.active = enabled;
        widget.visible = enabled;
    }
}
