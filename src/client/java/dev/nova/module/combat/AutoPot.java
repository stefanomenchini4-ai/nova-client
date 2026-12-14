package dev.nova.module.combat;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;

/** Toma una poción de curación o regeneración del hotbar cuando tu vida baja del umbral. */
public class AutoPot extends Module {
	private final NumberSetting health = add(new NumberSetting("Health", 10, 1, 20, 1));
	private int cooldown;

	public AutoPot() {
		super("AutoPot", "Bebe una poción de curación/regeneración del hotbar con poca vida.", Category.COMBAT);
	}

	@Override
	public void onTick() {
		if (cooldown > 0) {
			cooldown--;
			return;
		}
		LocalPlayer player = mc.player;
		if (player.getHealth() > health.get() || player.isUsingItem()) {
			return;
		}
		for (int slot = 0; slot < 9; slot++) {
			net.minecraft.world.item.ItemStack stack = player.getInventory().getItem(slot);
			if (!stack.is(Items.POTION) || !heals(stack)) {
				continue;
			}
			int previous = player.getInventory().selected;
			player.getInventory().selected = slot;
			mc.gameMode.useItem(player, InteractionHand.MAIN_HAND);
			player.getInventory().selected = previous;
			cooldown = 30;
			return;
		}
	}

	private static boolean heals(net.minecraft.world.item.ItemStack stack) {
		for (MobEffectInstance effect : PotionUtils.getMobEffects(stack)) {
			MobEffect type = effect.getEffect();
			if (type == MobEffects.HEAL || type == MobEffects.REGENERATION) {
				return true;
			}
		}
		return false;
	}
}
