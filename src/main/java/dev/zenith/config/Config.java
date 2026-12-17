package dev.zenith.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.zenith.gui.Theme;
import dev.zenith.module.Module;
import dev.zenith.module.ModuleManager;
import dev.zenith.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("zenith.json");

    private Config() {}

    public static void save(ModuleManager manager) {
        JsonObject root = new JsonObject();
        root.addProperty("theme", Theme.index);

        JsonObject mods = new JsonObject();
        for (Module m : manager.all()) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.isEnabled());
            o.addProperty("key", m.getKey());
            JsonObject s = new JsonObject();
            for (Setting setting : m.settings) s.add(setting.name, setting.save());
            o.add("settings", s);
            mods.add(m.name, o);
        }
        root.add("modules", mods);

        try {
            Files.writeString(FILE, GSON.toJson(root));
        } catch (IOException e) {
            System.err.println("[Zenith] Gagal menyimpan config: " + e);
        }
    }

    public static void load(ModuleManager manager) {
        if (!Files.exists(FILE)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
            if (root.has("theme")) Theme.index = Math.floorMod(root.get("theme").getAsInt(), Theme.COLORS.length);

            JsonObject mods = root.getAsJsonObject("modules");
            if (mods == null) return;
            for (Module m : manager.all()) {
                if (!mods.has(m.name)) continue;
                JsonObject o = mods.getAsJsonObject(m.name);
                if (o.has("enabled")) m.restoreEnabled(o.get("enabled").getAsBoolean());
                if (o.has("key")) m.setKey(o.get("key").getAsInt());
                JsonObject s = o.getAsJsonObject("settings");
                if (s == null) continue;
                for (Setting setting : m.settings) {
                    JsonElement e = s.get(setting.name);
                    if (e != null) {
                        try { setting.load(e); } catch (RuntimeException ignored) {}
                    }
                }
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[Zenith] Gagal memuat config: " + e);
        }
    }
}
