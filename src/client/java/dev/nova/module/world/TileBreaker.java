package dev.nova.module.world;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.BooleanSetting;
import dev.nova.module.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Mantené click izquierdo sobre un bloque: rompe también todos los bloques iguales que estén dentro del rango.
 * El tipo se elige con el primer bloque que empezás a minar y se mantiene mientras no sueltes el click.
 */
public class TileBreaker extends Module {
	private final NumberSetting range = add(new NumberSetting("Range", 4.0, 1.0, 5.5, 0.5));
	private final NumberSetting perTick = add(new NumberSetting("Blocks/tick (creativo)", 4, 1, 10, 1));
	private final BooleanSetting exposed = add(new BooleanSetting("Solo expuestos", true));
	private final BlockBreaker breaker = new BlockBreaker();
	private Block type;

	public TileBreaker() {
		super("TileBreaker", "Mantené click izquierdo sobre un bloque y rompe todos los iguales cercanos.", Category.WORLD);
	}

	@Override
	public void onTick() {
		LocalPlayer player = mc.player;
		if (mc.screen != null || mc.gameMode == null || player.isSpectator() || !mc.options.keyAttack.isDown()) {
			type = null;
			breaker.reset(mc);
			return;
		}

		HitResult hit = mc.hitResult;
		boolean aimingBlock = hit instanceof BlockHitResult && hit.getType() == HitResult.Type.BLOCK;
		if (type == null) {
			if (!aimingBlock) {
				return;
			}
			type = mc.level.getBlockState(((BlockHitResult) hit).getBlockPos()).getBlock();
		}

		// Si estás apuntando a un bloque de otro tipo, el click normal lo está minando: no pisamos eso.
		if (aimingBlock && mc.level.getBlockState(((BlockHitResult) hit).getBlockPos()).getBlock() != type) {
			breaker.reset(mc);
			return;
		}

		final Block wanted = type;
		breaker.tick(mc, player, range.get(), perTick.getInt(), exposed.get(), false, state -> state.getBlock() == wanted);
	}

	@Override
	protected void onDisable() {
		type = null;
		breaker.reset(mc);
	}
}
