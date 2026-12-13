package ru.svyaton.bookpaste.mixin;

import net.minecraft.client.gui.screens.inventory.BookEditScreen;

import org.spongepowered.asm.mixin.Mixin;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.injection.At;
import ru.svyaton.bookpaste.BookPasteBookLimits;

@Mixin(BookEditScreen.class)
abstract class UnlimitedBookEditScreenMixin {
    @ModifyExpressionValue(method = "appendPageToBook", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/BookEditScreen;getNumPages()I"),
            require = 1, allow = 1)
    private int bookpaste$editorPageCount(int count) {
        return count < BookPasteBookLimits.pageLimit() ? Math.min(count, 99) : Integer.MAX_VALUE;
    }
}
