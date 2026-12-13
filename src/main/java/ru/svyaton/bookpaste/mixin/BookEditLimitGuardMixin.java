package ru.svyaton.bookpaste.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import java.util.List;
//? if >=26.2 {
/*import net.minecraft.client.gui.Gui;*/
//?} else if >=26.1 {
/*import net.minecraft.client.Minecraft;*/
//?}
//? if >=26.1 {
/*import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;*/
//?} else {
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.BookEditScreen;
//?}
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.svyaton.bookpaste.BookPasteMessages;

//? if >=26.1 {
/*@Mixin(BookEditScreen.class)*/
//?} else {
@Mixin(BookEditScreen.class)
//?}
abstract class BookEditLimitGuardMixin {
    @Shadow @Final private List<String> pages;

    //? if >=26.1 {
    /*@Inject(method = "saveChanges", at = @At("HEAD"), cancellable = true)*/
    //?} else {
    @Inject(method = "finalizeBook", at = @At("HEAD"), cancellable = true)
    //?}
    private void bookpaste$guardLocalSave(CallbackInfo ci) {
        if (!BookPasteMessages.checkBookLimits(this.pages)) ci.cancel();
    }

    //? if >=26.2 {
    /*@WrapWithCondition(method = "*", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Gui;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V"), require = 1)
    private boolean bookpaste$allowBookClose(Gui gui, Screen next) {*/
    //?} else if >=26.1 {
    /*@WrapWithCondition(method = "*", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Minecraft;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V"), require = 1)
    private boolean bookpaste$allowBookClose(Minecraft client, Screen next) {*/
    //?} else if <1.17.1 {
    /*@WrapWithCondition(method = "*", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/MinecraftClient;openScreen(Lnet/minecraft/client/gui/screen/Screen;)V"), require = 1)
    private boolean bookpaste$allowBookClose(MinecraftClient client, Screen next) {*/
    //?} else {
    @WrapWithCondition(method = "*", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/MinecraftClient;setScreen(Lnet/minecraft/client/gui/screen/Screen;)V"), require = 1)
    private boolean bookpaste$allowBookClose(MinecraftClient client, Screen next) {
    //?}
        return next != null || BookPasteMessages.checkBookLimits(this.pages);
    }
}
