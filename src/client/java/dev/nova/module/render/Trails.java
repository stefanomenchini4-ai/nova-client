package dev.nova.module.render;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.BooleanSetting;
import dev.nova.module.setting.NumberSetting;
import dev.nova.render.RenderUtil;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Dibuja el camino reciente de los mobs, como huellas que van dejando al moverse. */
public class Trails extends Module {
	private static final int SAMPLE_EVERY = 3;
	private static final int MAX_POINTS = 40;

	private final BooleanSetting hostile = add(new BooleanSetting("Hostile", true));
	private final BooleanSetting animals = add(new BooleanSetting("Animals", false));
	private final BooleanSetting players = add(new BooleanSetting("Players", false));
	private final NumberSetting range = add(new NumberSetting("Range", 32, 8, 64, 4));

	private final Map<Integer, Deque<Vec3>> trails = new HashMap<>();
	private int ticks;

	public Trails() {
		super("Trails", "Marca el camino reciente de enemigos (y animales/jugadores si los activás).", Category.RENDER);
	}

	private boolean matches(Entity entity) {
		if (entity instanceof Player) return players.get();
		if (entity instanceof Enemy) return hostile.get();
		if (entity instanceof Animal) return animals.get();
		return false;
	}

	@Override
	public void onTick() {
		ticks++;
		if (ticks % SAMPLE_EVERY == 0) {
			double r = range.get();
			for (Entity entity : mc.level.getEntities(mc.player, mc.player.getBoundingBox().inflate(r), this::matches)) {
				Deque<Vec3> deque = trails.computeIfAbsent(entity.getId(), id -> new ArrayDeque<>());
				deque.addLast(entity.position());
				while (deque.size() > MAX_POINTS) {
					deque.removeFirst();
				}
			}
		}
		if (ticks % 40 == 0) {
			trails.keySet().removeIf(id -> mc.level.getEntity(id) == null);
		}
	}

	@Override
	public void renderWorld(WorldRenderContext context) {
		if (trails.isEmpty()) {
			return;
		}
		List<double[]> segments = RenderUtil.newSegmentList();
		for (Deque<Vec3> points : trails.values()) {
			Vec3 previous = null;
			for (Vec3 point : points) {
				if (previous != null) {
					segments.add(new double[]{previous.x, previous.y + 0.05, previous.z, point.x, point.y + 0.05, point.z});
				}
				previous = point;
			}
		}
		RenderUtil.drawLines(context, segments, 1.0F, 0.6F, 0.1F, 0.8F);
	}

	@Override
	protected void onDisable() {
		trails.clear();
	}
}
