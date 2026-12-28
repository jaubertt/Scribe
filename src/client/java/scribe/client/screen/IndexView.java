package scribe.client.screen;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import scribe.client.memory.BookmarkStore;
import scribe.client.text.Chapters;
import java.util.List;
public final class IndexView {
    public interface Host {
        List<Chapters.Chapter> chapters();
        List<BookmarkStore.Bookmark> bookmarks();
        boolean showsBookmarks();
        default boolean writing(){return false;}
        String firstWords(int page);
        void goTo(int page);
        int totalPages();
        default void bookmarkMenu(int page,int x,int y){}
        default void bookmarkTooltip(GuiGraphics g, BookmarkStore.Bookmark b, int mx,int my){}
    }
    public IndexView(Host host) {}
    public void render(GuiGraphics graphics, Font font, BookGeometry geo, int mouseX, int mouseY) {}
}
