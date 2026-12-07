package ru.svyaton.bookpaste.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.svyaton.bookpaste.BookPasteMessages;
import ru.svyaton.bookpaste.ScholarPageAccess;

@Pseudo
@Mixin(targets = "io.github.mortuusars.scholar.client.gui.screen.edit.LecternSpreadBookEditScreen", remap = false)
abstract class ScholarLecternScreenLimitMixin {
    @Inject(method = "sendChanges", at = @At("HEAD"), cancellable = true, require = 0)
    private void bookpaste$guardBookLimit(String title, CallbackInfo ci) {
        if (!BookPasteMessages.checkBookPageLimit(ScholarPageAccess.pageCount(this))) ci.cancel();
    }
}
