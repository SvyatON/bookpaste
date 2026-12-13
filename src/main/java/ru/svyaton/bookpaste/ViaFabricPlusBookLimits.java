package ru.svyaton.bookpaste;

import java.lang.reflect.Method;
import net.fabricmc.loader.api.FabricLoader;

final class ViaFabricPlusBookLimits {
    private static final String API_CLASS = "com.viaversion.viafabricplus.api.ViaFabricPlusAPI";
    private static final String PROTOCOL_CLASS = "com.viaversion.viaversion.api.protocol.version.ProtocolVersion";
    private static final int LEGACY_PAGE_LIMIT = 50;
    private static final int LEGACY_PAGE_LENGTH = 256;

    private ViaFabricPlusBookLimits() {
    }

    static int cap(int configured) {
        return configured > LEGACY_PAGE_LIMIT && legacyTarget() ? LEGACY_PAGE_LIMIT : configured;
    }

    static int pageLengthLimit() {
        return legacyTarget() ? LEGACY_PAGE_LENGTH : BookPasteBookLimits.MAX_PAGE_LENGTH;
    }

    private static boolean legacyTarget() {
        FabricLoader loader = FabricLoader.getInstance();
        if (loader.isModLoaded("viafabricplus")) return Bridge.isLegacyProtocol();
        return loader.isModLoaded("viafabric") && ViaFabricBookLimits.legacyTarget();
    }

    static BookPageLimitInfo describe(Object connection) {
        int pages = BookPasteBookLimits.pageLimit();
        String version = null;
        if (pages <= LEGACY_PAGE_LIMIT && pageLengthLimit() == LEGACY_PAGE_LENGTH) {
            if (FabricLoader.getInstance().isModLoaded("viafabricplus")) {
                version = ViaFabricBookLimits.activeVersionName(Bridge.currentUser());
            } else {
                version = ViaFabricBookLimits.activeVersionName();
            }
        }
        return new BookPageLimitInfo(connection, pages, version, LEGACY_PAGE_LIMIT, LEGACY_PAGE_LENGTH);
    }

    private static final class Bridge {
        private static final Bridge API = resolve();
        private final Method getApi;
        private final Method getTarget;
        private final Method olderThanOrEqualTo;
        private final Object legacyVersion;

        private Bridge(Method getApi, Method getTarget, Method olderThanOrEqualTo, Object legacyVersion) {
            this.getApi = getApi;
            this.getTarget = getTarget;
            this.olderThanOrEqualTo = olderThanOrEqualTo;
            this.legacyVersion = legacyVersion;
        }

        private static Bridge resolve() {
            try {
                Class<?> facade = Class.forName("com.viaversion.viafabricplus.ViaFabricPlus");
                Class<?> api = Class.forName(API_CLASS);
                Class<?> protocol = Class.forName(PROTOCOL_CLASS);
                Method getTarget;
                try {
                    getTarget = api.getMethod("targetVersion");
                } catch (NoSuchMethodException absent) {
                    getTarget = api.getMethod("getTargetVersion");
                }
                return new Bridge(facade.getMethod("api"), getTarget,
                        protocol.getMethod("olderThanOrEqualTo", protocol),
                        protocol.getField("v1_13_2").get(null));
            } catch (ReflectiveOperationException | LinkageError unavailable) {
                return null;
            }
        }

        private static Object currentUser() {
            if (API == null) return null;
            try {
                Object api = API.getApi.invoke(null);
                if (api == null) return null;
                Class<?> type = API.getTarget.getDeclaringClass();
                try {
                    return type.getMethod("userConnection").invoke(api);
                } catch (NoSuchMethodException absent) {
                    return type.getMethod("getUserConnection").invoke(api);
                }
            } catch (ReflectiveOperationException | LinkageError | RuntimeException unavailable) {
                return null;
            }
        }

        private static boolean isLegacyProtocol() {
            if (API == null) return false;
            try {
                Object api = API.getApi.invoke(null);
                if (api == null) return false;
                Object target = API.getTarget.invoke(api);
                return target != null && Boolean.TRUE.equals(API.olderThanOrEqualTo.invoke(target, API.legacyVersion));
            } catch (ReflectiveOperationException | LinkageError unavailable) {
                return false;
            }
        }
    }
}
