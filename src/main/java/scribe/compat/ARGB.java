package scribe.compat;

/** 1.20.1 equivalent of 26.3's ARGB colour helpers. */
public final class ARGB {
	private ARGB() {
	}

	public static int opaque(int rgb) {
		return 0xFF000000 | (rgb & 0xFFFFFF);
	}

	public static int red(int argb) {
		return (argb >> 16) & 255;
	}

	public static int green(int argb) {
		return (argb >> 8) & 255;
	}

	public static int blue(int argb) {
		return argb & 255;
	}

	public static int alpha(int argb) {
		return (argb >>> 24) & 255;
	}

	public static int color(int r, int g, int b) {
		return opaque((r << 16) | (g << 8) | b);
	}
}
