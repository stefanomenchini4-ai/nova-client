package dev.nova.module.render;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.BooleanSetting;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

public class Esp extends Module {
	public static Esp INSTANCE;

	private final BooleanSetting players = add(new BooleanSetting("Players", true));
	private final BooleanSetting hostile = add(new BooleanSetting("Hostile", true));
	private final BooleanSetting animals = add(new BooleanSetting("Animals", false));

	public Esp() {
		super("ESP", "Contorno brillante en entidades, visible a través de paredes.", Category.RENDER);
		INSTANCE = this;
	}

	public boolean shouldGlow(Entity entity) {
		if (entity == mc.player) {
			return false;
		}
		if (entity instanceof Player) {
			return players.get();
		}
		if (entity instanceof Enemy) {
			return hostile.get();
		}
		if (entity instanceof Animal) {
			return animals.get();
		}
		return false;
	}
}
