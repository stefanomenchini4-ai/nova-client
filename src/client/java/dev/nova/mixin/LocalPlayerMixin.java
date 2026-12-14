package dev.nova.mixin;

import dev.nova.module.movement.NoSlowdown;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
	/** NoSlowdown: dentro de aiStep, el juego te frena si "estás usando un ítem"; acá le decimos que no. */
	@Redirect(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z"), require = 0)
	private boolean nova$noSlowItems(LocalPlayer self) {
		NoSlowdown module = NoSlowdown.INSTANCE;
		if (module != null && module.isEnabled() && module.items()) {
			return false;
		}
		return self.isUsingItem();
	}
}
