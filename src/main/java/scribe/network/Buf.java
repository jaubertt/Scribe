package scribe.network;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

/** FriendlyByteBuf serialization helpers replacing 26.3's StreamCodec / ByteBufCodecs combinators. */
public final class Buf {
	private Buf() {
	}

	public static String string(FriendlyByteBuf buf, int maxLen, String value) {
		buf.writeUtf(value, maxLen);
		return value;
	}

	public static String string(FriendlyByteBuf buf, int maxLen) {
		return buf.readUtf(maxLen);
	}

	public static <T> void list(FriendlyByteBuf buf, int maxCount, List<T> values, java.util.function.BiConsumer<FriendlyByteBuf, T> writer) {
		buf.writeVarInt(Math.min(values.size(), maxCount));
		for (int i = 0; i < Math.min(values.size(), maxCount); i++) {
			writer.accept(buf, values.get(i));
		}
	}

	public static <T> List<T> list(FriendlyByteBuf buf, int maxCount, Function<FriendlyByteBuf, T> reader) {
		int count = Math.min(buf.readVarInt(), maxCount);
		List<T> values = new ArrayList<>(count);
		for (int i = 0; i < count; i++) {
			values.add(reader.apply(buf));
		}
		return List.copyOf(values);
	}

	public static <T> void optional(FriendlyByteBuf buf, Optional<T> value, java.util.function.BiConsumer<FriendlyByteBuf, T> writer) {
		if (value.isPresent()) {
			buf.writeBoolean(true);
			writer.accept(buf, value.get());
		} else {
			buf.writeBoolean(false);
		}
	}

	public static <T> Optional<T> optional(FriendlyByteBuf buf, Function<FriendlyByteBuf, T> reader) {
		return buf.readBoolean() ? Optional.of(reader.apply(buf)) : Optional.empty();
	}

	public static <T> void codec(FriendlyByteBuf buf, Codec<T> codec, T value) {
		Tag tag = codec.encodeStart(NbtOps.INSTANCE, value).result().orElseThrow(() -> new IllegalArgumentException("Cannot encode packet value"));
		buf.writeNbt((CompoundTag) tag);
	}

	public static <T> T codec(FriendlyByteBuf buf, Codec<T> codec) {
		CompoundTag tag = buf.readNbt();
		if (tag == null) {
			throw new IllegalArgumentException("Missing packet NBT");
		}
		return codec.parse(NbtOps.INSTANCE, tag).result().orElseThrow(() -> new IllegalArgumentException("Cannot decode packet value"));
	}

	public static void blockPos(FriendlyByteBuf buf, BlockPos pos) {
		buf.writeBlockPos(pos);
	}

	public static BlockPos blockPos(FriendlyByteBuf buf) {
		return buf.readBlockPos();
	}

	public static void itemStack(FriendlyByteBuf buf, ItemStack stack) {
		buf.writeItem(stack);
	}

	public static ItemStack itemStack(FriendlyByteBuf buf) {
		return buf.readItem();
	}
}
