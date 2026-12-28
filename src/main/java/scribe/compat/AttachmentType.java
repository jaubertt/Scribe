package scribe.compat;

import com.mojang.serialization.Codec;
import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.Nullable;

/** 1.20.1 equivalent of Fabric's AttachmentType, stored in entity/block-entity NBT. */
public final class AttachmentType<T> {
	private final ResourceLocation identifier;
	private final @Nullable Codec<T> codec;

	public AttachmentType(ResourceLocation identifier, @Nullable Codec<T> codec) {
		this.identifier = identifier;
		this.codec = codec;
	}

	public ResourceLocation identifier() {
		return this.identifier;
	}

	public @Nullable Codec<T> codec() {
		return this.codec;
	}
}
