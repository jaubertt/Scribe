package scribe.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import scribe.compat.ForgeEvents;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jspecify.annotations.Nullable;
import scribe.Scribe;

/** Forge 1.20.1 port: reloads book data packs. */
public final class ScribeBooks {
	private static volatile Map<ResourceLocation, ItemStack> books = Map.of();
	private static volatile Map<ResourceLocation, List<BookData.Found>> found = Map.of();

	private ScribeBooks() {
	}

	public static void init() {
		ForgeEvents.onAddReloadListener(Reader::new);
		// Loot function type registration is 1.20.1-specific; handled separately if needed.
	}

	public static @Nullable ItemStack book(ResourceLocation id) {
		ItemStack book = books.get(id);
		return book == null ? null : book.copy();
	}

	public static Set<ResourceLocation> ids() {
		return new TreeSet<>(books.keySet());
	}

	public static Map<ResourceLocation, List<ResourceLocation>> foundIn() {
		return Map.of();
	}

	public static void set(Map<ResourceLocation, ItemStack> newBooks, List<BookData.Found> newFound) {
		books = Map.copyOf(newBooks);
		found = Map.of();
	}

	static void addFound(LootTable table, LootContext context, List<ItemStack> drops) {
		// 1.20.1 port: loot table key tracking not available.
	}

	private static final class Reader implements PreparableReloadListener {
		record Read(Map<ResourceLocation, ItemStack> books, List<BookData.Found> found) {
		}

		@Override
		public CompletableFuture<Void> reload(PreparationBarrier barrier, ResourceManager manager, ProfilerFiller preparationsProfiler, ProfilerFiller reloadProfiler, Executor backgroundExecutor, Executor gameExecutor) {
			CompletableFuture<Read> prepared = CompletableFuture.supplyAsync(() -> prepare(manager), backgroundExecutor);
			return prepared.thenCompose(barrier::wait).thenAcceptAsync(read -> apply(read), gameExecutor);
		}

		protected Read prepare(ResourceManager manager) {
			Map<ResourceLocation, ItemStack> read = new LinkedHashMap<>();
			for (Map.Entry<ResourceLocation, Resource> file : manager.listResources(BookData.BOOKS, id -> id.getPath().endsWith(".json")).entrySet()) {
				ResourceLocation id = idOf(file.getKey(), BookData.BOOKS);
				JsonElement json = json(file.getKey(), file.getValue());
				if (json != null) {
					BookData.readBook(json, null).resultOrPartial(error -> Scribe.LOGGER.warn("Book {} ({}) left out: {}", id, file.getKey(), error))
						.ifPresent(book -> read.put(id, book));
				}
			}
			List<BookData.Found> foundBooks = new ArrayList<>();
			for (Map.Entry<ResourceLocation, Resource> file : manager.listResources(BookData.FOUND, id -> id.getPath().endsWith(".json")).entrySet()) {
				JsonElement json = json(file.getKey(), file.getValue());
				if (json != null) {
					BookData.readFound(json).resultOrPartial(error -> Scribe.LOGGER.warn("Found book {} left out: {}", file.getKey(), error)).ifPresent(entry -> {
						if (!read.containsKey(entry.book())) {
							Scribe.LOGGER.warn("Found book {} names {}, which no data pack has", file.getKey(), entry.book());
						}
						foundBooks.add(entry);
					});
				}
			}
			return new Read(read, foundBooks);
		}

		protected void apply(Read read) {
			set(read.books(), read.found());
			if (!read.books().isEmpty()) {
				Scribe.LOGGER.info("Books from data packs: {}, found in loot tables: {}", read.books().size(), read.found().size());
			}
		}

		private static @Nullable JsonElement json(ResourceLocation file, Resource resource) {
			try (java.io.Reader reader = resource.openAsReader()) {
				return JsonParser.parseReader(reader);
			} catch (Exception e) {
				Scribe.LOGGER.warn("Could not read {}: {}", file, e.toString());
				return null;
			}
		}
	}

	static ResourceLocation idOf(ResourceLocation file, String folder) {
		String path = file.getPath();
		path = path.substring(folder.length() + 1, path.length() - ".json".length());
		return new ResourceLocation(file.getNamespace(), path);
	}
}
