package dev.nova.module.combat;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.BooleanSetting;
import dev.nova.module.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Gira tu mira suavemente hacia el objetivo más cercano; no ataca por vos (para eso está KillAura). */
public class Aimbot extends Module {
	private final NumberSetting range = add(new NumberSetting("Range", 4.0, 2.0, 8.0, 0.5));
	private final NumberSetting turnSpeed = add(new NumberSetting("Turn speed", 35, 5, 180, 5));
	private final BooleanSetting players = add(new BooleanSetting("Players", true));
	private final BooleanSetting hostile = add(new BooleanSetting("Hostile", true));
	private final BooleanSetting animals = add(new BooleanSetting("Animals", false));

	public Aimbot() {
		super("Aimbot", "Gira la cámara hacia el enemigo más cercano; vos decidís cuándo golpear.", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer player = mc.player;
		Entity target = Targets.nearest(player, mc.level, range.get(), players.get(), hostile.get(), animals.get());
		if (target == null) {
			return;
		}

		Vec3 eyes = player.getEyePosition(1.0F);
		Vec3 to = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(eyes);
		double distanceHorizontal = Math.sqrt(to.x * to.x + to.z * to.z);
		float desiredYaw = (float) (Math.toDegrees(Math.atan2(to.z, to.x)) - 90.0);
		float desiredPitch = (float) -Math.toDegrees(Math.atan2(to.y, distanceHorizontal));

		float maxStep = (float) turnSpeed.get() / 20.0F;
		player.setYRot(step(player.getYRot(), desiredYaw, maxStep));
		player.setXRot(step(player.getXRot(), desiredPitch, maxStep));
	}

	private static float step(float current, float target, float maxStep) {
		float delta = net.minecraft.util.Mth.wrapDegrees(target - current);
		if (delta > maxStep) delta = maxStep;
		if (delta < -maxStep) delta = -maxStep;
		return current + delta;
	}
}
