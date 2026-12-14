package dev.nova.module.world;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Con un bloque en la mano, click derecho mirando al aire lo coloca justo ahí, sin necesidad de apoyarlo. */
public class AirPlace extends Module {
	private final NumberSetting distance = add(new NumberSetting("Distance", 4.0, 2.0, 5.5, 0.5));
	private final NumberSetting delay = add(new NumberSetting("Delay", 4, 1, 10, 1));
	private int cooldown;

	public AirPlace() {
		super("AirPlace", "Click derecho con un bloque mirando al aire: lo coloca flotando a esa distancia.", Category.WORLD);
	}

	@Override
	public void onTick() {
		LocalPlayer player = mc.player;
		if (cooldown > 0) {
			cooldown--;
		}
		if (!mc.options.keyUse.isDown() || mc.screen != null || mc.gameMode == null || cooldown > 0) {
			return;
		}
		// Si estás apuntando a un bloque o entidad, el click derecho normal se encarga.
		if (mc.hitResult != null && mc.hitResult.getType() != HitResult.Type.MISS) {
			return;
		}
		Inventory inventory = player.getInventory();
		if (!WorldUtil.isUsableBlock(inventory.getItem(inventory.selected))) {
			return;
		}

		Vec3 end = player.getEyePosition().add(player.getLookAngle().scale(distance.get()));
		BlockPos pos = BlockPos.containing(end);
		if (WorldUtil.placeInAir(mc, player, pos, inventory.selected)) {
			cooldown = delay.getInt();
		}
	}
}
