package scribe.api;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Scribe's own callback events (Forge port of the Fabric Event API definitions). */
public final class ScribeEvents {
	public static final BookSignedEvent BOOK_SIGNED = new BookSignedEvent();
	public static final BookEditedEvent BOOK_EDITED = new BookEditedEvent();

	private ScribeEvents() {
	}

	public static final class BookSignedEvent {
		private final List<BookSigned> listeners = new CopyOnWriteArrayList<>();

		public void register(BookSigned listener) {
			this.listeners.add(listener);
		}

		public BookSigned invoker() {
			return (player, book, lectern) -> {
				for (BookSigned listener : this.listeners) {
					listener.signed(player, book, lectern);
				}
			};
		}
	}

	public static final class BookEditedEvent {
		private final List<BookEdited> listeners = new CopyOnWriteArrayList<>();

		public void register(BookEdited listener) {
			this.listeners.add(listener);
		}

		public BookEdited invoker() {
			return (player, book, lectern) -> {
				for (BookEdited listener : this.listeners) {
					listener.edited(player, book, lectern);
				}
			};
		}
	}

	@FunctionalInterface
	public interface BookSigned {
		void signed(ServerPlayer player, ItemStack book, @Nullable BlockPos lectern);
	}

	@FunctionalInterface
	public interface BookEdited {
		void edited(ServerPlayer player, ItemStack book, @Nullable BlockPos lectern);
	}
}
