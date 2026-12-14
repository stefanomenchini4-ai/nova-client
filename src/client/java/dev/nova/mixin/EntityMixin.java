package dev.nova.mixin;

import dev.nova.module.combat.Hitbox;
import dev.nova.module.movement.NoSlowdown;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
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

	/** NoSlowdown: las telarañas y similares no te frenan. */
	@Inject(method = "makeStuckInBlock", at = @At("HEAD"), cancellable = true, require = 0)
	private void nova$noWebs(BlockState state, Vec3 motionMultiplier, CallbackInfo ci) {
		NoSlowdown module = NoSlowdown.INSTANCE;
		if (module != null && module.isEnabled() && module.webs() && (Object) this == Minecraft.getInstance().player) {
			ci.cancel();
		}
	}

	/** NoSlowdown: el soul sand y la miel no te frenan. */
	@Inject(method = "getBlockSpeedFactor", at = @At("RETURN"), cancellable = true, require = 0)
	private void nova$noSlowBlocks(CallbackInfoReturnable<Float> cir) {
		NoSlowdown module = NoSlowdown.INSTANCE;
		if (module != null && module.isEnabled() && module.blocks() && (Object) this == Minecraft.getInstance().player
				&& cir.getReturnValue() < 1.0F) {
			cir.setReturnValue(1.0F);
		}
	}
}
