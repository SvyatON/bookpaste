package ru.svyaton.bookpaste.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ru.svyaton.bookpaste.BookPasteBookLimits;

@Mixin(BookEditScreen.class)
abstract class UnlimitedBookEditScreenMixin {
    @ModifyExpressionValue(method = "appendPageToBook", at = @At(value = "CONSTANT", args = "intValue=100"),
            require = 1, allow = 1)
    private int bookpaste$editorPageLimit(int original) {
        int configured = BookPasteBookLimits.pageLimit();
        return original == BookPasteBookLimits.MAX_PAGE_COUNT ? configured : Math.min(original, configured);
    }
}
