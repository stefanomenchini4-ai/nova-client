package dev.nova.module.combat;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.BooleanSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;

public class TriggerBot extends Module {
	private final BooleanSetting players = add(new BooleanSetting("Players", true));
	private final BooleanSetting hostile = add(new BooleanSetting("Hostile", true));
	private final BooleanSetting animals = add(new BooleanSetting("Animals", false));

	public TriggerBot() {
		super("TriggerBot", "Ataca solo cuando tu mira apunta a una entidad.", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer player = mc.player;
		if (mc.gameMode == null || mc.screen != null) {
			return;
		}
		Entity target = mc.crosshairPickEntity;
		if (target == null || !Targets.valid(target, players.get(), hostile.get(), animals.get())) {
			return;
		}
		if (player.getAttackStrengthScale(0.0F) < 1.0F) {
			return;
		}
		mc.gameMode.attack(player, target);
		player.swing(InteractionHand.MAIN_HAND);
	}
}
