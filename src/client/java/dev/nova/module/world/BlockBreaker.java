package dev.nova.module.world;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

/**
 * Rompe bloques cercanos usando el mismo mecanismo que un click normal (empezar/continuar a minar), así que en
 * supervivencia cada bloque tarda lo que tardaría a mano con esa herramienta. En creativo rompe varios por tick.
 */
public final class BlockBreaker {
	private static volatile boolean keepAlive;

	private BlockPos current;

	/** El mixin de MultiPlayerGameMode consulta esto para que el juego no cancele el minado que estamos haciendo. */
	public static boolean keepAlive() {
		return keepAlive;
	}

	public void reset(Minecraft mc) {
		current = null;
		keepAlive = false;
		if (mc.gameMode != null) {
			mc.gameMode.stopDestroyBlock();
		}
	}

	public void tick(Minecraft mc, LocalPlayer player, double range, int perTick, boolean exposedOnly,
			boolean keepFloor, Predicate<BlockState> filter) {
		List<BlockPos> candidates = collect(mc, player, range, exposedOnly, keepFloor, filter);
		if (candidates.isEmpty()) {
			current = null;
			keepAlive = false;
			return;
		}

		Vec3 eye = player.getEyePosition();
		if (player.isCreative()) {
			keepAlive = false;
			int count = Math.min(perTick, candidates.size());
			for (int i = 0; i < count; i++) {
				BlockPos pos = candidates.get(i);
				mc.gameMode.startDestroyBlock(pos, faceToward(eye, pos));
			}
			player.swing(InteractionHand.MAIN_HAND);
			return;
		}

		// Supervivencia: de a un bloque. Seguimos con el actual mientras siga siendo válido.
		BlockPos target = candidates.get(0);
		if (current != null && candidates.contains(current)) {
			target = current;
		}
		current = target;
		keepAlive = true;
		mc.gameMode.continueDestroyBlock(target, faceToward(eye, target));
		player.swing(InteractionHand.MAIN_HAND);
	}

	private static Direction faceToward(Vec3 eye, BlockPos pos) {
		Vec3 c = Vec3.atCenterOf(pos);
		return Direction.getNearest(eye.x - c.x, eye.y - c.y, eye.z - c.z);
	}

	private static List<BlockPos> collect(Minecraft mc, LocalPlayer player, double range, boolean exposedOnly,
			boolean keepFloor, Predicate<BlockState> filter) {
		double r = Math.min(range, WorldUtil.MAX_REACH);
		int radius = (int) Math.ceil(r);
		BlockPos origin = player.blockPosition();
		Vec3 eye = player.getEyePosition();
		double r2 = r * r;

		List<BlockPos> result = new ArrayList<>();
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dy = -radius; dy <= radius; dy++) {
				for (int dz = -radius; dz <= radius; dz++) {
					BlockPos pos = origin.offset(dx, dy, dz);
					if (eye.distanceToSqr(Vec3.atCenterOf(pos)) > r2) {
						continue;
					}
					if (keepFloor && pos.getY() < origin.getY()) {
						continue;
					}
					BlockState state = mc.level.getBlockState(pos);
					if (state.isAir() || !state.getFluidState().isEmpty()) {
						continue;
					}
					if (state.getDestroySpeed(mc.level, pos) < 0.0F) {
						continue;
					}
					if (!filter.test(state)) {
						continue;
					}
					if (exposedOnly && !exposed(mc, pos)) {
						continue;
					}
					result.add(pos);
				}
			}
		}
		result.sort(Comparator.comparingDouble(p -> eye.distanceToSqr(Vec3.atCenterOf(p))));
		return result;
	}

	private static boolean exposed(Minecraft mc, BlockPos pos) {
		for (Direction side : Direction.values()) {
			BlockPos neighbor = pos.relative(side);
			if (!mc.level.getBlockState(neighbor).isSolidRender(mc.level, neighbor)) {
				return true;
			}
		}
		return false;
	}
}
