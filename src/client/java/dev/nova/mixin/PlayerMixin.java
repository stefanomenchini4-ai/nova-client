package dev.nova.mixin;

import dev.nova.module.movement.SafeWalk;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMixin {
	/** SafeWalk: el juego frena en los bordes cuando "te estás agachando al borde"; lo activamos siempre. */
	@Inject(method = "isStayingOnGroundSurface", at = @At("HEAD"), cancellable = true, require = 0)
	private void nova$safeWalk(CallbackInfoReturnable<Boolean> cir) {
		SafeWalk safeWalk = SafeWalk.INSTANCE;
		if (safeWalk != null && safeWalk.isEnabled() && (Object) this == Minecraft.getInstance().player) {
			cir.setReturnValue(true);
		}
	}
}
