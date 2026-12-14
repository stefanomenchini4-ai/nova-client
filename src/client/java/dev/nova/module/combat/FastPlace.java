package dev.nova.module.combat;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Mientras mantenés el click derecho, coloca bloques repetidamente en vez de uno por click. */
public class FastPlace extends Module {
	private final NumberSetting perSecond = add(new NumberSetting("Per second", 6, 1, 15, 1));
	private int ticks;

	public FastPlace() {
		super("FastPlace", "Coloca bloques en repetición mientras mantenés click derecho.", Category.COMBAT);
	}

	@Override
	public void onTick() {
		if (!mc.options.keyUse.isDown() || mc.screen != null) {
			ticks = 0;
			return;
		}
		ticks++;
		int interval = Math.max(1, Math.round(20.0F / (float) perSecond.get()));
		if (ticks < interval) {
			return;
		}
		ticks = 0;

		if (mc.hitResult instanceof BlockHitResult blockHit && blockHit.getType() == HitResult.Type.BLOCK) {
			LocalPlayer player = mc.player;
			InteractionHand hand = player.getMainHandItem().getItem() instanceof net.minecraft.world.item.BlockItem
					? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
			mc.gameMode.useItemOn(player, hand, blockHit);
		}
	}
}
