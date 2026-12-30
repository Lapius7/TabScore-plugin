package org.lapius7.tabscore;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ItemsTest {
    private static Selector s(String t) { return Selector.parse(t); }

    @Test void timeIsShort() {
        assertEquals("0s", Fmt.time(0));
        assertEquals("59s", Fmt.time(59));
        assertEquals("1m", Fmt.time(60));
        assertEquals("59m", Fmt.time(3599));
        assertEquals("1h 0m", Fmt.time(3600));
        assertEquals("12h 34m", Fmt.time(12 * 3600 + 34 * 60 + 59));
        assertEquals("999h 59m", Fmt.time(1000 * 3600 - 1));
        assertEquals("1000h", Fmt.time(1000 * 3600));
    }

    @Test void existingSelectorsKeepTheirText() {
        for (String t : new String[]{"playtime", "playtime:active", "playtime:afk:week", "playtime:today", "deaths", "mine", "distance:walk", "damage_taken:fall"})
            assertEquals(t, s(t).toString());
    }

    @Test void killIsShownAsKillsButStoredAsKill() {
        assertEquals("kills", s("kill").toString());
        assertEquals("kills:monster:today", s("kill:monster:today").toString());
        assertEquals("kill", s("kills").cat().id);
        assertEquals(s("kill"), s(s("kill").toString()));
    }

    @Test void liveItemsHaveNoPeriod() {
        assertTrue(s("ping").live());
        assertTrue(s("health").live());
        assertTrue(s("playtime:session").live());
        assertFalse(s("playtime").live());
        assertNull(s("ping:today"));
        assertNull(s("health:week"));
        assertNull(s("playtime:session:today"));
        assertNull(s("ping:foo"));
        assertTrue(s("ping").ascending());
        assertFalse(s("playtime").ascending());
    }

    @Test void placeholderForms() {
        assertEquals(s("playtime:today"), Selector.parseLoose("playtime_today"));
        assertEquals(s("playtime:active"), Selector.parseLoose("playtime_active"));
        assertEquals(s("ping"), Selector.parseLoose("PING"));
        assertNull(Selector.parseLoose("nothing"));
    }

    @Test void textAndColor() {
        assertEquals("35ms", Fmt.text(s("ping"), 35));
        assertEquals("-", Fmt.text(s("ping"), Fmt.UNKNOWN));
        assertEquals("20HP", Fmt.text(s("health"), 20));
        assertEquals("127h 2m", Fmt.text(s("playtime"), 457345));
        assertEquals("123", Fmt.text(s("distance"), 12345));
        assertEquals('a', Fmt.color(s("ping"), 79, 80, 180));
        assertEquals('e', Fmt.color(s("ping"), 80, 80, 180));
        assertEquals('e', Fmt.color(s("ping"), 179, 80, 180));
        assertEquals('c', Fmt.color(s("ping"), 180, 80, 180));
        assertEquals('7', Fmt.color(s("ping"), Fmt.UNKNOWN, 80, 180));
        assertEquals(0, Fmt.color(s("playtime"), 1, 80, 180));
    }

    @Test void playtimeAddsStoredAndNew() {
        PlayerData d = new PlayerData(UUID.randomUUID(), "a");
        d.baseTotal = Map.of("playtime|*", 100L, "playtime|active", 60L);
        d.add(Cat.PLAYTIME, "active", 5);
        d.add(Cat.PLAYTIME, "afk", 3);
        assertEquals(108, d.get(Cat.PLAYTIME, "*", Selector.Period.TOTAL));
        assertEquals(65, d.get(Cat.PLAYTIME, "active", Selector.Period.TOTAL));
        assertEquals(8, d.get(Cat.PLAYTIME, "*", Selector.Period.TODAY));
        d.ping = 42;
        assertEquals(42, d.live(s("ping")));
        assertEquals(Fmt.UNKNOWN, d.live(s("health")));
    }

    @Test void underscoreFormAcceptsBothNames() {
        for (String n : new String[]{"kills", "kill"}) {
            assertEquals(s("kill:player:today"), Selector.parseLoose(n + "_player_today"));
            assertEquals(s("kill:today"), Selector.parseLoose(n + "_today"));
        }
        assertEquals(s("damage_dealt:week"), Selector.parseLoose("damage_dealt_week"));
        assertEquals(s("playtime:session"), Selector.parseLoose("playtime_session"));
        assertNull(Selector.parseLoose("killsx_player"));
    }
}
