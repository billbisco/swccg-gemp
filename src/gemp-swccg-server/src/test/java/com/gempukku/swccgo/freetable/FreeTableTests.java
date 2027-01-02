package com.gempukku.swccgo.freetable;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/** The free table (#2017): no card is lost or doubled, nobody hears what they may not see, and a step can be taken back. */
public class FreeTableTests {
    /** Card 7_105 is called "Card 7_105."; every tenth is a location, every 60th an Objective with two fronts. */
    static final CardKinds KINDS = id -> {
        int number = Integer.parseInt(id.substring(id.indexOf('_') + 1));
        return new CardKinds.Kind("Card " + id + ".", id.startsWith("2"), number % 10 == 5, number % 10 == 5, number % 60 == 1, number % 60 == 1, String.valueOf(number % 8));
    };
    private static final String[] PEOPLE = {"Bill", "Lisa", "Mara", "Jyn", "Rey", "Biggs", "Wedge", "Dash"};
    private long _now = 1_000_000;

    private static List<String> deck(int set, int count) {
        List<String> cards = new ArrayList<>();
        for (int i = 1; i <= count; i++)
            cards.add(set + "_" + i);
        return cards;
    }

    /** A table where so many have laid down a deck: the first has the cards 1_1 to 1_60, the next 2_1 to 2_60. */
    private FreeTable table(int people, long seed) {
        FreeTable table = new FreeTable("ABCDEF", PEOPLE[0], false, KINDS, new Random(seed), _now);
        for (int i = 0; i < people; i++) {
            assertTrue(table.sit(PEOPLE[i], _now));
            assertNull(table.bringDeck(PEOPLE[i], deck(i + 1, 60), i % 2 == 0 ? deck(100 + i, 10) : List.of(), _now));
        }
        return table;
    }

    private static JSONObject move(String what, Object... more) {
        JSONObject move = new JSONObject();
        move.put("do", what);
        for (int i = 0; i < more.length; i += 2)
            move.put((String) more[i], more[i + 1] instanceof List<?> list ? new JSONArray(new ArrayList<>(list)) : more[i + 1]);
        // as it comes over the wire
        return JSON.parseObject(JSON.toJSONString(move, SerializerFeature.DisableCircularReferenceDetect));
    }

    private void done(FreeTable table, String who, JSONObject move) {
        assertNull(table.act(who, move, _now), move.toJSONString());
    }

    private JSONObject see(FreeTable table, String who) {
        return JSON.parseObject(JSON.toJSONString(table.view(who, null, _now), SerializerFeature.DisableCircularReferenceDetect));
    }

    private static JSONObject pile(JSONObject view, int seat, String kind) {
        for (Object thing : view.getJSONArray("things"))
            if (((JSONObject) thing).getIntValue("o") == seat && kind.equals(((JSONObject) thing).getString("kind")))
                return (JSONObject) thing;
        return null;
    }

    private static List<JSONObject> loose(JSONObject view) {
        List<JSONObject> cards = new ArrayList<>();
        for (Object thing : view.getJSONArray("things"))
            if (((JSONObject) thing).getString("kind") == null)
                cards.add((JSONObject) thing);
        return cards;
    }

    private static List<String> keys(JSONArray cards) {
        List<String> keys = new ArrayList<>();
        cards.forEach(card -> keys.add(((JSONObject) card).getString("k")));
        return keys;
    }

    @Test
    public void aGameIsSetOutAndPlayedByHand() {
        FreeTable table = table(2, 3);
        done(table, "Bill", move("start"));
        JSONObject bill = see(table, "Bill");
        //test1: the Objective lies there, and everybody looks through their own deck
        assertEquals("1_1", loose(bill).stream().filter(card -> card.getIntValue("o") == 0).findFirst().orElseThrow().getJSONObject("top").getString("b"));
        assertEquals(59, bill.getJSONObject("look").getJSONArray("cards").size());
        assertEquals(1, bill.getJSONObject("table").getIntValue("turn"), "the Dark Side begins");
        //test2: a location is laid in the middle row, sideways; another card in front of its player
        List<String> deck = keys(bill.getJSONObject("look").getJSONArray("cards"));
        done(table, "Bill", move("put", "l", List.of(deck.get(3)), "to", "table"));
        done(table, "Bill", move("put", "l", List.of(deck.get(4)), "to", "table"));
        List<JSONObject> laid = loose(see(table, "Lisa")).stream().filter(card -> card.getIntValue("o") == 0).toList();
        assertEquals("1_5", laid.get(1).getJSONObject("top").getString("b"));
        assertEquals(-90, laid.get(1).getIntValue("r"));
        assertEquals(0, laid.get(1).getDoubleValue("z"));
        assertEquals("1_6", laid.get(2).getJSONObject("top").getString("b"));
        //test3: shuffle and draw eight
        done(table, "Bill", move("ready"));
        bill = see(table, "Bill");
        assertEquals(8, bill.getJSONArray("hand").size());
        assertEquals(60 - 3 - 8, pile(bill, 0, "reserve").getIntValue("n"));
        assertNull(bill.get("look"));
        //test4: activate, use, lose, draw, destiny, end of turn
        done(table, "Bill", move("activate", "k", 5));
        done(table, "Bill", move("use", "k", 2));
        done(table, "Bill", move("lose", "k", 1));
        done(table, "Bill", move("put", "p", pile(bill, 0, "force").getString("i"), "k", 1, "to", "hand"));
        done(table, "Bill", move("destiny"));
        done(table, "Bill", move("destiny"));
        bill = see(table, "Bill");
        assertEquals(9, bill.getJSONArray("hand").size());
        assertEquals(2, pile(bill, 0, "force").getIntValue("n"));
        assertEquals(2, pile(bill, 0, "used").getIntValue("n"));
        assertEquals(41, pile(bill, 0, "reserve").getIntValue("n"));
        JSONObject lost = pile(bill, 0, "lost").getJSONObject("top");
        assertNotNull(lost.getString("b"), "the Lost Pile lies with its front up");
        assertEquals(2, loose(bill).stream().filter(card -> card.getString("destiny") != null).count());
        done(table, "Bill", move("destinyDone"));
        assertEquals("It is Lisa's turn.", table.act("Bill", move("endTurn"), _now));
        done(table, "Lisa", move("endTurn"));
        bill = see(table, "Bill");
        assertEquals(0, pile(bill, 0, "used").getIntValue("n"));
        assertEquals(45, pile(bill, 0, "reserve").getIntValue("n"));
        assertEquals(0, bill.getJSONObject("table").getIntValue("turn"));
    }

    @Test
    public void theUsedPileGoesUnderTheReserveDeckInItsOrder() {
        FreeTable table = table(1, 4);
        done(table, "Bill", move("activate", "k", 3));
        done(table, "Bill", move("use", "k", 3));
        List<Integer> used = table.pileOf("Bill", "used").stream().map(FreeThing.Card::number).toList();
        done(table, "Bill", move("recirculate"));
        assertEquals(used, table.pileOf("Bill", "reserve").stream().map(FreeThing.Card::number).limit(3).toList());
    }

    @Test
    public void attachedCardsGoAlongAndIntoThePileTogether() {
        FreeTable table = table(2, 5);
        String reserve = pile(see(table, "Bill"), 0, "reserve").getString("i");
        for (int i = 0; i < 3; i++)
            done(table, "Bill", move("put", "p", reserve, "to", "table", "x", i * 2, "z", 2, "up", true));
        List<JSONObject> cards = loose(see(table, "Bill"));
        String ship = cards.get(0).getString("i"), pilot = cards.get(1).getString("i"), other = cards.get(2).getString("i");
        done(table, "Bill", move("attach", "t", List.of(pilot, other), "to", ship));
        done(table, "Bill", move("move", "m", List.of(List.of(ship, 5, 3))));
        cards = loose(see(table, "Lisa"));
        JSONObject a = cards.stream().filter(c -> c.getString("i").equals(ship)).findFirst().orElseThrow(), b = cards.stream().filter(c -> c.getString("i").equals(pilot)).findFirst().orElseThrow();
        assertEquals(5, a.getDoubleValue("x"));
        assertEquals(ship, b.getString("on"));
        assertEquals(2.68, b.getDoubleValue("z"), .001);
        assertTrue(b.getLongValue("l") < a.getLongValue("l"), "it lies under its carrier");
        //test1: turned together, it stays at the upper edge
        done(table, "Bill", move("turn", "t", List.of(ship), "by", 90));
        b = loose(see(table, "Lisa")).stream().filter(c -> c.getString("i").equals(pilot)).findFirst().orElseThrow();
        assertEquals(4.68, b.getDoubleValue("x"), .001);
        assertEquals(90, b.getIntValue("r"));
        //test2: not around in a circle
        assertNotNull(table.act("Bill", move("attach", "t", List.of(ship), "to", pilot), _now));
        //test3: lost with all that it carries
        done(table, "Bill", move("put", "t", List.of(ship), "to", "lost"));
        assertEquals(3, pile(see(table, "Bill"), 0, "lost").getIntValue("n"));
        assertEquals(0, loose(see(table, "Bill")).size());
        //test4: and taken back as it was
        done(table, "Bill", move("undo"));
        assertEquals(3, loose(see(table, "Bill")).size());
    }

    @Test
    public void whoeverTakesACardFirstHasIt() {
        FreeTable table = table(2, 6);
        done(table, "Bill", move("put", "p", pile(see(table, "Bill"), 0, "reserve").getString("i"), "bottom", true, "to", "table", "x", 0, "z", 2, "up", true));
        String card = loose(see(table, "Bill")).get(0).getString("i");
        done(table, "Lisa", move("hold", "t", List.of(card)));
        assertEquals("Lisa has that one.", table.act("Bill", move("hold", "t", List.of(card)), _now));
        assertEquals("Lisa has that one.", table.act("Bill", move("put", "t", List.of(card), "to", "hand"), _now));
        //test1: what she holds is seen on its way by the others and not sent back to her
        String at = see(table, "Bill").getString("at");
        done(table, "Lisa", move("drag", "m", List.of(List.of(card, 3, 1))));
        assertEquals("[[\"" + card + "\",3.0,1.0]]", table.view("Bill", at, _now).getJSONArray("live").toString());
        assertNull(table.view("Lisa", at, _now).get("live"));
        //test2: a page that is gone lets go by itself, and the card is where it was
        _now += FreeTable.HOLD_MS + 1;
        done(table, "Bill", move("move", "m", List.of(List.of(card, -2, 2))));
        //test3: only one's own when the host says so, never somebody else's pile or hidden card
        done(table, "Bill", move("settings", "anybody", false));
        assertEquals("Only Bill moves this card.", table.act("Lisa", move("move", "m", List.of(List.of(card, 0, 0))), _now));
        done(table, "Bill", move("settings", "anybody", true));
        done(table, "Bill", move("flip", "t", List.of(card)));
        assertEquals("Only Bill turns this card over.", table.act("Lisa", move("flip", "t", List.of(card)), _now));
        assertEquals("That is Bill's.", table.act("Lisa", move("look", "p", card), _now));
        String reserve = pile(see(table, "Lisa"), 0, "reserve").getString("i");
        for (JSONObject move : List.of(move("put", "p", reserve, "to", "hand"), move("shuffle", "p", reserve), move("flipTop", "p", reserve), move("spread", "p", reserve), move("destiny", "p", reserve)))
            assertEquals("That is Bill's pile.", table.act("Lisa", move, _now));
        assertEquals("That card is not yours to take.", table.act("Lisa", move("put", "t", List.of(card), "to", "hand"), _now));
        //test4: but his lost card may be put on his Lost Pile
        done(table, "Lisa", move("put", "t", List.of(card), "to", pile(see(table, "Lisa"), 0, "lost").getString("i")));
    }

    @Test
    public void stepsAreTakenBackByWhoeverMadeThemOrWithTheirConsent() {
        FreeTable table = table(2, 7);
        String reserve = pile(see(table, "Bill"), 0, "reserve").getString("i");
        List<Integer> order = table.pileOf("Bill", "reserve").stream().map(FreeThing.Card::number).toList();
        done(table, "Bill", move("put", "p", reserve, "k", 2, "to", "hand"));
        done(table, "Bill", move("put", "p", reserve, "to", "table", "x", 1, "z", 2, "up", true));
        String card = loose(see(table, "Bill")).get(0).getString("i");
        done(table, "Lisa", move("activate", "k", 2));
        //test1: one after the other, past what somebody else did elsewhere
        done(table, "Bill", move("undo"));
        done(table, "Bill", move("undo"));
        assertEquals(order, table.pileOf("Bill", "reserve").stream().map(FreeThing.Card::number).toList());
        assertEquals(0, see(table, "Bill").getJSONArray("hand").size());
        assertEquals("There is nothing to take back.", table.act("Bill", move("undo"), _now));
        //test2: not when somebody has moved the card since
        done(table, "Bill", move("put", "p", reserve, "to", "table", "x", 1, "z", 2, "up", true));
        String laid = loose(see(table, "Bill")).get(0).getString("i");
        assertNotEquals(card, laid);
        done(table, "Lisa", move("move", "m", List.of(List.of(laid, 4, 1))));
        assertEquals("Something else was done with these cards since.", table.act("Bill", move("undo"), _now));
        //test3: somebody else's step with their yes
        done(table, "Bill", move("askUndo"));
        assertEquals(1, see(table, "Lisa").getJSONObject("table").getJSONObject("ask").getIntValue("of"));
        done(table, "Lisa", move("answerUndo", "yes", true));
        assertEquals(1, loose(see(table, "Bill")).get(0).getDoubleValue("x"));
        assertNull(see(table, "Lisa").getJSONObject("table").get("ask"));
        done(table, "Bill", move("undo"));
        //test4: a shuffle is for good, and what was done with the pile before it too
        done(table, "Bill", move("put", "p", reserve, "to", "hand"));
        done(table, "Bill", move("shuffle", "p", reserve));
        assertEquals("There is nothing to take back.", table.act("Bill", move("undo"), _now));
    }

    @Test
    public void aStepThatIsSentTwiceIsDoneOnce() {
        FreeTable table = table(1, 8);
        JSONObject draw = move("put", "p", pile(see(table, "Bill"), 0, "reserve").getString("i"), "to", "hand", "n", "77");
        done(table, "Bill", draw);
        done(table, "Bill", draw);
        assertEquals(1, see(table, "Bill").getJSONArray("hand").size());
    }

    @Test
    public void aStepThatCantBeDoneChangesNothing() {
        FreeTable table = table(2, 9);
        String reserve = pile(see(table, "Bill"), 0, "reserve").getString("i");
        done(table, "Bill", move("put", "p", reserve, "k", 3, "to", "hand"));
        List<String> hand = keys(see(table, "Bill").getJSONArray("hand"));
        String before = table.save().toJSONString();
        // the first two are there, the third is not
        assertNotNull(table.act("Bill", move("put", "c", List.of(hand.get(0), hand.get(1), "hnothing"), "to", "table"), _now));
        assertNotNull(table.act("Bill", move("put", "c", hand, "to", "seat5"), _now));
        JSONObject after = table.save();
        assertEquals(before, after.toJSONString());
    }

    @Test
    public void whoGetsUpTakesTheirCardsAlongAndNobodyElses() {
        FreeTable table = table(2, 10);
        String reserve = pile(see(table, "Lisa"), 1, "reserve").getString("i");
        done(table, "Lisa", move("put", "p", reserve, "k", 2, "to", "seat0"));
        done(table, "Bill", move("put", "p", pile(see(table, "Bill"), 0, "reserve").getString("i"), "k", 2, "to", "seat1"));
        assertEquals("Only the host does that.", table.act("Lisa", move("free", "seat", 0), _now));
        done(table, "Lisa", move("getUp"));
        List<Integer> left = table.allCards();
        assertEquals(70, left.size());
        assertEquals(70, new HashSet<>(left).size());
        assertEquals(List.of("Bill"), table.people());
        //test1: who comes next has an empty place
        assertTrue(table.sit("Mara", _now));
        assertFalse(see(table, "Mara").getJSONObject("table").getJSONArray("seats").getJSONObject(1).getBooleanValue("deck"));
        assertNull(table.bringDeck("Mara", deck(5, 60), List.of(), _now));
        //test2: the host leaves: somebody else is host
        done(table, "Bill", move("getUp"));
        assertEquals("Mara", table.host());
    }

    // ---- everything at random

    private static final Pattern CARD = Pattern.compile("\\b\\d+_\\d+\\b");

    /** What a page knows after the answers that it has got. */
    private static final class Page {
        final String who;
        String at;
        final Map<String, JSONObject> things = new TreeMap<>();
        Object table, hand, look;

        Page(String who) {
            this.who = who;
        }

        String hears(FreeTable table, long now) {
            String text = JSON.toJSONString(table.view(who, at, now), SerializerFeature.DisableCircularReferenceDetect);
            JSONObject view = JSON.parseObject(text);
            at = view.getString("at");
            if (view.getBooleanValue("whole")) {
                things.clear();
                look = null;
            }
            if (view.getJSONArray("gone") != null)
                view.getJSONArray("gone").forEach(things::remove);
            if (view.getJSONArray("things") != null)
                view.getJSONArray("things").forEach(thing -> things.put(((JSONObject) thing).getString("i"), (JSONObject) thing));
            if (view.containsKey("table"))
                this.table = view.get("table");
            if (view.containsKey("hand"))
                hand = view.get("hand");
            if (view.containsKey("look"))
                look = Boolean.FALSE.equals(view.get("look")) ? null : view.get("look");
            return text;
        }

    }

    @SafeVarargs
    private static <T> T one(Random random, T... of) {
        return of[random.nextInt(of.length)];
    }

    private JSONObject anyMove(Random random, Page page, int people) {
        List<String> things = new ArrayList<>(page.things.keySet()), cards = new ArrayList<>(), piles = new ArrayList<>();
        page.things.forEach((id, thing) -> (thing.getString("kind") == null && thing.getIntValue("n") == 1 ? cards : piles).add(id));
        List<String> hand = keys((JSONArray) page.hand), look = page.look == null ? List.of() : keys(((JSONObject) page.look).getJSONArray("cards"));
        String pile = piles.isEmpty() ? "none" : piles.get(random.nextInt(piles.size())), thing = things.isEmpty() ? "none" : things.get(random.nextInt(things.size()));
        List<String> some = new ArrayList<>();
        for (int i = random.nextInt(3); i >= 0 && !things.isEmpty(); i--)
            some.add((random.nextInt(4) > 0 && !cards.isEmpty() ? cards : things).get(random.nextInt((random.nextInt(4) > 0 && !cards.isEmpty() ? cards : things).size()) % Math.max(1, cards.isEmpty() ? things.size() : Math.min(cards.size(), things.size()))));
        List<String> held = hand.isEmpty() ? List.of() : List.of(hand.get(random.nextInt(hand.size()))), seen = look.isEmpty() ? List.of() : List.of(look.get(random.nextInt(look.size())));
        String to = one(random, "hand", "table", "table", "used", "lost", "reserve", "force", "outside", "seat" + random.nextInt(people), pile, thing);
        int x = random.nextInt(30) - 15, z = random.nextInt(14) - 7, k = 1 + random.nextInt(4);
        return switch (random.nextInt(36)) {
            case 0, 1, 2 -> move("put", "t", some, "to", to, "under", random.nextBoolean());
            case 3, 4, 5 -> move("put", "c", held, "to", to, "x", x, "z", z);
            case 6 -> move("put", "c", held, "to", "table", "up", random.nextBoolean());
            case 7, 8 -> move("put", "l", seen, "to", to, "under", random.nextBoolean());
            case 9, 10, 11 -> move("put", "p", pile, "k", k, "to", to, "bottom", random.nextInt(5) == 0, "x", x, "z", z);
            case 12 -> move("put", "t", some, "c", held, "l", seen, "p", pile, "to", to);
            case 13, 14 -> move("move", "m", List.of(List.of(thing, x, z), List.of(things.isEmpty() ? "none" : things.get(0), z, x)));
            case 15 -> move("turn", "t", some, "by", 90 * k);
            case 16, 17 -> move("flip", "t", some);
            case 18 -> move("flipTop", "p", pile);
            case 19, 20 -> move("attach", "t", some, "to", thing);
            case 21, 22 -> move("stack", "t", some);
            case 23 -> move("spread", "p", pile);
            case 24 -> move("shuffle", "p", pile);
            case 25 -> move("cut", "p", pile, "k", k);
            case 26 -> move("look", "p", thing, "k", random.nextInt(4));
            case 27 -> move("closeLook", "shuffle", random.nextBoolean());
            case 28 -> random.nextBoolean() ? move("show", "c", held, "to", random.nextInt(people)) : random.nextInt(6) > 0 ? move("show", "c", held) : move("show");
            case 29 -> move(one(random, "activate", "use", "lose", "retrieve", "recirculate", "endTurn", "destiny", "destinyDone"), "k", k);
            case 30 -> move("destiny", "p", pile);
            case 31, 32 -> random.nextInt(3) > 0 ? move("undo") : random.nextBoolean() ? move("askUndo") : move("answerUndo", "yes", true);
            case 33 -> move("hold", "t", some);
            case 34 -> move(random.nextBoolean() ? "letGo" : "drag", "t", some, "m", List.of(List.of(thing, x, z)));
            default -> random.nextInt(25) > 0 ? move("mark", "t", thing, "k", k) : move(one(random, "start", "ready", "counter", "roll", "seen", "name", "order", "longer"), "sides", 6, "p", pile, "name", "Mine");
        };
    }

    /**
     * Random steps of everybody, also such that can't be done. After each one every card is there once, no answer to
     * anybody has a card in it that they may not see, and what a page has put together from the answers is the table.
     */
    private void playAtRandom(int people, long seed, int steps) {
        Random random = new Random(seed);
        FreeTable table = table(people, seed);
        List<Integer> cards = table.allCards().stream().sorted().toList();
        List<Page> pages = new ArrayList<>();
        for (int i = 0; i < people; i++)
            pages.add(new Page(PEOPLE[i]));
        pages.forEach(page -> page.hears(table, _now));
        Set<String> public_ = new HashSet<>();
        Map<String, Set<String>> told = new HashMap<>(); // shown to somebody once: may be in what they were shown
        int worked = 0;
        for (int i = 0; i < steps; i++) {
            _now += random.nextInt(300);
            Page page = pages.get(random.nextInt(people));
            JSONObject move = anyMove(random, page, people);
            String before = JSON.toJSONString(page.hand);
            String why = table.act(page.who, move, _now);
            assertNotEquals("That did not work.", why, page.who + " " + move);
            worked += why == null ? 1 : 0;
            assertEquals(cards, table.allCards().stream().sorted().toList(), page.who + " " + move);
            if (why == null && "show".equals(move.getString("do"))) {
                Matcher matcher = CARD.matcher(before);
                while (matcher.find())
                    if (!move.containsKey("to") && !move.containsKey("c") || !move.containsKey("to"))
                        public_.add(matcher.group());
                    else
                        told.computeIfAbsent(PEOPLE[move.getIntValue("to")], any -> new HashSet<>()).add(matcher.group());
            }
            if (random.nextInt(50) == 0) { // the server starts again
                FreeTable same = FreeTable.load(JSON.parseObject(JSON.toJSONString(table.save(), SerializerFeature.DisableCircularReferenceDetect)), KINDS, random);
                assertEquals(cards, same.allCards().stream().sorted().toList());
            }
            JSONObject state = table.save();
            Set<String> seen = new HashSet<>();
            Map<String, Set<String>> hands = new HashMap<>();
            for (Object each : state.getJSONArray("things")) {
                JSONArray lie = ((JSONObject) each).getJSONArray("cards");
                if (!lie.isEmpty() && (lie.getJSONArray(lie.size() - 1).getIntValue(3) & 1) > 0)
                    seen.add(lie.getJSONArray(lie.size() - 1).getString(1));
                // in a pile, what lies with its front up may be read by everybody
                for (Object card : lie)
                    if ((((JSONArray) card).getIntValue(3) & 1) > 0)
                        public_.add(((JSONArray) card).getString(1));
            }
            public_.addAll(seen);
            for (Object each : state.getJSONArray("seats"))
                hands.put(((JSONObject) each).getString("name"), cardsIn(((JSONObject) each).getJSONArray("hand").toString()));
            if (random.nextInt(3) == 0)
                continue; // some pages are slow
            for (Page other : pages) {
                String text = other.hears(table, _now);
                JSONObject view = JSON.parseObject(text);
                // the cards on the table and the numbers: only what lies there with its front up
                assertSubset(cardsIn(String.valueOf(view.get("things"))), seen, other.who + " sees on the table, after " + move);
                assertSubset(cardsIn(String.valueOf(view.get("table"))), public_, other.who + " hears of the table");
                assertSubset(cardsIn(String.valueOf(view.get("log"))), public_, other.who + " reads " + view.get("log") + ", after " + move);
                assertSubset(cardsIn(String.valueOf(view.get("events"))), public_, other.who + " hears");
                assertSubset(cardsIn(String.valueOf(view.get("hand"))), hands.get(other.who), other.who + " has in hand");
                Set<String> shown = new HashSet<>(public_);
                shown.addAll(told.getOrDefault(other.who, Set.of()));
                assertSubset(cardsIn(String.valueOf(view.get("shown"))), shown, other.who + " was shown");
                if (view.get("look") instanceof JSONObject) {
                    JSONObject pile = other.things.get(view.getJSONObject("look").getString("pile"));
                    int owner = pile.getIntValue("o"), me = pages.indexOf(other);
                    if (owner != me && owner != -1)
                        assertSubset(cardsIn(view.getString("look")), public_, other.who + " looks into another's pile");
                }
            }
        }
        assertTrue(worked > steps / 8, worked + " of " + steps + " steps worked");
        for (Page page : pages) {
            page.hears(table, _now);
            Page fresh = new Page(page.who);
            fresh.hears(table, _now);
            for (Page each : List.of(page, fresh)) // where it is held at the moment comes in other words
                each.things.values().forEach(thing -> List.of("lx", "lz").forEach(thing::remove));
            fresh.things.forEach((id, thing) -> assertEquals(thing, page.things.get(id)));
            assertEquals(fresh.things.keySet(), page.things.keySet());
            assertEquals(fresh.table, page.table);
            assertEquals(fresh.hand, page.hand);
            assertEquals(fresh.look, page.look);
        }
    }

    private static Set<String> cardsIn(String text) {
        Set<String> cards = new HashSet<>();
        Matcher matcher = CARD.matcher(text);
        while (matcher.find())
            cards.add(matcher.group());
        return cards;
    }

    private static void assertSubset(Set<String> cards, Set<String> of, String what) {
        for (String card : cards)
            assertTrue(of.contains(card), what + ": " + card);
    }

    @Test
    public void noCardIsLostDoubledOrBetrayedByTwo() {
        for (long seed = 1; seed <= 6; seed++)
            playAtRandom(2, seed, 1500);
    }

    @Test
    public void norByEight() {
        playAtRandom(8, 11, 2500);
    }

    @Test
    public void aHiddenCardCantBeFollowedThroughAPileOrAHand() {
        FreeTable table = table(2, 12);
        String reserve = pile(see(table, "Bill"), 0, "reserve").getString("i");
        Map<String, String> ids = new HashMap<>();
        for (int round = 0; round < 40; round++) {
            done(table, "Bill", move("put", "p", reserve, "to", "table", "x", 0, "z", 2));
            JSONObject card = loose(see(table, "Lisa")).get(0);
            //test1: there is a back and nothing else, and the id is a new one each time
            assertEquals("{}", card.getString("top"));
            assertNull(ids.put(card.getString("i"), "pile"));
            //test2: through the hand: again a new one
            done(table, "Bill", move("put", "t", List.of(card.getString("i")), "to", "hand"));
            String inHand = keys(see(table, "Bill").getJSONArray("hand")).get(0);
            done(table, "Bill", move("put", "c", List.of(inHand), "to", "table", "up", false));
            String again = loose(see(table, "Lisa")).get(0).getString("i");
            assertNull(ids.put(again, "hand"));
            assertFalse(ids.containsKey(inHand));
            assertFalse(JSON.toJSONString(table.view("Lisa", null, _now)).contains(inHand));
            done(table, "Bill", move("put", "t", List.of(again), "to", reserve));
            done(table, "Bill", move("shuffle", "p", reserve));
        }
        //test3: a card laid on another makes a pile with an id of its own, and who takes one of them gets a new one
        done(table, "Bill", move("put", "p", reserve, "k", 2, "to", "table", "x", 0, "z", 2));
        List<JSONObject> two = loose(see(table, "Lisa"));
        done(table, "Bill", move("put", "t", List.of(two.get(0).getString("i")), "to", two.get(1).getString("i")));
        String made = loose(see(table, "Lisa")).get(0).getString("i");
        assertFalse(two.stream().anyMatch(card -> card.getString("i").equals(made)));
        //test4: who looks through a pile gets other keys after it was shuffled
        done(table, "Bill", move("look", "p", reserve));
        Set<String> first = new HashSet<>(keys(see(table, "Bill").getJSONObject("look").getJSONArray("cards")));
        done(table, "Bill", move("shuffle", "p", reserve));
        assertNull(see(table, "Bill").get("look"));
        done(table, "Bill", move("look", "p", reserve));
        assertTrue(keys(see(table, "Bill").getJSONObject("look").getJSONArray("cards")).stream().noneMatch(first::contains));
        assertNull(see(table, "Lisa").get("look"));
    }

    @Test
    public void aWatcherSeesNoHandAndMovesNothing() {
        FreeTable table = table(1, 13);
        done(table, "Bill", move("put", "p", pile(see(table, "Bill"), 0, "reserve").getString("i"), "k", 5, "to", "hand"));
        JSONObject view = see(table, "Nosy");
        assertNull(view.getJSONObject("table").get("me"));
        assertFalse(view.containsKey("hand"));
        assertEquals(Set.of(), cardsIn(view.toJSONString()));
        assertEquals("You have no seat here.", table.act("Nosy", move("activate"), _now));
    }
}
