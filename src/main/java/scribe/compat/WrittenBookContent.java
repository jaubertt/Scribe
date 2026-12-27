package scribe.compat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/** 1.20.1 equivalent of 26.3's WrittenBookContent, stored in vanilla written-book NBT. */
public record WrittenBookContent(Filterable<String> title, String author, int generation,
	List<Filterable<Component>> pages, boolean resolved) {
	public static final int MAX_GENERATION = 2;
	public static final int TITLE_MAX_LENGTH = 32;
	public static final int MAX_PAGES = 100;

	public static final Codec<WrittenBookContent> CODEC = RecordCodecBuilder.create(i -> i.group(
		Codec.STRING.xmap(Filterable::passThrough, Filterable::raw).fieldOf("title").forGetter(c -> c.title.raw()),
		Codec.STRING.fieldOf("author").forGetter(WrittenBookContent::author),
		Codec.INT.fieldOf("generation").forGetter(WrittenBookContent::generation),
		Codec.list(Codec.STRING.xmap(Component::literal, Component::getString))
			.fieldOf("pages").forGetter(c -> c.pages.stream().map(p -> p.raw()).toList()),
		Codec.BOOL.fieldOf("resolved").forGetter(WrittenBookContent::resolved)
	).apply(i, (title, author, generation, pages, resolved) -> new WrittenBookContent(
		Filterable.passThrough(title), author, generation,
		pages.stream().map(Filterable::passThrough).toList(), resolved)));

	public static WrittenBookContent of(String title, String author, int generation, List<String> pages, boolean resolved) {
		return new WrittenBookContent(Filterable.passThrough(title), author, generation,
			pages.stream().map(text -> Filterable.passThrough(Component.literal(text))).toList(), resolved);
	}

	public List<Component> plainPages() {
		List<Component> result = new ArrayList<>(this.pages.size());
		for (Filterable<Component> page : this.pages) {
			result.add(page.raw());
		}
		return result;
	}

	public @Nullable Component filteredPage(int index) {
		return index < 0 || index >= this.pages.size() ? null : this.pages.get(index).filtered();
	}
}
