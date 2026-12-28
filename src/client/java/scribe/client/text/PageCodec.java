package scribe.client.text;
public final class PageCodec {
    private PageCodec() {}
    public static String decodeText(String s){ return s==null?"":s; }
    public static String encodeText(String s){ return s==null?"":s; }
}
