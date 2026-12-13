package ru.svyaton.bookpaste.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.svyaton.bookpaste.BookLimitNotice;

@Mixin(ServerPlayer.class)
abstract class BookLimitNoticeMixin {
    @Inject(method = "openItemGui", at = @At("TAIL"), require = 1, allow = 1)
    private void bookpaste$onEditorOpen(ItemStack stack, InteractionHand hand, CallbackInfo ci) {
        if (stack.getItem() != Items.WRITABLE_BOOK) return;
        ServerPlayer player = (ServerPlayer) (Object) this;
        if (player.containerMenu != player.inventoryMenu || player.getItemInHand(hand) != stack) return;
        if (player.connection instanceof BookLimitNotice.Editor editor) editor.bookpaste$onBookOpened();
    }
}

@Mixin(net.minecraft.server.MinecraftServer.class)
abstract class BookLimitNoticeServerMixin implements BookLimitNotice.Host {
    @org.spongepowered.asm.mixin.Unique private BookLimitNotice.History bookpaste$history;

    @Override
    public BookLimitNotice.History bookpaste$openingHistory() {
        net.minecraft.server.MinecraftServer server = (net.minecraft.server.MinecraftServer) (Object) this;
        if (!server.isSameThread()) return null;
        if (this.bookpaste$history == null) this.bookpaste$history = new BookLimitNotice.History();
        return this.bookpaste$history;
    }

    @Inject(method = "stopServer", at = @At("RETURN"), require = 1)
    private void bookpaste$forgetOpenings(CallbackInfo ci) {
        this.bookpaste$history = null;
    }
}
