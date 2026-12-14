package dev.nova.module.movement;

import dev.nova.module.Category;
import dev.nova.module.Module;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class WaterWalk extends Module {
	public WaterWalk() {
		super("WaterWalk", "Caminás por encima del agua en vez de hundirte.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer player = mc.player;
		if (player.isShiftKeyDown() || player.getAbilities().flying) {
			return;
		}
		BlockPos feet = BlockPos.containing(player.getX(), player.getY(), player.getZ());
		BlockState state = mc.level.getBlockState(feet);
		if (!state.getFluidState().is(FluidTags.WATER)) {
			return;
		}
		Vec3 motion = player.getDeltaMovement();
		if (motion.y < 0) {
			player.setDeltaMovement(motion.x, 0, motion.z);
		}
		double surface = feet.getY() + 1.0;
		if (player.getY() < surface) {
			player.setPos(player.getX(), surface, player.getZ());
		}
	}
}
