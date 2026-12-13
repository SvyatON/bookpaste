package ru.svyaton.bookpaste;

import java.nio.file.Path;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod("bookpaste")
public final class BookPaste {
    public BookPaste(IEventBus bus) {
        ServerBookSettings.load();
        bus.addListener(BookPaste::registerPayloads);
    }

    static Path configDirectory() {
        return FMLPaths.CONFIGDIR.get();
    }

    static boolean isDedicatedServer() {
        return !FMLEnvironment.dist.isClient();
    }

    static boolean supportsLectern(Object connection) {
        return ServerBookCapabilities.supportsLectern(connection);
    }

    static boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1").optional();
        registrar.playToClient(BookLimitPayload.TYPE, BookLimitPayload.CODEC, (payload, context) ->
                BookPasteNetworkingClient.receive(payload, context));
        registrar.playToServer(BookLimitQuery.TYPE, BookLimitQuery.CODEC, (payload, context) -> {
            if (payload.protocol() == BookLimitPayload.PROTOCOL && context.player() instanceof ServerPlayer player) advertise(player);
        });
    }

    public static void refreshLimits(net.minecraft.server.MinecraftServer server) {
        if (server == null) return;
        int limit = ServerBookSettings.pageLimit();
        server.execute(() -> {
            BookLimitNotice.limitApplied(server, limit);
            server.getPlayerList().getPlayers().forEach(BookPaste::advertise);
        });
    }

    public static boolean canReceive(ServerPlayer player) {
        return player.connection.hasChannel(BookLimitPayload.TYPE);
    }

    private static void advertise(ServerPlayer player) {
        if (!canReceive(player)) return;
        int pages = ServerBookSettings.pageLimit();
        PacketDistributor.sendToPlayer(player, new BookLimitPayload(BookLimitPayload.PROTOCOL, pages));
        if (pages > 100 && ServerBookCapabilities.hasLecternCodec()) {
            PacketDistributor.sendToPlayer(player, new BookLimitPayload(ServerBookCapabilities.SCHOLAR_LECTERN, pages));
        }
    }
}
