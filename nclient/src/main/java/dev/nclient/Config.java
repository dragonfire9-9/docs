package dev.nclient;

import com.google.gson.*;
import dev.nclient.module.*;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("nclient.json");
    private Config() {}

    public static void save() {
        try {
            JsonObject root = new JsonObject();
            for (Feature m : NClient.modules().all()) {
                JsonObject o = new JsonObject();
                o.addProperty("enabled", m.enabled); o.addProperty("key", m.key);
                for (Setting s : m.settings) o.addProperty(s.name, s.value);
                root.add(m.name, o);
            }
            Files.writeString(FILE, new GsonBuilder().setPrettyPrinting().create().toJson(root));
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void load() {
        try {
            if (!Files.exists(FILE)) return;
            JsonObject root = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
            for (Feature m : NClient.modules().all()) {
                if (!root.has(m.name)) continue;
                JsonObject o = root.getAsJsonObject(m.name);
                if (o.has("key")) m.key = o.get("key").getAsInt();
                for (Setting s : m.settings) if (o.has(s.name)) s.value = o.get(s.name).getAsDouble();
                if (o.has("enabled") && o.get("enabled").getAsBoolean()) m.enabled = true; // onEnable deferred to first tick
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}
