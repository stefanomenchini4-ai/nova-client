package dev.nova.module.combat;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Items;

public class AutoTotem extends Module {
	private final NumberSetting health = add(new NumberSetting("Health", 20, 1, 20, 1));
	private final NumberSetting delay = add(new NumberSetting("Delay", 2, 0, 10, 1));
	private int timer;

	public AutoTotem() {
		super("AutoTotem", "Mantiene un tótem en la mano secundaria.", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer player = mc.player;
		if (mc.gameMode == null || mc.screen != null) {
			return;
		}
		if (timer > 0) {
			timer--;
			return;
		}
		if (player.getHealth() > health.get() || player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) {
			return;
		}

		Inventory inventory = player.getInventory();
		for (int i = 0; i < 36; i++) {
			if (inventory.getItem(i).is(Items.TOTEM_OF_UNDYING)) {
				// índices 0-8 = hotbar (slots 36-44 del menú), 9-35 = inventario (mismos slots)
				int slot = i < 9 ? 36 + i : i;
				mc.gameMode.handleInventoryMouseClick(player.inventoryMenu.containerId, slot, 40, ClickType.SWAP, player);
				timer = delay.getInt();
				return;
			}
		}
	}
}
