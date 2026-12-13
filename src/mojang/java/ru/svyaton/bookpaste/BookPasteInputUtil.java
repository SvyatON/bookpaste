package ru.svyaton.bookpaste;

import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class BookPasteInputUtil {
    private BookPasteInputUtil() {
    }

    public static boolean isPasteShortcut(int key, int modifiers) {
        int primary = Minecraft.ON_OSX ? GLFW.GLFW_MOD_SUPER : GLFW.GLFW_MOD_CONTROL;
        int keys = modifiers & (GLFW.GLFW_MOD_CONTROL | GLFW.GLFW_MOD_SUPER | GLFW.GLFW_MOD_SHIFT | GLFW.GLFW_MOD_ALT);
        return (key == GLFW.GLFW_KEY_V && (keys & ~GLFW.GLFW_MOD_SHIFT) == primary)
                || (key == GLFW.GLFW_KEY_INSERT && keys == GLFW.GLFW_MOD_SHIFT);
    }
}
