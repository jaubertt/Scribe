package scribe.compat;

import com.google.gson.JsonParseException;
import com.mojang.serialization.DataResult;
import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.alchemy.PotionUtils;
import scribe.compat.ItemEnchantments;
import org.jspecify.annotations.Nullable;

/**
 * 1.20.1 NBT-backed implementation of the data components Scribe relies on.
 * Vanilla-compatible fields (book pages/title/author, display name/lore/colour, stored enchantments)
 * are written to the tags vanilla 1.20.1 actually reads; Scribe-specific fields live under {@code scribe:}.
 */
public final class ScribeComponents {
	public static final String SCRIBE = "scribe";

	private ScribeComponents() {
	}

	public static <T> boolean has(ItemStack stack, DataComponentType<T> type) {
		if (stack.isEmpty()) {
			return false;
		}
		if (type == DataComponents.WRITTEN_BOOK_CONTENT) {
			return stack.is(Items.WRITTEN_BOOK);
		}
		if (type == DataComponents.WRITABLE_BOOK_CONTENT) {
			return stack.is(Items.WRITABLE_BOOK);
		}
		if (type == DataComponents.DYE) {
			return stack.getItem() instanceof DyeItem || hasScribe(stack, "dye");
		}
		if (type == DataComponents.POTION_CONTENTS) {
			return stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION);
		}
		return get(stack, type) != null;
	}

	public static <T> T getOrDefault(ItemStack stack, DataComponentType<T> type, T fallback) {
		T value = get(stack, type);
		return value == null ? fallback : value;
	}

	public static <T> @Nullable T get(ItemStack stack, DataComponentType<T> type) {
		if (stack.isEmpty()) {
			return null;
		}
		CompoundTag tag = stack.getTag();
		if (type == DataComponents.CUSTOM_DATA) {
			return cast(type, CustomData.of(tag == null ? new CompoundTag() : tag));
		}
		if (type == DataComponents.WRITTEN_BOOK_CONTENT) {
			return stack.is(Items.WRITTEN_BOOK) ? cast(type, readWritten(stack, tag)) : null;
		}
		if (type == DataComponents.WRITABLE_BOOK_CONTENT) {
			return stack.is(Items.WRITABLE_BOOK) ? cast(type, readWritable(tag)) : null;
		}
		if (type == DataComponents.DYED_COLOR) {
			Integer rgb = display(tag) == null ? null : peekInt(display(tag), ItemStack.TAG_COLOR);
			return rgb == null ? null : cast(type, new DyedItemColor(rgb, true));
		}
		if (type == DataComponents.CUSTOM_NAME) {
			CompoundTag display = display(tag);
			return display == null ? null : cast(type, readComponent(display.get(ItemStack.TAG_DISPLAY_NAME)));
		}
		if (type == DataComponents.ITEM_NAME) {
			return cast(type, readComponent(scribe(tag).get("item_name")));
		}
		if (type == DataComponents.LORE) {
			CompoundTag display = display(tag);
			return display == null ? null : cast(type, readLore(display.get(ItemStack.TAG_LORE)));
		}
		if (type == DataComponents.CUSTOM_MODEL_DATA) {
			return cast(type, CustomModelData.fromTag(scribe(tag).get("model_data")));
		}
		if (type == DataComponents.STORED_ENCHANTMENTS) {
			return tag == null || !tag.contains(ItemStack.TAG_ENCH, Tag.TAG_LIST)
				? null : cast(type, ItemEnchantments.of(stack));
		}
		if (type == DataComponents.ENCHANTMENTS) {
			return cast(type, ItemEnchantments.EMPTY);
		}
		if (type == DataComponents.DYE) {
			if (scribe(tag).contains("dye", Tag.TAG_STRING)) {
				return cast(type, DyeColor.byName(scribe(tag).getString("dye"), null));
			}
			return stack.getItem() instanceof DyeItem dye ? cast(type, dye.getDyeColor()) : null;
		}
		if (type == DataComponents.ITEM_MODEL) {
			String name = scribe(tag).getString("item_model");
			ResourceLocation id = name.isEmpty() ? null : ResourceLocation.tryParse(name);
			return cast(type, id);
		}
		if (type == DataComponents.MAX_STACK_SIZE) {
			return hasScribe(stack, "max_stack_size") ? cast(type, scribe(tag).getInt("max_stack_size")) : null;
		}
		if (type == DataComponents.RARITY) {
			String name = scribe(tag).getString("rarity");
			return name.isEmpty() ? null : cast(type, Rarity.valueOf(name.toUpperCase(java.util.Locale.ROOT)));
		}
		if (type == DataComponents.ENCHANTMENT_GLINT_OVERRIDE) {
			return hasScribe(stack, "glint") ? cast(type, scribe(tag).getBoolean("glint")) : null;
		}
		if (type == DataComponents.TOOLTIP_DISPLAY) {
			return hasScribe(stack, "hide_tooltip")
				? cast(type, new TooltipDisplay(scribe(tag).getBoolean("hide_tooltip"), java.util.Set.of())) : null;
		}
		if (type == DataComponents.POTION_CONTENTS) {
			return stack.is(Items.POTION) ? cast(type, new PotionContents(PotionUtils.getPotion(stack), List.of())) : null;
		}
		if (type == DataComponents.PROVIDES_TRIM_MATERIAL) {
			return hasScribe(stack, "trim_material") ? cast(type, scribe(tag).getBoolean("trim_material")) : null;
		}
		return null;
	}

	public static <T> T set(ItemStack stack, DataComponentType<T> type, @Nullable T value) {
		if (stack.isEmpty()) {
			return value;
		}
		if (type == DataComponents.CUSTOM_DATA) {
			if (value == null || ((CustomData) value).isEmpty()) {
				remove(stack, type);
			} else {
				CompoundTag root = stack.getOrCreateTag();
				CompoundTag incoming = ((CustomData) value).copyTag();
				for (String key : root.getAllKeys()) {
					root.remove(key);
				}
				root.merge(incoming);
			}
			return value;
		}
		if (value == null) {
			return remove(stack, type);
		}
		if (type == DataComponents.WRITTEN_BOOK_CONTENT) {
			writeWritten(stack, (WrittenBookContent) value);
		} else if (type == DataComponents.WRITABLE_BOOK_CONTENT) {
			writeWritable(stack, (WritableBookContent) value);
		} else if (type == DataComponents.DYED_COLOR) {
			display(stack.getOrCreateTag(), true).putInt(ItemStack.TAG_COLOR, ((DyedItemColor) value).rgb);
		} else if (type == DataComponents.CUSTOM_NAME) {
			writeComponent(display(stack.getOrCreateTag(), true), ItemStack.TAG_DISPLAY_NAME, (Component) value);
		} else if (type == DataComponents.ITEM_NAME) {
			writeComponent(scribe(stack.getOrCreateTag()), "item_name", (Component) value);
		} else if (type == DataComponents.LORE) {
			writeLore(display(stack.getOrCreateTag(), true), ItemStack.TAG_LORE, (ItemLore) value);
		} else if (type == DataComponents.CUSTOM_MODEL_DATA) {
			CustomModelData data = (CustomModelData) value;
			scribe(stack.getOrCreateTag()).put("model_data", data.toTag());
			stack.getOrCreateTag().putInt("CustomModelData", data.legacyValue());
		} else if (type == DataComponents.STORED_ENCHANTMENTS) {
			((ItemEnchantments) value).writeTo(stack);
		} else if (type == DataComponents.DYE) {
			scribe(stack.getOrCreateTag()).putString("dye", ((DyeColor) value).getSerializedName());
		} else if (type == DataComponents.ITEM_MODEL) {
			scribe(stack.getOrCreateTag()).putString("item_model", ((ResourceLocation) value).toString());
		} else if (type == DataComponents.MAX_STACK_SIZE) {
			scribe(stack.getOrCreateTag()).putInt("max_stack_size", (Integer) value);
		} else if (type == DataComponents.RARITY) {
			scribe(stack.getOrCreateTag()).putString("rarity", ((Rarity) value).getName());
		} else if (type == DataComponents.ENCHANTMENT_GLINT_OVERRIDE) {
			scribe(stack.getOrCreateTag()).putBoolean("glint", (Boolean) value);
		} else if (type == DataComponents.TOOLTIP_DISPLAY) {
			scribe(stack.getOrCreateTag()).putBoolean("hide_tooltip", ((TooltipDisplay) value).hideTooltip());
		} else if (type == DataComponents.PROVIDES_TRIM_MATERIAL) {
			scribe(stack.getOrCreateTag()).putBoolean("trim_material", (Boolean) value);
		}
		return value;
	}

	public static <T> @Nullable T remove(ItemStack stack, DataComponentType<T> type) {
		if (stack.isEmpty()) {
			return null;
		}
		T previous = get(stack, type);
		CompoundTag tag = stack.getTag();
		if (tag == null) {
			return previous;
		}
		if (type == DataComponents.WRITTEN_BOOK_CONTENT || type == DataComponents.WRITABLE_BOOK_CONTENT) {
			tag.remove("title");
			tag.remove("author");
			tag.remove("generation");
			tag.remove("resolved");
			tag.remove("pages");
			scribe(tag).remove("filtered_title");
			scribe(tag).remove("filtered_pages");
		} else if (type == DataComponents.DYED_COLOR) {
			CompoundTag display = display(tag, false);
			if (display != null) {
				display.remove(ItemStack.TAG_COLOR);
				cleanDisplay(tag, display);
			}
		} else if (type == DataComponents.CUSTOM_NAME || type == DataComponents.LORE) {
			CompoundTag display = display(tag, false);
			if (display != null) {
				display.remove(type == DataComponents.CUSTOM_NAME ? ItemStack.TAG_DISPLAY_NAME : ItemStack.TAG_LORE);
				cleanDisplay(tag, display);
			}
		} else if (type == DataComponents.CUSTOM_MODEL_DATA) {
			tag.remove("CustomModelData");
			scribe(tag).remove("model_data");
		} else if (type == DataComponents.STORED_ENCHANTMENTS) {
			tag.remove(ItemStack.TAG_ENCH);
		} else if (type == DataComponents.CUSTOM_DATA) {
			for (String key : tag.getAllKeys()) {
				if (!key.startsWith("scribe:") && !key.equals("CustomModelData")) {
					tag.remove(key);
				}
			}
		} else if (type == DataComponents.ITEM_NAME) {
			scribe(tag).remove("item_name");
		} else if (type == DataComponents.DYE) {
			scribe(tag).remove("dye");
		} else if (type == DataComponents.ITEM_MODEL) {
			scribe(tag).remove("item_model");
		} else if (type == DataComponents.MAX_STACK_SIZE) {
			scribe(tag).remove("max_stack_size");
		} else if (type == DataComponents.RARITY) {
			scribe(tag).remove("rarity");
		} else if (type == DataComponents.ENCHANTMENT_GLINT_OVERRIDE) {
			scribe(tag).remove("glint");
		} else if (type == DataComponents.TOOLTIP_DISPLAY) {
			scribe(tag).remove("hide_tooltip");
		} else if (type == DataComponents.PROVIDES_TRIM_MATERIAL) {
			scribe(tag).remove("trim_material");
		}
		return previous;
	}

	public static <T> void copyFrom(ItemStack target, DataComponentType<T> type, ItemStack source) {
		T value = get(source, type);
		if (value == null) {
			remove(target, type);
		} else {
			set(target, type, value);
		}
	}

	public static void updateCustomData(ItemStack stack, UnaryOperator<CompoundTag> updater) {
		if (stack.isEmpty()) {
			return;
		}
		CompoundTag root = stack.getOrCreateTag();
		CompoundTag result = updater.apply(root);
		if (result != root) {
			for (String key : root.getAllKeys()) {
				root.remove(key);
			}
			root.merge(result);
		}
		cleanEmpty(stack);
	}

	private static @Nullable CompoundTag display(@Nullable CompoundTag tag) {
		return display(tag, false);
	}

	private static CompoundTag display(CompoundTag tag, boolean create) {
		if (create) {
			return tag.getCompound(ItemStack.TAG_DISPLAY);
		}
		return tag.contains(ItemStack.TAG_DISPLAY, Tag.TAG_COMPOUND) ? tag.getCompound(ItemStack.TAG_DISPLAY) : null;
	}

	private static void cleanDisplay(CompoundTag root, CompoundTag display) {
		if (display.isEmpty()) {
			root.remove(ItemStack.TAG_DISPLAY);
		}
	}

	private static CompoundTag scribe(@Nullable CompoundTag tag) {
		return tag == null ? new CompoundTag() : tag.getCompound(SCRIBE);
	}

	private static boolean hasScribe(ItemStack stack, String key) {
		CompoundTag tag = stack.getTag();
		return tag != null && tag.contains(SCRIBE, Tag.TAG_COMPOUND) && tag.getCompound(SCRIBE).contains(key);
	}

	private static @Nullable Integer peekInt(@Nullable CompoundTag tag, String key) {
		return tag != null && tag.contains(key, Tag.TAG_INT) ? tag.getInt(key) : null;
	}

	private static void cleanEmpty(ItemStack stack) {
		CompoundTag tag = stack.getTag();
		if (tag != null && tag.isEmpty()) {
			stack.setTag(null);
		}
	}

	private static @Nullable Component readComponent(@Nullable Tag tag) {
		if (tag == null) {
			return null;
		}
		try {
			return Component.CODEC.parse(NbtOps.INSTANCE, tag).result().orElse(null);
		} catch (JsonParseException | RuntimeException ignored) {
			return Component.literal(tag.getAsString());
		}
	}

	private static void writeComponent(CompoundTag tag, String key, Component component) {
		DataResult<Tag> encoded = Component.CODEC.encodeStart(NbtOps.INSTANCE, component);
		encoded.result().ifPresent(value -> tag.put(key, value));
	}

	private static ItemLore readLore(@Nullable Tag tag) {
		if (!(tag instanceof ListTag list)) {
			return ItemLore.EMPTY;
		}
		List<Component> lines = new ArrayList<>();
		for (Tag entry : list) {
			Component line = readComponent(entry);
			if (line != null) {
				lines.add(line);
			}
		}
		return new ItemLore(lines);
	}

	private static void writeLore(CompoundTag tag, String key, ItemLore lore) {
		ListTag list = new ListTag();
		for (Component line : lore.lines()) {
			Component.CODEC.encodeStart(NbtOps.INSTANCE, line).result().ifPresent(list::add);
		}
		tag.put(key, list);
	}

	private static WrittenBookContent readWritten(ItemStack stack, @Nullable CompoundTag tag) {
		if (tag == null) {
			return new WrittenBookContent(Filterable.passThrough(""), "", 0, List.of(), false);
		}
		String title = tag.getString("title");
		String author = tag.getString("author");
		int generation = tag.getInt("generation");
		boolean resolved = tag.getBoolean("resolved");
		CompoundTag scribe = scribe(tag);
		Filterable<String> filterableTitle = scribe.contains("filtered_title", Tag.TAG_STRING)
			? new Filterable<>(title, scribe.getString("filtered_title")) : Filterable.passThrough(title);
		ListTag pages = tag.getList("pages", Tag.TAG_STRING);
		ListTag filteredPages = scribe.contains("filtered_pages", Tag.TAG_LIST)
			? scribe.getList("filtered_pages", Tag.TAG_STRING) : null;
		List<Filterable<Component>> content = new ArrayList<>(pages.size());
		for (int i = 0; i < pages.size(); i++) {
			Component raw = readComponent(pages.get(i));
			Component filtered = filteredPages != null && i < filteredPages.size() ? readComponent(filteredPages.get(i)) : null;
			content.add(new Filterable<>(raw == null ? Component.empty() : raw, filtered));
		}
		return new WrittenBookContent(filterableTitle, author, generation, content, resolved);
	}

	private static void writeWritten(ItemStack stack, WrittenBookContent content) {
		CompoundTag tag = stack.getOrCreateTag();
		tag.putString("title", content.title().raw());
		tag.putString("author", content.author());
		tag.putInt("generation", content.generation());
		tag.putBoolean("resolved", content.resolved());
		ListTag pages = new ListTag();
		ListTag filtered = new ListTag();
		boolean hasFiltered = false;
		for (Filterable<Component> page : content.pages()) {
			Component.CODEC.encodeStart(NbtOps.INSTANCE, page.raw()).result().ifPresent(pages::add);
			if (page.filtered() != null) {
				Component.CODEC.encodeStart(NbtOps.INSTANCE, page.filtered()).result().ifPresent(filtered::add);
				hasFiltered = true;
			} else {
				filtered.add(StringTag.valueOf(""));
			}
		}
		tag.put("pages", pages);
		CompoundTag scribe = scribe(tag);
		if (content.title().filtered() != null && !content.title().filtered().equals(content.title().raw())) {
			scribe.putString("filtered_title", content.title().filtered());
		} else {
			scribe.remove("filtered_title");
		}
		if (hasFiltered) {
			scribe.put("filtered_pages", filtered);
		} else {
			scribe.remove("filtered_pages");
		}
		writeScribe(tag, scribe);
	}

	private static WritableBookContent readWritable(@Nullable CompoundTag tag) {
		if (tag == null) {
			return WritableBookContent.EMPTY;
		}
		ListTag pages = tag.getList("pages", Tag.TAG_STRING);
		CompoundTag scribe = scribe(tag);
		ListTag filteredPages = scribe.contains("filtered_pages", Tag.TAG_LIST)
			? scribe.getList("filtered_pages", Tag.TAG_STRING) : null;
		List<Filterable<String>> content = new ArrayList<>(pages.size());
		for (int i = 0; i < pages.size(); i++) {
			String raw = pages.getString(i);
			String filtered = filteredPages != null && i < filteredPages.size() ? filteredPages.getString(i) : null;
			content.add(filtered == null || filtered.isEmpty() ? Filterable.passThrough(raw) : new Filterable<>(raw, filtered));
		}
		return new WritableBookContent(content);
	}

	private static void writeWritable(ItemStack stack, WritableBookContent content) {
		CompoundTag tag = stack.getOrCreateTag();
		ListTag pages = new ListTag();
		ListTag filtered = new ListTag();
		boolean hasFiltered = false;
		for (Filterable<String> page : content.pages()) {
			pages.add(StringTag.valueOf(page.raw()));
			if (page.filtered() != null && !page.filtered().isEmpty()) {
				filtered.add(StringTag.valueOf(page.filtered()));
				hasFiltered = true;
			} else {
				filtered.add(StringTag.valueOf(""));
			}
		}
		tag.put("pages", pages);
		CompoundTag scribe = scribe(tag);
		if (hasFiltered) {
			scribe.put("filtered_pages", filtered);
		} else {
			scribe.remove("filtered_pages");
		}
		writeScribe(tag, scribe);
	}

	private static void writeScribe(CompoundTag root, CompoundTag scribe) {
		if (scribe.isEmpty()) {
			root.remove(SCRIBE);
		} else {
			root.put(SCRIBE, scribe);
		}
	}

	@SuppressWarnings("unchecked")
	private static <T> @Nullable T cast(DataComponentType<T> type, Object value) {
		return (T) value;
	}
}
