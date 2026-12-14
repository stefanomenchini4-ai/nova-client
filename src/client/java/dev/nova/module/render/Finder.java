package dev.nova.module.render;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.ListSetting;
import dev.nova.module.setting.NumberSetting;
import dev.nova.render.RenderUtil;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Escanea un radio alrededor tuyo buscando el bloque elegido y lo marca; útil para encontrar cofres, spawners o minerales puntuales. */
public class Finder extends Module {
	private static final List<String> TARGETS = Arrays.asList(
			"Diamante", "Esmeralda", "Ancient Debris", "Oro", "Hierro", "Cofre / Baúl", "Spawner", "Ender Chest");

	private final ListSetting target = add(new ListSetting("Buscar", TARGETS, 0));
	private final NumberSetting radius = add(new NumberSetting("Radius", 24, 8, 48, 4));

	private final List<BlockPos> matches = new ArrayList<>();
	private int ticks;

	public Finder() {
		super("Finder", "Busca el bloque elegido en un radio y lo marca en el mundo; mirá el HUD para la distancia.", Category.RENDER);
	}

	private boolean isTarget(Block block) {
		switch (target.get()) {
			case "Diamante": return block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE;
			case "Esmeralda": return block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE;
			case "Ancient Debris": return block == Blocks.ANCIENT_DEBRIS;
			case "Oro": return block == Blocks.GOLD_ORE || block == Blocks.DEEPSLATE_GOLD_ORE || block == Blocks.NETHER_GOLD_ORE;
			case "Hierro": return block == Blocks.IRON_ORE || block == Blocks.DEEPSLATE_IRON_ORE;
			case "Cofre / Baúl": return block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST || block == Blocks.BARREL;
			case "Spawner": return block == Blocks.SPAWNER;
			case "Ender Chest": return block == Blocks.ENDER_CHEST;
			default: return false;
		}
	}

	@Override
	public void onTick() {
		ticks++;
		if (ticks % 20 != 0) {
			return;
		}
		matches.clear();
		BlockPos center = mc.player.blockPosition();
		int r = radius.getInt();
		BlockPos min = center.offset(-r, -r, -r);
		BlockPos max = center.offset(r, r, r);
		for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
			if (isTarget(mc.level.getBlockState(pos).getBlock())) {
				matches.add(pos.immutable());
				if (matches.size() >= 64) {
					break;
				}
			}
		}
	}

	@Override
	public void renderWorld(WorldRenderContext context) {
		if (matches.isEmpty()) {
			return;
		}
		List<double[]> segments = RenderUtil.newSegmentList();
		for (BlockPos pos : matches) {
			RenderUtil.addBox(segments, new AABB(pos).inflate(0.03));
		}
		RenderUtil.drawLines(context, segments, 0.3F, 1.0F, 0.4F, 0.9F);
	}

	@Override
	public String hudExtra() {
		if (matches.isEmpty()) {
			return "0 encontrados";
		}
		double nearest = Double.MAX_VALUE;
		for (BlockPos pos : matches) {
			nearest = Math.min(nearest, Math.sqrt(mc.player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5)));
		}
		return matches.size() + " encontrados, el más cerca a " + String.format(Locale.ROOT, "%.0f", nearest) + "m";
	}
}
