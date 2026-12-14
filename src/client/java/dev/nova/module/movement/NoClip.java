package dev.nova.module.movement;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

/** Desactiva la colisión con bloques para volar a través de paredes. Solo funciona para moverte: no te deja
 * romper, abrir ni tocar nada que el servidor no te permita igual. */
public class NoClip extends Module {
	private final NumberSetting speed = add(new NumberSetting("Speed", 1.0, 0.1, 5.0, 0.1));

	public NoClip() {
		super("NoClip", "Atravesás bloques al moverte. No te da permiso para interactuar con lo que atravesás.", Category.MOVEMENT);
	}

	@Override
	protected void onEnable() {
		mc.player.noPhysics = true;
	}

	@Override
	protected void onDisable() {
		if (mc.player != null) {
			mc.player.noPhysics = false;
		}
	}

	@Override
	public void onTick() {
		LocalPlayer player = mc.player;
		// Minecraft resincroniza "noPhysics" con el modo espectador en cada tick, así que si solo movemos con
		// setDeltaMovement (como Fly) la física normal lo vuelve a frenar contra los bloques. Para atravesarlos
		// de verdad, movemos la posición directamente sin pasar por el chequeo de colisión.
		player.noPhysics = true;
		player.setDeltaMovement(Vec3.ZERO);
		player.fallDistance = 0.0F;

		double sp = speed.get() * 0.4;
		Vec3 horizontal = MovementUtil.horizontal(player, sp);
		double vertical = 0.0;
		if (mc.options.keyJump.isDown()) {
			vertical += sp;
		}
		if (mc.options.keyShift.isDown()) {
			vertical -= sp;
		}
		player.setPos(player.getX() + horizontal.x, player.getY() + vertical, player.getZ() + horizontal.z);
	}
}
