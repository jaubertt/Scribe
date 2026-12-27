package scribe.network;

import net.minecraft.resources.ResourceLocation;

/** A Scribe network message, sent through the Forge SimpleChannel. */
public interface ScribePacket {
	ResourceLocation type();
}
