package ru.svyaton.bookpaste;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.Connection;

final class BookPasteNetworkingClient {
    private static ClientPacketListener connection;

    private BookPasteNetworkingClient() {}

    static void receive(Connection source, BookPaste.Limits message) {
        ClientPacketListener current = Minecraft.getInstance().getConnection();
        if (current != null && current.getConnection() == source) {
            ServerBookCapabilities.accept(current, message.protocol(), message.maxPages());
        }
    }

    static void tick(Minecraft client) {
        ClientPacketListener current = client.getConnection();
        if (current == connection) return;
        connection = current;
        ServerBookCapabilities.reset();
        if (current != null && BookPaste.CHANNEL.isRemotePresent(current.getConnection())) {
            BookPaste.CHANNEL.sendToServer(new BookPaste.Query());
        }
    }
}
