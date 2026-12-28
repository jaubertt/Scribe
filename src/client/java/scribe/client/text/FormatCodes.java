package scribe.client.text;

public final class FormatCodes {
	private FormatCodes() {}

	public static String strip(String s) {
		if (s == null || s.isEmpty()) return s == null ? "" : s;
		StringBuilder out = new StringBuilder(s.length());
		for (int i = 0; i < s.length(); i++) {
			char c = s.charAt(i);
			if (c == '\u00A7' && i + 1 < s.length()) {
				i++; // skip format code
				continue;
			}
			out.append(c);
		}
		return out.toString();
	}
}
