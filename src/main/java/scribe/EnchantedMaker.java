package scribe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import scribe.compat.CustomData;
import scribe.compat.DataComponents;
import scribe.compat.ScribeComponents;
import org.jspecify.annotations.Nullable;

public record EnchantedMaker(@Nullable UUID id, String name) {
	public static final String KEY = Scribe.MOD_ID + ":maker";
	public static final Codec<EnchantedMaker> CODEC = RecordCodecBuilder.create(i -> i.group(
		Codec.STRING.optionalFieldOf("id").forGetter(maker -> Optional.ofNullable(maker.id() == null ? null : maker.id().toString())),
		Codec.STRING.optionalFieldOf("name", "").forGetter(EnchantedMaker::name)
	).apply(i, (id, name) -> new EnchantedMaker(id.map(s -> {
		try { return UUID.fromString(s); } catch (Exception e) { return null; }
	}).orElse(null), name)));

	public EnchantedMaker {
		name = name == null ? "" : name;
	}

	public static @Nullable EnchantedMaker of(ItemStack stack) {
		CustomData data = ScribeComponents.get(stack, DataComponents.CUSTOM_DATA);
		if (data == null || data.isEmpty()) {
			return null;
		}
		Tag tag = data.copyTag().get(KEY);
		EnchantedMaker maker = tag == null ? null : CODEC.parse(NbtOps.INSTANCE, tag).result().orElse(null);
		return maker == null || maker.name().isBlank() ? null : maker;
	}

	public static ItemStack stamp(ItemStack book, Player maker) {
		return stamp(book, maker.getUUID(), maker.getGameProfile().getName());
	}

	public static ItemStack stamp(ItemStack book, UUID id, String name) {
		if (book.isEmpty() || name.isBlank()) {
			return book;
		}
		CustomData.update(DataComponents.CUSTOM_DATA, book, tag -> {
			EnchantedMaker.CODEC.encodeStart(NbtOps.INSTANCE, new EnchantedMaker(id, name)).result().ifPresent(value -> tag.put(KEY, value));
			return tag;
		});
		return book;
	}
}
