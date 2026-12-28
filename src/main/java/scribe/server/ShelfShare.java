package scribe.server;

import scribe.colors.BookColors;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

public record ShelfShare(List<Integer> dyes, List<ItemStack> books) {
	public static final String KEY = "scribe:shelf";
	public static final ShelfShare NOTHING = new ShelfShare(List.of(), List.of());
	public static final Codec<ShelfShare> CODEC = RecordCodecBuilder.create(fields -> fields.group(
		Codec.INT.listOf().optionalFieldOf("dyes", List.of()).forGetter(ShelfShare::dyes),
		ItemStack.CODEC.listOf().optionalFieldOf("books", List.of()).forGetter(ShelfShare::books)
	).apply(fields, ShelfShare::new));

	public static ShelfShare of(Container shelf, boolean withBooks) {
		List<Integer> dyes = new ArrayList<>(shelf.getContainerSize());
		List<ItemStack> books = withBooks ? new ArrayList<>(shelf.getContainerSize()) : List.of();
		for (int slot = 0; slot < shelf.getContainerSize(); slot++) {
			ItemStack stack = shelf.getItem(slot);
			dyes.add(BookColors.dyedOrZero(stack));
			if (withBooks) {
				books.add(BookPreview.of(stack));
			}
		}
		return new ShelfShare(dyes, books);
	}

	public static ShelfShare load(CompoundTag tag) {
		List<Integer> dyes = new ArrayList<>();
		List<ItemStack> books = new ArrayList<>();
		if (tag.contains(KEY, 10)) {
			CompoundTag dyeTag = tag.getCompound(KEY);
			if (dyeTag != null) {
				for (String key : dyeTag.getAllKeys()) {
					dyes.add(dyeTag.getInt(key));
				}
			}
		}
		if (tag.contains("books", 9)) {
			CompoundTag booksTag = tag.getCompound("books");
			if (booksTag != null) {
				for (String key : booksTag.getAllKeys()) {
					books.add(ItemStack.CODEC.parse(net.minecraft.nbt.NbtOps.INSTANCE, booksTag.getCompound(key)).orElse(ItemStack.EMPTY));
				}
			}
		}
		return new ShelfShare(dyes, books);
	}

	public static void save(CompoundTag tag, ShelfShare share, boolean withBooks) {
		CompoundTag dyeTag = new CompoundTag();
		for (int i = 0; i < share.dyes.size(); i++) {
			dyeTag.putInt("dye_" + i, share.dyes.get(i));
		}
		tag.put(KEY, dyeTag);
		if (withBooks) {
			CompoundTag booksTag = new CompoundTag();
			for (int i = 0; i < share.books.size(); i++) {
				booksTag.putString("book_" + i, share.books.get(i).getHoverName().getString());
			}
			tag.put("books", booksTag);
		}
	}

	public int dye(int slot) {
		return slot >= 0 && slot < this.dyes.size() ? this.dyes.get(slot) : 0;
	}

	public ItemStack book(int slot) {
		return slot >= 0 && slot < this.books.size() ? this.books.get(slot) : ItemStack.EMPTY;
	}
}