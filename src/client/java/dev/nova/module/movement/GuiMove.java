package dev.nova.module.movement;

import com.mojang.blaze3d.platform.InputConstants;
import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.BooleanSetting;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;

/** Podés seguir caminando con WASD (y saltar) con el inventario u otros menús abiertos. */
public class GuiMove extends Module {
	private final BooleanSetting jump = add(new BooleanSetting("Jump", true));
	private final BooleanSetting sprint = add(new BooleanSetting("Sprint", true));

	public GuiMove() {
		super("GuiMove", "Movete con WASD / espacio con inventarios y menús abiertos (no en el chat ni al escribir).", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		Screen screen = mc.screen;
		if (screen == null) {
			return;
		}
		if (screen instanceof ChatScreen || screen instanceof AbstractSignEditScreen || screen instanceof BookEditScreen
				|| screen.getFocused() instanceof EditBox) {
			return;
		}
		sync(mc.options.keyUp);
		sync(mc.options.keyDown);
		sync(mc.options.keyLeft);
		sync(mc.options.keyRight);
		if (jump.get()) {
			sync(mc.options.keyJump);
		}
		if (sprint.get()) {
			sync(mc.options.keySprint);
		}
	}

	private void sync(KeyMapping mapping) {
		InputConstants.Key key = KeyBindingHelper.getBoundKeyOf(mapping);
		if (key.getType() != InputConstants.Type.KEYSYM) {
			return;
		}
		mapping.setDown(InputConstants.isKeyDown(mc.getWindow().getWindow(), key.getValue()));
	}
}
