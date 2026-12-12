package dev.nova.module.combat;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.BooleanSetting;
import dev.nova.module.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

public class KillAura extends Module {
	private final NumberSetting range = add(new NumberSetting("Range", 3.5, 2.0, 6.0, 0.1));
	private final NumberSetting cps = add(new NumberSetting("CPS", 10, 1, 20, 1));
	private final BooleanSetting cooldown = add(new BooleanSetting("Cooldown", true));
	private final BooleanSetting players = add(new BooleanSetting("Players", true));
	private final BooleanSetting hostile = add(new BooleanSetting("Hostile", true));
	private final BooleanSetting animals = add(new BooleanSetting("Animals", false));
	private int ticks;

	public KillAura() {
		super("KillAura", "Ataca a la entidad más cercana dentro del rango.", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer player = mc.player;
		if (mc.gameMode == null || mc.level == null || !player.isAlive() || player.isSpectator()) {
			return;
		}

		ticks++;
		if (cooldown.get()) {
			if (player.getAttackStrengthScale(0.0F) < 1.0F) {
				return;
			}
		} else if (ticks < Math.max(1, (int) Math.round(20.0 / cps.get()))) {
			return;
		}

		Entity target = findTarget(player);
		if (target == null) {
			return;
		}

		mc.gameMode.attack(player, target);
		player.swing(InteractionHand.MAIN_HAND);
		ticks = 0;
	}

	private Entity findTarget(LocalPlayer player) {
		double r = range.get();
		AABB area = player.getBoundingBox().inflate(r);
		Entity best = null;
		double bestDist = Double.MAX_VALUE;
		for (Entity e : mc.level.getEntities(player, area,
				x -> Targets.valid(x, players.get(), hostile.get(), animals.get()))) {
			double d = player.distanceToSqr(e);
			if (d <= r * r && d < bestDist) {
				best = e;
				bestDist = d;
			}
		}
		return best;
	}
}
