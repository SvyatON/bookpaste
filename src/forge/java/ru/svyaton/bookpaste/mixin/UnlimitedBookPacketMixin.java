package ru.svyaton.bookpaste.mixin;

import io.netty.handler.codec.DecoderException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ServerboundEditBookPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import ru.svyaton.bookpaste.ServerBookSettings;

@Mixin(ServerboundEditBookPacket.class)
abstract class UnlimitedBookPacketMixin {
    @ModifyConstant(method = "<init>(Lnet/minecraft/network/FriendlyByteBuf;)V",
            constant = @Constant(intValue = 200), require = 1, allow = 1)
    private static int bookpaste$packetPageLimit(int original, FriendlyByteBuf buffer) {
        int position = buffer.readerIndex();
        int count = buffer.readVarInt();
        buffer.readerIndex(position);
        int limit = Math.max(100, ServerBookSettings.pageLimit());
        if (count < 0 || count > limit || count > buffer.readableBytes()) {
            throw new DecoderException("Invalid book page count: " + count);
        }
        return limit;
    }
}
