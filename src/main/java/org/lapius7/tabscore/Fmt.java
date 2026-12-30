package org.lapius7.tabscore;

/** 表示用の短い文字と色。Bukkit に依存しない(どのスレッドからでも呼べる)。 */
final class Fmt {
    /** まだ測れていない値(参加直後の ping など)。 */
    static final long UNKNOWN = -1;

    private Fmt() { }

    /** 秒 → 45s / 34m / 12h 34m。1000 時間からは分を省く(1234h)。 */
    static String time(long sec) {
        long s = Math.max(0, sec), h = s / 3600, m = s % 3600 / 60;
        if (h >= 1000) return h + "h";
        if (h > 0) return h + "h " + m + "m";
        return m > 0 ? m + "m" : s + "s";
    }

    /** raw は DB と同じ内部の単位(時間は秒、ping は ms)。 */
    static String text(Selector s, long raw) {
        if (raw == UNKNOWN) return "-";
        return switch (s.cat()) {
            case PLAYTIME -> time(raw);
            case PING -> raw + "ms";
            case HEALTH -> raw + "HP";
            default -> Long.toString(raw / s.cat().scale);
        };
    }

    /** 単位が文字に含まれている項目か(含まれるなら、後ろに単位を付けない)。 */
    static boolean hasUnit(Selector s) { return s.cat() == Cat.PLAYTIME || s.cat().live; }

    /** 値の良し悪しを表す色。a=緑 e=黄 c=赤 7=灰。色を付けない項目は 0。 */
    static char color(Selector s, long raw, int pingGood, int pingBad) {
        return switch (s.cat()) {
            case PING -> raw == UNKNOWN ? '7' : raw < pingGood ? 'a' : raw < pingBad ? 'e' : 'c';
            case HEALTH -> raw == UNKNOWN ? '7' : raw >= 12 ? 'a' : raw >= 6 ? 'e' : 'c';
            default -> 0;
        };
    }
}
