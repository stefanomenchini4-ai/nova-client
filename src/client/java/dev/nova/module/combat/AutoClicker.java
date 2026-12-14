package dev.nova.module.combat;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** Mientras mantenés click izquierdo, repite el ataque/golpe al ritmo (CPS) elegido. */
public class AutoClicker extends Module {
	private final NumberSetting cps = add(new NumberSetting("CPS", 12, 1, 20, 1));
	private int ticks;

	public AutoClicker() {
		super("AutoClicker", "Mantiene el click izquierdo apretado al CPS que elijas.", Category.COMBAT);
	}

	@Override
	public void onTick() {
		if (!mc.options.keyAttack.isDown() || mc.screen != null) {
			ticks = 0;
			return;
		}
		ticks++;
		int interval = Math.max(1, Math.round(20.0F / (float) cps.get()));
		if (ticks < interval) {
			return;
		}
		ticks = 0;

		LocalPlayer player = mc.player;
		HitResult hit = mc.hitResult;
		if (hit instanceof EntityHitResult entityHit) {
			Entity target = entityHit.getEntity();
			mc.gameMode.attack(player, target);
			player.swing(InteractionHand.MAIN_HAND);
		} else if (hit instanceof BlockHitResult blockHit) {
			mc.gameMode.startDestroyBlock(blockHit.getBlockPos(), blockHit.getDirection());
			player.swing(InteractionHand.MAIN_HAND);
		}
	}
}
