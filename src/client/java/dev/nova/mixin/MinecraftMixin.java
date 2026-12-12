package dev.nova.mixin;

import dev.nova.module.render.Esp;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
	/** ESP: hace que las entidades elegidas se dibujen con contorno brillante (visible a través de paredes). */
	@Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true, require = 0)
	private void nova$esp(Entity entity, CallbackInfoReturnable<Boolean> cir) {
		Esp esp = Esp.INSTANCE;
		if (esp != null && esp.isEnabled() && esp.shouldGlow(entity)) {
			cir.setReturnValue(true);
		}
	}
}
