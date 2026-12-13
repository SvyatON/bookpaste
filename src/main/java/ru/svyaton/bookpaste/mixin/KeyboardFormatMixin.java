package ru.svyaton.bookpaste.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import ru.svyaton.bookpaste.BookPasteHotkeys;
import ru.svyaton.bookpaste.PasteUndo;

//? if <26.3 {
import org.lwjgl.glfw.GLFW;
//?}
//? if >=26.1 {
/*import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.KeyEvent;*/
//?} else {
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Keyboard;
//? if >=1.21.9 {
import net.minecraft.client.input.KeyInput;
//?}
//?}

//? if >=26.1 {
/*@Mixin(KeyboardHandler.class)*/
//?} else {
@Mixin(Keyboard.class)
//?}
abstract class KeyboardFormatMixin {
    @Unique private Object bookpaste$closing;

    //? if >=26.1 {
    /*@Inject(method = "keyPress(JILnet/minecraft/client/input/KeyEvent;)V", at = @At("HEAD"), cancellable = true)
    private void bookpaste$before(long window, int action, KeyEvent input, CallbackInfo ci) {
        int key = input.key(), modifiers = input.modifiers();*/
    //?} else if >=1.21.9 {
    @Inject(method = "onKey(JILnet/minecraft/client/input/KeyInput;)V", at = @At("HEAD"), cancellable = true)
    private void bookpaste$before(long window, int action, KeyInput input, CallbackInfo ci) {
        int key = input.key(), modifiers = input.modifiers();
    //?} else {
    /*@Inject(method = "onKey(JIIII)V", at = @At("HEAD"), cancellable = true)
    private void bookpaste$before(long window, int key, int scan, int action, int modifiers, CallbackInfo ci) {*/
    //?}
        this.bookpaste$closing = null;
        if (action != 1 || (key != BOOKPASTE_ESCAPE && !bookpaste$isFunctionKey(key, modifiers))) return;
        //? if >=26.1 {
        /*Minecraft client = Minecraft.getInstance();
        if (client.getWindow().handle() != window) return;*/
        //?} else {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getWindow().getHandle() != window) return;
        //?}
        //? if >=26.2 {
        /*net.minecraft.client.gui.screens.Screen screen = client.gui.screen();*/
        //?} else if >=26.1 {
        /*net.minecraft.client.gui.screens.Screen screen = client.screen;*/
        //?} else {
        net.minecraft.client.gui.screen.Screen screen = client.currentScreen;
        //?}
        if (screen == null) return;
        if (key == BOOKPASTE_ESCAPE) {
            this.bookpaste$closing = BookPasteHotkeys.draftOwner(screen);
            return;
        }
        //? if >=26.1 {
        /*boolean matches = BookPasteHotkeys.TOGGLE_FORMAT_MODE.matches(input);*/
        //?} else if >=1.21.9 {
        boolean matches = BookPasteHotkeys.TOGGLE_FORMAT_MODE.matchesKey(input);
        //?} else {
        /*boolean matches = BookPasteHotkeys.TOGGLE_FORMAT_MODE.matchesKey(key, scan);*/
        //?}
        if (matches && BookPasteHotkeys.isEditor(screen)) {
            BookPasteHotkeys.cycleFormatMode(client);
            ci.cancel();
        }
    }

    //? if >=26.1 {
    /*@Inject(method = "keyPress(JILnet/minecraft/client/input/KeyEvent;)V", at = @At("RETURN"))*/
    //?} else if >=1.21.9 {
    @Inject(method = "onKey(JILnet/minecraft/client/input/KeyInput;)V", at = @At("RETURN"))
    //?} else {
    /*@Inject(method = "onKey(JIIII)V", at = @At("RETURN"))*/
    //?}
    private void bookpaste$after(CallbackInfo ci) {
        Object book = this.bookpaste$closing;
        this.bookpaste$closing = null;
        if (book == null) return;
        //? if >=26.2 {
        /*if (Minecraft.getInstance().gui.screen() == null) PasteUndo.cancelDraft(book);*/
        //?} else if >=26.1 {
        /*if (Minecraft.getInstance().screen == null) PasteUndo.cancelDraft(book);*/
        //?} else {
        if (MinecraftClient.getInstance().currentScreen == null) PasteUndo.cancelDraft(book);
        //?}
    }

    //? if >=26.3 {
    /*@Unique private static final int BOOKPASTE_ESCAPE = InputConstants.KEY_ESCAPE;

    @Unique
    private static boolean bookpaste$isFunctionKey(int key, int modifiers) {
        int mask = InputConstants.MOD_CONTROL | InputConstants.MOD_SUPER | InputConstants.MOD_SHIFT | InputConstants.MOD_ALT;
        return ((key >= InputConstants.KEY_F1 && key <= InputConstants.KEY_F12)
                || (key >= InputConstants.KEY_F13 && key <= InputConstants.KEY_F24)) && (modifiers & mask) == 0;
    }*/
    //?} else {
    @Unique private static final int BOOKPASTE_ESCAPE = GLFW.GLFW_KEY_ESCAPE;

    @Unique
    private static boolean bookpaste$isFunctionKey(int key, int modifiers) {
        int mask = GLFW.GLFW_MOD_CONTROL | GLFW.GLFW_MOD_SUPER | GLFW.GLFW_MOD_SHIFT | GLFW.GLFW_MOD_ALT;
        return key >= GLFW.GLFW_KEY_F1 && key <= GLFW.GLFW_KEY_F25 && (modifiers & mask) == 0;
    }
    //?}
}
