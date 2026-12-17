package id.rmpt.mobile.model;

public class DisplayRecord {
    public static final int TONE_NONE = 0;
    public static final int TONE_GREEN = 1;
    public static final int TONE_AMBER = 2;
    public static final int TONE_RED = 3;
    public static final int TONE_BLUE = 4;
    public static final int TONE_NEUTRAL = 5;

    public final long id;
    public final String title;
    public final String detail;
    public final String meta;
    public final String badge;
    public final int badgeTone;
    public final String trailing;
    public final int trailingTone;
    public final String dateValue;

    public DisplayRecord(long id, String title, String detail) {
        this(id, title, detail, "", "", TONE_NONE, "", TONE_NONE, "");
    }

    public DisplayRecord(long id, String title, String detail, String meta,
                         String badge, int badgeTone,
                         String trailing, int trailingTone,
                         String dateValue) {
        this.id = id;
        this.title = safe(title);
        this.detail = safe(detail);
        this.meta = safe(meta);
        this.badge = safe(badge);
        this.badgeTone = badgeTone;
        this.trailing = safe(trailing);
        this.trailingTone = trailingTone;
        this.dateValue = safe(dateValue);
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
