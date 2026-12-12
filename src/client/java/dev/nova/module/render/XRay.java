package dev.nova.module.render;

import dev.nova.module.Category;
import dev.nova.module.Module;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class XRay extends Module {
	public static XRay INSTANCE;

	private static final Set<Block> TARGETS = new HashSet<>(Arrays.asList(
			Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE,
			Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE,
			Blocks.COPPER_ORE, Blocks.DEEPSLATE_COPPER_ORE,
			Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE,
			Blocks.REDSTONE_ORE, Blocks.DEEPSLATE_REDSTONE_ORE,
			Blocks.LAPIS_ORE, Blocks.DEEPSLATE_LAPIS_ORE,
			Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE,
			Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE,
			Blocks.NETHER_GOLD_ORE, Blocks.NETHER_QUARTZ_ORE, Blocks.ANCIENT_DEBRIS,
			Blocks.SPAWNER, Blocks.CHEST, Blocks.TRAPPED_CHEST, Blocks.ENDER_CHEST));

	public XRay() {
		super("XRay", "Solo muestra minerales, spawners y cofres. Combinalo con Fullbright.", Category.RENDER);
		INSTANCE = this;
	}

	public boolean isTarget(Block block) {
		return TARGETS.contains(block);
	}

	@Override
	protected void onEnable() {
		mc.smartCull = false; // evita que se oculten las cuevas "cerradas"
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
