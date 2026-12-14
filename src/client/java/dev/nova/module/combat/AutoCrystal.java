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
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Coloca cristales del fin sobre obsidiana/bedrock cerca de tu objetivo y los rompe, siempre que el daño estimado
 * al objetivo sea suficiente y el que te llega a vos quede por debajo del máximo que elijas.
 * La estimación asume explosión sin bloques en el medio ni armadura (es conservadora para vos).
 */
public class AutoCrystal extends Module {
	private final NumberSetting range = add(new NumberSetting("Range", 4.5, 2.0, 5.5, 0.5));
	private final NumberSetting targetRange = add(new NumberSetting("Target range", 8, 3, 12, 1));
	private final NumberSetting delay = add(new NumberSetting("Delay", 2, 0, 10, 1));
	private final NumberSetting minDamage = add(new NumberSetting("Min damage", 4, 1, 20, 1));
	private final NumberSetting maxSelf = add(new NumberSetting("Max self damage", 6, 1, 20, 1));
	private final BooleanSetting place = add(new BooleanSetting("Place", true));
	private final BooleanSetting breaks = add(new BooleanSetting("Break", true));
	private final BooleanSetting players = add(new BooleanSetting("Players", true));
	private final BooleanSetting hostile = add(new BooleanSetting("Hostile", true));
	private int cooldown;

	public AutoCrystal() {
		super("AutoCrystal", "Pone y rompe cristales del fin cerca del objetivo si el daño a vos queda bajo tu máximo.", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer player = mc.player;
		if (mc.screen != null || mc.gameMode == null || player.isSpectator() || !player.isAlive()) {
			return;
		}
		if (cooldown > 0) {
			cooldown--;
			return;
		}
		Entity found = Targets.nearest(player, mc.level, targetRange.get(), players.get(), hostile.get(), false);
		if (!(found instanceof LivingEntity target)) {
			return;
		}

		if (breaks.get() && breakCrystal(player, target)) {
			cooldown = delay.getInt();
			return;
		}
		if (place.get() && placeCrystal(player, target)) {
			cooldown = delay.getInt();
		}
	}

	private boolean breakCrystal(LocalPlayer player, LivingEntity target) {
		double r = range.get();
		EndCrystal best = null;
		double bestScore = Double.NEGATIVE_INFINITY;
		for (EndCrystal crystal : mc.level.getEntitiesOfClass(EndCrystal.class, player.getBoundingBox().inflate(r))) {
			if (player.distanceToSqr(crystal) > r * r) {
				continue;
			}
			Vec3 center = crystal.position();
			double self = damage(center, player, 12.0);
			double dealt = damage(center, target, 12.0);
			if (!acceptable(player, self, dealt)) {
				continue;
			}
			double score = dealt - self;
			if (score > bestScore) {
				bestScore = score;
				best = crystal;
			}
		}
		if (best == null) {
			return false;
		}
		mc.gameMode.attack(player, best);
		player.swing(InteractionHand.MAIN_HAND);
		return true;
	}

	private boolean placeCrystal(LocalPlayer player, LivingEntity target) {
		InteractionHand hand;
		int slot = -1;
		Inventory inventory = player.getInventory();
		if (player.getOffhandItem().is(Items.END_CRYSTAL)) {
			hand = InteractionHand.OFF_HAND;
		} else {
			hand = InteractionHand.MAIN_HAND;
			for (int i = 0; i < 9; i++) {
				if (inventory.getItem(i).is(Items.END_CRYSTAL)) {
					slot = i;
					break;
				}
			}
			if (slot < 0) {
				return false;
			}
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
					if (!mc.level.getBlockState(pos).is(Blocks.OBSIDIAN) && !mc.level.getBlockState(pos).is(Blocks.BEDROCK)) {
						continue;
					}
					Vec3 top = new Vec3(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
					if (eye.distanceToSqr(top) > r * r || !mc.level.isEmptyBlock(pos.above())) {
						continue;
					}
					AABB space = new AABB(pos.getX(), pos.getY() + 1.0, pos.getZ(), pos.getX() + 1.0, pos.getY() + 3.0, pos.getZ() + 1.0);
					if (!mc.level.getEntities((Entity) null, space).isEmpty()) {
						continue;
					}
					double self = damage(top, player, 12.0);
					double dealt = damage(top, target, 12.0);
					if (!acceptable(player, self, dealt)) {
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
			return false;
		}

		Vec3 hit = new Vec3(bestPos.getX() + 0.5, bestPos.getY() + 1.0, bestPos.getZ() + 0.5);
		int previous = inventory.selected;
		if (slot >= 0) {
			inventory.selected = slot;
		}
		boolean ok = mc.gameMode.useItemOn(player, hand, new BlockHitResult(hit, Direction.UP, bestPos, false)).consumesAction();
		inventory.selected = previous;
		if (ok) {
			player.swing(hand);
		}
		return ok;
	}

	private boolean acceptable(LocalPlayer player, double self, double dealt) {
		double health = player.getHealth() + player.getAbsorptionAmount();
		return dealt >= minDamage.get() && self <= maxSelf.get() && self < health - 1.0;
	}

	/** Daño aproximado de una explosión de "diameter" (12 = cristal) sobre una entidad, sin bloques ni armadura. */
	static double damage(Vec3 center, LivingEntity entity, double diameter) {
		double distance = Math.sqrt(entity.distanceToSqr(center)) / diameter;
		if (distance > 1.0) {
			return 0.0;
		}
		double impact = 1.0 - distance;
		return (impact * impact + impact) / 2.0 * 7.0 * diameter + 1.0;
	}
}
