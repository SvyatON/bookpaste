package ru.svyaton.bookpaste.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.game.ServerboundEditBookPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.svyaton.bookpaste.BookLimitNotice;
import ru.svyaton.bookpaste.BookPageCount;
import ru.svyaton.bookpaste.BookPaste;
import ru.svyaton.bookpaste.ServerBookSettings;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class ServerBookLimitMixin implements BookLimitNotice.Editor {

    @Shadow
    public ServerPlayer player;

    @ModifyArg(method = "handleEditBook", at = @At(value = "INVOKE",
            target = "Ljava/util/stream/Stream;limit(J)Ljava/util/stream/Stream;", remap = false),
            index = 0, require = 1, allow = 1)
    private long bookpaste$filterPageLimit(long original) {
        return ServerBookSettings.pageLimit();
    }

    @Override
    public void bookpaste$onBookOpened() {
        if (BookPaste.canReceive(this.player)) return;
        int limit = ServerBookSettings.pageLimit();
        net.minecraft.server.MinecraftServer server = this.player.serverLevel().getServer();
        if (!BookLimitNotice.shouldWarnOnOpen(server, this.player.getUUID(), limit)) return;
        String language = this.bookpaste$language != null ? this.bookpaste$language : BookPageCount.language(this.player);
        this.player.sendSystemMessage(Component.literal(BookLimitNotice.opening(language, limit)));
    }

    @Unique private int bookpaste$warnedLimit;
    @Unique private String bookpaste$language;

    @Inject(method = "handleClientInformation", at = @At("RETURN"))
    private void bookpaste$rememberLanguage(CallbackInfo ci) {
        this.bookpaste$language = BookPageCount.language(this.player);
    }

    @Inject(method = "handleEditBook", at = @At(value = "INVOKE",
            target = "Ljava/util/Optional;ifPresent(Ljava/util/function/Consumer;)V", remap = false),
            cancellable = true, require = 1, allow = 1)
    private void bookpaste$enforceLimit(ServerboundEditBookPacket packet, CallbackInfo ci) {
        int limit = ServerBookSettings.pageLimit();
        int count = BookPageCount.count(packet);
        if (count > limit && count <= 100) {
            ServerGamePacketListenerImpl listener = (ServerGamePacketListenerImpl) (Object) this;
            PacketUtils.ensureRunningOnSameThread(packet, listener, this.player.serverLevel());
            ci.cancel();
            if (!listener.isAcceptingMessages() || this.player.connection != listener || this.player.isRemoved()) return;
            int slot = BookPageCount.slot(packet);
            if (!this.player.getInventory().getItem(slot).is(net.minecraft.world.item.Items.WRITABLE_BOOK)) return;

            if (this.player.containerMenu == this.player.inventoryMenu) this.player.inventoryMenu.sendAllDataToRemote();
            if (limit != this.bookpaste$warnedLimit && !BookPaste.canReceive(this.player)) {
                this.bookpaste$warnedLimit = limit;
                String language = this.bookpaste$language != null ? this.bookpaste$language : BookPageCount.language(this.player);
                this.player.sendSystemMessage(Component.literal(BookLimitNotice.message(language, limit)));
            }
            return;
        }
        if (count > limit || count > 100 && !BookPaste.canReceive(this.player)) ci.cancel();
    }
}
