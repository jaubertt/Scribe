package scribe.compat;

import com.mojang.serialization.Codec;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/** 1.20.1 equivalent of 26.3's ItemEnchantments, keyed by enchantment holders. */
public final class ItemEnchantments {
	public static final ItemEnchantments EMPTY = new ItemEnchantments(Map.of());
	public static final Codec<ItemEnchantments> CODEC = Codec.unboundedMap(ResourceLocation.CODEC, Codec.INT)
		.xmap(ItemEnchantments::fromMap, ItemEnchantments::toMap);

	private static ItemEnchantments fromMap(Map<ResourceLocation, Integer> map) {
		Map<Holder<Enchantment>> levels = new LinkedHashMap<>();
		for (Map.Entry<ResourceLocation, Integer> entry : map.entrySet()) {
			BuiltInRegistries.ENCHANTMENT.getHolder(ResourceKey.create(Registries.ENCHANTMENT, entry.getKey()))
				.ifPresent(holder -> levels.put(holder, entry.getValue()));
		}
		return of(levels);
	}

	private static Map<ResourceLocation, Integer> toMap(ItemEnchantments enchantments) {
		Map<ResourceLocation, Integer> map = new LinkedHashMap<>();
		for (Map.Entry<Holder<Enchantment>, Integer> entry : enchantments.levels.entrySet()) {
			entry.getKey().unwrapKey().ifPresent(key -> map.put(key.location(), entry.getValue()));
		}
		return map;
	}

	private final Map<Holder<Enchantment>, Integer> levels;

	private ItemEnchantments(Map<Holder<Enchantment>, Integer> levels) {
		this.levels = Collections.unmodifiableMap(levels);
	}

	public static ItemEnchantments of(Map<Holder<Enchantment>, Integer> levels) {
		return levels.isEmpty() ? EMPTY : new ItemEnchantments(new LinkedHashMap<>(levels));
	}

	public static ItemEnchantments of(ItemStack stack) {
		Map<Holder<Enchantment>, Integer> levels = new LinkedHashMap<>();
		for (Map.Entry<Enchantment, Integer> entry : EnchantmentHelper.getEnchantments(stack).entrySet()) {
			levels.put(BuiltInRegistries.ENCHANTMENT.wrapAsHolder(entry.getKey()), entry.getValue());
		}
		return of(levels);
	}

	public void writeTo(ItemStack stack) {
		Map<Enchantment, Integer> plain = new LinkedHashMap<>();
		for (Map.Entry<Holder<Enchantment>, Integer> entry : this.levels.entrySet()) {
			plain.put(entry.getKey().value(), entry.getValue());
		}
		EnchantmentHelper.setEnchantments(plain, stack);
	}

	public int size() {
		return this.levels.size();
	}

	public boolean isEmpty() {
		return this.levels.isEmpty();
	}

	public int getLevel(Holder<Enchantment> enchantment) {
		return this.levels.getOrDefault(enchantment, 0);
	}

	public Set<Map.Entry<Holder<Enchantment>, Integer>> entrySet() {
		return this.levels.entrySet();
	}

	@Override
	public boolean equals(Object object) {
		return object instanceof ItemEnchantments other && this.levels.equals(other.levels);
	}

	@Override
	public int hashCode() {
		return this.levels.hashCode();
	}
}
