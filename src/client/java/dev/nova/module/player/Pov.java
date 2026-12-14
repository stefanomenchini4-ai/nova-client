package dev.nova.module.player;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.ListSetting;
import dev.nova.module.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.List;

/**
 * Mirás el mundo desde los ojos de otra entidad cercana (como espectar), sin salir de tu cuerpo. Solo cambia la
 * cámara de tu cliente: ves lo que el servidor ya te envió, nada más.
 */
public class Pov extends Module {
	private final ListSetting mode = add(new ListSetting("Target", List.of("Jugador mas cercano", "Cualquier entidad"), 0));
	private final NumberSetting range = add(new NumberSetting("Range", 48, 8, 128, 8));
	private Entity current;

	public Pov() {
		super("POV", "Mirás desde la vista de la entidad más cercana. Al apagarlo volvés a tu cámara.", Category.PLAYER);
	}

	private boolean matches(Entity entity) {
		if (entity == mc.player || !entity.isAlive()) {
			return false;
		}
		return mode.getIndex() == 0 ? entity instanceof Player : entity instanceof LivingEntity;
	}

	@Override
	public void onTick() {
		LocalPlayer player = mc.player;
		double r = range.get();
		if (current != null && (current.isRemoved() || !matches(current) || player.distanceToSqr(current) > r * r)) {
			current = null;
		}
		if (current == null) {
			double bestDist = Double.MAX_VALUE;
			for (Entity e : mc.level.getEntities(player, player.getBoundingBox().inflate(r), this::matches)) {
				double d = player.distanceToSqr(e);
				if (d <= r * r && d < bestDist) {
					bestDist = d;
					current = e;
				}
			}
		}
		Entity wanted = current != null ? current : player;
		// Solo cambiamos cuando hace falta: setCameraEntity recarga efectos de pantalla cada vez que se llama.
		if (mc.getCameraEntity() != wanted) {
			mc.setCameraEntity(wanted);
		}
	}

	@Override
	protected void onDisable() {
		current = null;
		if (mc.player != null && mc.getCameraEntity() != mc.player) {
			mc.setCameraEntity(mc.player);
		}
	}
}
