package ru.svyaton.bookpaste;

import net.minecraft.network.protocol.game.ServerboundEditBookPacket;
import net.minecraft.server.level.ServerPlayer;

public final class BookPageCount {
    private BookPageCount() {
    }

    public static int slot(ServerboundEditBookPacket packet) {
        return packet.slot();
    }

    public static String language(ServerPlayer player) {
        return player.clientInformation().language();
    }

    public static int count(ServerboundEditBookPacket packet) {
        return packet.pages().size();
    }
}
