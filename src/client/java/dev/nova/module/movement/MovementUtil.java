package dev.nova.module.movement;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

final class MovementUtil {
	private MovementUtil() {
	}

	/** Velocidad horizontal según las teclas de movimiento y hacia donde mirás. */
	static Vec3 horizontal(LocalPlayer player, double speed) {
		float forward = player.input.forwardImpulse;
		float strafe = player.input.leftImpulse;
		double length = Math.sqrt(forward * forward + strafe * strafe);
		if (length == 0.0) {
			return Vec3.ZERO;
		}
		double f = forward / length;
		double s = strafe / length;
		double yaw = Math.toRadians(player.getYRot());
		double sin = Math.sin(yaw);
		double cos = Math.cos(yaw);
		return new Vec3((s * cos - f * sin) * speed, 0.0, (f * cos + s * sin) * speed);
	}
}
