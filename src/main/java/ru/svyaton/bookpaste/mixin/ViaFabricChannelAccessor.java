package ru.svyaton.bookpaste.mixin;

import io.netty.channel.Channel;
//? if >=26.1 {
/*import net.minecraft.network.Connection;*/
//?} else {
import net.minecraft.network.ClientConnection;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

//? if >=26.1 {
/*@Mixin(Connection.class)*/
//?} else {
@Mixin(ClientConnection.class)
//?}
public interface ViaFabricChannelAccessor {
    @Accessor("channel")
    Channel bookpaste$currentChannel();
}
