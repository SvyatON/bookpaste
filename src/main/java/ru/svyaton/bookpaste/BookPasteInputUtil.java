package ru.svyaton.bookpaste;

//? if >=26.1 {
/*import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.KeyEvent;*/
//?} else {
import org.lwjgl.glfw.GLFW;
//? if >=1.21.9 {
import net.minecraft.client.input.KeyInput;
//?} else {
/*import net.minecraft.client.MinecraftClient;*/
//?}
//?}

public final class BookPasteInputUtil {
    private BookPasteInputUtil() {
    }

    //? if >=26.3 {
    /*private static int shortcutLetter(KeyEvent input, int logical, int physical) {
        int letter = Character.toLowerCase(input.shortcutKey());
        if (letter == logical) return physical;
        if (input.key() != physical) return -1;
        boolean nonLatinLetter = Character.isLetter(letter)
                && Character.UnicodeScript.of(letter) != Character.UnicodeScript.LATIN;
        return letter == 0 || nonLatinLetter ? physical : -1;
    }

    public static boolean isUndoShortcut(KeyEvent input) {
        return PasteUndo.isShortcut(shortcutLetter(input, InputConstants.KEYCODE_Z, InputConstants.KEY_Z), input.modifiers());
    }

    public static boolean isPasteShortcut(KeyEvent input) {
        return input.isPaste() || (!input.hasAltDown() && ((
                shortcutLetter(input, InputConstants.KEYCODE_V, InputConstants.KEY_V) == InputConstants.KEY_V
                        && input.hasControlDownWithQuirk())
                || (input.key() == InputConstants.KEY_INSERT && input.hasShiftDown()
                        && (input.modifiers() & (InputConstants.MOD_CONTROL | InputConstants.MOD_SUPER)) == 0)));
    }*/
    //?} else if >=26.1 {
    /*public static boolean isUndoShortcut(KeyEvent input) {
        return PasteUndo.isShortcut(input.key(), input.modifiers());
    }

    public static boolean isPasteShortcut(KeyEvent input) {
        return input.isPaste() || (!input.hasAltDown() && (
                (input.key() == InputConstants.KEY_V && input.hasControlDownWithQuirk())
                || (input.key() == InputConstants.KEY_INSERT && input.hasShiftDown()
                        && (input.modifiers() & (InputConstants.MOD_CONTROL | InputConstants.MOD_SUPER)) == 0)));
    }*/
    //?} else if >=1.21.9 {
    public static boolean isUndoShortcut(KeyInput input) {
        return PasteUndo.isShortcut(input.key(), input.modifiers());
    }

    public static boolean isPasteShortcut(KeyInput input) {
        //? if >=1.21.11 {
        boolean primary = input.hasCtrlOrCmd();
        //?} else {
        /*boolean primary = input.hasCtrl();*/
        //?}
        return input.isPaste() || (!input.hasAlt() && (
                (input.key() == GLFW.GLFW_KEY_V && primary)
                || (input.key() == GLFW.GLFW_KEY_INSERT && input.hasShift()
                        && (input.modifiers() & (GLFW.GLFW_MOD_CONTROL | GLFW.GLFW_MOD_SUPER)) == 0)));
    }
    //?} else {
    /*public static boolean isPasteShortcut(int key, int modifiers) {
        int primary = MinecraftClient.IS_SYSTEM_MAC ? GLFW.GLFW_MOD_SUPER : GLFW.GLFW_MOD_CONTROL;
        int keys = modifiers & (GLFW.GLFW_MOD_CONTROL | GLFW.GLFW_MOD_SUPER | GLFW.GLFW_MOD_SHIFT | GLFW.GLFW_MOD_ALT);
        return (key == GLFW.GLFW_KEY_V && (keys & ~GLFW.GLFW_MOD_SHIFT) == primary)
                || (key == GLFW.GLFW_KEY_INSERT && keys == GLFW.GLFW_MOD_SHIFT);
    }*/
    //?}
}
