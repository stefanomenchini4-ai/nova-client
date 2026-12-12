package dev.nova.mixin;

import dev.nova.module.render.XRay;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Block.class)
public abstract class BlockMixin {
	/** X-Ray: solo se dibujan las caras de los bloques de la lista; el resto se oculta. */
	@Inject(method = "shouldRenderFace", at = @At("HEAD"), cancellable = true, require = 0)
	private static void nova$xray(BlockState state, BlockGetter level, BlockPos pos, Direction face,
			BlockPos neighborPos, CallbackInfoReturnable<Boolean> cir) {
		XRay xray = XRay.INSTANCE;
		if (xray != null && xray.isEnabled()) {
			cir.setReturnValue(xray.isTarget(state.getBlock()));
		}
	}
}
