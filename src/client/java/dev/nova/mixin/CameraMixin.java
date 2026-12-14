package dev.nova.mixin;

import dev.nova.module.movement.Freecam;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
	@Shadow
	protected abstract void setPosition(double x, double y, double z);

	/** Freecam: después de que el juego ubica la cámara, la movemos a la posición libre. */
	@Inject(method = "setup", at = @At("RETURN"), require = 0)
	private void nova$freecam(BlockGetter level, Entity entity, boolean detached, boolean thirdPersonReverse,
			float partialTick, CallbackInfo ci) {
		Freecam freecam = Freecam.INSTANCE;
		if (freecam != null && freecam.isEnabled()) {
			Vec3 pos = freecam.cameraPos(partialTick);
			if (pos != null) {
				setPosition(pos.x, pos.y, pos.z);
			}
		}
	}
}
