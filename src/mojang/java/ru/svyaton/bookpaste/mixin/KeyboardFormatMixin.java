package ru.svyaton.bookpaste.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import ru.svyaton.bookpaste.BookPasteHotkeys;
import ru.svyaton.bookpaste.PasteUndo;

import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
import ru.svyaton.bookpaste.BookPasteBookEditAccess;

@Mixin(KeyboardHandler.class)
abstract class KeyboardFormatMixin {
    @Unique private Object bookpaste$closing;

    @Inject(method = "keyPress(JIIII)V", at = @At("HEAD"), cancellable = true)
    private void bookpaste$before(long window, int key, int scan, int action, int modifiers, CallbackInfo ci) {
        this.bookpaste$closing = null;
        if (action != GLFW.GLFW_PRESS || (key != GLFW.GLFW_KEY_ESCAPE && !bookpaste$isFunctionKey(key, modifiers))) return;
        Minecraft client = Minecraft.getInstance();
        if (window != client.getWindow().getWindow() || client.screen == null) return;
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            if (client.screen instanceof BookPasteBookEditAccess) this.bookpaste$closing = client.screen;
        } else if (BookPasteHotkeys.TOGGLE_FORMAT_MODE.matches(key, scan) && BookPasteHotkeys.isEditor(client.screen)) {
            BookPasteHotkeys.cycleFormatMode(client);
            ci.cancel();
        }
    }

    @Inject(method = "keyPress(JIIII)V", at = @At("RETURN"))
    private void bookpaste$after(CallbackInfo ci) {
        Object book = this.bookpaste$closing;
        this.bookpaste$closing = null;
        if (book != null && Minecraft.getInstance().screen == null) PasteUndo.cancelDraft(book);
    }

    @Unique
    private static boolean bookpaste$isFunctionKey(int key, int modifiers) {
        int mask = GLFW.GLFW_MOD_CONTROL | GLFW.GLFW_MOD_SUPER | GLFW.GLFW_MOD_SHIFT | GLFW.GLFW_MOD_ALT;
        return key >= GLFW.GLFW_KEY_F1 && key <= GLFW.GLFW_KEY_F25 && (modifiers & mask) == 0;
    }
}
