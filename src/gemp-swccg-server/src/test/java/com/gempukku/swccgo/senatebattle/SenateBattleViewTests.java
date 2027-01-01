package com.gempukku.swccgo.senatebattle;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.senatebattle.EffectOnTable;
import com.gempukku.swccgo.logic.senatebattle.Politician;
import com.gempukku.swccgo.logic.senatebattle.SenateBattleEvent;
import com.gempukku.swccgo.logic.senatebattle.SenateBattleTable;
import com.gempukku.swccgo.logic.senatebattle.ShownCard;
import com.gempukku.swccgo.logic.senatebattle.Tactic;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.timing.DefaultUserFeedback;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** What the page of a Senate battle gets, and what it does not get to see. */
public class SenateBattleViewTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private static final SwccgoFormatLibrary FORMATS = new SwccgoFormatLibrary(LIBRARY);
    private static final String LIGHT = "light";
    private static final String DARK = "~dark";
    private static final String WATCHER = "watcher";

    private final DefaultUserFeedback _feedback = new DefaultUserFeedback();
    private DefaultSwccgGame _game;
    private SenateBattleTable _table;

    private void start(String light, String dark, int target, long seed) {
        SenateBattleLeaders.Entry one = SenateBattleLeaders.get().byId(light), other = SenateBattleLeaders.get().byId(dark);
        Map<String, SwccgDeck> decks = new HashMap<>(Map.of(LIGHT, one.deck(LIGHT), DARK, other.deck(DARK)));
        _game = new DefaultSwccgGame(FORMATS.getFormat("senatebattle"), decks, _feedback, LIBRARY, new HashMap<>(Map.of(LIGHT, 0, DARK, 0)), false);
        _feedback.setGame(_game);
        _game.getGameState().setRandomSeed(seed);
        _table = new SenateBattleTable(one.atTable(LIGHT, false), other.atTable(DARK, true), target, SenateBattleMotions.get().all(), new SenateBattleDialogue());
        _game.setSenateBattleTable(_table);
        _game.startGame();
    }

    /** The view as the page gets it. */
    private JSONObject view(String viewer) {
        return JSON.parseObject(JSON.toJSONString(SenateBattleView.build(_game, _table, null, viewer, _feedback.getAwaitingDecision(viewer)),
                SerializerFeature.DisableCircularReferenceDetect, SerializerFeature.WriteMapNullValue));
    }

    private String asked() {
        return _feedback.getUsersPendingDecision().iterator().next();
    }

    private void answer(int index) {
        String seat = asked();
        AwaitingDecision decision = _feedback.getAwaitingDecision(seat);
        _feedback.participantDecided(seat);
        try {
            decision.decisionMade(String.valueOf(index));
        } catch (DecisionResultInvalidException e) {
            throw new AssertionError(e);
        }
        _game.carryOutPendingActionsUntilDecisionNeeded();
    }

    private static JSONObject side(JSONObject view, String seat) {
        JSONArray sides = view.getJSONArray("sides");
        return seat.equals(sides.getJSONObject(0).getString("seat")) ? sides.getJSONObject(0) : sides.getJSONObject(1);
    }

    @Test
    public void nobodySeesWhatIsNotTheirs() {
        int seen = 0;
        String[][] pairings = {{"amidala", "lottdod"}, {"horox", "toonbuck"}, {"palpatine", "orn"}};
        for (int i = 0; i < pairings.length; i++) {
            start(pairings[i][0], pairings[i][1], SenateBattleTable.FULL_GAME, 7 + i);
            Random random = new Random(i);
            for (int decisions = 0; _game.getWinner() == null; decisions++) {
                assertTrue("the game goes on for ever", decisions < 2000);
                for (String viewer : List.of(LIGHT, DARK, WATCHER))
                    seen += check(view(viewer), viewer);
                answer(random.nextInt(_table.getOptions(asked()).size()));
            }
            JSONObject end = view(LIGHT);
            assertEquals("finished", end.getString("phase"));
            assertEquals(_game.getWinner(), end.getString("winner"));
            assertNull(end.get("decision"));
        }
        assertTrue("some next destinies are known", seen > 0);
    }

    /** @return how many destinies of the own deck the viewer knows */
    private int check(JSONObject view, String viewer) {
        int known = 0;
        assertEquals(viewer.equals(WATCHER) ? "spectator" : "player", view.getString("role"));
        assertEquals("the own decision only", viewer.equals(asked()), view.get("decision") != null);
        for (String seat : List.of(LIGHT, DARK)) {
            JSONObject side = side(view, seat);
            List<PhysicalCard> hand = _game.getGameState().getHand(seat);
            assertEquals(hand.size(), side.getIntValue("handCount"));
            assertEquals(seat.equals(viewer), side.containsKey("hand"));
            assertEquals(seat.equals(viewer), side.containsKey("next"));
            if (!seat.equals(viewer))
                continue;
            assertEquals(hand.size(), side.getJSONArray("hand").size());
            JSONArray next = side.getJSONArray("next");
            List<PhysicalCard> reserve = _game.getGameState().getReserveDeck(seat);
            for (int i = 0; i < next.size(); i++) {
                boolean knows = _table.getDelegation(seat).knows(reserve.get(i));
                assertEquals("a destiny the player has not seen", knows, next.get(i) != null);
                if (knows) {
                    known++;
                    assertEquals(reserve.get(i).getBlueprint().getDestiny(), next.getFloat(i), 0.01);
                }
            }
        }
        JSONArray events = view.getJSONArray("events");
        assertEquals(_table.getEvents().size(), events.size());
        for (int i = 0; i < events.size(); i++) {
            SenateBattleEvent event = _table.getEvents().get(i);
            assertEquals("both seats", 2, events.getJSONObject(i).getJSONObject("state").size());
            if (event.isOnlyForSeat() && !viewer.equals(event.getSeat())) {
                assertFalse(events.getJSONObject(i).containsKey("cards"));
                assertFalse(events.getJSONObject(i).containsKey("card"));
                assertFalse(events.getJSONObject(i).containsKey("text"));
            }
        }
        return known;
    }

    @Test
    public void aCardThatWasLookedAtIsShownToWhoLooked() {
        start("amidala", "orn", SenateBattleTable.QUICK_GAME, 3);
        PhysicalCard top = _game.getGameState().getReserveDeck(LIGHT).get(0);
        String title = top.getBlueprint().getTitle();
        _table.event(_game, "look", _table.getDelegation(DARK)).onlyForSeat().text("The next card is " + title + ".")
                .cards(List.of(new ShownCard(top.getCardId(), top.getBlueprintId(true), title, top.getBlueprint().getDestiny())));
        for (String viewer : List.of(LIGHT, DARK, WATCHER)) {
            JSONArray events = view(viewer).getJSONArray("events");
            JSONObject look = events.getJSONObject(events.size() - 1);
            assertEquals("look", look.getString("type"));
            if (viewer.equals(DARK)) {
                assertEquals(title, look.getJSONArray("cards").getJSONObject(0).getString("title"));
            } else {
                assertEquals(1, look.getIntValue("count"));
                assertFalse(look.toJSONString().contains(JSON.toJSONString(title)) || look.toJSONString().contains(title));
            }
        }
        // that they have seen it does not tell its owner what it is
        _table.getDelegation(DARK).sees(top);
        assertEquals(_table.getDelegation(LIGHT).knows(top), side(view(LIGHT), LIGHT).getJSONArray("next").get(0) != null);
    }

    @Test
    public void theSenateIsOpenToEverybody() {
        start("amidala", "lottdod", SenateBattleTable.FULL_GAME, 5);
        PhysicalCard effect = null;
        for (PhysicalCard card : _game.getGameState().getAllPermanentCards())
            if (card.getOwner().equals(DARK) && Tactic.forBlueprint(card.getBlueprintId(true)) == Tactic.SUBTRACT)
                effect = card;
        assertNotNull(effect);
        _table.getDelegation(DARK).addEffect(new EffectOnTable(effect, Tactic.SUBTRACT));
        for (String viewer : List.of(LIGHT, WATCHER)) {
            JSONObject view = view(viewer), dark = side(view, DARK);
            JSONObject leader = dark.getJSONArray("floor").getJSONObject(0);
            assertEquals(Politician.LOTT_DOD.getName(), leader.getString("name"));
            assertTrue(leader.getBooleanValue("leader"));
            assertEquals(4, leader.getIntValue("politics"));
            assertTrue(leader.getBooleanValue("senator"));
            assertEquals("12_179", dark.getJSONObject("objective").getString("blueprintId"));
            assertEquals(effect.getBlueprint().getTitle(), dark.getJSONArray("effects").getJSONObject(0).getString("title"));
            assertFalse(dark.getJSONArray("effects").getJSONObject(0).getBooleanValue("used"));
            assertNotNull(view.getJSONObject("motion").getString("resolution"));
            assertNotNull("the next motion is known", view.getJSONObject("next"));
            assertFalse("but not the ones after it", view.containsKey("agenda"));
        }
    }
}
