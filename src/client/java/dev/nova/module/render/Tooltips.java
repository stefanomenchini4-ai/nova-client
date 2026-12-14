package dev.nova.module.render;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.BooleanSetting;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;
import java.util.Locale;

/** Agrega datos útiles al texto que aparece al pasar el mouse sobre un ítem: durabilidad, ID y valor de comida. */
public class Tooltips extends Module {
	private final BooleanSetting durability = add(new BooleanSetting("Durability", true));
	private final BooleanSetting id = add(new BooleanSetting("Item ID", true));
	private final BooleanSetting food = add(new BooleanSetting("Food", true));

	public Tooltips() {
		super("Tooltips", "Muestra durabilidad, ID y valor de comida en el texto de los ítems.", Category.RENDER);
		ItemTooltipCallback.EVENT.register(this::append);
	}

	private void append(ItemStack stack, TooltipFlag flag, List<Component> lines) {
		if (!isEnabled() || stack.isEmpty()) {
			return;
		}
		if (durability.get() && stack.isDamageableItem()) {
			int left = stack.getMaxDamage() - stack.getDamageValue();
			lines.add(Component.literal("Durabilidad: " + left + "/" + stack.getMaxDamage()).withStyle(ChatFormatting.GRAY));
		}
		if (food.get() && stack.getItem().isEdible()) {
			FoodProperties properties = stack.getItem().getFoodProperties();
			if (properties != null) {
				float saturation = properties.getNutrition() * properties.getSaturationModifier() * 2.0F;
				lines.add(Component.literal(String.format(Locale.ROOT, "Comida: +%d hambre, +%.1f saturacion",
						properties.getNutrition(), saturation)).withStyle(ChatFormatting.GREEN));
			}
		}
		if (id.get()) {
			lines.add(Component.literal(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString()).withStyle(ChatFormatting.DARK_GRAY));
		}
	}
}
