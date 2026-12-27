package scribe.compat;

import com.mojang.serialization.Codec;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;

/** Minimal factory replacing Fabric's AttachmentRegistry. */
public final class AttachmentRegistry {
	private AttachmentRegistry() {
	}

	public static <T> AttachmentType<T> createPersistent(ResourceLocation id, Codec<T> codec) {
		return new AttachmentType<>(id, codec);
	}

	public static <T> AttachmentType<T> create(ResourceLocation id, Consumer<Builder<T>> configurator) {
		Builder<T> builder = new Builder<>();
		configurator.accept(builder);
		return new AttachmentType<>(id, builder.codec);
	}

	public static final class Builder<T> {
		private Codec<T> codec;

		public Builder<T> persistent(Codec<T> codec) {
			this.codec = codec;
			return this;
		}

		public Builder<T> syncWith(Object streamCodec, Object predicate) {
			return this;
		}

		public Builder<T> copyOnDeath() {
			return this;
		}
	}
}
