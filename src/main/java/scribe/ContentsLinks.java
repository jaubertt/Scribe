package scribe;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import scribe.compat.Filterable;
import scribe.compat.WrittenBookContent;

public final class ContentsLinks {
	public static final String MARK = "§*";

	private ContentsLinks() {
	}

	public static int targetPage(String visibleLine, int pageCount) {
		String line = visibleLine.strip();
		int end = line.length();
		int start = end;
		while (start > 0 && line.charAt(start - 1) >= '0' && line.charAt(start - 1) <= '9') {
			start--;
		}
		if (start == end || end - start > 3 || start < 2 || line.charAt(start - 1) != ' ') {
			return -1;
		}
		int page;
		try {
			page = Integer.parseInt(line.substring(start, end));
		} catch (NumberFormatException e) {
			return -1;
		}
		return page >= 1 && page <= pageCount ? page : -1;
	}

	public static boolean isContentsPage(String text) {
		return text.startsWith(MARK);
	}

	public static WrittenBookContent link(WrittenBookContent content) {
		int count = content.pages().size();
		List<Filterable<Component>> pages = new ArrayList<>(count);
		boolean changed = false;
		for (Filterable<Component> page : content.pages()) {
			Filterable<Component> linked = page.map(component -> link(component, count));
			boolean pageChanged = linked.raw() != page.raw() || java.util.Objects.equals(linked.filtered(), page.filtered());
			pages.add(pageChanged ? linked : page);
			changed |= pageChanged;
		}
		return changed ? new WrittenBookContent(content.title(), content.author(), content.generation(), pages, content.resolved()) : content;
	}

	public static Component link(Component page, int pageCount) {
		// 1.20.1 port: TOC line-linking simplified (no PlainTextContents dependency).
		String text = page.getString();
		if (text == null || text.isEmpty()) {
			return page;
		}
		String[] lines = text.split("\n", -1);
		boolean changed = false;
		List<Component> out = new ArrayList<>();
		for (int i = 0; i < lines.length; i++) {
			String line = lines[i];
			int target = targetPage(line, pageCount);
			if (target > 0) {
				MutableComponent linked = Component.literal(line)
					.withStyle(Style.EMPTY.withClickEvent(new ClickEvent(ClickEvent.Action.CHANGE_PAGE, String.valueOf(target))));
				out.add(linked);
				changed = true;
			} else {
				out.add(Component.literal(line));
			}
			if (i < lines.length - 1) {
				out.add(Component.literal("\n"));
			}
		}
		if (!changed) {
			return page;
		}
		MutableComponent result = Component.empty();
		for (Component c : out) {
			result.append(c);
		}
		return result;
	}
}
