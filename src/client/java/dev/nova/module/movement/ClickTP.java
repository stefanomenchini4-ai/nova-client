package dev.nova.module.movement;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Agachado + click derecho: te teletransporta al bloque que estás mirando. En un servidor, los saltos largos
 * pueden ser devueltos por el propio juego ("moved too quickly"); en un mundo propio funcionan bien.
 */
public class ClickTP extends Module {
	private final NumberSetting range = add(new NumberSetting("Range", 30, 4, 60, 2));
	private boolean wasDown;

	public ClickTP() {
		super("ClickTP", "Agachate (Shift) y click derecho: te llevás al bloque que mirás.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer player = mc.player;
		boolean down = mc.screen == null && mc.options.keyUse.isDown() && player.isShiftKeyDown();
		if (down && !wasDown) {
			teleport(player);
		}
		wasDown = down;
	}

	private void teleport(LocalPlayer player) {
		HitResult hit = player.pick(range.get(), 1.0F, false);
		if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) {
			return;
		}
		BlockPos pos = blockHit.getBlockPos().relative(blockHit.getDirection());
		double x = pos.getX() + 0.5;
		double y = pos.getY();
		double z = pos.getZ() + 0.5;

		AABB box = player.getBoundingBox().move(x - player.getX(), y - player.getY(), z - player.getZ());
		if (!mc.level.noCollision(player, box)) {
			box = box.move(0.0, 1.0, 0.0);
			y += 1.0;
			if (!mc.level.noCollision(player, box)) {
				return;
			}
		}
		player.setPos(x, y, z);
		player.setDeltaMovement(Vec3.ZERO);
		player.fallDistance = 0.0F;
	}
}
