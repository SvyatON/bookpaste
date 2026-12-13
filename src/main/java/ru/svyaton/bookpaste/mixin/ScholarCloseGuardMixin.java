package ru.svyaton.bookpaste.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.svyaton.bookpaste.ScholarCompat;

@Pseudo
@Mixin(targets = {
        "io.github.mortuusars.scholar.client.gui.screen.edit.InHandSpreadBookEditScreen",
        "io.github.mortuusars.scholar.client.gui.screen.edit.LecternSpreadBookEditScreen"
}, remap = false)
abstract class ScholarCloseGuardMixin {
    @Inject(method = {"onClose()V", "method_25419()V", "m_7379_()V"}, at = @At("HEAD"), cancellable = true, require = 0)
    private void bookpaste$guardClose(CallbackInfo ci) {
        if (!ScholarCompat.allowSave(this, false)) ci.cancel();
    }
}
