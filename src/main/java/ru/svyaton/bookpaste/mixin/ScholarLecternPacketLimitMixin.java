package ru.svyaton.bookpaste.mixin;

//? if >=26.1 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.svyaton.bookpaste.BookPacketPages;
import ru.svyaton.bookpaste.BookPaste;
import ru.svyaton.bookpaste.ServerBookCapabilities;
import ru.svyaton.bookpaste.ServerBookSettings;

@Pseudo
@Mixin(targets = "io.github.mortuusars.scholar.network.packet.serverbound.LecternEditBookC2SP", remap = false)
abstract class ScholarLecternPacketLimitMixin {
    @Shadow @Final private List<String> pages;

    @ModifyExpressionValue(method = "<clinit>", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/network/codec/ByteBufCodecs;list(I)Lnet/minecraft/network/codec/StreamCodec$CodecOperation;"),
            require = 0, allow = 1)
    private static StreamCodec.CodecOperation<ByteBuf, String, List<String>> bookpaste$lecternPages(
            StreamCodec.CodecOperation<ByteBuf, String, List<String>> original) {
        ServerBookCapabilities.registerLecternCodec();
        return BookPacketPages.codec();
    }

    @Inject(method = "handle", at = @At("HEAD"), cancellable = true)
    private void bookpaste$checkLecternLimit(@Coerce Object direction, @Coerce Object player, CallbackInfoReturnable<Boolean> cir) {
        int count = this.pages.size();
        if (count > ServerBookSettings.pageLimit()
                || count > 100 && (!(player instanceof ServerPlayer) || !BookPaste.canReceive((ServerPlayer) player))) {
            cir.setReturnValue(false);
        }
    }

    //? if >=26.4 {
    @Inject(method = "updateBookContents(Lnet/minecraft/server/level/ServerPlayer;Ljava/util/List;Lnet/minecraft/world/level/block/entity/LecternBlockEntity;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;set(Lnet/minecraft/core/component/DataComponentType;Ljava/lang/Object;)Ljava/lang/Object;", shift = At.Shift.AFTER),
            require = 0, allow = 1)
    private void bookpaste$markLecternChanged(ServerPlayer player, List<?> pages,
                                             net.minecraft.world.level.block.entity.LecternBlockEntity lectern,
                                             org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        if (lectern.getLevel() instanceof net.minecraft.server.level.ServerLevel level) {
            level.getServer().execute(() -> {
                if (!lectern.isRemoved() && lectern.getLevel() == level) {
                    level.blockEntityChanged(lectern.getBlockPos());
                }
            });
        }
    }
    //?}

    @ModifyArg(method = "handle", at = @At(value = "INVOKE",
            target = "Ljava/util/stream/Stream;limit(J)Ljava/util/stream/Stream;"), index = 0, require = 1, allow = 1)
    private long bookpaste$filterLecternLimit(long original) {
        return ServerBookSettings.pageLimit();
    }
}*/
//?}
//? if >=1.20.5 && <26.1 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.svyaton.bookpaste.BookPacketPages;
import ru.svyaton.bookpaste.BookPaste;
import ru.svyaton.bookpaste.ServerBookCapabilities;
import ru.svyaton.bookpaste.ServerBookSettings;

@Pseudo
@Mixin(targets = "io.github.mortuusars.scholar.network.packet.serverbound.LecternEditBookC2SP", remap = false)
abstract class ScholarLecternPacketLimitMixin {
    @Shadow @Final private List<String> pages;

    @ModifyExpressionValue(method = "<clinit>", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/network/codec/PacketCodecs;toList(I)Lnet/minecraft/network/codec/PacketCodec$ResultFunction;", remap = true),
            require = 0, allow = 1)
    private static PacketCodec.ResultFunction<ByteBuf, String, List<String>> bookpaste$lecternPages(
            PacketCodec.ResultFunction<ByteBuf, String, List<String>> original) {
        ServerBookCapabilities.registerLecternCodec();
        return BookPacketPages.codec();
    }

    @Inject(method = "handle", at = @At("HEAD"), cancellable = true)
    private void bookpaste$checkLecternLimit(@Coerce Object direction, @Coerce Object player, CallbackInfoReturnable<Boolean> cir) {
        int count = this.pages.size();
        if (count > ServerBookSettings.pageLimit()
                || count > 100 && (!(player instanceof ServerPlayerEntity) || !BookPaste.canReceive((ServerPlayerEntity) player))) {
            cir.setReturnValue(false);
        }
    }

    @ModifyArg(method = "handle", at = @At(value = "INVOKE",
            target = "Ljava/util/stream/Stream;limit(J)Ljava/util/stream/Stream;"), index = 0, require = 1, allow = 1)
    private long bookpaste$filterLecternLimit(long original) {
        return ServerBookSettings.pageLimit();
    }
}
//?}
