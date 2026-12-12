package dev.nova.mixin;

import dev.nova.module.render.Zoom;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
	/** Zoom: divide el FOV del mundo (no el de la mano). */
	@Inject(method = "getFov", at = @At("RETURN"), cancellable = true, require = 0)
	private void nova$zoom(Camera camera, float partialTick, boolean useFovSetting, CallbackInfoReturnable<Double> cir) {
		Zoom zoom = Zoom.INSTANCE;
		if (useFovSetting && zoom != null && zoom.isEnabled()) {
			cir.setReturnValue(cir.getReturnValue() / zoom.factor());
		}
	}
}
