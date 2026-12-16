package ru.svyaton.bookpaste.mixin;

//? if >=26.1 {
/*import org.spongepowered.asm.mixin.Mixin;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import ru.svyaton.bookpaste.BookPasteBookLimits;

@Mixin(BookEditScreen.class)
abstract class UnlimitedBookEditScreenMixin {
    //? if >=26.4 {
    @org.spongepowered.asm.mixin.Shadow @org.spongepowered.asm.mixin.Final private java.util.List<String> pages;

    @ModifyExpressionValue(method = "updateButtonVisibility", at = @At(value = "CONSTANT", args = "intValue=99"), require = 1, allow = 1)
    private int bookpaste$lastEditablePage(int original) {
        int last = BookPasteBookLimits.pageLimit() - 1;
        if (original != BookPasteBookLimits.MAX_PAGE_COUNT - 1) last = Math.min(original, last);
        return Math.max(last, this.pages.size() - 1);
    }
    //?}

    @ModifyExpressionValue(method = "appendPageToBook", at = @At(value = "CONSTANT", args = "intValue=100"), require = 1, allow = 1)
    private int bookpaste$editorPageLimit(int original) {
        int configured = BookPasteBookLimits.pageLimit();
        return original == BookPasteBookLimits.MAX_PAGE_COUNT ? configured : Math.min(original, configured);
    }
}*/
//?}
//? if <26.1 {
import org.spongepowered.asm.mixin.Mixin;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.client.gui.screen.ingame.BookEditScreen;
import ru.svyaton.bookpaste.BookPasteBookLimits;

@Mixin(BookEditScreen.class)
abstract class UnlimitedBookEditScreenMixin {
    @ModifyExpressionValue(method = "appendNewPage", at = @At(value = "CONSTANT", args = "intValue=100"), require = 1, allow = 1)
    private int bookpaste$editorPageLimit(int original) {
        int configured = BookPasteBookLimits.pageLimit();
        return original == BookPasteBookLimits.MAX_PAGE_COUNT ? configured : Math.min(original, configured);
    }
}
//?}
