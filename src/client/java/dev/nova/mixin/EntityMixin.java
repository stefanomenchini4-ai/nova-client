package dev.nova.mixin;

import dev.nova.module.combat.Hitbox;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {
	/** Hitbox: agranda el área con la que apuntás a otras entidades. */
	@Inject(method = "getPickRadius", at = @At("RETURN"), cancellable = true, require = 0)
	private void nova$hitbox(CallbackInfoReturnable<Float> cir) {
		Hitbox hitbox = Hitbox.INSTANCE;
		if (hitbox != null && hitbox.isEnabled()) {
			cir.setReturnValue(cir.getReturnValue() + hitbox.expansion((Entity) (Object) this));
		}
	}
}
