package dev.nova.gui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.nova.NovaClient;
import dev.nova.module.Category;
import dev.nova.module.Config;
import dev.nova.module.Module;
import dev.nova.module.ModuleManager;
import dev.nova.module.setting.BooleanSetting;
import dev.nova.module.setting.NumberSetting;
import dev.nova.module.setting.Setting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * ClickGUI: un panel por categoría.
 * Click izquierdo = activar/desactivar, click derecho = mostrar ajustes,
 * click medio = asignar tecla, arrastrar el título = mover el panel.
 */
public class ClickGuiScreen extends Screen {
	public static final int ACCENT = 0xFF8B5CF6;

	private static final int PANEL_W = 124;
	private static final int HEADER_H = 18;
	private static final int ROW_H = 15;
	private static final int SETTING_H = 14;
	private static final int ACCENT_DARK = 0xE02E1F5E;
	private static final String DEFAULT_HINT =
			"Click izq: activar  |  Click der: ajustes  |  Click medio: asignar tecla  |  Arrastrá el título para mover";

	private static final class Panel {
		final Category category;
		int x;
		int y;
		boolean open = true;

		Panel(Category category, int x, int y) {
			this.category = category;
			this.x = x;
			this.y = y;
		}
	}

	/** Zona clickeable registrada durante el dibujado (encabezado, módulo o ajuste). */
	private record Hit(int x, int y, int w, int h, Panel panel, Module module, Setting setting) {
		boolean contains(double mx, double my) {
			return mx >= x && mx < x + w && my >= y && my < y + h;
		}

		boolean isHeader() {
			return module == null && setting == null;
		}
	}

	private static final Map<Category, Panel> PANELS = new EnumMap<>(Category.class);
	private static final Set<Module> EXPANDED = new HashSet<>();

	private final List<Hit> hits = new ArrayList<>();
	private Panel dragPanel;
	private int dragOffsetX;
	private int dragOffsetY;
	private NumberSetting slider;
	private int sliderX;
	private int sliderW;
	private Module listening;
	private String hint = DEFAULT_HINT;

	public ClickGuiScreen() {
		super(Component.literal("Nova"));
		if (PANELS.isEmpty()) {
			int i = 0;
			for (Category c : Category.values()) {
				PANELS.put(c, new Panel(c, 14 + i * (PANEL_W + 10), 14));
				i++;
			}
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void removed() {
		Config.save();
	}

	// ------------------------------------------------------------------ dibujado

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		g.fill(0, 0, this.width, this.height, 0x88000000);
		hits.clear();
		hint = DEFAULT_HINT;

		for (Panel panel : PANELS.values()) {
			renderPanel(g, panel, mouseX, mouseY);
		}

		g.drawString(this.font, hint, 8, this.height - 14, 0xFFB0B0B0);
		super.render(g, mouseX, mouseY, partialTick);
	}

	private void renderPanel(GuiGraphics g, Panel panel, int mouseX, int mouseY) {
		int x = panel.x;
		int y = panel.y;

		g.fill(x, y, x + PANEL_W, y + HEADER_H, ACCENT);
		g.drawString(this.font, panel.category.label(), x + 6, y + 5, 0xFFFFFFFF);
		g.drawString(this.font, panel.open ? "-" : "+", x + PANEL_W - 10, y + 5, 0xFFFFFFFF);
		hits.add(new Hit(x, y, PANEL_W, HEADER_H, panel, null, null));

		if (!panel.open) {
			return;
		}

		int cy = y + HEADER_H;
		for (Module module : ModuleManager.byCategory(panel.category)) {
			boolean hover = mouseX >= x && mouseX < x + PANEL_W && mouseY >= cy && mouseY < cy + ROW_H;
			int background = module.isEnabled() ? ACCENT_DARK : (hover ? 0xE02A2A2A : 0xE0141414);
			g.fill(x, cy, x + PANEL_W, cy + ROW_H, background);
			if (module.isEnabled()) {
				g.fill(x, cy, x + 2, cy + ROW_H, ACCENT);
			}

			String label = listening == module ? "Presioná una tecla..." : module.getName();
			g.drawString(this.font, label, x + 6, cy + 4, module.isEnabled() ? 0xFFFFFFFF : 0xFFB8B8B8);

			if (!module.getSettings().isEmpty()) {
				g.drawString(this.font, EXPANDED.contains(module) ? "v" : ">", x + PANEL_W - 10, cy + 4, 0xFF777777);
			}
			String keyLabel = keyLabel(module);
			if (!keyLabel.isEmpty() && listening != module) {
				int kx = x + PANEL_W - 18 - this.font.width(keyLabel);
				g.drawString(this.font, keyLabel, kx, cy + 4, 0xFF7C7C7C);
			}

			if (hover) {
				hint = module.getDescription();
			}
			hits.add(new Hit(x, cy, PANEL_W, ROW_H, panel, module, null));
			cy += ROW_H;

			if (EXPANDED.contains(module)) {
				for (Setting setting : module.getSettings()) {
					renderSetting(g, setting, x, cy);
					hits.add(new Hit(x, cy, PANEL_W, SETTING_H, panel, module, setting));
					cy += SETTING_H;
				}
			}
		}
		g.fill(x, cy, x + PANEL_W, cy + 2, ACCENT);
	}

	private void renderSetting(GuiGraphics g, Setting setting, int x, int y) {
		g.fill(x, y, x + PANEL_W, y + SETTING_H, 0xE00C0C0C);
		if (setting instanceof BooleanSetting b) {
			g.fill(x + 6, y + 4, x + 12, y + 10, b.get() ? ACCENT : 0xFF3A3A3A);
			g.drawString(this.font, b.getName(), x + 17, y + 3, 0xFFDDDDDD);
		} else if (setting instanceof NumberSetting n) {
			double pct = (n.get() - n.min()) / (n.max() - n.min());
			g.fill(x, y, x + (int) (PANEL_W * pct), y + SETTING_H, 0xE04C2D91);
			g.drawString(this.font, n.getName() + ": " + n.display(), x + 6, y + 3, 0xFFDDDDDD);
		}
	}

	private static String keyLabel(Module module) {
		if (module.getKey() == GLFW.GLFW_KEY_UNKNOWN) {
			return "";
		}
		return "[" + InputConstants.Type.KEYSYM.getOrCreate(module.getKey()).getDisplayName().getString() + "]";
	}

	// ------------------------------------------------------------------ entrada

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		for (int i = hits.size() - 1; i >= 0; i--) {
			Hit hit = hits.get(i);
			if (!hit.contains(mouseX, mouseY)) {
				continue;
			}

			if (hit.isHeader()) {
				if (button == 0) {
					dragPanel = hit.panel();
					dragOffsetX = (int) mouseX - hit.panel().x;
					dragOffsetY = (int) mouseY - hit.panel().y;
				} else if (button == 1) {
					hit.panel().open = !hit.panel().open;
				}
				return true;
			}

			if (hit.setting() != null) {
				if (button == 0) {
					if (hit.setting() instanceof BooleanSetting b) {
						b.toggle();
					} else if (hit.setting() instanceof NumberSetting n) {
						slider = n;
						sliderX = hit.x();
						sliderW = hit.w();
						updateSlider(mouseX);
					}
				}
				return true;
			}

			Module module = hit.module();
			if (button == 0) {
				module.toggle();
			} else if (button == 1) {
				if (!module.getSettings().isEmpty() && !EXPANDED.remove(module)) {
					EXPANDED.add(module);
				}
			} else if (button == 2) {
				listening = module;
			}
			return true;
		}
		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
		if (dragPanel != null) {
			dragPanel.x = Math.max(0, (int) mouseX - dragOffsetX);
			dragPanel.y = Math.max(0, (int) mouseY - dragOffsetY);
			return true;
		}
		if (slider != null) {
			updateSlider(mouseX);
			return true;
		}
		return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		dragPanel = null;
		slider = null;
		return super.mouseReleased(mouseX, mouseY, button);
	}

	private void updateSlider(double mouseX) {
		if (slider == null) {
			return;
		}
		double pct = Math.max(0.0, Math.min(1.0, (mouseX - sliderX) / sliderW));
		slider.set(slider.min() + pct * (slider.max() - slider.min()));
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (listening != null) {
			listening.setKey(keyCode == GLFW.GLFW_KEY_ESCAPE ? GLFW.GLFW_KEY_UNKNOWN : keyCode);
			listening = null;
			return true;
		}
		if (NovaClient.openGuiKey != null && NovaClient.openGuiKey.matches(keyCode, scanCode)) {
			this.onClose();
			return true;
		}
		return super.keyPressed(keyCode, scanCode, modifiers);
	}
}
