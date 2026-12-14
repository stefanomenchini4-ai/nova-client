package dev.nova.module.render;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.NumberSetting;
import dev.nova.render.RenderUtil;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/** Dibuja una línea con el camino que fuiste recorriendo, para poder volver sobre tus pasos. */
public class Breadcrumbs extends Module {
	private final NumberSetting length = add(new NumberSetting("Length", 300, 50, 2000, 50));
	private final Deque<Vec3> points = new ArrayDeque<>();

	public Breadcrumbs() {
		super("Breadcrumbs", "Deja una línea con tu recorrido reciente (Length = cuántos puntos recuerda).", Category.RENDER);
	}

	@Override
	public void onTick() {
		Vec3 current = mc.player.position();
		if (points.isEmpty() || points.getLast().distanceToSqr(current) > 0.04) {
			points.addLast(current);
		}
		int max = length.getInt();
		while (points.size() > max) {
			points.removeFirst();
		}
	}

	@Override
	public void renderWorld(WorldRenderContext context) {
		if (points.size() < 2) {
			return;
		}
		List<double[]> segments = RenderUtil.newSegmentList();
		Vec3 previous = null;
		for (Vec3 point : points) {
			if (previous != null) {
				segments.add(new double[]{previous.x, previous.y + 0.05, previous.z, point.x, point.y + 0.05, point.z});
			}
			previous = point;
		}
		RenderUtil.drawLines(context, segments, 0.3F, 0.9F, 1.0F, 0.9F);
	}

	@Override
	protected void onDisable() {
		points.clear();
	}
}
