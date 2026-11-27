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

    //? if >=26.1 {
    /*public static boolean isPasteShortcut(KeyEvent input) {
        return input.isPaste()
                || (input.key() == InputConstants.KEY_V && input.hasControlDown())
                || (input.key() == InputConstants.KEY_INSERT && input.hasShiftDown());
    }*/
    //?} else if >=1.21.9 {
    public static boolean isPasteShortcut(KeyInput input) {
        return input.isPaste()
                || (input.key() == GLFW.GLFW_KEY_V && input.hasCtrl())
                || (input.key() == GLFW.GLFW_KEY_INSERT && input.hasShift());
    }
    //?} else {
    /*public static boolean isPasteShortcut(int key, int modifiers) {
        int pasteModifiers = GLFW.GLFW_MOD_CONTROL | (MinecraftClient.IS_SYSTEM_MAC ? GLFW.GLFW_MOD_SUPER : 0);
        return (key == GLFW.GLFW_KEY_V && (modifiers & pasteModifiers) != 0)
                || (key == GLFW.GLFW_KEY_INSERT && (modifiers & GLFW.GLFW_MOD_SHIFT) != 0);
    }*/
    //?}
}
