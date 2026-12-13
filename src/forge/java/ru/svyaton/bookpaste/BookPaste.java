package ru.svyaton.bookpaste;

import java.nio.file.Path;
import net.minecraft.network.Connection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

@Mod("bookpaste")
public final class BookPaste {
    private static final String VERSION = "1";
    static final int PROTOCOL = 1;
    static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation("bookpaste", "limits"), () -> VERSION,
            BookPaste::acceptsVersion, BookPaste::acceptsVersion);

    record Query() {}
    record Limits(int protocol, int maxPages) {}

    public BookPaste() {
        ServerBookSettings.load();
        CHANNEL.messageBuilder(Query.class, 0, NetworkDirection.PLAY_TO_SERVER)
                .encoder((message, buffer) -> {})
                .decoder(buffer -> new Query())
                .consumerMainThread((message, context) -> {
                    ServerPlayer player = context.get().getSender();
                    if (player != null) advertise(player);
                })
                .add();
        CHANNEL.messageBuilder(Limits.class, 1, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((message, buffer) -> {
                    buffer.writeVarInt(message.protocol());
                    buffer.writeVarInt(message.maxPages());
                })
                .decoder(buffer -> new Limits(buffer.readVarInt(), buffer.readVarInt()))
                .consumerMainThread((message, context) -> {
                    Connection connection = context.get().getNetworkManager();
                    DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                            BookPasteNetworkingClient.receive(connection, message));
                })
                .add();
    }

    private static boolean acceptsVersion(String version) {
        return VERSION.equals(version) || NetworkRegistry.ABSENT.version().equals(version)
                || NetworkRegistry.ACCEPTVANILLA.equals(version);
    }

    static Path configDirectory() {
        return FMLPaths.CONFIGDIR.get();
    }

    static boolean isDedicatedServer() {
        return !FMLEnvironment.dist.isClient();
    }

    static boolean supportsLectern(Object connection) {
        return LecternSupport.READY && ServerBookCapabilities.supportsLectern(connection);
    }

    private static final class LecternSupport {
        static final boolean READY = initialize();

        private static boolean initialize() {
            if (!isModLoaded("scholar")) return false;
            try {
                Class.forName("io.github.mortuusars.scholar.network.packet.serverbound.LecternEditBookC2SP",
                        true, BookPaste.class.getClassLoader());
                return ServerBookCapabilities.hasLecternCodec();
            } catch (ClassNotFoundException | LinkageError unavailable) {
                return false;
            }
        }
    }

    static boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    public static boolean canReceive(ServerPlayer player) {
        return player.connection != null && CHANNEL.isRemotePresent(player.connection.connection);
    }

    public static void refreshLimits(MinecraftServer server) {
        if (server == null) return;
        int limit = ServerBookSettings.pageLimit();
        server.execute(() -> {
            BookLimitNotice.limitApplied(server, limit);
            server.getPlayerList().getPlayers().forEach(BookPaste::advertise);
        });
    }

    private static void advertise(ServerPlayer player) {
        if (canReceive(player)) {
            int pages = ServerBookSettings.pageLimit();
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Limits(PROTOCOL, pages));
            if (pages > 100 && supportsLectern(null)) {
                CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                        new Limits(ServerBookCapabilities.SCHOLAR_LECTERN, pages));
            }
        }
    }
}
