package ru.svyaton.bookpaste.mixin;

//? if >=1.21.6 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.ArrayList;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import java.util.List;
//? if >=26.2 {
/*import net.minecraft.client.gui.Gui;*/
//?} else if >=26.1 {
/*import net.minecraft.client.Minecraft;*/
//?}
//? if >=26.1 {
/*import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.BookSignScreen;*/
//?} else {
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.BookSigningScreen;
//?}
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.svyaton.bookpaste.BookPagePolicy;
import ru.svyaton.bookpaste.BookPasteBookLimits;
import ru.svyaton.bookpaste.BookPasteMessages;

//? if >=26.1 {
/*@Mixin(BookSignScreen.class)*/
//?} else {
@Mixin(BookSigningScreen.class)
//?}
abstract class BookSigningLimitGuardMixin {
    @Shadow @Final private List<String> pages;
    @Unique private boolean bookpaste$refusedSave;

    //? if >=26.1 {
    /*@Inject(method = "saveChanges", at = @At("HEAD"), cancellable = true)*/
    //?} else {
    @Inject(method = "onFinalize", at = @At("HEAD"), cancellable = true)
    //?}
    private void bookpaste$guardLocalSave(CallbackInfo ci) {
        bookpaste$refusedSave = !BookPasteMessages.checkBookLimits(this.pages);
        if (bookpaste$refusedSave) ci.cancel();
    }

    //? if >=26.1 {
    /*@ModifyExpressionValue(method = "saveChanges", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/gui/screens/inventory/BookSignScreen;pages:Ljava/util/List;"), require = 1)*/
    //?} else {
    @ModifyExpressionValue(method = "onFinalize", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/gui/screen/ingame/BookSigningScreen;pages:Ljava/util/List;"), require = 1)
    //?}
    private List<String> bookpaste$signPages(List<String> original) {
        if (original.size() <= BookPasteBookLimits.pageLimit()) return original;
        return new ArrayList<>(original.subList(0, BookPagePolicy.effectiveCount(original)));
    }

    //? if >=26.2 {
    /*@WrapWithCondition(method = "*", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Gui;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V"), require = 1)
    private boolean bookpaste$allowBookClose(Gui gui, Screen next) {*/
    //?} else if >=26.1 {
    /*@WrapWithCondition(method = "*", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Minecraft;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V"), require = 1)
    private boolean bookpaste$allowBookClose(Minecraft client, Screen next) {*/
    //?} else {
    @WrapWithCondition(method = "*", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/MinecraftClient;setScreen(Lnet/minecraft/client/gui/screen/Screen;)V"), require = 1)
    private boolean bookpaste$allowBookClose(MinecraftClient client, Screen next) {
    //?}
        boolean refused = bookpaste$refusedSave;
        bookpaste$refusedSave = false;
        return next != null || !refused;
    }
}
//?}
