package ru.svyaton.bookpaste;

import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class BookPasteInputUtil {
    private BookPasteInputUtil() {
    }

    public static boolean isPasteShortcut(int key, int modifiers) {
        int pasteModifiers = GLFW.GLFW_MOD_CONTROL | (Minecraft.ON_OSX ? GLFW.GLFW_MOD_SUPER : 0);
        return (key == GLFW.GLFW_KEY_V && (modifiers & pasteModifiers) != 0)
                || (key == GLFW.GLFW_KEY_INSERT && (modifiers & GLFW.GLFW_MOD_SHIFT) != 0);
    }
}
