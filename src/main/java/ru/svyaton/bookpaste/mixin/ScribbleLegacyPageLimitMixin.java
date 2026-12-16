package ru.svyaton.bookpaste.mixin;

//? if >=26.1 {
/*import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.gui.components.AbstractWidget;*/
//?} else {
import net.minecraft.client.gui.screen.ingame.BookEditScreen;
//? if >=1.17 {
import net.minecraft.client.gui.widget.ClickableWidget;
//?}
//?}
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.svyaton.bookpaste.BookPasteBookEditAccess;
import ru.svyaton.bookpaste.ScribblePageAccess;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import ru.svyaton.bookpaste.BookPasteBookLimits;

@Mixin(value = BookEditScreen.class, priority = 1100)
abstract class ScribbleLegacyPageLimitMixin {
    @Dynamic("Scribble 1.x")
    @ModifyConstant(method = {"insertPage()V", "scribble$insertPage()V"},
            constant = @Constant(intValue = 100), require = 0, remap = false)
    private int bookpaste$legacyScribbleLimit(int original) {
        return BookPasteBookLimits.pageLimit();
    }

    //? if >=1.17 {
    //? if >=26.1 {
    /*@Inject(method = "updateButtonVisibility", at = @At("RETURN"), require = 0)*/
    //?} else if >=1.21.6 {
    @Inject(method = "updatePreviousPageButtonVisibility", at = @At("RETURN"), require = 0)
    //?} else {
    /*@Inject(method = "updateButtons", at = @At("RETURN"), require = 0)*/
    //?}
    private void bookpaste$updateInsertButton(CallbackInfo ci) {
        //? if >=26.1 {
        /*AbstractWidget button = (AbstractWidget) ScribblePageAccess.legacyInsertButton(this);*/
        //?} else {
        ClickableWidget button = (ClickableWidget) ScribblePageAccess.legacyInsertButton(this);
        //?}
        if (button == null) return;
        BookPasteBookEditAccess editor = (BookPasteBookEditAccess) this;
        boolean visible = !editor.bookpaste$isSigning() && editor.bookpaste$getPages().size() < BookPasteBookLimits.pageLimit();
        //? if >=26.4 {
        /*button.setVisible(visible);*/
        //?} else {
        button.visible = visible;
        //?}
    }
    //?}

    //? if >=1.20 && <26.1 {
    @Dynamic("Scribble 1.x")
    //? if >=1.21.6 {
    @ModifyArg(method = "scribble$confirmIf(ZLjava/lang/String;Ljava/lang/Runnable;)V",
    //?} else {
    /*@ModifyArg(method = {"close", "method_25419"},*/
    //?}
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screen/ConfirmScreen;<init>(Lit/unimi/dsi/fastutil/booleans/BooleanConsumer;Lnet/minecraft/text/Text;Lnet/minecraft/text/Text;)V"),
            index = 0, require = 0)
    private BooleanConsumer bookpaste$confirmDiscard(BooleanConsumer action, net.minecraft.text.Text title,
            net.minecraft.text.Text description) {
        if (!title.equals(net.minecraft.text.Text.translatable("text.scribble.quit_without_saving.title"))) return action;
        return ScribblePageAccess.onLegacyDiscard(this, action, () -> net.minecraft.client.MinecraftClient.getInstance().currentScreen);
    }
    //?}
}
