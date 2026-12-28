package scribe.compat;

import com.mojang.serialization.Codec;
import java.util.Set;

/** Minimal 1.20.1 equivalent of 26.3's TooltipDisplay. */
public record TooltipDisplay(boolean hideTooltip, Set<DataComponentType<?>> hiddenComponents) {
	public static final TooltipDisplay DEFAULT = new TooltipDisplay(false, Set.of());
	public static final Codec<TooltipDisplay> CODEC = Codec.BOOL.xmap(
		hide -> new TooltipDisplay(hide, Set.of()), TooltipDisplay::hideTooltip);

	public boolean shows(DataComponentType<?> type) {
		return !this.hideTooltip && !this.hiddenComponents.contains(type);
	}
}
