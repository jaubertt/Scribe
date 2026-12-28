package scribe.compat;

import com.mojang.serialization.Codec;
import org.jspecify.annotations.Nullable;

/** Minimal stand-in for the 26.3 data component key, used by the 1.20.1 NBT-backed compatibility layer. */
public record DataComponentType<T>(String name, @Nullable Codec<T> codec) {
	@Override
	public String toString() {
		return this.name;
	}
}
