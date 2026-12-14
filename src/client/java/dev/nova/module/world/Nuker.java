package dev.nova.module.world;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.BooleanSetting;
import dev.nova.module.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;

/** Rompe automáticamente los bloques cercanos, del más cercano al más lejano. */
public class Nuker extends Module {
	private final NumberSetting range = add(new NumberSetting("Range", 4.0, 1.0, 5.5, 0.5));
	private final NumberSetting perTick = add(new NumberSetting("Blocks/tick (creativo)", 4, 1, 10, 1));
	private final BooleanSetting exposed = add(new BooleanSetting("Solo expuestos", true));
	private final BooleanSetting keepFloor = add(new BooleanSetting("No romper el piso", true));
	private final BlockBreaker breaker = new BlockBreaker();

	public Nuker() {
		super("Nuker", "Rompe los bloques cercanos solo. En supervivencia tarda lo mismo que a mano; en creativo rompe varios por tick.", Category.WORLD);
	}

	@Override
	public void onTick() {
		LocalPlayer player = mc.player;
		if (mc.screen != null || mc.gameMode == null || player.isSpectator()) {
			breaker.reset(mc);
			return;
		}
		breaker.tick(mc, player, range.get(), perTick.getInt(), exposed.get(), keepFloor.get(), state -> true);
	}

	@Override
	protected void onDisable() {
		breaker.reset(mc);
	}
}
