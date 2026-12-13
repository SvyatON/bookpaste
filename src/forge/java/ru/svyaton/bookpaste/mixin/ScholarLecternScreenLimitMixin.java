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
abstract class ScholarLecternScreenLimitMixin implements ScholarPageAccess.LecternDraft {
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

    @ModifyExpressionValue(method = "updatePage", at = @At(value = "INVOKE",
            target = "Ljava/util/List;size()I", remap = false), require = 0, remap = false)
    private int bookpaste$stopAtLastSpread(int size) {
        return size >= ScholarCompat.pageLimit(this, 100) ? Integer.MAX_VALUE : size;
    }

    @Inject(method = "sendChanges", at = @At("HEAD"), cancellable = true, require = 0)
    private void bookpaste$guardBookLimit(String title, CallbackInfo ci) {
        if (!ScholarCompat.allowSave(this, true)) ci.cancel();
    }

    @Inject(method = "sendChanges(Ljava/lang/String;)V", at = @At(value = "INVOKE",
            target = "Lio/github/mortuusars/scholar/network/Packets;sendToServer(Lio/github/mortuusars/scholar/network/packet/Packet;)V",
            shift = At.Shift.AFTER, remap = false), require = 0, remap = false)
    private void bookpaste$markLecternDraftSent(String title, CallbackInfo ci) {
        if (!bookpaste$localSpread || title != null) return;
        try {
            Class<?> editor = Class.forName("io.github.mortuusars.scholar.client.gui.screen.edit.SpreadBookEditScreen",
                    false, getClass().getClassLoader());
            java.lang.reflect.Field modified = editor.getDeclaredField("bookModified");
            if (editor.isInstance(this) && modified.getType() == boolean.class
                    && !java.lang.reflect.Modifier.isStatic(modified.getModifiers())
                    && !java.lang.reflect.Modifier.isFinal(modified.getModifiers()) && modified.trySetAccessible()) {
                modified.setBoolean(this, false);
            }
        } catch (ReflectiveOperationException | SecurityException incompatible) {
        }
    }
}
