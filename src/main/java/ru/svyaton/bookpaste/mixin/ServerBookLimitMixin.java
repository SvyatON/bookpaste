package ru.svyaton.bookpaste.mixin;

//? if >=26.1 {
/*import net.minecraft.network.protocol.game.ServerboundEditBookPacket;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Unique;
import ru.svyaton.bookpaste.BookLimitNotice;
import ru.svyaton.bookpaste.BookPaste;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.svyaton.bookpaste.ServerBookSettings;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class ServerBookLimitMixin implements BookLimitNotice.Editor {
    @Shadow
    public ServerPlayer player;

    @Override
    public void bookpaste$onBookOpened() {
        if (BookPaste.canReceive(this.player)) return;
        int limit = ServerBookSettings.pageLimit();
        net.minecraft.server.MinecraftServer server = this.player.level().getServer();
        if (!BookLimitNotice.shouldWarnOnOpen(server, this.player.getUUID(), limit)) return;
        this.player.sendSystemMessage(Component.literal(
                BookLimitNotice.opening(this.player.clientInformation().language(), limit)));
    }

    @Unique private int bookpaste$warnedLimit;

    @Inject(method = "handleEditBook", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/network/protocol/game/ServerboundEditBookPacket;title()Ljava/util/Optional;"),
            cancellable = true, require = 1, allow = 1)
    private void bookpaste$enforceLimit(ServerboundEditBookPacket packet, CallbackInfo ci) {
        int limit = ServerBookSettings.pageLimit();
        if (packet.pages().size() > limit && packet.pages().size() <= 100) {
            ServerGamePacketListenerImpl listener = (ServerGamePacketListenerImpl) (Object) this;
            PacketUtils.ensureRunningOnSameThread(packet, listener, this.player.level());
            ci.cancel();
            if (!listener.isAcceptingMessages() || this.player.connection != listener || this.player.isRemoved()) return;
            int slot = packet.slot();
            Inventory inventory = this.player.getInventory();
            if (!inventory.getItem(slot).has(DataComponents.WRITABLE_BOOK_CONTENT)) return;

            listener.send(inventory.createInventoryUpdatePacket(slot));
            if (limit != this.bookpaste$warnedLimit && !BookPaste.canReceive(this.player)) {
                this.bookpaste$warnedLimit = limit;
                this.player.sendSystemMessage(Component.literal(
                        BookLimitNotice.message(this.player.clientInformation().language(), limit)));
            }
            return;
        }
        if (packet.pages().size() > limit
                || packet.pages().size() > 100 && !ru.svyaton.bookpaste.BookPaste.canReceive(this.player)) {
            ci.cancel();
        }
    }
}*/
//?}
//? if <26.1 {
import net.minecraft.network.packet.c2s.play.BookUpdateC2SPacket;
//? if <1.20.2 {
/*import net.minecraft.network.packet.c2s.play.ClientSettingsC2SPacket;*/
//?}
//? if <1.19 {
/*import net.minecraft.text.LiteralText;*/
//?} else {
import net.minecraft.text.Text;
//?}
import org.spongepowered.asm.mixin.Unique;
import ru.svyaton.bookpaste.BookLimitNotice;
import ru.svyaton.bookpaste.BookPaste;
//? if >=1.17.1 {
import net.minecraft.network.NetworkThreadUtils;
import net.minecraft.entity.player.PlayerInventory;
import ru.svyaton.bookpaste.BookPageCount;
//?}
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
//? if >=1.17.1 && <1.21.5 {
/*import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;*/
//?}
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.svyaton.bookpaste.ServerBookSettings;

@Mixin(ServerPlayNetworkHandler.class)
abstract class ServerBookLimitMixin implements BookLimitNotice.Editor {
    //? if >=1.17.1 && <1.21 {
    /*@ModifyConstant(method = "onBookUpdate", constant = @Constant(longValue = 100L), require = 1, allow = 1)
    private long bookpaste$filterPageLimit(long original) {
        return ServerBookSettings.pageLimit();
    }*/
    //?}
    //? if >=1.21 && <1.21.5 {
    /*@ModifyConstant(method = "onBookUpdate", constant = @Constant(longValue = 100L), require = 0, allow = 1)
    private long bookpaste$filterPageLimit(long original) {
        return ServerBookSettings.pageLimit();
    }*/
    //?}

    @Shadow
    public ServerPlayerEntity player;

    @Override
    public void bookpaste$onBookOpened() {
        if (BookPaste.canReceive(this.player)) return;
        int limit = ServerBookSettings.pageLimit();
        //? if >=1.21.9 {
        net.minecraft.server.MinecraftServer server = this.player.getEntityWorld().getServer();
        //?} else if >=1.21.6 {
        /*net.minecraft.server.MinecraftServer server = this.player.getWorld().getServer();*/
        //?} else {
        /*net.minecraft.server.MinecraftServer server = this.player.server;*/
        //?}
        if (!BookLimitNotice.shouldWarnOnOpen(server, this.player.getUuid(), limit)) return;
        //? if >=1.20.2 {
        String language = this.player.getClientOptions().language();
        //?} else {
        /*String language = this.bookpaste$language;*/
        //?}
        //? if >=1.19 {
        this.player.sendMessage(Text.literal(BookLimitNotice.opening(language, limit)), false);
        //?} else {
        /*this.player.sendMessage(new LiteralText(BookLimitNotice.opening(language, limit)), false);*/
        //?}
    }

    //? if >=1.17.1 {
    @Inject(method = "onBookUpdate", at = @At(value = "INVOKE",
            target = "Ljava/util/Optional;ifPresent(Ljava/util/function/Consumer;)V", remap = false),
            cancellable = true, require = 1, allow = 1)
    //?} else {
    /*@Inject(method = "onBookUpdate", at = @At("HEAD"), cancellable = true)*/
    //?}
    private void bookpaste$enforceLimit(BookUpdateC2SPacket packet, CallbackInfo ci) {
        int limit = ServerBookSettings.pageLimit();
        //? if >=1.17.1 {
        int count = BookPageCount.count(packet);
        if (count > limit && count <= 100) {
            ServerPlayNetworkHandler listener = (ServerPlayNetworkHandler) (Object) this;
            //? if >=1.21.9 {
            NetworkThreadUtils.forceMainThread(packet, listener, this.player.getEntityWorld());
            //?} else if >=1.21.6 {
            /*NetworkThreadUtils.forceMainThread(packet, listener, this.player.getWorld());*/
            //?} else {
            /*NetworkThreadUtils.forceMainThread(packet, listener, this.player.server);*/
            //?}
            ci.cancel();
            //? if >=1.20.5 {
            this.bookpaste$rejectDraft(listener, packet.slot(), limit);
            //?} else {
            /*this.bookpaste$rejectDraft(listener, packet.getSlot(), limit);*/
            //?}
            return;
        }
        if (count > limit || count > 100 && !BookPaste.canReceive(this.player)) ci.cancel();
        //?} else {
        /*if (ru.svyaton.bookpaste.BookPageCount.count(packet) > limit
                || ru.svyaton.bookpaste.BookPageCount.count(packet) > 100 && !ru.svyaton.bookpaste.BookPaste.canReceive(this.player)) {
            ci.cancel();
            if (limit < 100) this.player.server.execute(() -> this.bookpaste$notifyRejected(limit));
        }*/
        //?}
    }

    //? if <1.20.2 {
    /*@Unique private String bookpaste$language;*/
    //?}
    @Unique private int bookpaste$warnedLimit;

    //? if <1.20.2 {
    /*@Inject(method = "onClientSettings", at = @At("RETURN"))
    private void bookpaste$rememberLanguage(ClientSettingsC2SPacket settings, CallbackInfo ci) {
        //? if <1.17 {
        this.bookpaste$language = settings instanceof ClientSettingsLanguageAccessor
                ? ((ClientSettingsLanguageAccessor) settings).bookpaste$getLanguage() : null;
        //?} else if <1.18 {
        this.bookpaste$language = settings.getLanguage();
        //?} else {
        this.bookpaste$language = settings.language();
        //?}
    }*/
    //?}

    //? if >=1.17.1 {
    @Unique
    private void bookpaste$rejectDraft(ServerPlayNetworkHandler listener, int slot, int limit) {
        if (this.player.networkHandler != listener || this.player.isRemoved() || this.player.isDisconnected()) return;
        //? if >=1.19.4 {
        if (!listener.isConnectionOpen()) return;
        //?} else {
        /*if (!listener.connection.isOpen()) return;*/
        //?}

        PlayerInventory inventory = this.player.getInventory();
        //? if >=1.21.5 {
        if (!inventory.getStack(slot).contains(net.minecraft.component.DataComponentTypes.WRITABLE_BOOK_CONTENT)) return;
        listener.sendPacket(inventory.createSlotSetPacket(slot));
        //?} else {
        /*if (!inventory.getStack(slot).isOf(net.minecraft.item.Items.WRITABLE_BOOK)) return;
        if (this.player.currentScreenHandler == this.player.playerScreenHandler) this.player.playerScreenHandler.syncState();*/
        //?}
        if (limit == this.bookpaste$warnedLimit || BookPaste.canReceive(this.player)) return;
        this.bookpaste$warnedLimit = limit;
        //? if >=1.20.2 {
        String language = this.player.getClientOptions().language();
        //?} else {
        /*String language = this.bookpaste$language;*/
        //?}
        //? if >=1.19 {
        this.player.sendMessage(Text.literal(BookLimitNotice.message(language, limit)), false);
        //?} else {
        /*this.player.sendMessage(new LiteralText(BookLimitNotice.message(language, limit)), false);*/
        //?}
    }
    //?} else {
    /*@Unique
    private void bookpaste$notifyRejected(int limit) {
        if (limit == this.bookpaste$warnedLimit || BookPaste.canReceive(this.player)) return;
        this.bookpaste$warnedLimit = limit;
        this.player.sendMessage(new LiteralText(BookLimitNotice.message(this.bookpaste$language, limit)), false);
    }*/
    //?}
}
//?}
