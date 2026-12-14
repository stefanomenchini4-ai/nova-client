package dev.nova.module.render;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.BooleanSetting;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class XRay extends Module {
	public static XRay INSTANCE;

	private final BooleanSetting oresCommon = add(new BooleanSetting("Carbón/Cobre/Hierro", true));
	private final BooleanSetting oresPrecious = add(new BooleanSetting("Oro/Redstone/Lapis", true));
	private final BooleanSetting diamondsDebris = add(new BooleanSetting("Diamante/Esmeralda/Debris", true));
	private final BooleanSetting containers = add(new BooleanSetting("Cofres", true));
	private final BooleanSetting spawners = add(new BooleanSetting("Spawners", true));
	private final BooleanSetting netherOres = add(new BooleanSetting("Nether (oro/cuarzo)", true));

	private static final Set<Block> COMMON = set(Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE,
			Blocks.COPPER_ORE, Blocks.DEEPSLATE_COPPER_ORE, Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE);
	private static final Set<Block> PRECIOUS = set(Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE,
			Blocks.REDSTONE_ORE, Blocks.DEEPSLATE_REDSTONE_ORE, Blocks.LAPIS_ORE, Blocks.DEEPSLATE_LAPIS_ORE);
	private static final Set<Block> PRECIOUS2 = set(Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE,
			Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE, Blocks.ANCIENT_DEBRIS);
	private static final Set<Block> CONTAINERS = set(Blocks.CHEST, Blocks.TRAPPED_CHEST, Blocks.ENDER_CHEST, Blocks.BARREL);
	private static final Set<Block> SPAWNERS = set(Blocks.SPAWNER);
	private static final Set<Block> NETHER = set(Blocks.NETHER_GOLD_ORE, Blocks.NETHER_QUARTZ_ORE);

	private static Set<Block> set(Block... blocks) {
		return new HashSet<>(Arrays.asList(blocks));
	}

	public XRay() {
		super("XRay", "Solo muestra las categorías de bloques marcadas abajo. Combinalo con Fullbright.", Category.RENDER);
		INSTANCE = this;
	}

	public boolean isTarget(Block block) {
		if (oresCommon.get() && COMMON.contains(block)) return true;
		if (oresPrecious.get() && PRECIOUS.contains(block)) return true;
		if (diamondsDebris.get() && PRECIOUS2.contains(block)) return true;
		if (containers.get() && CONTAINERS.contains(block)) return true;
		if (spawners.get() && SPAWNERS.contains(block)) return true;
		return netherOres.get() && NETHER.contains(block);
	}

	@Override
	protected void onEnable() {
		mc.smartCull = false;
		reload();
	}

	@Override
	protected void onDisable() {
		mc.smartCull = true;
		reload();
	}

	private void reload() {
		if (mc.levelRenderer != null && mc.level != null) {
			mc.levelRenderer.allChanged();
		}
	}
}
