package ru.svyaton.bookpaste.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.svyaton.bookpaste.ScholarCompat;
import ru.svyaton.bookpaste.ScholarPageAccess;

@Pseudo
@Mixin(targets = "io.github.mortuusars.scholar.client.gui.screen.edit.SpreadBookEditScreen", remap = false)
abstract class ScholarBookEditPageLimitMixin implements ScholarPageAccess.SavedDraft {
    @Unique private boolean bookpaste$rightDisabled;
    @Unique private java.util.List<String> bookpaste$saved;

    @Override public java.util.List<String> bookpaste$savedPages() {
        return bookpaste$saved;
    }

    @Inject(method = "setupPages", at = @At("RETURN"), require = 0, remap = false)
    private void bookpaste$loadedPages(CallbackInfo ci) {
        bookpaste$saved = ScholarPageAccess.snapshot(this);
    }

    @Inject(method = "saveChanges(ZLjava/lang/String;)V", at = @At(value = "INVOKE",
            target = "Lio/github/mortuusars/scholar/client/gui/screen/edit/SpreadBookEditScreen;sendChanges(Ljava/lang/String;)V",
            shift = At.Shift.AFTER, remap = false), require = 0, remap = false)
    private void bookpaste$sentPages(CallbackInfo ci) {
        bookpaste$saved = ScholarPageAccess.snapshot(this);
    }

    @ModifyConstant(method = {"appendEmptyPage", "setBookContents"},
            constant = @Constant(intValue = 100), require = 0, remap = false)
    private int bookpaste$scholarEditPageLimit(int original) {
        return ScholarCompat.pageLimit(this, original);
    }

    @ModifyConstant(method = "canInsertEmptyPage", constant = @Constant(intValue = 99), require = 0, remap = false)
    private int bookpaste$lastInsertableIndex(int original) {
        return ScholarCompat.pageLimit(this, 100) - 1;
    }

    @ModifyConstant(method = "/^lambda\\$insertEmptyPage\\$/", constant = @Constant(intValue = 100), require = 0, remap = false)
    private int bookpaste$firstExcessPage(int original) {
        int keep = Math.max(ScholarCompat.pageLimit(this, original), ScholarPageAccess.pageCount(this));
        return keep == Integer.MAX_VALUE ? keep : keep + 1;
    }

    @ModifyExpressionValue(method = "pageForward", at = @At(value = "INVOKE",
            target = "Ljava/util/List;size()I", remap = false), require = 0, remap = false)
    private int bookpaste$stopAtLastSpread(int size) {
        return size >= ScholarCompat.pageLimit(this, 100) ? Integer.MAX_VALUE : size;
    }

    @Inject(method = "setTextBoxes(Z)V", at = @At("RETURN"), require = 0, remap = false)
    private void bookpaste$updateRightPage(boolean reset, CallbackInfo ci) {
        this.bookpaste$rightDisabled = ScholarPageAccess.updateRightPage(this, this.bookpaste$rightDisabled);
    }

    @Inject(method = "saveChanges(ZLjava/lang/String;)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void bookpaste$guardChanges(boolean signing, String title, CallbackInfo ci) {
        if (!ScholarCompat.allowSave(this, signing)) ci.cancel();
    }

    @Inject(method = "enterSignMode", at = @At("HEAD"), cancellable = true, require = 0)
    private void bookpaste$guardSigning(CallbackInfo ci) {
        if (!ScholarCompat.allowSave(this, true)) ci.cancel();
    }
}
