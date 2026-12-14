package dev.nova.gui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.nova.NovaClient;
import dev.nova.module.Category;
import dev.nova.module.Config;
import dev.nova.module.Module;
import dev.nova.module.ModuleManager;
import dev.nova.module.setting.BooleanSetting;
import dev.nova.module.setting.ListSetting;
import dev.nova.module.setting.NumberSetting;
import dev.nova.module.setting.Setting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * ClickGUI de una sola ventana: pestañas por categoría a la izquierda, lista de módulos (con buscador y
 * scroll) a la derecha. Click izq: activar. Click der: ajustes. Click medio: asignar tecla. Rueda: scroll.
 * Arrastrá el encabezado "NOVA" para mover toda la ventana.
 */
public class ClickGuiScreen extends Screen {
	public static final int ACCENT = 0xFF8B5CF6;

	private static final int WINDOW_W = 300;
	private static final int SIDEBAR_W = 78;
	private static final int HEADER_H = 20;
	private static final int SEARCH_H = 18;
	private static final int LIST_H = 190;
	private static final int STATUS_H = 14;
	private static final int ROW_H = 15;
	private static final int SETTING_H = 14;
	private static final int TAB_H = 20;
	private static final String DEFAULT_HINT =
			"Click izq: activar | Click der: ajustes | Click medio: tecla | Rueda: scroll";

	private static int windowX = -1;
	private static int windowY = -1;
	private static Category selectedTab = Category.COMBAT;
	private static final Set<Module> EXPANDED = new HashSet<>();
	private static String lastSearch = "";

	private record Entry(Module module, Setting setting, int height) {
	}

	private record Hit(int x, int y, int w, int h, Category tab, Module module, Setting setting, boolean headerDrag) {
		boolean contains(double mx, double my) {
			return mx >= x && mx < x + w && my >= y && my < y + h;
		}
	}

	private final List<Hit> hits = new ArrayList<>();
	private EditBox searchBox;
	private int scroll;
	private boolean draggingWindow;
	private int dragOffsetX;
	private int dragOffsetY;
	private NumberSetting activeSlider;
	private int sliderX;
	private int sliderW;
	private Module listening;
	private String hint = DEFAULT_HINT;

	public ClickGuiScreen() {
		super(Component.literal("Nova"));
		if (windowX < 0) {
			windowX = 20;
			windowY = 20;
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void removed() {
		lastSearch = searchBox.getValue();
		Config.save();
	}

	@Override
	protected void init() {
		searchBox = new EditBox(this.font, windowX + SIDEBAR_W + 6, windowY + HEADER_H + 3,
				WINDOW_W - SIDEBAR_W - 12, SEARCH_H - 6, Component.literal("Buscar"));
		searchBox.setMaxLength(24);
		searchBox.setValue(lastSearch);
		this.addRenderableWidget(searchBox);
	}

	// ------------------------------------------------------------------ contenido

	private List<Entry> buildEntries() {
		List<Entry> entries = new ArrayList<>();
		String query = searchBox.getValue().trim().toLowerCase(Locale.ROOT);
		List<Module> modules = query.isEmpty()
				? ModuleManager.byCategory(selectedTab)
				: ModuleManager.all().stream().filter(m -> m.getName().toLowerCase(Locale.ROOT).contains(query)).toList();

		for (Module module : modules) {
			entries.add(new Entry(module, null, ROW_H));
			if (EXPANDED.contains(module)) {
				for (Setting setting : module.getSettings()) {
					entries.add(new Entry(module, setting, SETTING_H));
				}
			}
		}
		return entries;
	}

	// ------------------------------------------------------------------ dibujado

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		g.fill(0, 0, this.width, this.height, 0x77000000);
		hits.clear();
		hint = DEFAULT_HINT;

		int x = windowX;
		int y = windowY;
		int contentX = x + SIDEBAR_W;
		int contentW = WINDOW_W - SIDEBAR_W;
		int listTop = y + HEADER_H + SEARCH_H;
		int listBottom = listTop + LIST_H;

		// fondo general + encabezado
		g.fill(x, y, x + WINDOW_W, y + HEADER_H + SEARCH_H + LIST_H + STATUS_H, 0xF0101014);
		g.fill(x, y, x + WINDOW_W, y + HEADER_H, ACCENT);
		g.drawString(this.font, "NOVA", x + 8, y + 6, 0xFFFFFFFF);
		String hintClose = "Right Shift cierra";
		g.drawString(this.font, hintClose, x + WINDOW_W - this.font.width(hintClose) - 8, y + 6, 0xFFE4DBFF);
		hits.add(new Hit(x, y, WINDOW_W, HEADER_H, null, null, null, true));

		renderSidebar(g, x, y + HEADER_H, mouseX, mouseY);

		searchBox.setX(contentX + 6);
		searchBox.setY(y + HEADER_H + 3);
		searchBox.setWidth(contentW - 12);

		List<Entry> entries = buildEntries();
		int totalHeight = entries.stream().mapToInt(Entry::height).sum();
		int maxScroll = Math.max(0, totalHeight - LIST_H);
		scroll = Math.max(0, Math.min(scroll, maxScroll));

		g.enableScissor(contentX, listTop, contentX + contentW, listBottom);
		int rowY = listTop - scroll;
		for (Entry entry : entries) {
			if (rowY + entry.height() > listTop && rowY < listBottom) {
				if (entry.setting() == null) {
					renderModuleRow(g, entry.module(), contentX, rowY, contentW, mouseX, mouseY);
				} else {
					renderSetting(g, entry.setting(), contentX, rowY, contentW);
				}
				if (rowY + entry.height() / 2 >= listTop && rowY + entry.height() / 2 < listBottom) {
					hits.add(new Hit(contentX, rowY, contentW, entry.height(), null, entry.module(), entry.setting(), false));
				}
			}
			rowY += entry.height();
		}
		if (entries.isEmpty()) {
			g.drawString(this.font, "Sin resultados", contentX + 8, listTop + 6, 0xFF808080);
		}
		g.disableScissor();

		g.fill(x, listBottom, x + WINDOW_W, listBottom + STATUS_H, 0xF01A1A22);
		g.drawString(this.font, hint, x + 6, listBottom + 3, 0xFFB0B0B0);

		super.render(g, mouseX, mouseY, partialTick);
	}

	private void renderSidebar(GuiGraphics g, int x, int top, int mouseX, int mouseY) {
		g.fill(x, top, x + SIDEBAR_W, top + SEARCH_H + LIST_H + STATUS_H, 0xF0191923);
		int ty = top;
		for (Category category : Category.values()) {
			boolean selected = category == selectedTab;
			boolean hover = mouseX >= x && mouseX < x + SIDEBAR_W && mouseY >= ty && mouseY < ty + TAB_H;
			g.fill(x, ty, x + SIDEBAR_W, ty + TAB_H, selected ? ACCENT : (hover ? 0xFF2A2A36 : 0xF0191923));
			g.drawString(this.font, category.label(), x + 7, ty + 6, selected ? 0xFFFFFFFF : 0xFFAAAAAA);
			hits.add(new Hit(x, ty, SIDEBAR_W, TAB_H, category, null, null, false));
			ty += TAB_H;
		}
	}

	private void renderModuleRow(GuiGraphics g, Module module, int x, int y, int w, int mouseX, int mouseY) {
		boolean hover = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + ROW_H;
		int background = module.isEnabled() ? 0xE02E1F5E : (hover ? 0xE02A2A2A : 0xE0141414);
		g.fill(x, y, x + w, y + ROW_H, background);
		if (module.isEnabled()) {
			g.fill(x, y, x + 3, y + ROW_H, ACCENT);
		}

		String label = listening == module ? "Presioná una tecla..." : module.getName();
		g.drawString(this.font, label, x + 8, y + 4, module.isEnabled() ? 0xFFFFFFFF : 0xFFC8C8C8);

		String keyLabel = keyLabel(module);
		int rightX = x + w - 8;
		if (!keyLabel.isEmpty() && listening != module) {
			rightX -= this.font.width(keyLabel);
			g.drawString(this.font, keyLabel, rightX, y + 4, 0xFF9C8CD8);
			rightX -= 4;
		}
		if (!module.getSettings().isEmpty()) {
			String arrow = EXPANDED.contains(module) ? "v" : ">";
			g.drawString(this.font, arrow, rightX - this.font.width(arrow), y + 4, 0xFF777777);
		}

		if (hover) {
			hint = module.getDescription();
		}
	}

	private void renderSetting(GuiGraphics g, Setting setting, int x, int y, int w) {
		g.fill(x, y, x + w, y + SETTING_H, 0xE00C0C0C);
		if (setting instanceof BooleanSetting b) {
			g.fill(x + 10, y + 3, x + 17, y + 10, b.get() ? ACCENT : 0xFF3A3A3A);
			g.drawString(this.font, b.getName(), x + 22, y + 3, 0xFFDDDDDD);
		} else if (setting instanceof NumberSetting n) {
			double pct = (n.get() - n.min()) / (n.max() - n.min());
			g.fill(x + 6, y, x + 6 + (int) ((w - 12) * pct), y + SETTING_H, 0xE04C2D91);
			g.drawString(this.font, n.getName() + ": " + n.display(), x + 10, y + 3, 0xFFDDDDDD);
		} else if (setting instanceof ListSetting l) {
			g.drawString(this.font, l.getName() + ": " + l.get() + "  (click para cambiar)", x + 10, y + 3, 0xFFDDDDDD);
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
		if (super.mouseClicked(mouseX, mouseY, button)) {
			return true;
		}
		for (int i = hits.size() - 1; i >= 0; i--) {
			Hit hit = hits.get(i);
			if (!hit.contains(mouseX, mouseY)) {
				continue;
			}

			if (hit.headerDrag()) {
				if (button == 0) {
					draggingWindow = true;
					dragOffsetX = (int) mouseX - windowX;
					dragOffsetY = (int) mouseY - windowY;
				}
				return true;
			}

			if (hit.tab() != null) {
				if (button == 0) {
					selectedTab = hit.tab();
					scroll = 0;
				}
				return true;
			}

			if (hit.setting() != null) {
				if (button == 0) {
					if (hit.setting() instanceof BooleanSetting b) {
						b.toggle();
					} else if (hit.setting() instanceof NumberSetting n) {
						activeSlider = n;
						sliderX = hit.x() + 6;
						sliderW = hit.w() - 12;
						updateSlider(mouseX);
					} else if (hit.setting() instanceof ListSetting l) {
						l.next();
					}
				} else if (button == 1 && hit.setting() instanceof ListSetting l) {
					l.previous();
				}
				return true;
			}

			Module module = hit.module();
			if (button == 0) {
				module.toggle();
			} else if (button == 1) {
				if (!module.getSettings().isEmpty()) {
					if (!EXPANDED.remove(module)) {
						EXPANDED.add(module);
					}
				}
			} else if (button == 2) {
				listening = module;
			}
			return true;
		}
		return false;
	}

	@Override
	public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
		if (draggingWindow) {
			windowX = Math.max(0, (int) mouseX - dragOffsetX);
			windowY = Math.max(0, (int) mouseY - dragOffsetY);
			return true;
		}
		if (activeSlider != null) {
			updateSlider(mouseX);
			return true;
		}
		return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		draggingWindow = false;
		activeSlider = null;
		return super.mouseReleased(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
		scroll -= (int) (amount * 18);
		return true;
	}

	private void updateSlider(double mouseX) {
		if (activeSlider == null) {
			return;
		}
		double pct = Math.max(0.0, Math.min(1.0, (mouseX - sliderX) / sliderW));
		activeSlider.set(activeSlider.min() + pct * (activeSlider.max() - activeSlider.min()));
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (listening != null) {
			listening.setKey(keyCode == GLFW.GLFW_KEY_ESCAPE ? GLFW.GLFW_KEY_UNKNOWN : keyCode);
			listening = null;
			return true;
		}
		if (super.keyPressed(keyCode, scanCode, modifiers)) {
			return true;
		}
		if (NovaClient.openGuiKey != null && NovaClient.openGuiKey.matches(keyCode, scanCode)) {
			this.onClose();
			return true;
		}
		return false;
	}
}
