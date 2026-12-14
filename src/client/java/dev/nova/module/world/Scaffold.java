package dev.nova.module.world;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.BooleanSetting;
import dev.nova.module.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** Coloca un bloque del hotbar bajo tus pies mientras caminás o saltás, para ir puenteando solo. */
public class Scaffold extends Module {
	private final NumberSetting expand = add(new NumberSetting("Expand", 0, 0, 4, 1));
	private final NumberSetting delay = add(new NumberSetting("Delay", 1, 0, 6, 1));
	private final BooleanSetting air = add(new BooleanSetting("Air fallback", false));
	private int cooldown;

	public Scaffold() {
		super("Scaffold", "Coloca bloques bajo tus pies al caminar/saltar (usa bloques del hotbar). Expand adelanta la colocación.", Category.WORLD);
	}

	@Override
	public void onTick() {
		LocalPlayer player = mc.player;
		if (mc.screen != null || mc.gameMode == null || player.isSpectator() || player.getAbilities().flying) {
			return;
		}
		if (cooldown > 0) {
			cooldown--;
			return;
		}
		int slot = WorldUtil.findBlockSlot(player);
		if (slot < 0) {
			return;
		}

		BlockPos base = player.blockPosition().below();
		if (WorldUtil.place(mc, player, base, slot, air.get())) {
			cooldown = delay.getInt();
			return;
		}

		int steps = expand.getInt();
		Vec3 motion = player.getDeltaMovement();
		double len = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
		if (steps <= 0 || len < 0.05) {
			return;
		}
		double dx = motion.x / len;
		double dz = motion.z / len;
		for (int i = 1; i <= steps; i++) {
			BlockPos ahead = base.offset((int) Math.round(dx * i), 0, (int) Math.round(dz * i));
			if (WorldUtil.place(mc, player, ahead, slot, air.get())) {
				cooldown = delay.getInt();
				return;
			}
		}
	}
}
