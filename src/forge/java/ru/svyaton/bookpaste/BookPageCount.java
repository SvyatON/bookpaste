package ru.svyaton.bookpaste;

import net.minecraft.network.protocol.game.ServerboundEditBookPacket;
import net.minecraft.server.level.ServerPlayer;

public final class BookPageCount {
    private BookPageCount() {}

    public static int slot(ServerboundEditBookPacket packet) {
        return packet.getSlot();
    }

    public static String language(ServerPlayer player) {
        return player.getLanguage();
    }

    public static int count(ServerboundEditBookPacket packet) {
        return packet.getPages().size();
    }
}
