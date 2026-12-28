package scribe.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import scribe.Scribe;

public record LibrarianReadingPayload(int entityId, boolean reading, ItemStack book) implements ScribePacket {
	public static final ResourceLocation TYPE = Scribe.id("librarian_reading");

	public static void register() {
		ScribeNet.register(TYPE, LibrarianReadingPayload.class, LibrarianReadingPayload::encode, LibrarianReadingPayload::decode);
	}

	public static void encode(LibrarianReadingPayload msg, FriendlyByteBuf buf) {
		buf.writeVarInt(msg.entityId());
		buf.writeBoolean(msg.reading());
		Buf.itemStack(buf, msg.book());
	}

	public static LibrarianReadingPayload decode(FriendlyByteBuf buf) {
		return new LibrarianReadingPayload(buf.readVarInt(), buf.readBoolean(), Buf.itemStack(buf));
	}

	@Override
	public ResourceLocation type() {
		return TYPE;
	}
}
