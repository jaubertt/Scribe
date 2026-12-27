package scribe.compat;

import com.mojang.serialization.Codec;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** 1.20.1 equivalent of 26.3's DyedItemColor, backed by display.color and scribe:color. */
public record DyedItemColor(int rgb, boolean showInTooltip) {
	public static final int LEATHER_COLOR = 0xA06540;
	public static final int DEFAULT = LEATHER_COLOR;
	public static final Codec<DyedItemColor> CODEC = Codec.INT.xmap(
		rgb -> new DyedItemColor(rgb, true), DyedItemColor::rgb);

	public static @Nullable DyedItemColor of(int rgb) {
		return new DyedItemColor(rgb, true);
	}

	public static int getOrDefault(ItemStack stack, int fallback) {
		DyedItemColor color = ScribeComponents.get(stack, DataComponents.DYED_COLOR);
		return color == null ? fallback : color.rgb;
	}

	public static @Nullable DyedItemColor applyDyes(@Nullable DyedItemColor current, List<DyeColor> dyes) {
		if (dyes.isEmpty()) {
			return current;
		}
		float r = 0.0F;
		float g = 0.0F;
		float b = 0.0F;
		int weight = 0;
		if (current != null) {
			float[] base = fromRgb(current.rgb);
			r = base[0];
			g = base[1];
			b = base[2];
			weight = 1;
		}
		for (DyeColor dye : dyes) {
			float[] add = fromRgb(dye.getTextureDiffuseColor());
			r += add[0];
			g += add[1];
			b += add[2];
			weight++;
		}
		if (weight == 0) {
			return current;
		}
		r /= weight;
		g /= weight;
		b /= weight;
		int mixed = (Mth.clamp((int) (r * 255.0F), 0, 255) << 16)
			| (Mth.clamp((int) (g * 255.0F), 0, 255) << 8)
			| Mth.clamp((int) (b * 255.0F), 0, 255);
		return new DyedItemColor(mixed, current == null || current.showInTooltip);
	}

	public static @Nullable DyedItemColor applyDyes(ItemStack stack, List<DyeColor> dyes) {
		return applyDyes(ScribeComponents.get(stack, DataComponents.DYED_COLOR), dyes);
	}

	private static float[] fromRgb(int rgb) {
		return new float[] {((rgb >> 16) & 255) / 255.0F, ((rgb >> 8) & 255) / 255.0F, (rgb & 255) / 255.0F};
	}

	public int argb() {
		return 0xFF000000 | this.rgb;
	}
}
