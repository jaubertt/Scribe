package scribe.compat;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Rarity;
import scribe.compat.ItemEnchantments;

/** Component keys equivalent to the ones Scribe uses on 26.3, mapped to 1.20.1 item NBT by {@link ScribeComponents}. */
public final class DataComponents {
	private static final Codec<Component> COMPONENT_CODEC = Codec.STRING.xmap(
		s -> {
			Component c = Component.Serializer.fromJson(s);
			return c == null ? Component.empty() : c;
		},
		Component.Serializer::toJson
	);

	public static final DataComponentType<WrittenBookContent> WRITTEN_BOOK_CONTENT = new DataComponentType<>("written_book_content", null);
	public static final DataComponentType<WritableBookContent> WRITABLE_BOOK_CONTENT = new DataComponentType<>("writable_book_content", null);
	public static final DataComponentType<CustomData> CUSTOM_DATA = new DataComponentType<>("custom_data", CompoundTag.CODEC.xmap(CustomData::of, CustomData::copyTag));
	public static final DataComponentType<DyedItemColor> DYED_COLOR = new DataComponentType<>("dyed_color", null);
	public static final DataComponentType<Component> CUSTOM_NAME = new DataComponentType<>("custom_name", COMPONENT_CODEC);
	public static final DataComponentType<Component> ITEM_NAME = new DataComponentType<>("item_name", COMPONENT_CODEC);
	public static final DataComponentType<ItemLore> LORE = new DataComponentType<>("lore", null);
	public static final DataComponentType<CustomModelData> CUSTOM_MODEL_DATA = new DataComponentType<>("custom_model_data", null);
	public static final DataComponentType<ItemEnchantments> STORED_ENCHANTMENTS = new DataComponentType<>("stored_enchantments", null);
	public static final DataComponentType<ItemEnchantments> ENCHANTMENTS = new DataComponentType<>("enchantments", null);
	public static final DataComponentType<DyeColor> DYE = new DataComponentType<>("dye", StringRepresentable.fromEnum(DyeColor::values));
	public static final DataComponentType<ResourceLocation> ITEM_MODEL = new DataComponentType<>("item_model", ResourceLocation.CODEC);
	public static final DataComponentType<Integer> MAX_STACK_SIZE = new DataComponentType<>("max_stack_size", Codec.INT);
	public static final DataComponentType<Rarity> RARITY = new DataComponentType<>("rarity", Codec.STRING.xmap(s -> Rarity.valueOf(s.toUpperCase(java.util.Locale.ROOT)), r -> r.name().toLowerCase(java.util.Locale.ROOT)));
	public static final DataComponentType<Boolean> ENCHANTMENT_GLINT_OVERRIDE = new DataComponentType<>("enchantment_glint_override", Codec.BOOL);
	public static final DataComponentType<TooltipDisplay> TOOLTIP_DISPLAY = new DataComponentType<>("tooltip_display", null);
	public static final DataComponentType<PotionContents> POTION_CONTENTS = new DataComponentType<>("potion_contents", null);
	public static final DataComponentType<Boolean> PROVIDES_TRIM_MATERIAL = new DataComponentType<>("provides_trim_material", Codec.BOOL);

	private DataComponents() {
	}
}
