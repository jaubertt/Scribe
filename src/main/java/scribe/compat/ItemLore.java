package scribe.compat;

import com.mojang.serialization.Codec;
import java.util.List;
import net.minecraft.network.chat.Component;

/** 1.20.1 equivalent of 26.3's ItemLore. */
public record ItemLore(List<Component> lines) {
	public static final ItemLore EMPTY = new ItemLore(List.of());
	public static final int MAX_LINES = 16;
	public static final Codec<ItemLore> CODEC = Codec.STRING.listOf()
		.xmap(list -> new ItemLore(list.stream().map(s -> (net.minecraft.network.chat.Component) net.minecraft.network.chat.Component.literal(s)).toList()), l -> l.lines().stream().map(net.minecraft.network.chat.Component::getString).toList());

	public ItemLore {
		lines = List.copyOf(lines);
	}
}
