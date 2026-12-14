package dev.nova.module.player;

import com.mojang.authlib.GameProfile;
import dev.nova.module.Category;
import dev.nova.module.Module;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.Entity;

import java.util.UUID;

/**
 * Crea un jugador falso que solo existe en TU pantalla (el servidor no sabe de él) para probar daño, ESP o
 * módulos de combate. No se puede golpear "de verdad": los ataques a una entidad que el servidor no conoce se ignoran.
 */
public class FakePlayer extends Module {
	private static final int ENTITY_ID = -987654;

	public FakePlayer() {
		super("FakePlayer", "Crea un jugador de prueba solo visible para vos, parado donde estás.", Category.PLAYER);
	}

	@Override
	protected void onEnable() {
		if (mc.level == null || mc.player == null) {
			return;
		}
		RemotePlayer fake = new RemotePlayer(mc.level, new GameProfile(UUID.randomUUID(), "FakePlayer"));
		fake.copyPosition(mc.player);
		fake.setYHeadRot(mc.player.getYHeadRot());
		fake.getInventory().replaceWith(mc.player.getInventory());
		mc.level.addPlayer(ENTITY_ID, fake);
	}

	@Override
	protected void onDisable() {
		if (mc.level != null) {
			mc.level.removeEntity(ENTITY_ID, Entity.RemovalReason.DISCARDED);
		}
	}

	@Override
	public void onTick() {
		// Si cambiaste de mundo, el jugador falso ya no existe: apagamos el módulo.
		if (mc.level.getEntity(ENTITY_ID) == null) {
			setEnabled(false);
		}
	}
}
