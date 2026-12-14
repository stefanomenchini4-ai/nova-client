package dev.nova.module.world;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.NumberSetting;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Acelera el minado: mientras mantenés click sobre un bloque, avanza el progreso varias veces por tick y acorta
 * la espera entre bloques. Un servidor vanilla solo acepta romper un poco más rápido que lo normal, así que con
 * valores altos puede "devolver" el bloque.
 */
public class FastBreak extends Module {
	private final NumberSetting boost = add(new NumberSetting("Boost", 1, 1, 4, 1));
	private BlockPos last;

	public FastBreak() {
		super("FastBreak", "Mina más rápido mientras mantenés click izquierdo (los valores altos pueden ser rechazados por el servidor).", Category.WORLD);
	}

	@Override
	public void onTick() {
		if (mc.screen != null || mc.gameMode == null || mc.player.isCreative() || !mc.options.keyAttack.isDown()) {
			last = null;
			return;
		}
		if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
			last = null;
			return;
		}
		BlockPos pos = hit.getBlockPos();
		// Solo si ya veníamos minando este mismo bloque (así no mandamos "inicios" de más).
		if (pos.equals(last)) {
			for (int i = 0; i < boost.getInt(); i++) {
				mc.gameMode.continueDestroyBlock(pos, hit.getDirection());
			}
		}
		last = pos;
	}
}
