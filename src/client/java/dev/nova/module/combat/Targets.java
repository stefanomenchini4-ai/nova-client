package dev.nova.module.combat;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

/** Filtro común de objetivos para KillAura y TriggerBot. */
final class Targets {
	private Targets() {
	}

	static boolean valid(Entity entity, boolean players, boolean hostile, boolean animals) {
		if (!(entity instanceof LivingEntity living) || !living.isAlive()) {
			return false;
		}
		if (entity instanceof Player player) {
			return players && !player.isSpectator() && !player.isCreative();
		}
		if (entity instanceof Enemy) {
			return hostile;
		}
		if (entity instanceof Animal) {
			return animals;
		}
		return false;
	}
}
