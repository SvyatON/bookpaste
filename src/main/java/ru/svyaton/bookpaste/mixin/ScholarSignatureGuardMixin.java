package ru.svyaton.bookpaste.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.svyaton.bookpaste.ScholarCompat;

@Pseudo
@Mixin(targets = "io.github.mortuusars.scholar.client.gui.screen.BookSigningScreen", remap = false)
abstract class ScholarSignatureGuardMixin {
    @Inject(method = "sign()V", at = @At(value = "INVOKE", target = "Ljava/util/function/Consumer;accept(Ljava/lang/Object;)V"),
            cancellable = true, require = 0)
    private void bookpaste$guardConfirmation(CallbackInfo ci) {
        if (!ScholarCompat.allowSignature(this)) ci.cancel();
    }
}
