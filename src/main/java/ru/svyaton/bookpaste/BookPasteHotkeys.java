package ru.svyaton.bookpaste;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//? if <26.3 {
import org.lwjgl.glfw.GLFW;
//?}
//? if >=26.1 {
/*import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;*/
//?} else {
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
//? if >=1.16.5 {
import net.minecraft.client.gui.screen.option.ControlsOptionsScreen;
import net.minecraft.client.option.KeyBinding;
//?}
//? if <1.16.5 {
/*import net.minecraft.client.gui.screen.options.ControlsOptionsScreen;
import net.minecraft.client.options.KeyBinding;*/
//?}
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
//?}

public final class BookPasteHotkeys {
    //? if >=26.3 {
    /*public static final KeyMapping TOGGLE_FORMAT_MODE = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.bookpaste.toggle_format_mode",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_F8,
            KeyMapping.Category.register(net.minecraft.resources.Identifier.fromNamespaceAndPath("bookpaste", "controls"))
    ));*/
    //?}
    //? if >=26.1 && <26.3 {
    /*public static final KeyMapping TOGGLE_FORMAT_MODE = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.bookpaste.toggle_format_mode",
            InputConstants.Type.KEYSYM,
            InputConstants.KEY_F8,
            KeyMapping.Category.register(net.minecraft.resources.Identifier.fromNamespaceAndPath("bookpaste", "controls"))
    ));*/
    //?}
    //? if >=1.21.10 {
    //? if <26.1 {
    public static final KeyBinding TOGGLE_FORMAT_MODE = KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                    "key.bookpaste.toggle_format_mode",
                    InputUtil.Type.KEYSYM,
                    InputUtil.GLFW_KEY_F8,
                    KeyBinding.Category.create(Identifier.of("bookpaste", "controls"))
            )
    );
    //?}
    //?}
    //? if >=1.17.1 {
    //? if <1.21.10 {
    /*public static final KeyBinding TOGGLE_FORMAT_MODE = KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                    "key.bookpaste.toggle_format_mode",
                    InputUtil.Type.KEYSYM,
                    InputUtil.GLFW_KEY_F8,
                    "category.bookpaste.controls"
            )
    );*/
    //?}
    //?}
    //? if <1.17.1 {
    /*public static final KeyBinding TOGGLE_FORMAT_MODE = KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                    "key.bookpaste.toggle_format_mode",
                    InputUtil.Type.KEYSYM,
                    GLFW.GLFW_KEY_F8,
                    "category.bookpaste.controls"
            )
    );*/
    //?}

    private BookPasteHotkeys() {
    }

    public static void initialize() {
        //? if >=26.2 {
        /*ClientTickEvents.END_CLIENT_TICK.register(client -> {
            retainUndo(client.gui.screen());
            if (shouldIgnoreHotkey(client.gui.screen())) {
                while (TOGGLE_FORMAT_MODE.consumeClick()) {
                }
                return;
            }

            while (TOGGLE_FORMAT_MODE.consumeClick()) {
                cycleFormatMode(client);
            }
        });*/
        //?}
        //? if >=26.1 {
        //? if <26.2 {
        /*ClientTickEvents.END_CLIENT_TICK.register(client -> {
            retainUndo(client.screen);
            if (shouldIgnoreHotkey(client.screen)) {
                while (TOGGLE_FORMAT_MODE.consumeClick()) {
                }
                return;
            }

            while (TOGGLE_FORMAT_MODE.consumeClick()) {
                cycleFormatMode(client);
            }
        });*/
        //?}
        //?}
        //? if <26.1 {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            retainUndo(client.currentScreen);
            if (shouldIgnoreHotkey(client.currentScreen)) {
                while (TOGGLE_FORMAT_MODE.wasPressed()) {
                }
                return;
            }

            while (TOGGLE_FORMAT_MODE.wasPressed()) {
                cycleFormatMode(client);
            }
        });
        //?}
    }

    //? if >=26.1 {
    /*public static void cycleFormatMode(Minecraft client) {*/
    //?} else {
    public static void cycleFormatMode(MinecraftClient client) {
    //?}
        PasteFormatMode nextMode = BookPasteConfigManager.getConfig().formatMode().next();
        if (!BookPasteConfigManager.saveFormatMode(nextMode)) {
            //? if >=26.1 {
            /*BookPasteMessages.warn(client, net.minecraft.network.chat.Component.translatable("text.bookpaste.config.save_failed"));*/
            //?} else if >=1.19 {
            BookPasteMessages.warn(client, net.minecraft.text.Text.translatable("text.bookpaste.config.save_failed"));
            //?} else {
            /*BookPasteMessages.warn(client, new net.minecraft.text.TranslatableText("text.bookpaste.config.save_failed"));*/
            //?}
            return;
        }
        BookPasteMessages.showModeChanged(client, nextMode);
    }

    //? if >=26.1 {
    /*public static void setToggleFormatModeKey(Minecraft client, InputConstants.Key key) {
        TOGGLE_FORMAT_MODE.setKey(key);
        KeyMapping.resetMapping();
        client.options.save();
    }*/
    //?} else {
    public static void setToggleFormatModeKey(MinecraftClient client, InputUtil.Key key) {
        TOGGLE_FORMAT_MODE.setBoundKey(key);
        KeyBinding.updateKeysByCode();
        client.options.write();
    }
    //?}

    //? if >=26.1 {
    /*public static void resetToggleFormatModeKey(Minecraft client) {
        setToggleFormatModeKey(client, TOGGLE_FORMAT_MODE.getDefaultKey());
    }*/
    //?} else {
    public static void resetToggleFormatModeKey(MinecraftClient client) {
        setToggleFormatModeKey(client, TOGGLE_FORMAT_MODE.getDefaultKey());
    }
    //?}

    //? if >=26.1 {
    /*public static KeyBindsScreen createControlsScreen(Minecraft client, Screen parent) {
        return new KeyBindsScreen(parent, client.options);
    }*/
    //?} else {
    public static ControlsOptionsScreen createControlsScreen(MinecraftClient client, Screen parent) {
        return new ControlsOptionsScreen(parent, client.options);
    }
    //?}

    //? if >=26.1 {
    /*private static boolean shouldIgnoreHotkey(Screen screen) {
        return screen instanceof BookPasteConfigScreen || screen instanceof KeyBindsScreen;
    }*/
    //?} else {
    private static boolean shouldIgnoreHotkey(Screen screen) {
        return screen instanceof BookPasteConfigScreen || screen instanceof ControlsOptionsScreen;
    }
    //?}

    private static void retainUndo(Screen screen) {
        //? if >=26.1 {
        /*if (screen instanceof net.minecraft.client.gui.screens.inventory.BookSignScreen) return;*/
        //?} else if >=1.21.6 {
        if (screen instanceof net.minecraft.client.gui.screen.ingame.BookSigningScreen) return;
        //?}
        if (!ScribbleCompat.isDiscardScreen(screen)) PasteUndo.retainFor(screen);
    }

    public static Object draftOwner(Screen screen) {
        //? if >=26.1 {
        /*if (screen instanceof net.minecraft.client.gui.screens.inventory.BookSignScreen) {
            return EditorSelection.field(screen, net.minecraft.client.gui.screens.inventory.BookEditScreen.class);
        }*/
        //?} else if >=1.21.6 {
        if (screen instanceof net.minecraft.client.gui.screen.ingame.BookSigningScreen) {
            return EditorSelection.field(screen, net.minecraft.client.gui.screen.ingame.BookEditScreen.class);
        }
        //?}
        return screen instanceof BookPasteBookEditAccess ? screen : null;
    }

    public static boolean isEditor(Screen screen) {
        if (screen == null) return false;
        //? if >=26.1 {
        /*if (screen instanceof net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen) return true;*/
        //?} else if >=1.19.3 {
        if (screen instanceof net.minecraft.client.gui.screen.ingame.AbstractSignEditScreen) return true;
        //?} else {
        /*if (screen instanceof net.minecraft.client.gui.screen.ingame.SignEditScreen) return true;*/
        //?}
        return screen instanceof BookPasteScreenHandler || ScholarCompat.isScholarScreen(screen.getClass())
                || ScribbleCompat.isScribbleScreen(screen);
    }
}
