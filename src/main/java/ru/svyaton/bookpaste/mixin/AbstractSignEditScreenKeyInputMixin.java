package ru.svyaton.bookpaste.mixin;
//? if >=26.1 {
/*import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.client.input.KeyEvent;
*///?}
//? if >=26.1 && <26.4 {
/*import net.minecraft.client.gui.font.TextFieldHelper;*/
//?}
//? if >=1.21.9 {
//? if <26.1 {
import net.minecraft.client.gui.screen.ingame.AbstractSignEditScreen;
import net.minecraft.client.input.KeyInput;
//?}
//?}
//? if >=1.19.3 {
//? if <1.21.9 {
import net.minecraft.client.gui.screen.ingame.AbstractSignEditScreen;
//?}
//?}
//? if >=1.19.3 && <26.1 {
import net.minecraft.block.entity.SignBlockEntity;
//?}
//? if <1.19.3 {
/*import net.minecraft.client.gui.screen.ingame.SignEditScreen;*/
//?}
//? if <26.1 {
import net.minecraft.client.util.SelectionManager;
//?}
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

//? if >=26.4 {
/*@Mixin(AbstractSignEditScreen.class)
public abstract class AbstractSignEditScreenKeyInputMixin {
    @Shadow @Final
    protected SignBlockEntity sign;

    @Shadow @Final
    private String[] messages;

    @Inject(method = "keyPressed(Lnet/minecraft/client/input/KeyEvent;)Z", at = @At("HEAD"), cancellable = true)
    private void bookpaste$handlePaste(KeyEvent input, CallbackInfoReturnable<Boolean> cir) {
        if ((BookPasteInputUtil.isUndoShortcut(input) && PasteUndo.undo(this))
                || (BookPasteInputUtil.isPasteShortcut(input) && SignPasteCompat.handlePaste(
                        (AbstractSignEditScreen) (Object) this, sign.getMaxTextLineWidth(), messages))) {
            cir.setReturnValue(true);
        }
    }
}*/
//?}
//? if >=26.1 && <26.4 {
/*@Mixin(AbstractSignEditScreen.class)
public abstract class AbstractSignEditScreenKeyInputMixin {
    @Shadow @Final
    protected SignBlockEntity sign;

    @Shadow @Final
    private TextFieldHelper signField;

    @Inject(method = "keyPressed(Lnet/minecraft/client/input/KeyEvent;)Z", at = @At("HEAD"), cancellable = true)
    private void bookpaste$handlePaste(KeyEvent input, CallbackInfoReturnable<Boolean> cir) {
        if ((BookPasteInputUtil.isUndoShortcut(input) && PasteUndo.undo(this))
                || (BookPasteInputUtil.isPasteShortcut(input) && SignPasteCompat.handlePaste(this, sign.getMaxTextLineWidth(), EditorSelection.of(signField::getCursorPos, signField::getSelectionPos, signField::setSelectionRange)))) {
            cir.setReturnValue(true);
        }
    }
}*/
//?}
//? if >=1.21.9 {
//? if <26.1 {
@Mixin(AbstractSignEditScreen.class)
public abstract class AbstractSignEditScreenKeyInputMixin {
    @Shadow @Final
    protected SignBlockEntity blockEntity;

    @Shadow
    private SelectionManager selectionManager;

    @Inject(method = "keyPressed(Lnet/minecraft/client/input/KeyInput;)Z", at = @At("HEAD"), cancellable = true)
    private void bookpaste$handlePaste(KeyInput input, CallbackInfoReturnable<Boolean> cir) {
        if ((BookPasteInputUtil.isUndoShortcut(input) && PasteUndo.undo(this))
                || (BookPasteInputUtil.isPasteShortcut(input) && SignPasteCompat.handlePaste(this, blockEntity.getMaxTextWidth(), EditorSelection.of(selectionManager::getSelectionStart, selectionManager::getSelectionEnd, selectionManager::setSelection)))) {
            cir.setReturnValue(true);
        }
    }
}
//?}
//?}
//? if >=1.19.3 {
//? if <1.21.9 {
/*@Mixin(AbstractSignEditScreen.class)
public abstract class AbstractSignEditScreenKeyInputMixin {
    @Shadow @Final
    protected SignBlockEntity blockEntity;

    @Shadow
    private SelectionManager selectionManager;

    @Inject(method = "keyPressed(III)Z", at = @At("HEAD"), cancellable = true)
    private void bookpaste$handlePaste(int keyCode, int scancode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if ((PasteUndo.isShortcut(keyCode, modifiers) && PasteUndo.undo(this))
                || (BookPasteInputUtil.isPasteShortcut(keyCode, modifiers) && SignPasteCompat.handlePaste(this, blockEntity.getMaxTextWidth(), EditorSelection.of(selectionManager::getSelectionStart, selectionManager::getSelectionEnd, selectionManager::setSelection)))) {
            cir.setReturnValue(true);
        }
    }
}*/
//?}
//?}
//? if >=1.16.2 && <1.19.3 {
/*@Mixin(SignEditScreen.class)
public abstract class AbstractSignEditScreenKeyInputMixin {
    @Shadow
    private SelectionManager selectionManager;

    @Inject(method = "keyPressed(III)Z", at = @At("HEAD"), cancellable = true)
    private void bookpaste$handlePaste(int keyCode, int scancode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if ((PasteUndo.isShortcut(keyCode, modifiers) && PasteUndo.undo(this))
                || (BookPasteInputUtil.isPasteShortcut(keyCode, modifiers) && SignPasteCompat.handlePaste(this, 90, EditorSelection.of(selectionManager::getSelectionStart, selectionManager::getSelectionEnd, selectionManager::setSelection)))) {
            cir.setReturnValue(true);
        }
    }
}*/
//?}
//? if <1.16.2 {
/*@Mixin(SignEditScreen.class)
public abstract class AbstractSignEditScreenKeyInputMixin {
    @Shadow
    private SelectionManager selectionManager;

    @Inject(method = "keyPressed(III)Z", at = @At("HEAD"), cancellable = true)
    private void bookpaste$handlePaste(int keyCode, int scancode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if ((PasteUndo.isShortcut(keyCode, modifiers) && PasteUndo.undo(this))
                || (BookPasteInputUtil.isPasteShortcut(keyCode, modifiers) && SignPasteCompat.handlePaste(this, 90, EditorSelection.of(selectionManager::getSelectionStart, selectionManager::getSelectionEnd, selectionManager::method_27548)))) {
            cir.setReturnValue(true);
        }
    }
}*/
//?}
