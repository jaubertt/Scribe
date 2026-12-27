package scribe.compat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import org.jspecify.annotations.Nullable;

/**
 * 1.20.1 equivalent of 26.3's structured CustomModelData.
 * Stored in {@code scribe:model_data} NBT; the integer {@code CustomModelData} tag is kept in sync
 * so 1.20.1 item model overrides can still select a base cover variant.
 */
public record CustomModelData(List<Float> floats, List<Boolean> flags, List<String> strings, List<Integer> colors) {
	public static final CustomModelData EMPTY = new CustomModelData(List.of(), List.of(), List.of(), List.of());

	public static final Codec<CustomModelData> CODEC = RecordCodecBuilder.create(i -> i.group(
		Codec.FLOAT.listOf().optionalFieldOf("floats", List.of()).forGetter(CustomModelData::floats),
		Codec.BOOL.listOf().optionalFieldOf("flags", List.of()).forGetter(CustomModelData::flags),
		Codec.STRING.listOf().optionalFieldOf("strings", List.of()).forGetter(CustomModelData::strings),
		Codec.INT.listOf().optionalFieldOf("colors", List.of()).forGetter(CustomModelData::colors)
	).apply(i, CustomModelData::new));

	public CustomModelData {
		floats = List.copyOf(floats);
		flags = List.copyOf(flags);
		strings = List.copyOf(strings);
		colors = List.copyOf(colors);
	}

	public @Nullable Boolean getBoolean(int index) {
		return index < this.flags.size() ? this.flags.get(index) : null;
	}

	public @Nullable String getString(int index) {
		return index < this.strings.size() ? this.strings.get(index) : null;
	}

	public @Nullable Float getFloat(int index) {
		return index < this.floats.size() ? this.floats.get(index) : null;
	}

	public @Nullable Integer getColor(int index) {
		return index < this.colors.size() ? this.colors.get(index) : null;
	}

	public CompoundTag toTag() {
		CompoundTag tag = new CompoundTag();
		ListTag floatsTag = new ListTag();
		for (float value : this.floats) {
			floatsTag.add(net.minecraft.nbt.FloatTag.valueOf(value));
		}
		ListTag flagsTag = new ListTag();
		for (boolean value : this.flags) {
			flagsTag.add(net.minecraft.nbt.ByteTag.valueOf(value));
		}
		ListTag stringsTag = new ListTag();
		for (String value : this.strings) {
			stringsTag.add(StringTag.valueOf(value));
		}
		ListTag colorsTag = new ListTag();
		for (int value : this.colors) {
			colorsTag.add(net.minecraft.nbt.IntTag.valueOf(value));
		}
		tag.put("floats", floatsTag);
		tag.put("flags", flagsTag);
		tag.put("strings", stringsTag);
		tag.put("colors", colorsTag);
		return tag;
	}

	public static @Nullable CustomModelData fromTag(@Nullable Tag tag) {
		if (!(tag instanceof CompoundTag compound)) {
			return null;
		}
		List<Float> floats = new java.util.ArrayList<>();
		for (Tag entry : compound.getList("floats", Tag.TAG_FLOAT)) {
			floats.add(((net.minecraft.nbt.FloatTag) entry).getAsFloat());
		}
		List<Boolean> flags = new java.util.ArrayList<>();
		for (Tag entry : compound.getList("flags", Tag.TAG_BYTE)) {
			flags.add(((net.minecraft.nbt.ByteTag) entry).getAsByte() != 0);
		}
		List<String> strings = new java.util.ArrayList<>();
		for (Tag entry : compound.getList("strings", Tag.TAG_STRING)) {
			strings.add(entry.getAsString());
		}
		List<Integer> colors = new java.util.ArrayList<>();
		for (Tag entry : compound.getList("colors", Tag.TAG_INT)) {
			colors.add(((net.minecraft.nbt.IntTag) entry).getAsInt());
		}
		return new CustomModelData(floats, flags, strings, colors);
	}

	/** Compact integer for vanilla 1.20.1 custom_model_data item overrides. */
	public int legacyValue() {
		int value = 0;
		for (int i = 0; i < this.flags.size() && i < 8; i++) {
			if (Boolean.TRUE.equals(this.flags.get(i))) {
				value |= 1 << i;
			}
		}
		return value + this.strings.size() * 16;
	}
}
