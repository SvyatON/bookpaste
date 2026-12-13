package ru.svyaton.bookpaste;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;

import net.fabricmc.loader.api.FabricLoader;

public final class BookPasteConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("bookpaste.json");
    private static final Path LEGACY_SERVER_PATH = FabricLoader.getInstance().getConfigDir().resolve("bookpaste-server.json");
    private static volatile BookPasteConfig config = new BookPasteConfig();
    private static boolean unreadableConfig;

    private BookPasteConfigManager() {
    }

    public static void load() {
        load(false);
    }

    public static void loadForServer() {
        load(true);
    }

    private static synchronized void load(boolean strict) {
        try {
            boolean exists = Files.exists(CONFIG_PATH);
            JsonObject document = exists ? read(CONFIG_PATH) : new JsonObject();
            boolean legacyToggle = document.has("unlimitedBookPages");
            boolean renameToggle = !document.has("customBookPages") && legacyToggle;
            if (renameToggle) document.add("customBookPages", document.get("unlimitedBookPages"));
            if (document.has("customBookPages") && (!document.get("customBookPages").isJsonPrimitive()
                    || !document.getAsJsonPrimitive("customBookPages").isBoolean())) {
                throw new IllegalArgumentException("customBookPages must be a boolean");
            }
            BookPasteConfig loaded = new BookPasteConfig();
            if (document.has("customBookPages")) {
                loaded.setCustomBookPages(document.get("customBookPages").getAsBoolean());
            }
            if (document.has("formatMode") && document.get("formatMode").isJsonPrimitive()) {
                String name = document.get("formatMode").getAsString();
                for (PasteFormatMode mode : PasteFormatMode.values()) {
                    if (mode.name().equals(name) || mode.id().equals(name)) loaded.setFormatMode(mode);
                }
            }
            boolean migrate = !document.has("maxPages") && Files.exists(LEGACY_SERVER_PATH);
            JsonObject limits = migrate ? read(LEGACY_SERVER_PATH) : document;
            if (limits.has("maxPages")) {
                if (!limits.get("maxPages").isJsonPrimitive()
                        || !limits.getAsJsonPrimitive("maxPages").isNumber()) {
                    throw new IllegalArgumentException("maxPages must be a non-negative integer");
                }
                loaded.setMaxPages(limits.get("maxPages").getAsBigDecimal().intValueExact());
            }
            boolean inferToggle = !document.has("customBookPages") && limits.has("maxPages");
            if (inferToggle || renameToggle && limits.has("maxPages") && net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType() == net.fabricmc.api.EnvType.SERVER) {
                loaded.setCustomBookPages(loaded.maxPages() != 100);
            }
            if (document.has("lastCustomMaxPages")) {
                try {
                    if (!document.get("lastCustomMaxPages").isJsonPrimitive()
                            || !document.getAsJsonPrimitive("lastCustomMaxPages").isNumber()) {
                        throw new IllegalArgumentException("lastCustomMaxPages must be a non-negative integer");
                    }
                    loaded.setLastCustomMaxPages(document.get("lastCustomMaxPages").getAsBigDecimal().intValueExact());
                } catch (RuntimeException exception) {
                    if (!strict) java.util.logging.Logger.getLogger("BookPaste").log(
                            java.util.logging.Level.WARNING, "Ignoring invalid lastCustomMaxPages", exception);
                }
            }
            config = loaded;
            unreadableConfig = false;
            if (!exists || migrate || legacyToggle || inferToggle) {
                try {
                    AtomicConfigFile.write(CONFIG_PATH, serialize(loaded));
                } catch (IOException | SecurityException writeFailure) {
                    if (strict) throw writeFailure;
                    java.util.logging.Logger.getLogger("BookPaste").log(java.util.logging.Level.WARNING,
                            "BookPaste settings loaded, but the file could not be updated", writeFailure);
                }
            }
        } catch (IOException | RuntimeException exception) {
            if (strict) {
                throw new IllegalStateException("Cannot load " + CONFIG_PATH, exception);
            }
            config = new BookPasteConfig();
            unreadableConfig = true;
            java.util.logging.Logger.getLogger("BookPaste").log(java.util.logging.Level.WARNING,
                    "Could not load BookPaste config; using defaults without replacing the file", exception);
        }
    }

    private static JsonObject read(Path path) throws IOException {
        try (Reader input = Files.newBufferedReader(path, StandardCharsets.UTF_8);
                JsonReader reader = new JsonReader(input)) {
            reader.setLenient(true);
            JsonObject document = GSON.fromJson(reader, JsonObject.class);
            if (document == null) {
                throw new IllegalArgumentException("Invalid BookPaste config");
            }
            if (reader.peek() != JsonToken.END_DOCUMENT) {
                throw new IllegalArgumentException("Unexpected content after BookPaste config");
            }
            return document;
        }
    }

    public static synchronized void save() {
        write(config);
    }

    public static boolean saveFormatMode(PasteFormatMode formatMode) {
        return saveSettings(formatMode, true, 0, 0);
    }

    public static synchronized boolean saveSettings(PasteFormatMode formatMode, boolean keepLocalLimit,
            int pages, int rememberedPages) {
        BookPasteConfig next = new BookPasteConfig();
        next.setFormatMode(formatMode);
        if (keepLocalLimit) {
            next.setCustomBookPages(config.customBookPages());
            next.setMaxPages(config.maxPages());
            next.setLastCustomMaxPages(config.lastCustomMaxPages());
        } else {
            next.setCustomBookPages(pages != 100);
            next.setMaxPages(pages);
            next.setLastCustomMaxPages(pages == 100 ? rememberedPages : pages);
        }
        if (!write(next)) return false;
        config = next;
        return true;
    }

    private static boolean write(BookPasteConfig next) {
        if (unreadableConfig) {
            java.util.logging.Logger.getLogger("BookPaste").warning(
                    "Not overwriting an unreadable BookPaste config. Correct the file and restart the game.");
            return false;
        }
        try {
            AtomicConfigFile.write(CONFIG_PATH, serialize(next));
            return true;
        } catch (IOException | SecurityException exception) {
            java.util.logging.Logger.getLogger("BookPaste").log(java.util.logging.Level.WARNING,
                    "Failed to save BookPaste config", exception);
            return false;
        }
    }

    private static String serialize(BookPasteConfig value) {
        JsonObject document = new JsonObject();
        document.addProperty("customBookPages", value.customBookPages());
        document.addProperty("maxPages", value.maxPages());
        document.addProperty("lastCustomMaxPages", value.lastCustomMaxPages());
        document.addProperty("formatMode", value.formatMode().name());
        return "# Server: only customBookPages and maxPages are used. Other fields are client-only.\n"
                + GSON.toJson(document)
                .replace("  \"customBookPages\":", "  # Enable a custom page limit. false = 100 pages.\n  \"customBookPages\":")
                .replace("  \"maxPages\":", "  # Maximum pages per book. 0 = unlimited.\n  \"maxPages\":")
                .replace("  \"lastCustomMaxPages\":", "  # Client only: last custom limit, restored when the switch is enabled again.\n  \"lastCustomMaxPages\":")
                .replace("  \"formatMode\":", "  # Client only: SMART_FILL = smart wrapping, WHOLE_PARAGRAPHS = keep paragraphs together.\n  \"formatMode\":")
                + "\n";
    }

    public static BookPasteConfig getConfig() {
        return config;
    }
}
