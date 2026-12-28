package scribe.network;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import scribe.Scribe;

/** Forge networking facade replacing Fabric's PayloadTypeRegistry / ServerPlayNetworking / ClientPlayNetworking. */
public final class ScribeNet {
	private static final String PROTOCOL = "1";
	public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
		Scribe.id("main"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

	private static final Map<ResourceLocation, Entry<?>> ENTRIES = new HashMap<>();
	private static int nextId = 0;

	private ScribeNet() {
	}

	private static final class Entry<T extends ScribePacket> {
		final int id;
		final Class<T> clazz;
		final BiConsumer<T, FriendlyByteBuf> encoder;
		final Function<FriendlyByteBuf, T> decoder;
		BiConsumer<T, ServerPlayer> serverHandler;
		Consumer<T> clientHandler;

		Entry(int id, Class<T> clazz, BiConsumer<T, FriendlyByteBuf> encoder, Function<FriendlyByteBuf, T> decoder) {
			this.id = id;
			this.clazz = clazz;
			this.encoder = encoder;
			this.decoder = decoder;
		}
	}

	@SuppressWarnings("unchecked")
	private static <T extends ScribePacket> Entry<T> entry(ResourceLocation type) {
		return (Entry<T>) ENTRIES.get(type);
	}

	/** Registers a packet codec without a handler (used for shared payload definitions). */
	public static <T extends ScribePacket> void register(ResourceLocation type, Class<T> clazz,
		BiConsumer<T, FriendlyByteBuf> encoder, Function<FriendlyByteBuf, T> decoder) {
		if (ENTRIES.containsKey(type)) {
			throw new IllegalStateException("Duplicate Scribe packet: " + type);
		}
		ENTRIES.put(type, new Entry<>(nextId++, clazz, encoder, decoder));
	}

	public static <T extends ScribePacket> void registerServer(ResourceLocation type, BiConsumer<T, ServerPlayer> handler) {
		Entry<T> entry = entry(type);
		if (entry == null) {
			throw new IllegalStateException("Unregistered Scribe packet: " + type);
		}
		entry.serverHandler = handler;
	}

	public static <T extends ScribePacket> void registerClient(ResourceLocation type, Consumer<T> handler) {
		Entry<T> entry = entry(type);
		if (entry == null) {
			throw new IllegalStateException("Unregistered Scribe packet: " + type);
		}
		entry.clientHandler = handler;
	}

	/** Registers all codecs and handlers with the Forge channel. Called once during mod init. */
	@SuppressWarnings({"unchecked", "rawtypes"})
	public static void finalizeChannels() {
		for (Entry<?> raw : ENTRIES.values()) {
			Entry entry = raw;
			CHANNEL.messageBuilder(entry.clazz, entry.id, NetworkDirection.PLAY_TO_SERVER)
				.encoder(entry.encoder)
				.decoder(entry.decoder)
				.consumerMainThread((msg, context) -> {
					if (entry.serverHandler != null) {
						net.minecraftforge.network.NetworkEvent.Context ctx = ((java.util.function.Supplier<net.minecraftforge.network.NetworkEvent.Context>) context).get();
						ServerPlayer player = ctx.getSender();
						if (player != null) {
							entry.serverHandler.accept(msg, player);
						}
						ctx.setPacketHandled(true);
					}
				})
				.add();
			CHANNEL.messageBuilder(entry.clazz, entry.id, NetworkDirection.PLAY_TO_CLIENT)
				.encoder(entry.encoder)
				.decoder(entry.decoder)
				.consumerMainThread((msg, context) -> {
					if (entry.clientHandler != null) {
						entry.clientHandler.accept(msg);
						((java.util.function.Supplier<net.minecraftforge.network.NetworkEvent.Context>) context).get().setPacketHandled(true);
					}
				})
				.add();
		}
	}

	public static void send(ServerPlayer player, ScribePacket packet) {
		Entry<?> entry = ENTRIES.get(packet.type());
		if (entry != null) {
			CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
		}
	}

	public static void send(ScribePacket packet) {
		Entry<?> entry = ENTRIES.get(packet.type());
		if (entry != null) {
			CHANNEL.sendToServer(packet);
		}
	}

	public static boolean canSend(ServerPlayer player, ResourceLocation type) {
		return ENTRIES.containsKey(type) && CHANNEL.isRemotePresent(connectionOf(player));
	}

	public static boolean canSend(ResourceLocation type) {
		if (!ENTRIES.containsKey(type)) {
			return false;
		}
		Minecraft client = Minecraft.getInstance();
		Connection connection = client.getConnection() == null ? null : client.getConnection().getConnection();
		return connection != null && (CHANNEL.isRemotePresent(connection) || NetworkRegistry.canConnectToVanillaServer());
	}

	@SuppressWarnings("deprecation")
	private static Connection connectionOf(ServerPlayer player) {
		return player.connection != null ? player.connection.connection : null;
	}
}
