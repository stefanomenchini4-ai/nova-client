package dev.nova.module.world;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Ayudas compartidas por los módulos que colocan bloques. Respeta el alcance normal del juego (máx. ~5.5). */
public final class WorldUtil {
	public static final double MAX_REACH = 5.5;

	private WorldUtil() {
	}

	public static boolean replaceable(Minecraft mc, BlockPos pos) {
		BlockState state = mc.level.getBlockState(pos);
		return state.isAir() || state.canBeReplaced();
	}

	public static boolean isUsableBlock(ItemStack stack) {
		if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem item)) {
			return false;
		}
		return !(item.getBlock() instanceof FallingBlock) && !(item.getBlock() instanceof EntityBlock);
	}

	/** Slot del hotbar con un bloque "seguro" para construir; prefiere el que ya tenés en la mano. */
	public static int findBlockSlot(LocalPlayer player) {
		Inventory inventory = player.getInventory();
		if (isUsableBlock(inventory.getItem(inventory.selected))) {
			return inventory.selected;
		}
		for (int i = 0; i < 9; i++) {
			if (isUsableBlock(inventory.getItem(i))) {
				return i;
			}
		}
		return -1;
	}

	public static boolean inReach(LocalPlayer player, BlockPos pos, double range) {
		double r = Math.min(range, MAX_REACH);
		return player.getEyePosition().distanceToSqr(Vec3.atCenterOf(pos)) <= r * r;
	}

	/**
	 * Intenta colocar el bloque del slot dado en "target" apoyándolo contra algún vecino sólido.
	 * Si no hay vecino y airFallback está activo, lo coloca "en el aire" (el servidor vanilla lo permite
	 * para bloques que no necesitan soporte).
	 */
	public static boolean place(Minecraft mc, LocalPlayer player, BlockPos target, int slot, boolean airFallback) {
		if (!replaceable(mc, target) || !inReach(player, target, MAX_REACH)) {
			return false;
		}
		for (Direction side : Direction.values()) {
			BlockPos neighbor = target.relative(side);
			BlockState state = mc.level.getBlockState(neighbor);
			if (state.isAir() || state.canBeReplaced() || !state.getFluidState().isEmpty()) {
				continue;
			}
			Direction face = side.getOpposite();
			Vec3 hit = new Vec3(
					neighbor.getX() + 0.5 + face.getStepX() * 0.5,
					neighbor.getY() + 0.5 + face.getStepY() * 0.5,
					neighbor.getZ() + 0.5 + face.getStepZ() * 0.5);
			if (use(mc, player, slot, new BlockHitResult(hit, face, neighbor, false))) {
				return true;
			}
		}
		if (airFallback) {
			return placeInAir(mc, player, target, slot);
		}
		return false;
	}

	/** Coloca el bloque directamente en una posición vacía, sin apoyo. */
	public static boolean placeInAir(Minecraft mc, LocalPlayer player, BlockPos target, int slot) {
		if (!replaceable(mc, target) || !inReach(player, target, MAX_REACH)) {
			return false;
		}
		return use(mc, player, slot, new BlockHitResult(Vec3.atCenterOf(target), Direction.UP, target, false));
	}

	private static boolean use(Minecraft mc, LocalPlayer player, int slot, BlockHitResult hit) {
		Inventory inventory = player.getInventory();
		int previous = inventory.selected;
		inventory.selected = slot;
		boolean success = mc.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, hit).consumesAction();
		inventory.selected = previous;
		if (success) {
			player.swing(InteractionHand.MAIN_HAND);
		}
		return success;
	}
}
