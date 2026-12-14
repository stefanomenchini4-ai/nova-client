package dev.nova.mixin;

import dev.nova.module.combat.NoMissDelay;
import dev.nova.module.combat.Reach;
import dev.nova.module.world.BlockBreaker;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public abstract class GameModeMixin {
	/** Reach: alcance para bloques. */
	@Inject(method = "getPickRange", at = @At("RETURN"), cancellable = true, require = 0)
	private void nova$reach(CallbackInfoReturnable<Float> cir) {
		Reach reach = Reach.INSTANCE;
		if (reach != null && reach.isEnabled()) {
			cir.setReturnValue((float) reach.distance());
		}
	}

	/** Reach: con alcance mayor a 3 el juego usa su alcance "largo" (6) también para entidades. */
	@Inject(method = "hasFarPickRange", at = @At("RETURN"), cancellable = true, require = 0)
	private void nova$farReach(CallbackInfoReturnable<Boolean> cir) {
		Reach reach = Reach.INSTANCE;
		if (reach != null && reach.isEnabled() && reach.distance() > 3.0) {
			cir.setReturnValue(true);
		}
	}

	/** NoMissDelay: sin pausa después de golpear al aire. */
	@Inject(method = "hasMissTime", at = @At("RETURN"), cancellable = true, require = 0)
	private void nova$noMissDelay(CallbackInfoReturnable<Boolean> cir) {
		NoMissDelay module = NoMissDelay.INSTANCE;
		if (module != null && module.isEnabled()) {
			cir.setReturnValue(false);
		}
	}

	/** Nuker/TileBreaker: el juego aborta el minado cuando no mantenés click; mientras minamos solos, lo evitamos. */
	@Inject(method = "stopDestroyBlock", at = @At("HEAD"), cancellable = true, require = 0)
	private void nova$keepDestroying(CallbackInfo ci) {
		if (BlockBreaker.keepAlive()) {
			ci.cancel();
		}
	}
}
