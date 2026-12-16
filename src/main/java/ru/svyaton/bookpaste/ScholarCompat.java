package ru.svyaton.bookpaste;

//? if >=26.1 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;*/
//?} else {
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
//? if >=1.20 {
import net.minecraft.client.gui.widget.ClickableWidget;
//?}
//?}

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
        //? if >=26.1 {
        /*Minecraft client = Minecraft.getInstance();
        Object remote = client.hasSingleplayerServer() ? null : client.getConnection();*/
        //?} else {
        MinecraftClient client = MinecraftClient.getInstance();
        Object remote = client.isInSingleplayer() ? null : client.getNetworkHandler();
        //?}
        return ServerBookCapabilities.supportsLectern(remote) ? limit : 100;
    }

    public static boolean allowSave(Object screen, boolean force) {
        if (!force && ScholarPageAccess.cleanOrReverted(screen)) return true;
        int limit = pageLimit(screen, 100);
        try {
            java.util.List<String> pages = ScholarPageAccess.pages(screen);
            return BookPasteMessages.checkBookPageLimit(BookPagePolicy.effectiveCount(pages), limit)
                    && BookPasteMessages.checkBookPageLengths(pages);
        } catch (ReflectiveOperationException | ClassCastException incompatible) {
            return BookPasteMessages.checkBookPageLimit(ScholarPageAccess.pageCount(screen), limit);
        }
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
        //? if >=26.2 {
        /*Minecraft client = Minecraft.getInstance();
        Screen screen = client.gui.screen();*/
        //?} else if >=26.1 {
        /*Minecraft client = Minecraft.getInstance();
        Screen screen = client.screen;*/
        //?} else {
        MinecraftClient client = MinecraftClient.getInstance();
        Screen screen = client.currentScreen;
        //?}
        if (screen == null || !isScholarScreen(screen.getClass())) return false;
        //? if >=26.1 {
        /*String clipboard = client.keyboardHandler.getClipboard();
        if (clipboard == null || clipboard.trim().isEmpty()) return false;
        String input = keepFormatting ? clipboard : net.minecraft.ChatFormatting.stripFormatting(clipboard);
        return ScholarPageAccess.paste(screen, editor, screen.getFocused(), clipboard, input,
                client.keyboardHandler::getClipboard, client.keyboardHandler::setClipboard);*/
        //?} else {
        String clipboard = client.keyboard.getClipboard();
        if (clipboard == null || clipboard.trim().isEmpty()) return false;
        String input = keepFormatting ? clipboard : net.minecraft.util.Formatting.strip(clipboard);
        return ScholarPageAccess.paste(screen, editor, screen.getFocused(), clipboard, input,
                client.keyboard::getClipboard, client.keyboard::setClipboard);
        //?}
    }

    static void sendStatus(int pages, String remaining, PasteHelper.PageFitter fitter) {
        //? if >=26.1 {
        /*BookPasteMessages.show(Minecraft.getInstance(), PasteHelper.createStatusMessage(pages, remaining, fitter));*/
        //?} else {
        BookPasteMessages.show(MinecraftClient.getInstance(), PasteHelper.createStatusMessage(pages, remaining, fitter));
        //?}
    }

    static void focus(Object screen, Object widget) {
        if (((Screen) screen).getFocused() == widget) return;
        //? if >=26.1 {
        /*((Screen) screen).setFocused((GuiEventListener) widget);*/
        //?} else {
        ((Screen) screen).setFocused((Element) widget);
        //?}
    }

    static void setRightPageEnabled(Object screen, Object left, Object right, boolean enabled) {
        //? if >=1.20 {
        //? if >=26.1 {
        /*AbstractWidget widget = (AbstractWidget) right;*/
        //?} else {
        ClickableWidget widget = (ClickableWidget) right;
        //?}
        if (!enabled && ((Screen) screen).getFocused() == right) focus(screen, left);
        widget.active = enabled;
        //? if >=26.4 {
        /*widget.setVisible(enabled);*/
        //?} else {
        widget.visible = enabled;
        //?}
        //?}
    }
}
