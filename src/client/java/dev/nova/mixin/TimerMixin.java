package dev.nova.mixin;

import dev.nova.module.movement.GameTimer;
import net.minecraft.client.Timer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Timer.class)
public abstract class TimerMixin {
	/** Timer: escala la hora que recibe el reloj del juego, así los ticks corren más rápido o más lento. */
	@ModifyVariable(method = "advanceTime", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
	private long nova$timer(long now) {
		return GameTimer.scale(now);
	}
}
