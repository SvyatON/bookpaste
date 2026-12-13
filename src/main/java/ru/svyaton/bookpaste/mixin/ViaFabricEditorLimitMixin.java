package ru.svyaton.bookpaste.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.List;
//? if >=26.1 {
/*import net.minecraft.client.gui.screens.inventory.BookEditScreen;*/
//?} else {
import net.minecraft.client.gui.screen.ingame.BookEditScreen;
//?}
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import ru.svyaton.bookpaste.BookPasteBookLimits;

@Mixin(BookEditScreen.class)
abstract class ViaFabricEditorLimitMixin {
    @Shadow @Final private List<String> pages;

    //? if >=1.21.6 {
    @ModifyExpressionValue(method = "init", at = @At(value = "CONSTANT", args = "intValue=1024", ordinal = 0), require = 0)
    //?} else {
    /*@ModifyExpressionValue(method = "method_27596(Ljava/lang/String;)Z", at = @At(value = "CONSTANT", args = "intValue=1024", ordinal = 0), require = 0)*/
    //?}
    private int bookpaste$translatedPageLength(int original) {
        int limit = BookPasteBookLimits.pageLengthLimit();
        if (limit >= original) return original;
        return BookPasteBookLimits.firstLongPage(this.pages, limit) == 0 ? limit : original;
    }
}
