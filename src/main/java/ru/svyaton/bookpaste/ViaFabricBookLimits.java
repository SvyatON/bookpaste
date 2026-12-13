package ru.svyaton.bookpaste;

import io.netty.channel.Channel;
import java.lang.reflect.Method;
import ru.svyaton.bookpaste.mixin.ViaFabricChannelAccessor;

final class ViaFabricBookLimits {
    private static final int LAST_LEGACY_PROTOCOL = 404;
    private static final ViaFabricBookLimits API = resolve();

    private final Method manager;
    private final Method connectionManager;
    private final Method connections;
    private final Method channel;
    private final Method clientSide;
    private final Method active;
    private final Method protocolInfo;
    private final Method serverVersion;
    private final Method registered;

    private ViaFabricBookLimits() throws ReflectiveOperationException {
        manager = Class.forName("com.viaversion.viaversion.api.Via").getMethod("getManager");
        connectionManager = manager.getReturnType().getMethod("getConnectionManager");
        connections = connectionManager.getReturnType().getMethod("getConnections");
        Class<?> user = Class.forName("com.viaversion.viaversion.api.connection.UserConnection");
        channel = user.getMethod("getChannel");
        clientSide = user.getMethod("isClientSide");
        active = user.getMethod("isActive");
        protocolInfo = user.getMethod("getProtocolInfo");
        serverVersion = protocolInfo.getReturnType().getMethod("getServerProtocolVersion");
        registered = Class.forName("com.viaversion.viaversion.api.protocol.version.ProtocolVersion")
                .getMethod("isRegistered", int.class);
    }

    private static ViaFabricBookLimits resolve() {
        try {
            return new ViaFabricBookLimits();
        } catch (ReflectiveOperationException | LinkageError | RuntimeException unavailable) {
            return null;
        }
    }

    static boolean legacyTarget() {
        return legacyProtocol() != 0;
    }

    static String activeVersionName() {
        return versionName(legacyProtocol());
    }

    static String activeVersionName(Object user) {
        if (user == null || API == null) return null;
        try {
            Channel current = (Channel) API.channel.invoke(user);
            return current != null && current.isActive() && API.activeClient(user)
                    ? versionName(API.legacyProtocol(user)) : null;
        } catch (ReflectiveOperationException | LinkageError | RuntimeException unavailable) {
            return null;
        }
    }

    private static String versionName(int id) {
        if (id == 0) return null;
        try {
            Class<?> type = API.registered.getDeclaringClass();
            Object version = type.getMethod("getProtocol", int.class).invoke(null, id);
            return (String) type.getMethod("getName").invoke(version);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException unavailable) {
            return null;
        }
    }

    private static int legacyProtocol() {
        if (API == null) return 0;
        //? if >=26.1 {
        /*net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
        if (client == null || client.hasSingleplayerServer()) return 0;
        net.minecraft.client.multiplayer.ClientPacketListener play = client.getConnection();*/
        //?} else {
        net.minecraft.client.MinecraftClient client = net.minecraft.client.MinecraftClient.getInstance();
        if (client == null || client.isInSingleplayer()) return 0;
        net.minecraft.client.network.ClientPlayNetworkHandler play = client.getNetworkHandler();
        //?}
        Object connection = play == null ? null : play.getConnection();
        if (!(connection instanceof ViaFabricChannelAccessor)) return 0;
        Channel current = ((ViaFabricChannelAccessor) connection).bookpaste$currentChannel();
        if (current == null || !current.isActive()) return 0;
        try {
            return API.matches(current);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException unavailable) {
            return 0;
        }
    }

    private int matches(Channel current) throws ReflectiveOperationException {
        Object registry = connectionManager.invoke(manager.invoke(null));
        for (Object user : (Iterable<?>) connections.invoke(registry)) {
            if (channel.invoke(user) == current && activeClient(user)) return legacyProtocol(user);
        }
        return 0;
    }

    private boolean activeClient(Object user) throws ReflectiveOperationException {
        return Boolean.TRUE.equals(clientSide.invoke(user)) && Boolean.TRUE.equals(active.invoke(user));
    }

    private int legacyProtocol(Object user) throws ReflectiveOperationException {
        int id = (Integer) serverVersion.invoke(protocolInfo.invoke(user));
        return id > 0 && id <= LAST_LEGACY_PROTOCOL && Boolean.TRUE.equals(registered.invoke(null, id)) ? id : 0;
    }
}
