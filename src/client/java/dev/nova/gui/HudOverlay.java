package dev.nova.gui;

import dev.nova.module.Module;
import dev.nova.module.ModuleManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.Comparator;
import java.util.List;

/** HUD: marca de agua arriba a la izquierda y lista de módulos activos arriba a la derecha. */
public final class HudOverlay {
	private HudOverlay() {
	}

	public static void render(GuiGraphics g, float tickDelta) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.options.hideGui || mc.player == null) {
			return;
		}
		Font font = mc.font;
		g.drawString(font, "Nova", 4, 4, ClickGuiScreen.ACCENT);

		List<Module> active = ModuleManager.all().stream()
				.filter(Module::isEnabled)
				.sorted(Comparator.comparingInt((Module m) -> font.width(m.getName())).reversed())
				.toList();

		int screenWidth = mc.getWindow().getGuiScaledWidth();
		int y = 4;
		for (Module module : active) {
			String extra = module.hudExtra();
			String line = extra == null ? module.getName() : module.getName() + " [" + extra + "]";
			g.drawString(font, line, screenWidth - font.width(line) - 4, y, 0xFFC4B5FD);
			y += 10;
		}
	}
}
