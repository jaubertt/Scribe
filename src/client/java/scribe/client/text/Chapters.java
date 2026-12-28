package scribe.client.text;
import java.util.List;
public final class Chapters {
    private Chapters() {}
    public record Chapter(int page, String title) {}
    public static List<Chapter> find(List<String> pages){ return List.of(); }
    public static String headerFor(List<Chapter> chapters, List<String> texts, int page){ return ""; }
    public static int previousChapterPage(List<Chapter> chapters, int page){ return -1; }
    public static int nextChapterPage(List<Chapter> chapters, int page){ return -1; }
}
