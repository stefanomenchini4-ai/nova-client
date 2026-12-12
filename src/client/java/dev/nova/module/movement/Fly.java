package dev.nova.module.movement;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

public class Fly extends Module {
	private final NumberSetting speed = add(new NumberSetting("Speed", 1.0, 0.1, 5.0, 0.1));

	public Fly() {
		super("Fly", "Volás libremente: espacio sube, shift baja.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer player = mc.player;
		if (player.isPassenger() || player.isFallFlying()) {
			return;
		}
		double sp = speed.get();
		Vec3 horizontal = MovementUtil.horizontal(player, sp);
		double vertical = 0.0;
		if (mc.options.keyJump.isDown()) {
			vertical += sp;
		}
		if (mc.options.keyShift.isDown()) {
			vertical -= sp;
		}
		player.setDeltaMovement(horizontal.x, vertical, horizontal.z);
	}
}
