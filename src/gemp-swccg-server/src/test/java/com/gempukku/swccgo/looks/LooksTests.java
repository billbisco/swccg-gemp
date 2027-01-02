package com.gempukku.swccgo.looks;

import com.gempukku.swccgo.achievements.AchievementAward;
import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.achievements.AchievementGrants;
import com.gempukku.swccgo.achievements.MemoryAchievementAwardDAO;
import com.gempukku.swccgo.bugreport.PlayerNotices;
import com.gempukku.swccgo.collection.TestCollections;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.db.NoticeDAO;
import com.gempukku.swccgo.db.PlayerDAO;
import com.gempukku.swccgo.db.vo.CollectionType;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.state.SeatLook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
        int titles = 0, earned = 0, light = 0, dark = 0, mats = 0, pods = 0, rooms = 0, freeRooms = 0, scenes = 0, shelf = 0;
        for (LookCatalog.Item item : LookCatalog.get().items()) {
            if (item.kind() == LookCatalog.Kind.TITLE) {
                titles += item.earned() == null ? 1 : 0;
                earned += item.earned() == null ? 0 : 1;
                assertEquals(item.earned() == null ? 250 : 0, item.price(), item.id());
            } else if (item.kind() == LookCatalog.Kind.MAT) {
                mats++;
                assertEquals(1000, item.price(), item.id());
            } else if (item.kind() == LookCatalog.Kind.ROOM) {
                rooms += item.free() ? 0 : 1;
                freeRooms += item.free() ? 1 : 0;
                assertEquals(item.free() ? 0 : 1000, item.price(), item.id());
            } else if (item.kind() == LookCatalog.Kind.SCENE) {
                scenes++;
                assertEquals(2000, item.price(), item.id());
            } else if (item.kind() == LookCatalog.Kind.SHELF) {
                shelf++;
                assertFalse(item.sold(), item.id() + " is earned, never sold");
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
        assertEquals(List.of(15, 5, 4, 4, 5, 5, 5, 2, 4, 4), List.of(titles, earned, light, dark, mats, pods, rooms, freeRooms, scenes, shelf));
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
                one("shelf-a", "shelf", "Cup", "\"price\":5,\"picture\":\"images/shelf/a.webp\""), one("room-a", "room", "Hall", "\"price\":5,\"free\":true,\"picture\":\"images/rooms/a.webp\""), one("room-a", "room", "Hall", "\"free\":true"),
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

    /** What DbNoticeDAO keeps of gifts: from, to, item and words. */
    private final List<String> _gifts = Collections.synchronizedList(new ArrayList<>());

    private Player person(int id, String name, String type) throws Exception {
        Player player = new Player(id, name, "x", type, null, null, null, null);
        when(_players.findPlayerForLogin(name)).thenReturn(player);
        return player;
    }

    private PlayerNotices notices() {
        NoticeDAO stored = mock(NoticeDAO.class);
        when(stored.isAvailable()).thenReturn(true);
        when(stored.addGift(anyInt(), anyInt(), any(), any(), any())).thenAnswer(call -> _gifts.add(call.getArgument(0) + " " + call.getArgument(1) + " " + call.getArgument(3)));
        when(stored.giftsSince(anyInt(), any())).thenAnswer(call -> (int) _gifts.stream().filter(gift -> gift.startsWith(call.getArgument(0) + " ")).count());
        when(stored.countUnseen(anyInt())).thenAnswer(call -> (int) _gifts.stream().filter(gift -> gift.contains(" " + call.getArgument(0) + " ")).count());
        return new PlayerNotices(stored);
    }

    @Test
    public void aGiftIsPaidByOneAndOwnedByTheOther() throws Exception {
        person(8, "Finn", "u");
        assertEquals(Looks.Gift.NOT_AVAILABLE, _looks.give(_rey, "title-moff", 250, "Finn", "force"));
        assertFalse(_looks.shop(_rey).containsKey("gifts"));
        PlayerNotices notices = notices();
        _looks.setGifts(notices, 3);
        assertEquals(0, notices.unseen(8));
        //test1: paid, owned, told, and in both credit histories
        assertEquals(Looks.Gift.SENT, _looks.give(_rey, "title-moff", 250, " Finn ", "force"));
        assertEquals(350, _collections.credits(_rey));
        assertEquals(List.of("Rey -250 Gift to Finn: Title: Moff", "Finn Gift from Rey: Title: Moff"), _collections.history);
        assertEquals(Set.of("title-moff"), _dao.owned(8));
        assertEquals(Set.of(), _dao.owned(7));
        assertEquals(List.of("7 8 force title-moff"), _gifts);
        assertEquals(1, notices.unseen(8));
        assertEquals(Map.of("left", 2, "perDay", 3, "taken", true), _looks.shop(_rey).get("gifts"));
        //test2: not again
        assertEquals(Looks.Gift.HAS_IT, _looks.give(_rey, "title-moff", 250, "Finn", "force"));
        assertEquals(350, _collections.credits(_rey));
    }

    @Test
    public void whatCannotBeGiven() throws Exception {
        _looks.setGifts(notices(), 3);
        person(8, "Finn", "u");
        person(9, "Gone", "ud");
        person(10, "Banned", "");
        person(11, "~OzzelBot", "u");
        person(12, "Librarian", "u");
        when(_players.findPlayerForLogin("Rey")).thenReturn(_rey);
        //test1: nothing that is earned, no old price, no words of one's own
        assertEquals(Looks.Gift.NOT_FOR_SALE, _looks.give(_rey, "title-boonta-eve-champion", 0, "Finn", "force"));
        assertEquals(Looks.Gift.PRICE_CHANGED, _looks.give(_rey, "title-moff", 1, "Finn", "force"));
        assertEquals(Looks.Gift.NO_SUCH_WORDS, _looks.give(_rey, "title-moff", 250, "Finn", "You cheat"));
        assertEquals(Looks.Gift.NO_SUCH_WORDS, _looks.give(_rey, "title-moff", 250, "Finn", null));
        //test2: only to somebody who plays, and not to oneself
        for (String nobody : new String[]{"Nobody", "Gone", "Banned", "~OzzelBot", "Librarian", "", null})
            assertEquals(Looks.Gift.NO_SUCH_PLAYER, _looks.give(_rey, "title-moff", 250, nobody, "force"), nobody);
        assertEquals(Looks.Gift.YOURSELF, _looks.give(_rey, "title-moff", 250, "Rey", "force"));
        //test3: not by somebody who is muted, nor to somebody who wants none
        Player finn = _players.findPlayerForLogin("Finn");
        _looks.refuse(finn, "Rey", true);
        _looks.refuse(finn, "Nobody", true);
        assertEquals(Looks.Gift.REFUSED, _looks.give(_rey, "title-moff", 250, "Finn", "force"));
        _looks.refuse(finn, "Rey", false);
        _looks.refuse(finn, null, true);
        assertEquals(Looks.Gift.REFUSED, _looks.give(_rey, "title-moff", 250, "Finn", "force"));
        _looks.refuse(finn, null, false);
        //test4: not without the credits
        pay(100);
        assertEquals(Looks.Gift.NOT_ENOUGH, _looks.give(_rey, "mat-hoth", 1000, "Finn", "force"));
        assertEquals(700, _collections.credits(_rey));
        assertEquals(Set.of(), _dao.owned(8));
        assertEquals(List.of(), _gifts);
    }

    @Test
    public void onlySoManyGiftsADayAlsoWithManyClicksAtOnce() throws Exception {
        _looks.setGifts(notices(), 3);
        pay(20000);
        for (int i = 0; i < 20; i++)
            person(100 + i, "P" + i, "u");
        ExecutorService tabs = Executors.newFixedThreadPool(8);
        try {
            List<Callable<Looks.Gift>> clicks = new ArrayList<>();
            for (int i = 0; i < 20; i++) {
                String to = "P" + i;
                clicks.add(() -> _looks.give(_rey, "title-moff", 250, to, "game"));
            }
            int sent = 0;
            for (Future<Looks.Gift> click : tabs.invokeAll(clicks)) {
                sent += click.get() == Looks.Gift.SENT ? 1 : 0;
                assertTrue(click.get() == Looks.Gift.SENT || click.get() == Looks.Gift.ENOUGH_TODAY);
            }
            assertEquals(3, sent);
            assertEquals(20600 - 750, _collections.credits(_rey));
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
    public void aFreeRoomIsEverybodysAndOnlyItsOwnerSeesIt() throws Exception {
        //test1: nobody pays for it or gives it away, and it can be worn at once
        assertEquals(Looks.Bought.NOT_FOR_SALE, _looks.buy(_rey, "room-lookout", 0));
        assertEquals(true, shown("room-lookout").get("owned"));
        assertEquals(true, shown("room-lookout").get("free"));
        assertFalse(shown("room-lookout").containsKey("price"));
        assertEquals("", _looks.room(_rey));
        assertTrue(_looks.wear(_rey, LookCatalog.Kind.ROOM, "room-lookout"));
        assertEquals("room-lookout", _looks.room(_rey));
        //test2: a room tells the table nothing; one with a price is worn only once it is bought
        assertNull(_looks.atTable("Rey", Side.LIGHT));
        assertFalse(_looks.wear(_rey, LookCatalog.Kind.ROOM, "room-tavern"));
        _dao.add(7, "room-tavern", 1000, 1);
        assertTrue(_looks.wear(_rey, LookCatalog.Kind.ROOM, "room-tavern"));
        assertEquals("room-tavern", _looks.room(_rey));
    }

    @Test
    public void aVictorySceneAndAKeepsakeAreSeenByTheTable() {
        _dao.add(7, "scene-star-jump", 2000, 1);
        assertTrue(_looks.wear(_rey, LookCatalog.Kind.SCENE, "scene-star-jump"));
        assertEquals(new SeatLook("", "", "", "", "", "scene-star-jump"), _looks.atTable("Rey", Side.DARK));
        // A keepsake is not sold, and not worn before it is earned
        assertEquals(Looks.Bought.NOT_FOR_SALE, _looks.buy(_rey, "shelf-cup", 0));
        assertFalse(_looks.wear(_rey, LookCatalog.Kind.SHELF, "shelf-cup"));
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
