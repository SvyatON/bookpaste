package ru.svyaton.bookpaste.mixin;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.client.gui.font.TextFieldHelper;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.svyaton.bookpaste.BookPasteInputUtil;
import ru.svyaton.bookpaste.SignPasteCompat;
import ru.svyaton.bookpaste.PasteUndo;
import ru.svyaton.bookpaste.EditorSelection;

@Mixin(AbstractSignEditScreen.class)
public abstract class AbstractSignEditScreenKeyInputMixin {
    @Shadow @Final
    private SignBlockEntity sign;

    @Shadow
    private TextFieldHelper signField;

    @Shadow
    private int line;

    @Shadow @Final
    private String[] messages;

    @Shadow
    private void setMessage(String message) {
    }

    @Inject(method = "keyPressed(III)Z", at = @At("HEAD"), cancellable = true)
    private void bookpaste$handlePaste(int keyCode, int scancode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if ((PasteUndo.isShortcut(keyCode, modifiers) && PasteUndo.undo(this))
                || (BookPasteInputUtil.isPasteShortcut(keyCode, modifiers)
                && SignPasteCompat.handlePaste(this, sign.getMaxTextLineWidth(),
                        EditorSelection.of(signField::getCursorPos, signField::getSelectionPos, signField::setSelectionRange),
                        messages, line, row -> line = row, this::setMessage))) {
            cir.setReturnValue(true);
        }
    }
}
