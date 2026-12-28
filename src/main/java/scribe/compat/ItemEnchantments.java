package scribe.compat;

import com.mojang.serialization.Codec;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jspecify.annotations.Nullable;

/** 1.20.1 simplified enchantments holder. */
public record ItemEnchantments(Map<Enchantment, Integer> levels) {
	public static final ItemEnchantments EMPTY = new ItemEnchantments(Map.of());
	public static final Codec<ItemEnchantments> CODEC = Codec.unit(EMPTY);

	public static ItemEnchantments of(Map<Enchantment, Integer> levels) {
		return levels.isEmpty() ? EMPTY : new ItemEnchantments(Map.copyOf(levels));
	}

	public static ItemEnchantments fromTag(@Nullable CompoundTag tag) {
		if (tag == null || tag.isEmpty()) {
			return EMPTY;
		}
		Map<Enchantment, Integer> levels = new LinkedHashMap<>();
		for (String key : tag.getAllKeys()) {
			Enchantment ench = BuiltInRegistries.ENCHANTMENT.get(new ResourceLocation(key));
			if (ench != null) {
				levels.put(ench, tag.getInt(key));
			}
		}
		return of(levels);
	}

	public CompoundTag toTag() {
		CompoundTag tag = new CompoundTag();
		for (Map.Entry<Enchantment, Integer> entry : this.levels.entrySet()) {
			ResourceLocation id = BuiltInRegistries.ENCHANTMENT.getKey(entry.getKey());
			if (id != null) {
				tag.putInt(id.toString(), entry.getValue());
			}
		}
		return tag;
	}

	public boolean isEmpty() {
		return this.levels.isEmpty();
	}
}
