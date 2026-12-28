package scribe;
import scribe.compat.ScribeComponents;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.commands.Commands;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registry;
import scribe.compat.DataComponents;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.util.StringUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import scribe.compat.CustomData;
import scribe.compat.WrittenBookContent;
import org.jspecify.annotations.Nullable;

public record RealAuthor(@Nullable UUID id, String name, boolean penName) {
	public static final String KEY = Scribe.MOD_ID + ":author";
	public static final Codec<RealAuthor> CODEC = RecordCodecBuilder.create(i -> i.group(
			net.minecraft.core.UUIDUtil.STRING_CODEC.optionalFieldOf("id").forGetter(author -> Optional.ofNullable(author.id())),
		Codec.STRING.optionalFieldOf("name", "").forGetter(RealAuthor::name),
		Codec.BOOL.optionalFieldOf("pen_name", false).forGetter(RealAuthor::penName)
	).apply(i, (id, name, penName) -> new RealAuthor(id.orElse(null), name, penName)));

	public RealAuthor {
		name = name == null ? "" : name;
	}

	public static @Nullable RealAuthor of(ItemStack stack) {
		CustomData data = ScribeComponents.get(stack, DataComponents.CUSTOM_DATA);
		if (data == null || data.isEmpty()) {
			return null;
		}
		Tag tag = data.copyTag().get(KEY);
		return tag == null ? null : CODEC.parse(NbtOps.INSTANCE, tag).result().orElse(null);
	}

	public static boolean isPenName(ItemStack stack) {
		RealAuthor author = of(stack);
		return author != null && author.penName();
	}

	public static boolean isPenName(String shown, String realName) {
		return !shown.isBlank() && !shown.strip().equalsIgnoreCase(realName);
	}

	public static ItemStack stamp(ItemStack written, Player signer) {
		return stamp(written, signer.getUUID(), signer.getGameProfile().getName());
	}

	public static ItemStack stamp(ItemStack written, UUID id, String name) {
		WrittenBookContent content = ScribeComponents.get(written, DataComponents.WRITTEN_BOOK_CONTENT);
		if (content == null) {
			return written;
		}
		write(written, new RealAuthor(id, name, isPenName(content.author(), name)));
		return written;
	}

	private static void write(ItemStack stack, RealAuthor author) {
		CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> scribe.compat.NbtCodec.store(tag, KEY, CODEC, author));
	}

	public static void copyPenName(ItemStack from, ItemStack preview) {
		if (isPenName(from)) {
			write(preview, new RealAuthor(null, "", true));
		}
	}

	public static boolean isAuthor(ItemStack book, UUID player, String playerName) {
		RealAuthor author = of(book);
		if (author != null && author.id() != null) {
			return author.id().equals(player);
		}
		WrittenBookContent content = ScribeComponents.get(book, DataComponents.WRITTEN_BOOK_CONTENT);
		if (content == null || content.author().isBlank()) {
			return true;
		}
		return content.author().strip().equalsIgnoreCase(playerName);
	}

	public static boolean isAuthor(ItemStack book, Player player) {
		return isAuthor(book, player.getUUID(), player.getGameProfile().getName());
	}

	public static String realName(ItemStack book) {
		RealAuthor author = of(book);
		if (author != null && author.id() != null && !author.getName().isBlank()) {
			return author.getName();
		}
		WrittenBookContent content = ScribeComponents.get(book, DataComponents.WRITTEN_BOOK_CONTENT);
		return content == null ? "" : content.author();
	}

	public static boolean isOperator(Player player) {
		return player.hasPermissions(2); // LEVEL_GAMEMASTERS = 2
	}

	public static boolean guardsColor(ItemStack book) {
		return ScribeComponents.has(book, DataComponents.WRITTEN_BOOK_CONTENT);
	}

	public static boolean mayRecolor(ItemStack book, Player player) {
		return !guardsColor(book) || isAuthor(book, player) || isOperator(player);
	}

	public static boolean hasAuthor(ItemStack book) {
		if (!guardsColor(book)) {
			return false;
		}
		RealAuthor author = of(book);
		WrittenBookContent content = ScribeComponents.get(book, DataComponents.WRITTEN_BOOK_CONTENT);
		return (author != null && author.id() != null) || (content != null && !content.author().isBlank());
	}
}
