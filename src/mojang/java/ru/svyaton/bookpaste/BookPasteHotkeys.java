package ru.svyaton.bookpaste;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class BookPasteHotkeys {

    public static final KeyMapping TOGGLE_FORMAT_MODE = new KeyMapping(
                    "key.bookpaste.toggle_format_mode",
                    InputConstants.Type.KEYSYM,
                    InputConstants.KEY_F8,
                    "category.bookpaste.controls"
            );

    private BookPasteHotkeys() {
    }

    public static void tick(Minecraft client) {
            if (shouldIgnoreHotkey(client.screen)) {
                while (TOGGLE_FORMAT_MODE.consumeClick()) {
                }
                return;
            }

            while (TOGGLE_FORMAT_MODE.consumeClick()) {
                cycleFormatMode(client);
            }
    }

    public static void cycleFormatMode(Minecraft client) {

        PasteFormatMode nextMode = BookPasteConfigManager.getConfig().formatMode().next();
        if (!BookPasteConfigManager.saveFormatMode(nextMode)) {
            BookPasteMessages.warn(client, net.minecraft.network.chat.Component.translatable("text.bookpaste.config.save_failed"));
            return;
        }
        BookPasteMessages.showModeChanged(client, nextMode);
    }

    public static void setToggleFormatModeKey(Minecraft client, InputConstants.Key key) {
        TOGGLE_FORMAT_MODE.setKey(key);
        KeyMapping.resetMapping();
        client.options.save();
    }

    public static void resetToggleFormatModeKey(Minecraft client) {
        setToggleFormatModeKey(client, TOGGLE_FORMAT_MODE.getDefaultKey());
    }

    public static Screen createControlsScreen(Minecraft client, Screen parent) {
        return BookPasteClient.controls(client, parent);
    }

    private static boolean shouldIgnoreHotkey(Screen screen) {
        return screen instanceof BookPasteConfigScreen || BookPasteClient.isControls(screen);
    }


    public static boolean isEditor(Screen screen) {
        return screen != null && (screen instanceof BookPasteScreenHandler
                || screen instanceof net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen
                || ScholarCompat.isScholarScreen(screen.getClass()) || ScribbleCompat.isScribbleScreen(screen));
    }
}
