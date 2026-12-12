package dev.nova.module.render;

import dev.nova.module.Category;
import dev.nova.module.Module;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class Fullbright extends Module {
	private boolean applied;

	public Fullbright() {
		super("Fullbright", "Visión nocturna constante (efecto solo en tu cliente).", Category.RENDER);
	}

	@Override
	public void onTick() {
		LocalPlayer player = mc.player;
		if (!player.hasEffect(MobEffects.NIGHT_VISION)) {
			player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1_000_000, 0, false, false));
			applied = true;
		}
	}

	@Override
	protected void onDisable() {
		if (applied && mc.player != null) {
			mc.player.removeEffect(MobEffects.NIGHT_VISION);
		}
		applied = false;
	}
}
