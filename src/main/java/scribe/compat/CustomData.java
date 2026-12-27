package scribe.compat;

import java.util.Objects;
import java.util.function.UnaryOperator;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/** 1.20.1 equivalent of 26.3's CustomData: a view over an item stack's custom NBT. */
public final class CustomData {
	public static final CustomData EMPTY = new CustomData(new CompoundTag());
	private final CompoundTag tag;

	private CustomData(CompoundTag tag) {
		this.tag = tag;
	}

	public static CustomData of(CompoundTag tag) {
		return tag.isEmpty() ? EMPTY : new CustomData(tag.copy());
	}

	public boolean isEmpty() {
		return this.tag.isEmpty();
	}

	public CompoundTag copyTag() {
		return this.tag.copy();
	}

	public static void update(DataComponentType<CustomData> type, ItemStack stack, UnaryOperator<CompoundTag> updater) {
		if (type != DataComponents.CUSTOM_DATA) {
			return;
		}
		ScribeComponents.updateCustomData(stack, updater);
	}

	@Override
	public boolean equals(Object object) {
		return object instanceof CustomData other && this.tag.equals(other.tag);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(this.tag);
	}
}
