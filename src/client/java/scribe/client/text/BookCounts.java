package scribe.client.text;
import net.minecraft.network.chat.Component;
import java.util.List;
public final class BookCounts {
    private BookCounts() {}
    public static int words(List<String> pages){ return 0; }
    public static List<Component> pageNumberLines(int page,int total,int words,int chapters){ return List.of(); }
}
