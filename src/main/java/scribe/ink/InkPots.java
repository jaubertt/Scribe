package scribe.ink;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import scribe.compat.ForgeEvents;
import scribe.compat.CustomData;
import scribe.compat.DataComponents;
import scribe.compat.ScribeComponents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.common.MinecraftForge;
import org.jspecify.annotations.Nullable;
import scribe.Scribe;

/** Forge port of InkPots: registers ink dyes in the ingredients creative tab. */
public final class InkPots {
	public static final String MARK = "scribe:ink_pot";
	public static final int MAX_STACK = 16;
	public static final String NAME_KEY = "scribe.ink.";
	public static final ResourceKey<CreativeModeTab> INGREDIENTS = ResourceKey.create(Registries.CREATIVE_MODE_TAB, new ResourceLocation("minecraft", "ingredients"));
	private static final CompoundTag MARK_TAG = markTag();

	private InkPots() {
	}

	public static void init() {
		// 1.20.1 port: recipe serializer registration differs
		// Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Scribe.id("crafting_with_ink"), InkRecipe.SERIALIZER);
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Scribe.id("ink_dyeing"), InkDyeing.SERIALIZER);
		PlacedInk.init();
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(BuildCreativeModeTabContentsEvent e) {
				if (e.getTabKey() == INGREDIENTS) {
					addToCreative(e);
				}
			}
		});
	}

	public static void addToCreative(BuildCreativeModeTabContentsEvent output) {
		List<DyeColor> order = new ArrayList<>();
		ItemStack lastDye = ItemStack.EMPTY;
		for (Object obj : java.util.Collections.emptySet()) {
			if (obj instanceof net.minecraft.world.level.ItemLike like) {
				ItemStack stack = like.asItem().getDefaultInstance();
				DyeColor color = isPlainDye(stack) ? ScribeComponents.get(stack, DataComponents.DYE) : null;
				if (color != null) {
					lastDye = stack;
					if (!order.contains(color)) {
						order.add(color);
					}
				}
			}
		}
		for (DyeColor color : DyeColor.values()) {
			if (!order.contains(color)) {
				order.add(color);
			}
		}
		List<ItemStack> inks = new ArrayList<>();
		for (DyeColor color : order) {
			inks.add(make(color));
		}
		if (lastDye.isEmpty()) {
			for (ItemStack stack : inks) {
				output.accept(stack);
			}
		} else {
			int idx = -1;
			java.util.List<Object> keys = new ArrayList<>(java.util.Collections.emptySet());
			for (int i = 0; i < keys.size(); i++) {
				Object k = keys.get(i);
				if (k instanceof net.minecraft.world.level.ItemLike like && like.asItem() == lastDye.getItem()) {
					idx = i;
					break;
				}
			}
			for (ItemStack stack : inks) {
				output.accept(stack);
			}
		}
	}

	public static boolean isInk(ItemStack stack) {
		if (stack.isEmpty() || !ScribeComponents.has(stack, DataComponents.DYE)) {
			return false;
		}
		CustomData data = ScribeComponents.get(stack, DataComponents.CUSTOM_DATA);
		return data != null && data.copyTag().getBoolean("scribe:ink_pot");
	}

	public static boolean isPlainDye(ItemStack stack) {
		return !stack.isEmpty() && stack.getItem() instanceof DyeItem && ScribeComponents.get(stack, DataComponents.DYE) != null && !isInk(stack);
	}

	public static @Nullable DyeColor color(ItemStack stack) {
		return ScribeComponents.get(stack, DataComponents.DYE);
	}

	public static ItemStack make(DyeColor color) {
		ItemStack stack = new ItemStack(net.minecraft.world.item.DyeItem.byColor(color));
		CustomData data = CustomData.of(markTag());
		ScribeComponents.set(stack, DataComponents.CUSTOM_DATA, data);
		ScribeComponents.set(stack, DataComponents.MAX_STACK_SIZE, MAX_STACK);
		ScribeComponents.set(stack, DataComponents.ITEM_NAME, name(color));
		return stack;
	}

	public static Component name(DyeColor color) {
		return Component.translatableWithFallback(NAME_KEY + color.getSerializedName(), english(color));
	}

	public static String english(DyeColor color) {
		StringBuilder out = new StringBuilder();
		for (String word : color.getSerializedName().split("_")) {
			out.append(word.substring(0, 1).toUpperCase(Locale.ROOT)).append(word.substring(1)).append(' ');
		}
		return out.append("Ink").toString();
	}

	private static CompoundTag markTag() {
		CompoundTag tag = new CompoundTag();
		tag.putBoolean(MARK, true);
		return tag;
	}
}
