package ru.svyaton.bookpaste.mixin;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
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

    @Inject(method = "updateButtonVisibility", at = @At("RETURN"), require = 0)
    private void bookpaste$updateInsertButton(CallbackInfo ci) {
        AbstractWidget button = (AbstractWidget) ScribblePageAccess.legacyInsertButton(this);
        if (button == null) return;
        BookPasteBookEditAccess editor = (BookPasteBookEditAccess) this;
        button.visible = !editor.bookpaste$isSigning() && editor.bookpaste$getPages().size() < BookPasteBookLimits.pageLimit();
    }

    @Dynamic("Scribble 1.x")
    @ModifyArg(method = {"onClose", "m_7379_"}, remap = false,
            at = @At(value = "INVOKE", remap = false, target = "Lnet/minecraft/client/gui/screens/ConfirmScreen;<init>(Lit/unimi/dsi/fastutil/booleans/BooleanConsumer;Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/Component;)V"),
            index = 0, require = 0)
    private BooleanConsumer bookpaste$confirmDiscard(BooleanConsumer action, net.minecraft.network.chat.Component title,
            net.minecraft.network.chat.Component description) {
        if (!title.equals(net.minecraft.network.chat.Component.translatable("text.scribble.quit_without_saving.title"))) return action;
        return ScribblePageAccess.onLegacyDiscard(this, action, () -> net.minecraft.client.Minecraft.getInstance().screen);
    }
}
