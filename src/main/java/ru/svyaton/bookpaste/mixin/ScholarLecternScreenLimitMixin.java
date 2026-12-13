package ru.svyaton.bookpaste.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.svyaton.bookpaste.ScholarCompat;
import ru.svyaton.bookpaste.ScholarPageAccess;

@Pseudo
@Mixin(targets = "io.github.mortuusars.scholar.client.gui.screen.edit.LecternSpreadBookEditScreen", remap = false)
abstract class ScholarLecternScreenLimitMixin
        //? if >=1.20 {
        implements ScholarPageAccess.LecternDraft
        //?}
{
    //? if >=1.20 {
    @Unique private boolean bookpaste$localSpread;

    @Override public void bookpaste$spreadJumped() {
        bookpaste$localSpread = true;
    }

    @Inject(method = "sendButtonClick(I)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void bookpaste$turnLocalSpread(int button, CallbackInfo ci) {
        if (button == 3 && !ScholarCompat.allowSave(this, false)) {
            ci.cancel();
            return;
        }
        if (button != 1 && button != 2) return;
        bookpaste$localSpread = ScholarPageAccess.turnDraft(this, button == 1 ? -1 : 1, bookpaste$localSpread);
        if (bookpaste$localSpread) ci.cancel();
    }

    //?}
    @ModifyExpressionValue(method = "updatePage", at = @At(value = "INVOKE",
            target = "Ljava/util/List;size()I", remap = false), require = 0, remap = false)
    private int bookpaste$stopAtLastSpread(int size) {
        return size >= ScholarCompat.pageLimit(this, 100) ? Integer.MAX_VALUE : size;
    }

    @Inject(method = "sendChanges", at = @At("HEAD"), cancellable = true, require = 0)
    private void bookpaste$guardBookLimit(String title, CallbackInfo ci) {
        if (!ScholarCompat.allowSave(this, true)) ci.cancel();
    }
}
