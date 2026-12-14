package dev.nova.mixin;

import dev.nova.module.combat.AntiKnockback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	/** AntiKnockback: reduce la fuerza del empuje recibido antes de que se aplique. */
	@ModifyVariable(method = "knockback(DDD)V", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
	private double nova$antiKnockback(double strength) {
		if ((Object) this == Minecraft.getInstance().player) {
			AntiKnockback module = AntiKnockback.INSTANCE;
			if (module != null && module.isEnabled()) {
				return strength * (1.0 - module.reductionFraction());
			}
		}
		return strength;
	}
}
