package dev.nova.module.combat;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.NumberSetting;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;

public class Hitbox extends Module {
	public static Hitbox INSTANCE;

	private final NumberSetting size = add(new NumberSetting("Expand", 0.3, 0.1, 1.5, 0.05));

	public Hitbox() {
		super("Hitbox", "Agranda el área para apuntar a otras entidades.", Category.COMBAT);
		INSTANCE = this;
	}

	/** Cuánto se agranda el área de puntería de la entidad dada. */
	public float expansion(Entity entity) {
		if (entity == mc.player || !(entity instanceof LivingEntity) || entity instanceof ArmorStand) {
			return 0.0F;
		}
		return (float) size.get();
	}
}
