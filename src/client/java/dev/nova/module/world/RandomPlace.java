package dev.nova.module.world;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.phys.AABB;

import java.util.concurrent.ThreadLocalRandom;

/** Mientras mantenés click derecho con un bloque en la mano, lo va colocando en lugares al azar a tu alrededor. */
public class RandomPlace extends Module {
	private final NumberSetting radius = add(new NumberSetting("Radius", 3, 1, 5, 1));
	private final NumberSetting count = add(new NumberSetting("Blocks/tick", 1, 1, 3, 1));
	private final NumberSetting delay = add(new NumberSetting("Delay", 2, 0, 10, 1));
	private int cooldown;

	public RandomPlace() {
		super("RandomPlace", "Mantené click derecho con un bloque: lo coloca en posiciones al azar cerca tuyo.", Category.WORLD);
	}

	@Override
	public void onTick() {
		LocalPlayer player = mc.player;
		if (cooldown > 0) {
			cooldown--;
			return;
		}
		if (!mc.options.keyUse.isDown() || mc.screen != null || mc.gameMode == null || player.isSpectator()) {
			return;
		}
		Inventory inventory = player.getInventory();
		if (!WorldUtil.isUsableBlock(inventory.getItem(inventory.selected))) {
			return;
		}

		ThreadLocalRandom random = ThreadLocalRandom.current();
		int r = radius.getInt();
		BlockPos origin = player.blockPosition();
		int placed = 0;
		for (int attempt = 0; attempt < 24 && placed < count.getInt(); attempt++) {
			BlockPos pos = origin.offset(random.nextInt(-r, r + 1), random.nextInt(-r, r + 1), random.nextInt(-r, r + 1));
			if (player.getBoundingBox().intersects(new AABB(pos))) {
				continue;
			}
			if (WorldUtil.place(mc, player, pos, inventory.selected, false)) {
				placed++;
			}
		}
		if (placed > 0) {
			cooldown = delay.getInt();
		}
	}
}
