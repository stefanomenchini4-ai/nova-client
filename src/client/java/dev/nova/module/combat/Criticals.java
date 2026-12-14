package dev.nova.module.combat;

import dev.nova.module.Category;
import dev.nova.module.Module;
import net.minecraft.client.player.LocalPlayer;

/** Da un pequeño salto justo antes de que el ataque esté listo, para que llegue como golpe crítico.
 * Es un ayudante simple: no garantiza el crítico en cada golpe. */
public class Criticals extends Module {
	public Criticals() {
		super("Criticals", "Salta un poco antes de cada golpe para ayudar a que sea crítico.", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer player = mc.player;
		if (!player.onGround() || player.isInWater() || player.getAbilities().flying) {
			return;
		}
		float cooldown = player.getAttackStrengthScale(0.0F);
		if (cooldown > 0.9F && cooldown < 1.0F && mc.options.keyAttack.isDown()) {
			player.jumpFromGround();
		}
	}
}
