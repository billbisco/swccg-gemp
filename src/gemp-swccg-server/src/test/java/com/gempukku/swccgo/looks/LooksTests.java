package com.gempukku.swccgo.looks;

import com.gempukku.swccgo.achievements.AchievementAward;
import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.achievements.AchievementGrants;
import com.gempukku.swccgo.achievements.MemoryAchievementAwardDAO;
import com.gempukku.swccgo.collection.TestCollections;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.db.PlayerDAO;
import com.gempukku.swccgo.db.vo.CollectionType;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.state.SeatLook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Buying, earning and wearing titles and card backs (#2003). */
public class LooksTests {
    private final PlayerDAO _players = mock(PlayerDAO.class);
    private final TestCollections _collections = new TestCollections(_players);
    private final LookDAO _dao = new LookDAO.InMemory();
    private final MemoryAchievementAwardDAO _achievements = new MemoryAchievementAwardDAO();
    private final Looks _looks = new Looks(LookCatalog.get(), _dao, _collections.manager, _achievements, _players);
    private Player _rey;

    @BeforeEach
    public void rey() {
        _rey = new Player(7, "Rey", "x", "u", null, null, null, null);
        when(_players.getPlayer("Rey")).thenReturn(_rey);
        pay(600);
        _collections.history.clear();
    }

    private void pay(int credits) {
        _collections.manager.addCurrencyToPlayerCollection(false, "test", _rey, CollectionType.MY_CARDS, credits);
    }

    private void earn(String achievement) {
        _achievements.insertIgnore(List.of(new AchievementAward(7, achievement, 1, null, AchievementGrants.SILVER, null, 1)));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> shown(String id) {
        return ((List<Map<String, Object>>) _looks.shop(_rey).get("items")).stream().filter(item -> id.equals(item.get("id"))).findFirst().orElseThrow();
    }

    private static String one(String id, String kind, String name, String rest) {
        return "{\"id\":\"" + id + "\",\"kind\":\"" + kind + "\",\"name\":\"" + name + "\",\"line\":\"Words.\"," + rest + "}";
    }

    @Test
    public void theFileHasWhatWasAgreed() {
        int titles = 0, earned = 0, light = 0, dark = 0, mats = 0, pods = 0;
        for (LookCatalog.Item item : LookCatalog.get().items()) {
            if (item.kind() == LookCatalog.Kind.TITLE) {
                titles += item.earned() == null ? 1 : 0;
                earned += item.earned() == null ? 0 : 1;
                assertEquals(item.earned() == null ? 250 : 0, item.price(), item.id());
            } else if (item.kind() == LookCatalog.Kind.MAT) {
                mats++;
                assertEquals(1000, item.price(), item.id());
            } else {
                assertEquals(500, item.price(), item.id());
                pods += item.kind() == LookCatalog.Kind.POD ? 1 : 0;
                light += item.kind() == LookCatalog.Kind.BACK_LIGHT ? 1 : 0;
                dark += item.kind() == LookCatalog.Kind.BACK_DARK ? 1 : 0;
            }
            assertFalse(item.line().contains("\u2014") || item.line().contains("\u00ab"), item.id());
            if (item.earned() != null)
                assertFalse(AchievementCatalog.retired(item.earned()), item.id() + " can still be earned");
        }
        assertEquals(List.of(15, 5, 4, 4, 5, 5), List.of(titles, earned, light, dark, mats, pods));
    }

    @Test
    public void aFileWithAMistakeIsRefused() {
        LookCatalog.parse("[" + one("title-a", "title", "Moff", "\"price\":5") + "]");
        for (String wrong : new String[]{
                one("title-a", "title", "Moff", "\"price\":0"), one("title-a", "title", "Moff", "\"picture\":null"),
                one("title-a", "title", "Moff", "\"price\":5,\"earned\":\"ten-games\""), one("title-a", "title", "Moff", "\"earned\":\"no-such-thing\""),
                one("title-a", "title", "Moff, Tarkin", "\"price\":5"), one("title-a", "title", "Somebody With A Long Name", "\"price\":5"),
                one("title-a", "hat", "Moff", "\"price\":5"), one("light-a", "back-dark", "Moff", "\"price\":5,\"picture\":\"images/backs/lightcardback-a.webp\""),
                one("mat-a", "mat", "Moff", "\"price\":5"), one("a", "pod", "Moff", "\"price\":5"), one("pod-a", "pod", "Moff", "\"price\":5,\"picture\":\"images/pods/a.webp\""), one("a", "mat", "Moff", "\"price\":5,\"picture\":\"images/mats/a.webp\""),
                one("light-a", "back-light", "Moff", "\"price\":5,\"picture\":\"https://example.com/a.webp\""),
                one("title-a", "title", "Moff", "\"price\":5") + "," + one("title-a", "title", "Moff", "\"price\":5")})
            assertThrows(IllegalArgumentException.class, () -> LookCatalog.parse("[" + wrong + "]"), wrong);
    }

    @Test
    public void anItemIsPaidOnceAndStays() {
        //test1: the price of the file is taken, with a line in the credit history
        assertEquals(Looks.Bought.YES, _looks.buy(_rey, "title-moff", 250));
        assertEquals(350, _collections.credits(_rey));
        assertEquals(List.of("Rey -250 Title: Moff"), _collections.history);
        assertEquals(true, shown("title-moff").get("owned"));
        //test2: again is free and changes nothing
        assertEquals(Looks.Bought.HAS_IT, _looks.buy(_rey, "title-moff", 250));
        //test3: not enough
        assertEquals(Looks.Bought.NOT_ENOUGH, _looks.buy(_rey, "dark-trench", 500));
        assertFalse(_dao.owned(7).contains("dark-trench"));
        assertEquals(350, _collections.credits(_rey));
        //test4: a page with an old price
        assertEquals(Looks.Bought.PRICE_CHANGED, _looks.buy(_rey, "title-smuggler", 1));
        assertEquals(List.of("Rey -250 Title: Moff"), _collections.history);
    }

    @Test
    public void thePriceIsTheFiles() {
        Looks cheap = new Looks(LookCatalog.parse("[" + one("title-moff", "title", "Moff", "\"price\":40") + "]"), _dao, _collections.manager, _achievements, _players);
        assertEquals(Looks.Bought.YES, cheap.buy(_rey, "title-moff", 40));
        assertEquals(560, _collections.credits(_rey));
    }

    @Test
    public void manyClicksAtOncePayOnce() throws Exception {
        pay(10000);
        ExecutorService tabs = Executors.newFixedThreadPool(8);
        try {
            List<Callable<Looks.Bought>> clicks = new ArrayList<>();
            for (int i = 0; i < 40; i++)
                clicks.add(() -> _looks.buy(_rey, "light-hoth", 500));
            int paid = 0;
            for (Future<Looks.Bought> click : tabs.invokeAll(clicks))
                paid += click.get() == Looks.Bought.YES ? 1 : 0;
            assertEquals(1, paid);
            assertEquals(10100, _collections.credits(_rey));
        } finally {
            tabs.shutdown();
        }
    }

    @Test
    public void earnedThingsAreNotSold() {
        //test1: no price, how to earn it, and no way to buy or wear it
        Map<String, Object> champion = shown("title-boonta-eve-champion");
        assertFalse(champion.containsKey("price"));
        assertEquals("I Did It!", champion.get("achievement"));
        assertEquals("You win Boonta Eve Podrace.", champion.get("how"));
        assertEquals(Looks.Bought.NOT_FOR_SALE, _looks.buy(_rey, "title-boonta-eve-champion", 0));
        assertEquals(Looks.Bought.NOT_FOR_SALE, _looks.buy(_rey, "title-of-nobody", 0));
        assertFalse(_looks.wear(_rey, LookCatalog.Kind.TITLE, "title-boonta-eve-champion"));
        assertEquals(600, _collections.credits(_rey));
        //test2: with the achievement it is theirs
        earn("i-did-it");
        assertEquals(true, shown("title-boonta-eve-champion").get("owned"));
        assertTrue(_looks.wear(_rey, LookCatalog.Kind.TITLE, "title-boonta-eve-champion"));
        assertEquals(new SeatLook("Boonta Eve Champion", ""), _looks.atTable("Rey", Side.DARK));
    }

    @Test
    public void oneOfEachKindIsWornAndNoneIsAlwaysThere() {
        _dao.add(7, "title-moff", 250, 1);
        _dao.add(7, "title-smuggler", 250, 1);
        _dao.add(7, "light-hoth", 500, 1);
        //test1: nothing at first, and nothing that is not owned or of another kind
        assertNull(_looks.atTable("Rey", Side.LIGHT));
        assertFalse(_looks.wear(_rey, LookCatalog.Kind.BACK_DARK, "dark-trench"));
        assertFalse(_looks.wear(_rey, LookCatalog.Kind.BACK_DARK, "light-hoth"));
        assertFalse(_looks.wear(_rey, null, "light-hoth"));
        //test2: the last choice counts; the back is for the side they play
        assertTrue(_looks.wear(_rey, LookCatalog.Kind.TITLE, "title-moff"));
        assertTrue(_looks.wear(_rey, LookCatalog.Kind.TITLE, "title-smuggler"));
        assertTrue(_looks.wear(_rey, LookCatalog.Kind.BACK_LIGHT, "light-hoth"));
        assertEquals(new SeatLook("Smuggler", "light-hoth"), _looks.atTable("Rey", Side.LIGHT));
        assertEquals(new SeatLook("Smuggler", ""), _looks.atTable("Rey", Side.DARK));
        assertEquals(true, shown("light-hoth").get("worn"));
        assertEquals(false, shown("title-moff").get("worn"));
        //test: a table mat, whichever side they play
        _dao.add(7, "mat-endor", 1000, 1);
        assertTrue(_looks.wear(_rey, LookCatalog.Kind.MAT, "mat-endor"));
        assertEquals(new SeatLook("Smuggler", "", "mat-endor", ""), _looks.atTable("Rey", Side.DARK));
        //test: a paint for their Podracers
        _dao.add(7, "pod-red-five", 500, 1);
        assertTrue(_looks.wear(_rey, LookCatalog.Kind.POD, "pod-red-five"));
        assertEquals(new SeatLook("Smuggler", "", "mat-endor", "pod-red-five"), _looks.atTable("Rey", null));
        assertTrue(_looks.wear(_rey, LookCatalog.Kind.POD, null));
        assertTrue(_looks.wear(_rey, LookCatalog.Kind.MAT, null));
        //test3: none
        assertTrue(_looks.wear(_rey, LookCatalog.Kind.TITLE, null));
        assertTrue(_looks.wear(_rey, LookCatalog.Kind.BACK_LIGHT, null));
        assertNull(_looks.atTable("Rey", Side.LIGHT));
    }

    @Test
    public void aGameStartsWithoutLooksWhenTheyCannotBeRead() {
        LookDAO broken = mock(LookDAO.class);
        when(broken.worn(anyInt())).thenThrow(new RuntimeException("no database"));
        assertNull(new Looks(LookCatalog.get(), broken, _collections.manager, _achievements, _players).atTable("Rey", Side.LIGHT));
        //test: visitors and bots have none
        assertNull(_looks.atTable("~OzzelBot", Side.LIGHT));
        assertNull(_looks.atTable("Nobody", Side.LIGHT));
    }
}
