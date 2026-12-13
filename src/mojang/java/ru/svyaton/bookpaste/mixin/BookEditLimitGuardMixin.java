package ru.svyaton.bookpaste.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.svyaton.bookpaste.BookPagePolicy;
import ru.svyaton.bookpaste.BookPasteBookLimits;
import ru.svyaton.bookpaste.BookPasteMessages;

@Mixin(BookEditScreen.class)
abstract class BookEditLimitGuardMixin {
    @Shadow @Final private List<String> pages;

    @Inject(method = "saveChanges", at = @At("HEAD"), cancellable = true)
    private void bookpaste$guardLocalSave(CallbackInfo ci) {
        if (!BookPagePolicy.fits(this.pages, BookPasteBookLimits.pageLimit())) ci.cancel();
    }

    @WrapWithCondition(method = "*", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Minecraft;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V"), require = 1)
    private boolean bookpaste$allowBookClose(Minecraft client, Screen next) {
        return next != null || BookPasteMessages.checkBookPageLimit(BookPagePolicy.effectiveCount(this.pages));
    }
}
