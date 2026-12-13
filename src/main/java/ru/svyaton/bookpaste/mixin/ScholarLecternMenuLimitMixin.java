package ru.svyaton.bookpaste.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
//? if >=26.1 {
/*import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;*/
//?} else {
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import ru.svyaton.bookpaste.BookPaste;
import ru.svyaton.bookpaste.ServerBookCapabilities;
import ru.svyaton.bookpaste.ServerBookSettings;

@Pseudo
@Mixin(targets = "io.github.mortuusars.scholar.menu.LecternSpreadBookEditMenu", remap = false)
abstract class ScholarLecternMenuLimitMixin implements ServerBookCapabilities.LecternMenu {
    @Unique
    private static int bookpaste$menuLimit(Object player) {
        int pages = ServerBookSettings.pageLimit();
        if (pages <= 100) return pages;
        //? if >=26.1 {
        /*return ServerBookCapabilities.hasLecternCodec() && player instanceof ServerPlayer
                && BookPaste.canReceive((ServerPlayer) player) ? pages : 100;*/
        //?} else {
        return ServerBookCapabilities.hasLecternCodec() && player instanceof ServerPlayerEntity
                && BookPaste.canReceive((ServerPlayerEntity) player) ? pages : 100;
        //?}
    }

    @ModifyExpressionValue(method = {"clickMenuButton", "method_7604", "onButtonClick"}, at = @At(value = "INVOKE",
            target = "Lio/github/mortuusars/scholar/menu/LecternSpreadBookEditMenu;getSpreadCount()I", ordinal = 0, remap = false),
            require = 0, remap = false)
    //? if >=26.1 {
    /*private int bookpaste$spreadLimit(int original, Player player, int button) {*/
    //?} else {
    private int bookpaste$spreadLimit(int original, PlayerEntity player, int button) {
    //?}
        int pages = bookpaste$menuLimit(player);
        return pages / 2 + pages % 2;
    }

    @ModifyConstant(method = {"clickMenuButton", "method_7604", "onButtonClick"}, constant = @Constant(intValue = 100, ordinal = 0),
            require = 0, remap = false)
    //? if >=26.1 {
    /*private int bookpaste$lecternPageLimit(int original, Player player, int button) {*/
    //?} else {
    private int bookpaste$lecternPageLimit(int original, PlayerEntity player, int button) {
    //?}
        return bookpaste$menuLimit(player);
    }
}
