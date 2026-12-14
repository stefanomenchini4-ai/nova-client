package dev.nova.module.movement;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.NumberSetting;
import net.minecraft.client.CameraType;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * Cámara libre: tu personaje se queda quieto y la cámara vuela. Mirás con el mouse, te movés con WASD / espacio /
 * shift. Es solo la cámara de tu cliente: no ves nada que el servidor no te haya enviado ya.
 */
public class Freecam extends Module {
	public static Freecam INSTANCE;

	private final NumberSetting speed = add(new NumberSetting("Speed", 1.0, 0.1, 5.0, 0.1));

	private LocalPlayer owner;
	private Input savedInput;
	private CameraType savedType;
	private Vec3 pos;
	private Vec3 prev;

	public Freecam() {
		super("Freecam", "Cámara libre: tu personaje queda quieto y vos volás con la cámara.", Category.MOVEMENT);
		INSTANCE = this;
	}

	/** Posición de la cámara interpolada para el cuadro actual; null si Freecam no está activo. */
	public Vec3 cameraPos(float partialTick) {
		if (pos == null || prev == null) {
			return null;
		}
		return prev.lerp(pos, partialTick);
	}

	@Override
	protected void onEnable() {
		LocalPlayer player = mc.player;
		if (player == null) {
			return;
		}
		owner = player;
		pos = player.getEyePosition();
		prev = pos;
		savedInput = player.input;
		player.input = new Input();
		savedType = mc.options.getCameraType();
		// En tercera persona el juego dibuja a tu personaje; la posición de la cámara la pisa el mixin.
		mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
	}

	@Override
	protected void onDisable() {
		if (owner != null && mc.player == owner && savedInput != null) {
			owner.input = savedInput;
		}
		if (savedType != null) {
			mc.options.setCameraType(savedType);
		}
		owner = null;
		savedInput = null;
		savedType = null;
		pos = null;
		prev = null;
	}

	@Override
	public void onTick() {
		LocalPlayer player = mc.player;
		if (player != owner || pos == null) {
			setEnabled(false);
			return;
		}

		prev = pos;
		double yaw = Math.toRadians(player.getYRot());
		double pitch = Math.toRadians(player.getXRot());
		Vec3 forward = new Vec3(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
		Vec3 right = new Vec3(-Math.cos(yaw), 0.0, -Math.sin(yaw));

		double f = (mc.options.keyUp.isDown() ? 1 : 0) - (mc.options.keyDown.isDown() ? 1 : 0);
		double s = (mc.options.keyRight.isDown() ? 1 : 0) - (mc.options.keyLeft.isDown() ? 1 : 0);
		double v = (mc.options.keyJump.isDown() ? 1 : 0) - (mc.options.keyShift.isDown() ? 1 : 0);

		double sp = speed.get() * 0.8;
		pos = pos.add(forward.scale(f * sp)).add(right.scale(s * sp)).add(0.0, v * sp, 0.0);
	}
}
