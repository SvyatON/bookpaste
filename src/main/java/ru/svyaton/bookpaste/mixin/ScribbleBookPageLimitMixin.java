package ru.svyaton.bookpaste.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.svyaton.bookpaste.BookPasteBookLimits;
import ru.svyaton.bookpaste.BookPasteMessages;
import ru.svyaton.bookpaste.PasteUndo;
import ru.svyaton.bookpaste.ScribblePageAccess;

@Pseudo
@Mixin(targets = "me.chrr.scribble.screen.ScribbleBookEditScreen", remap = false)
abstract class ScribbleBookPageLimitMixin {
    @ModifyConstant(method = {"canInsertPages", "updateCurrentPages", "/^lambda\\$updateCurrentPages\\$/"},
            constant = @Constant(intValue = 100), require = 0, remap = false)
    private int bookpaste$scribblePageLimit(int original) {
        return BookPasteBookLimits.pageLimit();
    }

    @Inject(method = "/^lambda\\$initMenuControls\\$/", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void bookpaste$guardSave(CallbackInfo ci) {
        java.util.List<String> pages = ScribblePageAccess.pagesForSave(this);
        if (pages != null && (!BookPasteMessages.checkBookPageLimit(pages.size())
                || !BookPasteMessages.checkBookPageLengths(pages))) ci.cancel();
    }

    @Inject(method = "/^lambda\\$onClose\\$/", at = @At("HEAD"), require = 0, remap = false)
    private void bookpaste$discardDraft(CallbackInfo ci) {
        PasteUndo.cancelDraft(this);
    }

    //? if >=1.21.11 {
    @org.spongepowered.asm.mixin.Unique private Runnable bookpaste$reselect;

    @Inject(method = "confirmIf(ZLjava/lang/String;Ljava/lang/Runnable;)V", at = @At("HEAD"), require = 0, remap = false)
    private void bookpaste$rememberSelection(boolean ask, String key, Runnable action, CallbackInfo ci) {
        bookpaste$reselect = ask && "quit_without_saving".equals(key)
                ? ru.svyaton.bookpaste.ScribbleCompat.rememberSelection(this) : null;
    }

    @Inject(method = "/^lambda\\$confirmIf\\$/", at = @At("RETURN"), require = 0, remap = false)
    private void bookpaste$restoreSelection(Runnable action, boolean confirmed, CallbackInfo ci) {
        Runnable restore = bookpaste$reselect;
        bookpaste$reselect = null;
        if (!confirmed && restore != null) restore.run();
    }
    //?}
}
