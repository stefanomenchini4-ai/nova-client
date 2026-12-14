package dev.nova.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/**
 * Dibuja líneas en el mundo con el test de profundidad desactivado, para que se vean a través de paredes.
 * Pensado para ESP, tracers, trails y marcadores del buscador de bloques.
 */
public final class RenderUtil {
	private RenderUtil() {
	}

	/** Agrega las 12 aristas de una caja a la lista de segmentos (cada segmento: x1,y1,z1,x2,y2,z2). */
	public static void addBox(List<double[]> segments, AABB box) {
		double x0 = box.minX, y0 = box.minY, z0 = box.minZ;
		double x1 = box.maxX, y1 = box.maxY, z1 = box.maxZ;

		segments.add(new double[]{x0, y0, z0, x1, y0, z0});
		segments.add(new double[]{x1, y0, z0, x1, y0, z1});
		segments.add(new double[]{x1, y0, z1, x0, y0, z1});
		segments.add(new double[]{x0, y0, z1, x0, y0, z0});

		segments.add(new double[]{x0, y1, z0, x1, y1, z0});
		segments.add(new double[]{x1, y1, z0, x1, y1, z1});
		segments.add(new double[]{x1, y1, z1, x0, y1, z1});
		segments.add(new double[]{x0, y1, z1, x0, y1, z0});

		segments.add(new double[]{x0, y0, z0, x0, y1, z0});
		segments.add(new double[]{x1, y0, z0, x1, y1, z0});
		segments.add(new double[]{x1, y0, z1, x1, y1, z1});
		segments.add(new double[]{x0, y0, z1, x0, y1, z1});
	}

	public static List<double[]> newSegmentList() {
		return new ArrayList<>();
	}

	/** Dibuja todos los segmentos cargados en una sola tanda, ignorando qué hay delante. */
	public static void drawLines(WorldRenderContext context, List<double[]> segments, float r, float g, float b, float a) {
		if (segments.isEmpty()) {
			return;
		}
		PoseStack poseStack = context.matrixStack();
		Vec3 cam = context.camera().getPosition();

		poseStack.pushPose();
		poseStack.translate(-cam.x, -cam.y, -cam.z);
		Matrix4f matrix = poseStack.last().pose();

		RenderSystem.disableDepthTest();
		RenderSystem.disableCull();
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.lineWidth(2.0F);
		RenderSystem.setShader(GameRenderer::getPositionColorShader);

		Tesselator tesselator = Tesselator.getInstance();
		BufferBuilder buffer = tesselator.getBuilder();
		buffer.begin(VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION_COLOR);
		for (double[] seg : segments) {
			buffer.vertex(matrix, (float) seg[0], (float) seg[1], (float) seg[2]).color(r, g, b, a).endVertex();
			buffer.vertex(matrix, (float) seg[3], (float) seg[4], (float) seg[5]).color(r, g, b, a).endVertex();
		}
		BufferUploader.drawWithShader(buffer.end());

		RenderSystem.lineWidth(1.0F);
		RenderSystem.disableBlend();
		RenderSystem.enableCull();
		RenderSystem.enableDepthTest();
		poseStack.popPose();
	}

	/** Dibuja un pequeño bloque de texto flotando sobre una posición del mundo, siempre mirando a la cámara. */
	public static void drawLabel(WorldRenderContext context, Vec3 worldPos, List<String> lines, int textColor) {
		if (lines.isEmpty()) {
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		Font font = mc.font;
		Vec3 cam = context.camera().getPosition();
		PoseStack poseStack = context.matrixStack();
		MultiBufferSource.BufferSource buffer = context.consumers();
		if (buffer == null) {
			return;
		}

		poseStack.pushPose();
		poseStack.translate(worldPos.x - cam.x, worldPos.y - cam.y, worldPos.z - cam.z);
		poseStack.mulPose(context.camera().rotation());
		poseStack.scale(-0.025F, -0.025F, 0.025F);
		Matrix4f matrix = poseStack.last().pose();

		int lineHeight = 10;
		int startY = -(lines.size() * lineHeight);
		for (int i = 0; i < lines.size(); i++) {
			String line = lines.get(i);
			float textX = -font.width(line) / 2.0F;
			float textY = startY + i * lineHeight;
			font.drawInBatch(line, textX, textY, textColor, false, matrix, buffer,
					Font.DisplayMode.SEE_THROUGH, 0x60000000, 0xF000F0);
		}
		poseStack.popPose();
	}
}
