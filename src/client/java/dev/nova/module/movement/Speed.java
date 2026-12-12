package dev.nova.module.movement;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

public class Speed extends Module {
	private final NumberSetting multiplier = add(new NumberSetting("Multiplier", 1.6, 1.0, 5.0, 0.1));

	public Speed() {
		super("Speed", "Te movés más rápido en el suelo y en el aire.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer player = mc.player;
		if (player.isPassenger() || player.isFallFlying()) {
			return;
		}
		Vec3 horizontal = MovementUtil.horizontal(player, 0.28 * multiplier.get());
		if (horizontal.x == 0.0 && horizontal.z == 0.0) {
			return;
		}
		Vec3 motion = player.getDeltaMovement();
		player.setDeltaMovement(horizontal.x, motion.y, horizontal.z);
	}
}
