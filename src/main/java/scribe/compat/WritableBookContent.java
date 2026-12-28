package scribe.compat;

import com.mojang.serialization.Codec;
import java.util.List;

/** 1.20.1 equivalent of 26.3's WritableBookContent. */
public record WritableBookContent(List<Filterable<String>> pages) {
	public static final WritableBookContent EMPTY = new WritableBookContent(List.of());
	public static final int MAX_PAGES = 100;
	public static final int PAGE_EDIT_LENGTH = 1024;

	public static final Codec<WritableBookContent> CODEC = Codec.STRING.listOf()
		.xmap(list -> new WritableBookContent(list.stream().map(Filterable::passThrough).toList()), WritableBookContent::rawPages);

	public List<String> rawPages() {
		return this.pages.stream().map(Filterable::raw).toList();
	}
}
