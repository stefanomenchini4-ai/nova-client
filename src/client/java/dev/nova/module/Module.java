package dev.nova.module;

import dev.nova.module.setting.Setting;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Module {
	protected final Minecraft mc = Minecraft.getInstance();

	private final String name;
	private final String description;
	private final Category category;
	private final List<Setting> settings = new ArrayList<>();

	private volatile boolean enabled;
	private int key = GLFW.GLFW_KEY_UNKNOWN;
	private boolean keyDown;

	protected Module(String name, String description, Category category) {
		this.name = name;
		this.description = description;
		this.category = category;
	}

	protected final <T extends Setting> T add(T setting) {
		settings.add(setting);
		return setting;
	}

	public final String getName() {
		return name;
	}

	public final String getDescription() {
		return description;
	}

	public final Category getCategory() {
		return category;
	}

	public final List<Setting> getSettings() {
		return Collections.unmodifiableList(settings);
	}

	public final boolean isEnabled() {
		return enabled;
	}

	public final int getKey() {
		return key;
	}

	public final void setKey(int key) {
		this.key = key;
	}

	final boolean wasKeyDown() {
		return keyDown;
	}

	final void setKeyDown(boolean down) {
		this.keyDown = down;
	}

	public final void toggle() {
		setEnabled(!enabled);
	}

	public final void setEnabled(boolean value) {
		if (enabled == value) {
			return;
		}
		enabled = value;
		if (value) {
			onEnable();
		} else {
			onDisable();
		}
	}

	protected void onEnable() {
	}

	protected void onDisable() {
	}

	/** Se llama una vez por tick mientras el módulo está activo y hay un mundo cargado. */
	public void onTick() {
	}

	/** Se llama durante el renderizado del mundo (después de las entidades) mientras el módulo está activo. */
	public void renderWorld(net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext context) {
	}

	/** Texto corto opcional que se agrega al lado del nombre del módulo en el HUD (p. ej. resultados de un buscador). */
	public String hudExtra() {
		return null;
	}
}
