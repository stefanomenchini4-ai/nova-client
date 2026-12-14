package dev.nova.module.combat;

import dev.nova.module.Category;
import dev.nova.module.Module;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/** Se pone automáticamente la mejor armadura que tengas en el inventario. */
public class AutoArmor extends Module {
	private static final List<Item> HELMETS = List.of(Items.NETHERITE_HELMET, Items.DIAMOND_HELMET,
			Items.IRON_HELMET, Items.CHAINMAIL_HELMET, Items.GOLDEN_HELMET, Items.TURTLE_HELMET, Items.LEATHER_HELMET);
	private static final List<Item> CHESTPLATES = List.of(Items.NETHERITE_CHESTPLATE, Items.DIAMOND_CHESTPLATE,
			Items.IRON_CHESTPLATE, Items.CHAINMAIL_CHESTPLATE, Items.GOLDEN_CHESTPLATE, Items.LEATHER_CHESTPLATE);
	private static final List<Item> LEGGINGS = List.of(Items.NETHERITE_LEGGINGS, Items.DIAMOND_LEGGINGS,
			Items.IRON_LEGGINGS, Items.CHAINMAIL_LEGGINGS, Items.GOLDEN_LEGGINGS, Items.LEATHER_LEGGINGS);
	private static final List<Item> BOOTS = List.of(Items.NETHERITE_BOOTS, Items.DIAMOND_BOOTS,
			Items.IRON_BOOTS, Items.CHAINMAIL_BOOTS, Items.GOLDEN_BOOTS, Items.LEATHER_BOOTS);

	private int cooldown;

	public AutoArmor() {
		super("AutoArmor", "Equipa la mejor armadura disponible en tu inventario.", Category.COMBAT);
	}

	@Override
	public void onTick() {
		if (cooldown > 0) {
			cooldown--;
			return;
		}
		LocalPlayer player = mc.player;
		if (mc.screen != null) {
			return;
		}
		if (equipBest(player, HELMETS, 5) || equipBest(player, CHESTPLATES, 6)
				|| equipBest(player, LEGGINGS, 7) || equipBest(player, BOOTS, 8)) {
			cooldown = 10;
		}
	}

	private boolean equipBest(LocalPlayer player, List<Item> priority, int armorMenuSlot) {
		Inventory inventory = player.getInventory();
		ItemStack worn = inventory.armor.get(armorMenuSlot - 5);
		int wornRank = rank(priority, worn.getItem());

		for (int i = 0; i < 36; i++) {
			ItemStack stack = inventory.getItem(i);
			int itemRank = rank(priority, stack.getItem());
			if (itemRank >= 0 && itemRank < wornRank) {
				int sourceSlot = i < 9 ? 36 + i : i;
				int containerId = player.inventoryMenu.containerId;
				// 1) levanta lo que tenés puesto, 2) lo cambia por la pieza mejor, 3) la coloca en el slot de armadura
				mc.gameMode.handleInventoryMouseClick(containerId, armorMenuSlot, 0, ClickType.PICKUP, player);
				mc.gameMode.handleInventoryMouseClick(containerId, sourceSlot, 0, ClickType.PICKUP, player);
				mc.gameMode.handleInventoryMouseClick(containerId, armorMenuSlot, 0, ClickType.PICKUP, player);
				return true;
			}
		}
		return false;
	}

	private static int rank(List<Item> priority, Item item) {
		int index = priority.indexOf(item);
		return index < 0 ? Integer.MAX_VALUE : index;
	}
}
