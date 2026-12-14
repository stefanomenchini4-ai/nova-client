package dev.nova.module.combat;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.BooleanSetting;
import dev.nova.module.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Carga con piedra luminosa y detona anclas de reaparición que YA colocaste cerca de tu objetivo (solo explotan
 * fuera del Nether). Verifica el daño estimado a vos antes de detonar. No coloca anclas por su cuenta.
 */
public class AutoAnchor extends Module {
	private final NumberSetting range = add(new NumberSetting("Range", 4.5, 2.0, 5.5, 0.5));
	private final NumberSetting targetRange = add(new NumberSetting("Target range", 8, 3, 12, 1));
	private final NumberSetting delay = add(new NumberSetting("Delay", 2, 0, 10, 1));
	private final NumberSetting minDamage = add(new NumberSetting("Min damage", 4, 1, 20, 1));
	private final NumberSetting maxSelf = add(new NumberSetting("Max self damage", 6, 1, 20, 1));
	private final BooleanSetting players = add(new BooleanSetting("Players", true));
	private final BooleanSetting hostile = add(new BooleanSetting("Hostile", true));
	private int cooldown;

	public AutoAnchor() {
		super("AutoAnchor", "Carga y detona anclas de reaparición ya colocadas cerca del objetivo (fuera del Nether).", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer player = mc.player;
		if (mc.screen != null || mc.gameMode == null || player.isSpectator() || !player.isAlive() || player.isShiftKeyDown()) {
			return;
		}
		if (cooldown > 0) {
			cooldown--;
			return;
		}
		if (mc.level.dimensionType().respawnAnchorWorks()) {
			return; // en el Nether las anclas no explotan
		}
		Entity found = Targets.nearest(player, mc.level, targetRange.get(), players.get(), hostile.get(), false);
		if (!(found instanceof LivingEntity target)) {
			return;
		}

		double r = range.get();
		int radius = (int) Math.ceil(r);
		BlockPos origin = player.blockPosition();
		Vec3 eye = player.getEyePosition();
		BlockPos bestPos = null;
		double bestScore = Double.NEGATIVE_INFINITY;

		for (int dx = -radius; dx <= radius; dx++) {
			for (int dy = -radius; dy <= radius; dy++) {
				for (int dz = -radius; dz <= radius; dz++) {
					BlockPos pos = origin.offset(dx, dy, dz);
					if (!mc.level.getBlockState(pos).is(Blocks.RESPAWN_ANCHOR)) {
						continue;
					}
					Vec3 center = Vec3.atCenterOf(pos);
					if (eye.distanceToSqr(center) > r * r) {
						continue;
					}
					double self = AutoCrystal.damage(center, player, 10.0);
					double dealt = AutoCrystal.damage(center, target, 10.0);
					double health = player.getHealth() + player.getAbsorptionAmount();
					if (dealt < minDamage.get() || self > maxSelf.get() || self >= health - 1.0) {
						continue;
					}
					double score = dealt - self;
					if (score > bestScore) {
						bestScore = score;
						bestPos = pos;
					}
				}
			}
		}
		if (bestPos == null) {
			return;
		}

		BlockState state = mc.level.getBlockState(bestPos);
		int charge = state.getValue(RespawnAnchorBlock.CHARGE);
		Inventory inventory = player.getInventory();
		int slot = -1;
		if (charge == 0) {
			for (int i = 0; i < 9; i++) {
				if (inventory.getItem(i).is(Items.GLOWSTONE)) {
					slot = i;
					break;
				}
			}
		} else if (!inventory.getItem(inventory.selected).is(Items.GLOWSTONE)) {
			slot = inventory.selected;
		} else {
			for (int i = 0; i < 9; i++) {
				if (!inventory.getItem(i).is(Items.GLOWSTONE)) {
					slot = i;
					break;
				}
			}
		}
		if (slot < 0) {
			return;
		}

		Vec3 hit = new Vec3(bestPos.getX() + 0.5, bestPos.getY() + 1.0, bestPos.getZ() + 0.5);
		int previous = inventory.selected;
		inventory.selected = slot;
		boolean ok = mc.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, new BlockHitResult(hit, Direction.UP, bestPos, false)).consumesAction();
		inventory.selected = previous;
		if (ok) {
			player.swing(InteractionHand.MAIN_HAND);
			cooldown = delay.getInt();
		}
	}
}
