package dev.nova.mixin;

import dev.nova.module.movement.NoSlowdown;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
	/**
	 * NoSlowdown: justo antes de que se mueva el jugador (llamada a super.aiStep), deshacemos el x0.2 que
	 * el juego aplica al usar un ítem. Es un @Inject común (no @Redirect) para no chocar con MixinExtras.
	 */
	@Inject(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;aiStep()V"), require = 0)
	private void nova$noSlowItems(CallbackInfo ci) {
		NoSlowdown module = NoSlowdown.INSTANCE;
		LocalPlayer self = (LocalPlayer) (Object) this;
		if (module != null && module.isEnabled() && module.items() && self.isUsingItem() && !self.isPassenger()) {
			self.input.leftImpulse *= 5.0F;
			self.input.forwardImpulse *= 5.0F;
		}
	}
}
