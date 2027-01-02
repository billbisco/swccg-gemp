package com.gempukku.swccgo.story;

import com.alibaba.fastjson.JSON;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.story.StoryRules;
import com.gempukku.swccgo.logic.story.StoryScenario;
import com.gempukku.swccgo.logic.story.StoryState;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.timing.DefaultUserFeedback;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The prologue's games on the engine: how each is set up, and the rules the story adds. */
public class StoryGameTests {
    private static final String LIGHT = "Traveller", DARK = "Empire";
    private final StoryBook _book = StoryBook.lightPrologue();

    {
        // No game of the book has a rescue at the moment; the engine can do it, and this is how it is written
        try (var in = StoryGameTests.class.getResourceAsStream("/story/rescue-game.json")) {
            _book.games.put("rescue", JSON.parseObject(new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8), StoryBook.Game.class));
        } catch (java.io.IOException exp) {
            throw new IllegalStateException(exp);
        }
    }

    private final class Table {
        final DefaultSwccgGame game;
        final DefaultUserFeedback feedback = new DefaultUserFeedback();
        final Map<String, Integer> light, dark;
        final StoryScenario scenario;

        Table(String id, String place) {
            StoryBook.Game spec = _book.games.get(id);
            String json = JSON.toJSONString(spec.scenario).replace("$crew", "2_6");
            scenario = JSON.parseObject(place == null ? json : json.replace("$place", place), StoryScenario.class);
            if (spec.banter)
                scenario.banter = _book.banter;
            // a deck of 60 as it is late in a campaign, and the enemy's of the same size
            light = new LinkedHashMap<>(StoryDecks.read(_book.startDeck));
            light.putAll(Map.of("2_6", 9, "1_146", 9, "1_31", 9, "1_90", 9, "1_105", 9, "502_1", 1, "7_9", 1));
            StoryDecks.lend(light, StoryDecks.needed(scenario, "light", spec.essential));
            light.merge("2_6", Math.max(0, 60 - StoryDecks.size(light)), Integer::sum);
            while (StoryDecks.size(light) > 60)
                light.merge(light.get("1_90") > 1 ? "1_90" : "1_105", -1, Integer::sum);
            dark = StoryDecks.sized(StoryDecks.swapped(_book.decks.get(spec.dark), spec.swap), StoryDecks.needed(scenario, "dark", null), StoryDecks.size(light));
            Map<String, SwccgDeck> decks = new HashMap<>();
            decks.put(LIGHT, StoryDecks.toDeck("light", light));
            decks.put(DARK, StoryDecks.toDeck("dark", dark));
            Map<String, Integer> clocks = new HashMap<>(Map.of(LIGHT, 0, DARK, 0));
            game = new DefaultSwccgGame(VirtualTableScenario._formatLibrary.getFormat(spec.format), decks, feedback, VirtualTableScenario._cardLibrary, clocks, false);
            feedback.setGame(game);
            game.getGameState().setRandomSeed(7);
            game.getGameState().setStory(scenario);
            game.startGame();
        }

        GameState state() {
            return game.getGameState();
        }

        StoryState story() {
            return state().getStory();
        }

        PhysicalCard site(int i) {
            return StoryRules.site(game, i);
        }

        List<String> at(int site, String player) {
            List<String> there = new ArrayList<>();
            for (PhysicalCard card : Filters.filterAllOnTable(game, Filters.and(Filters.owner(player), Filters.at(site(site)))))
                there.add(card.getBlueprintId(true));
            Collections.sort(there);
            return there;
        }

        /** Answers with whatever passes: an empty answer if it is allowed, else the first choice. */
        void pass() throws Exception {
            for (String player : List.of(DARK, LIGHT)) {
                AwaitingDecision decision = feedback.getAwaitingDecision(player);
                if (decision == null)
                    continue;
                feedback.participantDecided(player);
                List<String> answers = new ArrayList<>(List.of("", "0"));
                Map<String, String[]> params = decision.getDecisionParameters();
                for (String key : List.of("min", "defaultValue"))
                    if (params.get(key) != null)
                        answers.add(params.get(key)[0]);
                if (params.get("cardId") != null && params.get("cardId").length > 0)
                    answers.add(params.get("cardId")[0]);
                boolean done = false;
                for (String answer : answers) {
                    try {
                        decision.decisionMade(answer);
                        done = true;
                        break;
                    } catch (Exception wrong) {
                        // the next one
                    }
                }
                assertTrue(done, "no way to pass: " + decision.getText());
            }
            game.carryOutPendingActionsUntilDecisionNeeded();
        }

        void passUntil(String player, int turn, Phase phase) throws Exception {
            for (int i = 0; i < 2000 && game.getWinner() == null; i++) {
                if (state().getCurrentPlayerId().equals(player) && state().getPlayersLatestTurnNumber(player) == turn && state().getCurrentPhase() == phase
                        && feedback.getAwaitingDecision(player) != null)
                    return;
                pass();
            }
            throw new AssertionError("never got to turn " + turn + " " + phase + ", winner " + game.getWinner());
        }

        /** Chooses the story's own action with this text. */
        void choose(String text) throws Exception {
            AwaitingDecision decision = feedback.getAwaitingDecision(LIGHT);
            String[] texts = decision.getDecisionParameters().get("actionText");
            for (int i = 0; i < texts.length; i++) {
                if (texts[i].startsWith(text)) {
                    feedback.participantDecided(LIGHT);
                    decision.decisionMade(decision.getDecisionParameters().get("actionId")[i]);
                    game.carryOutPendingActionsUntilDecisionNeeded();
                    return;
                }
            }
            throw new AssertionError(text + " is not offered: " + String.join(", ", texts));
        }

        boolean offers(String text) {
            for (Action action : StoryRules.getTopLevelActions(game, LIGHT))
                if (action.getText().startsWith(text))
                    return true;
            return false;
        }

        void place(String player, String blueprint, int site) {
            for (List<PhysicalCard> pile : List.of(state().getReserveDeck(player), state().getHand(player), state().getForcePile(player), state().getUsedPile(player))) {
                for (PhysicalCard card : pile) {
                    if (card.getBlueprintId(true).equals(blueprint)) {
                        state().removeCardFromZone(card);
                        state().playCardToLocation(card, site(site), player);
                        return;
                    }
                }
            }
            throw new AssertionError(blueprint);
        }

        void clear(String player, int site) {
            for (PhysicalCard card : Filters.filterAllOnTable(game, Filters.and(Filters.owner(player), Filters.at(site(site))))) {
                state().removeCardFromZone(card);
                state().addCardToZone(card, Zone.OUT_OF_PLAY, player);
            }
        }
    }

    private static Map<String, Integer> allCards(Table table, String player) {
        Map<String, Integer> cards = new TreeMap<>();
        for (PhysicalCard card : table.state().getAllPermanentCards())
            if (player.equals(card.getOwner()))
                cards.merge(card.getBlueprintId(true), 1, Integer::sum);
        return cards;
    }

    @Test
    public void aRescueIsSetUpAsWritten() {
        Table table = new Table("rescue", null);
        assertEquals("1_129", table.site(0).getBlueprintId(true));
        assertEquals("1_133", table.site(1).getBlueprintId(true));
        assertEquals(1, Math.abs(table.site(0).getLocationZoneIndex() - table.site(1).getLocationZoneIndex()), "next to each other");
        assertEquals(List.of("2_6", "6_26"), table.at(0, LIGHT));
        assertEquals(List.of("2_92", "7_201", "7_201", "7_201"), table.at(0, DARK));
        List<String> hand = table.state().getHand(LIGHT).stream().map(c -> c.getBlueprintId(true)).toList();
        assertTrue(hand.containsAll(List.of("1_31", "2_6", "6_53", "4_48", "1_152")), hand.toString());
        assertEquals(8, hand.size());
        assertEquals(8, table.state().getHand(DARK).size());
        assertEquals(new TreeMap<>(table.light), allCards(table, LIGHT));
        assertEquals(new TreeMap<>(table.dark), allCards(table, DARK));
        assertEquals(60, StoryDecks.size(table.light));
        assertEquals(LIGHT, table.state().getCurrentPlayerId(), "the Light Side goes first");
    }

    @Test
    public void biggsComesOnTheThirdTurn() throws Exception {
        Table table = new Table("rescue", null);
        table.passUntil(LIGHT, 2, Phase.ACTIVATE);
        assertFalse(table.story().isRescued());
        assertFalse(table.offers("Withdraw"));
        table.passUntil(LIGHT, 3, Phase.ACTIVATE);
        assertTrue(table.story().isRescued());
        assertTrue(table.at(1, LIGHT).contains("1_3"));
        table.passUntil(LIGHT, 4, Phase.ACTIVATE);
        assertEquals(1, table.at(1, LIGHT).stream().filter("1_3"::equals).count());
    }

    @Test
    public void biggsComesOnTheSecondTurnWhenHalfIsGone() throws Exception {
        Table table = new Table("rescue", null);
        table.passUntil(LIGHT, 1, Phase.DEPLOY);
        int half = table.story().getLightStart() / 2;
        assertTrue(half > 20);
        while (table.state().getPlayerLifeForce(LIGHT) > half) {
            PhysicalCard top = table.state().getReserveDeck(LIGHT).stream().filter(c -> !"1_3".equals(c.getBlueprintId(true))).findFirst().orElseThrow();
            table.state().removeCardFromZone(top);
            table.state().addCardToTopOfZone(top, Zone.LOST_PILE, LIGHT);
        }
        table.passUntil(LIGHT, 2, Phase.ACTIVATE);
        assertTrue(table.story().isRescued());
    }

    @Test
    public void thePlayerLeavesWithBiggs() throws Exception {
        Table table = new Table("rescue", null);
        table.passUntil(LIGHT, 3, Phase.MOVE);
        table.choose("Withdraw");
        assertEquals(StoryState.WITHDREW, table.story().getOutcome());
        assertEquals(DARK, table.game.getWinner());
        assertTrue(table.game.isFinished());
    }

    @Test
    public void everyPatrolSiteHasItsTable() {
        for (StoryBook.Place place : _book.places.values()) {
            Table table = new Table("patrol", place.site);
            assertEquals(place.site, table.site(0).getBlueprintId(true));
            assertEquals(List.of("1_3", "2_6"), table.at(0, LIGHT));
            assertEquals(List.of("7_201", "7_201", "7_312"), table.at(0, DARK), place.name);
            assertEquals(new TreeMap<>(table.light), allCards(table, LIGHT));
        }
    }

    @Test
    public void aPatrolIsOverWhenNoEnemyIsLeft() throws Exception {
        Table table = new Table("patrol", "1_133");
        table.passUntil(LIGHT, 1, Phase.DEPLOY);
        assertNull(table.game.getWinner());
        table.clear(DARK, 0);
        table.pass();
        assertEquals(LIGHT, table.game.getWinner());
        assertEquals(StoryState.WON, table.story().getOutcome());
    }

    @Test
    public void theWayInIsWonByControlAtTheEndOfATurn() throws Exception {
        Table table = new Table("entry", null);
        table.passUntil(LIGHT, 1, Phase.DEPLOY);
        table.clear(DARK, 0);
        table.pass();
        assertNull(table.game.getWinner(), "not before the turn ends");
        for (int i = 0; i < 50 && table.game.getWinner() == null; i++)
            table.pass();
        assertEquals(LIGHT, table.game.getWinner());
    }

    @Test
    public void theAlarmBringsOneMoreSandtrooper() throws Exception {
        Table table = new Table("alarm", null);
        assertEquals("7_290", table.site(1).getBlueprintId(true));
        assertEquals(List.of("1_3", "1_31", "6_26"), table.at(1, LIGHT));
        assertEquals(List.of("1_194", "1_194", "2_91"), table.at(1, DARK));
        table.passUntil(DARK, 2, Phase.DRAW);
        assertFalse(table.at(1, DARK).contains("7_201"));
        table.passUntil(LIGHT, 3, Phase.ACTIVATE);
        assertEquals(1, table.at(1, DARK).stream().filter("7_201"::equals).count());
    }

    private void heist(String id, List<String> sites, int hidden, int eisley, int target, String ship) throws Exception {
        Table table = new Table(id, null);
        assertEquals(sites,
                List.of(0, 1, 2, 3, 4).stream().map(i -> table.site(i).getBlueprintId(true)).toList());
        for (int i = 1; i < 4; i++)
            assertEquals(1, table.site(i + 1).getLocationZoneIndex() - table.site(i).getLocationZoneIndex(), "in order: " + List.of(0, 1, 2, 3, 4).stream().map(n -> table.site(n).getTitle() + " " + table.site(n).getLocationZoneIndex()).toList());
        boolean second = "heist_b".equals(id);
        assertEquals(second ? List.of("1_3", "1_31", "6_26") : List.of("1_3", "6_26"), table.at(hidden, LIGHT));
        assertEquals(second ? List.of("1_312", "502_2", "7_201") : List.of("1_312", "502_2", "7_201", "7_201"), table.at(target, DARK));
        assertEquals(List.of("7_201", "7_312"), table.at(eisley, DARK));
        assertEquals(second ? List.of("1_304") : List.of("1_304", "1_304"), table.at(0, DARK));
        assertEquals(new TreeMap<>(table.light), allCards(table, LIGHT));
        assertEquals(new TreeMap<>(table.dark), allCards(table, DARK));
        assertEquals(60, StoryDecks.size(table.light));
        assertEquals(60, StoryDecks.size(table.dark));

        // The ship is not in the game until it is taken over
        table.passUntil(LIGHT, 1, Phase.CONTROL);
        assertFalse(table.offers("Take over"));
        table.passUntil(LIGHT, 1, Phase.DEPLOY);
        table.clear(DARK, target);
        PhysicalCard biggs = Filters.findFirstActive(table.game, null, Filters.title("Biggs Darklighter"));
        assertNotNull(biggs);
        table.state().moveCardToLocation(biggs, table.site(target));
        table.passUntil(LIGHT, 2, Phase.CONTROL);
        assertTrue(table.offers("Take over"));
        table.choose("Take over");
        assertTrue(table.story().isShipTaken());
        PhysicalCard craft = biggs.getAttachedTo();
        assertEquals(ship, craft.getBlueprintId(true));
        assertEquals(LIGHT, craft.getOwner());
        assertNull(table.game.getWinner());
        table.passUntil(LIGHT, 2, Phase.MOVE);
        table.state().moveCardToLocation(craft, table.site(0));
        table.pass();
        assertEquals(LIGHT, table.game.getWinner());
        assertEquals(StoryState.WON, table.story().getOutcome());
    }

    @Test
    public void theFreighterIsTakenBack() throws Exception {
        heist("heist_a", List.of("1_289", "1115_22", "7_133", "1_133", "1_129"), 1, 3, 4, "7_144");
    }

    /** SWCCG keeps Mos Eisley at the end of Tatooine's exterior sites, so the landing site lies at the other end. */
    @Test
    public void theSentinelIsStolen() throws Exception {
        heist("heist_b", List.of("1_289", "221_35", "7_133", "1115_22", "1_133"), 3, 4, 1, "7_307");
    }

    @Test
    public void peopleSaySomethingOnce() throws Exception {
        Table table = new Table("heist_a", null);
        table.passUntil(LIGHT, 1, Phase.DEPLOY);
        table.place(LIGHT, "502_1", 1);
        table.place(LIGHT, "7_9", 1);
        int before = said(table);
        table.pass();
        assertEquals(before + 4, said(table));
        table.pass();
        assertEquals(before + 4, said(table));
    }

    private static int said(Table table) {
        return (int) table.state().getLastMessages().stream().filter(m -> m.contains("storyLine")).count();
    }
}
