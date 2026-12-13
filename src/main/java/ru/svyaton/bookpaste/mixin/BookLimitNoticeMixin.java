package ru.svyaton.bookpaste.mixin;

//? if >=26.1 {
/*import net.minecraft.core.component.DataComponents;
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
        if (stack.getItem() != Items.WRITABLE_BOOK || !stack.has(DataComponents.WRITABLE_BOOK_CONTENT)
                || stack.has(DataComponents.WRITTEN_BOOK_CONTENT)) return;
        ServerPlayer player = (ServerPlayer) (Object) this;
        if (player.containerMenu != player.inventoryMenu || player.getItemInHand(hand) != stack) return;
        if (player.connection instanceof BookLimitNotice.Editor editor) editor.bookpaste$onBookOpened();
    }
}*/
//?}
//? if <26.1 {
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.svyaton.bookpaste.BookLimitNotice;

@Mixin(ServerPlayerEntity.class)
abstract class BookLimitNoticeMixin {
    //? if <1.16.5 {
    /*@Inject(method = "openEditBookScreen", at = @At("TAIL"), require = 1, allow = 1)*/
    //?} else {
    @Inject(method = "useBook", at = @At("TAIL"), require = 1, allow = 1)
    //?}
    private void bookpaste$onEditorOpen(ItemStack stack, Hand hand, CallbackInfo ci) {
        if (stack.getItem() != Items.WRITABLE_BOOK) return;
        //? if >=1.20.5 {
        if (!stack.contains(net.minecraft.component.DataComponentTypes.WRITABLE_BOOK_CONTENT)
                || stack.contains(net.minecraft.component.DataComponentTypes.WRITTEN_BOOK_CONTENT)) return;
        //?}
        ServerPlayerEntity player = (ServerPlayerEntity) (Object) this;
        if (player.currentScreenHandler != player.playerScreenHandler || player.getStackInHand(hand) != stack) return;
        if (player.networkHandler instanceof BookLimitNotice.Editor) {
            ((BookLimitNotice.Editor) player.networkHandler).bookpaste$onBookOpened();
        }
    }
}
//?}

@Mixin(net.minecraft.server.MinecraftServer.class)
abstract class BookLimitNoticeServerMixin implements BookLimitNotice.Host {
    @org.spongepowered.asm.mixin.Unique private BookLimitNotice.History bookpaste$history;

    @Override
    public BookLimitNotice.History bookpaste$openingHistory() {
        net.minecraft.server.MinecraftServer server = (net.minecraft.server.MinecraftServer) (Object) this;
        //? if >=26.1 {
        /*if (!server.isSameThread()) return null;*/
        //?} else {
        if (!server.isOnThread()) return null;
        //?}
        if (this.bookpaste$history == null) this.bookpaste$history = new BookLimitNotice.History();
        return this.bookpaste$history;
    }

    //? if >=26.1 {
    /*@Inject(method = "stopServer", at = @At("RETURN"), require = 1)*/
    //?} else {
    @Inject(method = "shutdown", at = @At("RETURN"), require = 1)
    //?}
    private void bookpaste$forgetOpenings(CallbackInfo ci) {
        this.bookpaste$history = null;
    }
}
