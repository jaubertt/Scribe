package scribe.client.memory;
import java.util.List;
public final class BookmarkStore {
    private BookmarkStore() {}
    public record Bookmark(int page, String note) {}
    public static final class Marks {
        public List<Bookmark> list(){ return List.of(); }
    }
}
