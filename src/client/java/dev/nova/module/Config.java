package dev.nova.module;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.nova.module.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;

/** Guarda y carga teclas asignadas y valores de los ajustes (config/nova.json). */
public final class Config {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private Config() {
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("nova.json");
	}

	public static void save() {
		JsonObject root = new JsonObject();
		for (Module m : ModuleManager.all()) {
			JsonObject entry = new JsonObject();
			entry.addProperty("key", m.getKey());
			JsonObject settings = new JsonObject();
			for (Setting s : m.getSettings()) {
				settings.add(s.getName(), s.serialize());
			}
			entry.add("settings", settings);
			root.add(m.getName(), entry);
		}
		try {
			Files.writeString(file(), GSON.toJson(root));
		} catch (IOException ignored) {
			// si no se puede guardar, no pasa nada
		}
	}

	public static void load() {
		Path path = file();
		if (!Files.exists(path)) {
			return;
		}
		try (Reader reader = Files.newBufferedReader(path)) {
			JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
			for (Module m : ModuleManager.all()) {
				if (!root.has(m.getName())) {
					continue;
				}
				JsonObject entry = root.getAsJsonObject(m.getName());
				if (entry.has("key")) {
					m.setKey(entry.get("key").getAsInt());
				}
				if (entry.has("settings")) {
					JsonObject settings = entry.getAsJsonObject("settings");
					for (Setting s : m.getSettings()) {
						if (settings.has(s.getName())) {
							s.deserialize(settings.get(s.getName()));
						}
					}
				}
			}
		} catch (Exception ignored) {
			// config corrupta: se ignora y se usan los valores por defecto
		}
	}
}
