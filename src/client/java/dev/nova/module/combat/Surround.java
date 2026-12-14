package dev.nova.module.combat;

import dev.nova.module.Category;
import dev.nova.module.Module;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Tapa los huecos a tu alrededor con bloques del hotbar para protegerte en una pelea.
 * Es una versión simple: solo rellena los 4 costados a la altura de tus pies. */
public class Surround extends Module {
	private static final Direction[] SIDES = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
	private int cooldown;

	public Surround() {
		super("Surround", "Coloca bloques a tu alrededor (versión simple, sin tapar arriba/abajo).", Category.COMBAT);
	}

	@Override
	public void onTick() {
		if (cooldown > 0) {
			cooldown--;
			return;
		}
		LocalPlayer player = mc.player;
		if (player.isSpectator()) {
			return;
		}
		int hotbarSlot = findBlockSlot(player);
		if (hotbarSlot < 0) {
			return;
		}
		BlockPos feet = player.blockPosition();
		for (Direction side : SIDES) {
			BlockPos target = feet.relative(side);
			if (!mc.level.getBlockState(target).getCollisionShape(mc.level, target).isEmpty()) {
				continue;
			}
			BlockPos support = target.below();
			if (!mc.level.getBlockState(support).isFaceSturdy(mc.level, support, Direction.UP)) {
				continue;
			}
			if (place(player, hotbarSlot, support)) {
				cooldown = 2;
				return;
			}
		}
	}

	private boolean place(LocalPlayer player, int hotbarSlot, BlockPos support) {
		int previous = player.getInventory().selected;
		player.getInventory().selected = hotbarSlot;
		Vec3 hitVec = new Vec3(support.getX() + 0.5, support.getY() + 1.0, support.getZ() + 0.5);
		BlockHitResult hit = new BlockHitResult(hitVec, Direction.UP, support, false);
		boolean success = mc.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, hit).consumesAction();
		player.getInventory().selected = previous;
		return success;
	}

	private static int findBlockSlot(LocalPlayer player) {
		for (int i = 0; i < 9; i++) {
			ItemStack stack = player.getInventory().getItem(i);
			if (stack.getItem() instanceof BlockItem && stack.getCount() > 0) {
				return i;
			}
		}
		return -1;
	}
}
