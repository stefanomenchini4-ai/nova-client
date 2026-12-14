package dev.nova.module.combat;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/** Filtro y búsqueda de objetivos compartidos por los módulos de combate. */
public final class Targets {
	private Targets() {
	}

	public static boolean valid(Entity entity, boolean players, boolean hostile, boolean animals) {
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

	/** La entidad válida más cercana al jugador dentro del rango, o null si no hay ninguna. */
	public static Entity nearest(LocalPlayer player, Level level, double range, boolean players, boolean hostile, boolean animals) {
		AABB area = player.getBoundingBox().inflate(range);
		Entity best = null;
		double bestDist = Double.MAX_VALUE;
		for (Entity entity : level.getEntities(player, area, e -> valid(e, players, hostile, animals))) {
			double dist = player.distanceToSqr(entity);
			if (dist <= range * range && dist < bestDist) {
				best = entity;
				bestDist = dist;
			}
		}
		return best;
	}
}
