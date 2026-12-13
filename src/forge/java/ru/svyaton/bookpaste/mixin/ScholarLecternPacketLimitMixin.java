package ru.svyaton.bookpaste.mixin;

import io.netty.handler.codec.DecoderException;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.svyaton.bookpaste.BookPaste;
import ru.svyaton.bookpaste.BookPasteBookLimits;
import ru.svyaton.bookpaste.ServerBookCapabilities;
import ru.svyaton.bookpaste.ServerBookSettings;

@Pseudo
@Mixin(targets = "io.github.mortuusars.scholar.network.packet.serverbound.LecternEditBookC2SP", remap = false)
abstract class ScholarLecternPacketLimitMixin {
    @Shadow @Final
    private List<String> pages;

    @Inject(method = "<clinit>", at = @At("TAIL"), require = 0)
    private static void bookpaste$registerLectern(CallbackInfo ci) {
        ServerBookCapabilities.registerLecternCodec();
    }

    @ModifyConstant(method = "fromBuffer", constant = @Constant(intValue = 200), require = 0)
    private static int bookpaste$decodePageLimit(int original, FriendlyByteBuf buffer) {
        int position = buffer.readerIndex();
        int count = buffer.readVarInt();
        buffer.readerIndex(position);
        int limit = ServerBookSettings.pageLimit();
        if (count < 0 || count > limit || count > buffer.readableBytes()) {
            throw new DecoderException("Invalid book page count: " + count);
        }
        return limit;
    }

    @ModifyConstant(method = "handle", constant = @Constant(longValue = 100L), require = 0)
    private long bookpaste$filterPageLimit(long original) {
        return ServerBookSettings.pageLimit();
    }

    @Inject(method = "handle", at = @At("HEAD"), cancellable = true, require = 0)
    private void bookpaste$enforceLimit(@Coerce Object direction, Player player, CallbackInfoReturnable<Boolean> cir) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        int count = this.pages.size();
        if (count > ServerBookSettings.pageLimit()
                || count > BookPasteBookLimits.MAX_PAGE_COUNT && !BookPaste.canReceive(serverPlayer)) {
            cir.setReturnValue(false);
        }
    }
}
