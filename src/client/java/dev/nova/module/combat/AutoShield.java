package dev.nova.module.combat;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Items;

/** Levanta el escudo solo cuando hay un enemigo cerca, y lo baja cuando ya no lo hay. */
public class AutoShield extends Module {
	private final NumberSetting range = add(new NumberSetting("Range", 4.0, 2.0, 8.0, 0.5));

	public AutoShield() {
		super("AutoShield", "Bloquea con el escudo apenas un enemigo entra en rango.", Category.COMBAT);
	}

	private InteractionHand shieldHand(LocalPlayer player) {
		if (player.getMainHandItem().is(Items.SHIELD)) return InteractionHand.MAIN_HAND;
		if (player.getOffhandItem().is(Items.SHIELD)) return InteractionHand.OFF_HAND;
		return null;
	}

	@Override
	public void onTick() {
		LocalPlayer player = mc.player;
		InteractionHand hand = shieldHand(player);
		if (hand == null) {
			return;
		}
		Entity target = Targets.nearest(player, mc.level, range.get(), true, true, false);
		if (target != null && !player.isUsingItem()) {
			mc.gameMode.useItem(player, hand);
		} else if (target == null && player.isUsingItem() && player.getUseItem().is(Items.SHIELD)) {
			mc.gameMode.releaseUsingItem(player);
		}
	}

	@Override
	protected void onDisable() {
		LocalPlayer player = mc.player;
		if (player != null && player.isUsingItem() && player.getUseItem().is(Items.SHIELD)) {
			mc.gameMode.releaseUsingItem(player);
		}
	}
}
