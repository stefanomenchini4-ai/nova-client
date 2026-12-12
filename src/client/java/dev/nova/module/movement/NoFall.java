package dev.nova.module.movement;

import dev.nova.module.Category;
import dev.nova.module.Module;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

public class NoFall extends Module {
	public NoFall() {
		super("NoFall", "Evita el daño por caída.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer player = mc.player;
		if (player.fallDistance > 2.5F && !player.getAbilities().flying && mc.getConnection() != null) {
			mc.getConnection().send(new ServerboundMovePlayerPacket.StatusOnly(true));
		}
	}
}
