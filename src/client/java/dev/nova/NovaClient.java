package dev.nova;

import com.mojang.blaze3d.platform.InputConstants;
import dev.nova.gui.ClickGuiScreen;
import dev.nova.gui.HudOverlay;
import dev.nova.module.Config;
import dev.nova.module.ModuleManager;
import dev.nova.module.Module;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class NovaClient implements ClientModInitializer {
	public static final String MOD_ID = "nova";
	public static KeyMapping openGuiKey;

	@Override
	public void onInitializeClient() {
		ModuleManager.init();
		Config.load();

		openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.nova.open_gui", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "key.categories.nova"));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openGuiKey.consumeClick()) {
				if (client.screen == null) {
					client.setScreen(new ClickGuiScreen());
				}
			}
			ModuleManager.tick(client);
		});

		HudRenderCallback.EVENT.register(HudOverlay::render);
		WorldRenderEvents.AFTER_ENTITIES.register(context -> {
			for (Module module : ModuleManager.all()) {
				if (module.isEnabled()) {
					module.renderWorld(context);
				}
			}
		});
		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> Config.save());
	}
}
