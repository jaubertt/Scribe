package scribe.compat;

import com.mojang.serialization.Codec;
import net.minecraft.resources.ResourceLocation;

/** 1.20.1 equivalent of Fabric's AttachmentType, stored in entity/block-entity NBT. */
public final class AttachmentType<T> {
	private final ResourceLocation identifier;
	private final Codec<T> codec;

	public AttachmentType(ResourceLocation identifier, Codec<T> codec) {
		this.identifier = identifier;
		this.codec = codec;
	}

	public ResourceLocation identifier() {
		return this.identifier;
	}

	public Codec<T> codec() {
		return this.codec;
	}
}
