package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.cards.conditions.LostPodraceCondition;
import com.gempukku.swccgo.common.GameEndReason;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.seats.SeatsInPlay;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.timing.GuiUtils;
import com.gempukku.swccgo.logic.timing.PodraceStats;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Boonta Eve Podrace and 'insert' cards at a table with more than two players (docs/multiplayer-special-cards.md). */
public class SeatsPodraceTests {
    private static final Side D = Side.DARK, L = Side.LIGHT;
    private static final String ARENA = "11_94", DARK_RACE = "11_79", LIGHT_RACE = "11_24";
    private static final String START = "Initiate a Podrace", DRAW = "Draw race destiny";

    private SeatsTable table;
    private PhysicalCard arena;

    /** The Podrace Arena is on table, with p1's Boonta Eve Podrace on it. */
    private void setUp(SeatPlan.Mode mode, Side first) {
        Side second = first == D ? L : D;
        Map<String, String> cards = new HashMap<>();
        cards.put("p1", first == D ? ARENA + "," + DARK_RACE : LIGHT_RACE);
        cards.put("p2", first == D ? LIGHT_RACE + ",11_38" : ARENA);
        table = SeatsTable.withCards(mode, "wc96", cards, mode.getSeats() == 3 ? new Side[]{first, second, second} : new Side[]{first, second, first, second});
        table.game.startGame();
        table.playTo("p1", Phase.ACTIVATE);
        arena = table.location(first == D ? "p1" : "p2", ARENA);
        table.state().attachCard(table.takeFromAnywhere("p1", first == D ? DARK_RACE : LIGHT_RACE), arena);
        table.playTo("p1", Phase.CONTROL);
    }

    private SeatsInPlay seats() {
        return table.state().getSeatsInPlay();
    }

    /** Goes on until this player is asked for an action in the current phase. */
    private void asked(String player) {
        assertTrue(table.pending(), table.playUntil(() -> {
            AwaitingDecision decision = table.feedback.getAwaitingDecision(player);
            return decision != null && decision.getText().startsWith("Choose ") && decision.getText().contains(" action");
        }, 40));
    }

    private boolean may(String player, String action) {
        asked(player);
        return table.actions(player).contains(action);
    }

    private void start(String player) throws Exception {
        asked(player);
        table.picks(player, START);
        assertTrue(table.pending(), table.playUntil(() -> table.state().isDuringPodrace(), 30));
    }

    private void raceDestinies(String player, int number) {
        for (PhysicalCard card : new ArrayList<>(table.state().getReserveDeck(player))) {
            if (number > 0 && Float.valueOf(3).equals(card.getBlueprint().getDestiny())) {
                table.state().removeCardsFromZone(Collections.singleton(card));
                card.setRaceDestinyForPlayer(player);
                table.state().stackCard(card, arena, false, false, false);
                number--;
            }
        }
        assertEquals("cards of destiny 3", 0, number);
    }

    /** Race destinies for more than 24. */
    private void isFarAhead(String player) {
        List<PhysicalCard> cards = new ArrayList<>(table.state().getReserveDeck(player));
        cards.removeIf(card -> card.getBlueprint().getDestiny() == null);
        cards.sort((one, other) -> Float.compare(other.getBlueprint().getDestiny(), one.getBlueprint().getDestiny()));
        for (PhysicalCard card : cards) {
            if (GuiUtils.getHighestRaceTotal(table.game, player) > 24)
                return;
            table.state().removeCardsFromZone(Collections.singleton(card));
            card.setRaceDestinyForPlayer(player);
            table.state().stackCard(card, arena, false, false, false);
        }
        assertTrue(GuiUtils.getHighestRaceTotal(table.game, player) > 24);
    }

    private int lost(Map<String, Integer> before, String player) {
        return before.get(player) - table.state().getPlayerLifeForce(player);
    }

    private Map<String, Integer> lifeForce() {
        Map<String, Integer> lifeForce = new LinkedHashMap<>();
        for (String player : table.plan.getPlayers())
            lifeForce.put(player, table.state().getPlayerLifeForce(player));
        return lifeForce;
    }

    private void finishes() {
        assertTrue(table.pending(), table.playUntil(() -> !table.state().isDuringPodrace(), 300));
    }

    @Test
    public void AnyPlayerStartsTheOnePodraceOfTheGame() throws Exception {
        //test1: 2 against 2: opponents and the owner's partner may start it; once it was started nobody may again, with no copy
        setUp(SeatPlan.Mode.TWO_ON_TWO, D);
        for (String player : Arrays.asList("p2", "p3", "p4")) {
            assertTrue(player, may(player, START));
        }
        table.playTo("p1", Phase.DEPLOY);
        start("p3");
        isFarAhead("p1");
        finishes();
        table.state().attachCard(table.takeFromAnywhere("p2", LIGHT_RACE), arena);
        table.playTo("p2", Phase.CONTROL);
        for (String player : Arrays.asList("p2", "p3", "p4", "p1"))
            assertFalse(player, may(player, START));
    }

    @Test
    public void OnePodraceForEachPlayersCard() throws Exception {
        //test2: with the option p2's own copy may start a second Podrace, p1's may not; never two at a time
        setUp(SeatPlan.Mode.FREE_FOR_ALL_3, D);
        seats().setPodraces(SeatsInPlay.Podraces.ONE_PER_PLAYER);
        table.state().attachCard(table.takeFromAnywhere("p2", LIGHT_RACE), arena);
        table.playTo("p1", Phase.DEPLOY);
        table.picksCard("p1", table.state().getAttachedCards(arena).get(0));
        assertTrue(table.playUntil(() -> table.state().isDuringPodrace(), 30));
        assertFalse("one at a time", may("p2", START));
        isFarAhead("p3");
        finishes();
        table.playTo("p2", Phase.CONTROL);
        assertEquals("only p2's copy", 1, Collections.frequency(table.actions("p2"), START));
        table.picks("p2", START);
        assertTrue(table.playUntil(() -> table.state().isDuringPodrace(), 30));
        isFarAhead("p1");
        finishes();
        table.playTo("p3", Phase.CONTROL);
        assertFalse(may("p3", START));
        // Won one, lost none: each player's own record
        assertTrue(table.state().hasWonPodrace("p3") && table.state().hasWonPodrace("p1"));
    }

    @Test
    public void UnlimitedPodracing() throws Exception {
        //test3: the same card starts one Podrace after the other
        setUp(SeatPlan.Mode.FREE_FOR_ALL_3, D);
        seats().setPodraces(SeatsInPlay.Podraces.UNLIMITED);
        table.playTo("p1", Phase.DEPLOY);
        for (String player : Arrays.asList("p1", "p2")) {
            start(player);
            assertFalse(may("p3", START));
            isFarAhead("p3");
            finishes();
        }
        table.playTo("p3", Phase.DEPLOY);
        assertTrue(may("p3", START));
    }

    @Test
    public void TheDarkCardRacesInItsOwnersControlPhase() throws Exception {
        //test4: "your control phase": everybody, the partner too, draws once in p1's control phase and in nobody else's
        setUp(SeatPlan.Mode.TWO_ON_TWO, D);
        start("p1");
        for (String player : Arrays.asList("p2", "p3", "p4", "p1")) {
            assertTrue(player, may(player, DRAW));
            table.picks(player, DRAW);
            assertTrue(table.playUntil(() -> stacked(player) == 1, 30));
        }
        for (String player : Arrays.asList("p2", "p3", "p4", "p1"))
            assertFalse(player + " drew", may(player, DRAW));
        assertEquals("p1", table.state().getCurrentPlayerId());
        assertEquals(Phase.CONTROL, table.state().getCurrentPhase());
        table.playTo("p2", Phase.CONTROL);
        for (String player : table.plan.getPlayers())
            assertFalse(player, may(player, DRAW));
    }

    private int stacked(String player) {
        int number = 0;
        for (PhysicalCard card : table.state().getStackedCards(arena))
            if (player.equals(card.getRaceDestinyForPlayer()))
                number++;
        return number;
    }

    @Test
    public void TheLightCardRacesInTheNextOpponentsControlPhase() throws Exception {
        //test5: "opponent's control phase": everybody draws in p2's, nobody in p3's or p1's; when p2 is out, in p3's
        setUp(SeatPlan.Mode.FREE_FOR_ALL_3, L);
        start("p1");
        for (String player : table.plan.getPlayers())
            assertFalse("p1's phase: " + player, may(player, DRAW));
        table.playTo("p2", Phase.CONTROL);
        for (String player : table.plan.getPlayers()) {
            assertTrue(player, may(player, DRAW));
            table.picks(player, DRAW);
            assertTrue(table.playUntil(() -> stacked(player) == 1, 30));
        }
        assertEquals("p2", table.state().getCurrentPlayerId());
        assertEquals(Phase.CONTROL, table.state().getCurrentPhase());
        table.playTo("p3", Phase.CONTROL);
        for (String player : Arrays.asList("p3", "p1", "p2"))
            assertFalse("p3's phase: " + player, may(player, DRAW));
        leaves("p2");
        table.playTo("p1", Phase.CONTROL);
        table.playTo("p3", Phase.CONTROL);
        assertTrue(may("p3", DRAW));
        assertTrue(may("p1", DRAW));
    }

    private void leaves(String player) {
        table.game.playerLost(player, GameEndReason.LOSS__CONCEDED);
        table.game.carryOutPendingActionsUntilDecisionNeeded();
        assertTrue(table.playUntil(() -> !table.state().getPlayerOrder().getAllPlayers().contains(player), 60));
    }

    @Test
    public void TheWinnerChoosesAmongTheLast() throws Exception {
        //test6: p2 and p3 are last with the same total: the winner p1 is asked, and only the one chosen loses 6 Force
        setUp(SeatPlan.Mode.FREE_FOR_ALL_3, D);
        table.playTo("p1", Phase.DEPLOY);
        start("p1");
        isFarAhead("p1");
        raceDestinies("p2", 1);
        raceDestinies("p3", 1);
        Map<String, Integer> before = lifeForce();
        assertTrue(table.pending(), table.playUntil(() -> table.feedback.getAwaitingDecision("p1") != null
                && table.feedback.getAwaitingDecision("p1").getText().contains("loses it"), 300));
        assertEquals(Arrays.asList("p2", "p3"), Arrays.asList(table.feedback.getAwaitingDecision("p1").getDecisionParameters().get("results")));
        table.answers("p1", "1");
        finishes();
        assertEquals("p3", table.state().getPodraceLoser());
        // The race destiny went back to the Used Pile
        assertEquals(6 - 1, lost(before, "p3"));
        assertEquals(-1, lost(before, "p2"));
        LostPodraceCondition second = new LostPodraceCondition("p2"), third = new LostPodraceCondition("p3");
        assertFalse(second.isFulfilled(table.state(), table.game.getModifiersQuerying()));
        assertTrue(third.isFulfilled(table.state(), table.game.getModifiersQuerying()));
    }

    @Test
    public void ATeammateOfTheWinnerNeverLoses() throws Exception {
        //test7: each player races alone; p3 has the lowest total of all, but is p1's partner, so p4 loses
        setUp(SeatPlan.Mode.TWO_ON_TWO, D);
        table.playTo("p1", Phase.DEPLOY);
        start("p1");
        isFarAhead("p1");
        raceDestinies("p2", 2);
        raceDestinies("p4", 1);
        Map<String, Integer> before = lifeForce();
        finishes();
        assertEquals("p4", table.state().getPodraceLoser());
        assertEquals(6 - 1, lost(before, "p4"));
        assertEquals(-2, lost(before, "p2"));
        assertEquals(0, lost(before, "p3"));
    }

    @Test
    public void EverybodyNotOnTheWinnersTeamLoses() throws Exception {
        //test8: the table option: p2 and p4 lose 6 Force each, the partner nothing; nobody is asked, and the loser on record is the last
        setUp(SeatPlan.Mode.TWO_ON_TWO, D);
        seats().setEverybodyElseLosesPodrace(true);
        table.playTo("p1", Phase.DEPLOY);
        start("p2");
        isFarAhead("p1");
        raceDestinies("p2", 2);
        Map<String, Integer> before = lifeForce();
        finishes();
        assertEquals(6 - 2, lost(before, "p2"));
        assertEquals(6, lost(before, "p4"));
        assertEquals(0, lost(before, "p3"));
        assertEquals("p4", table.state().getPodraceLoser());
        assertTrue(table.state().hasLostPodrace("p2") && table.state().hasLostPodrace("p4"));
        assertFalse(table.state().hasLostPodrace("p3") || table.state().hasLostPodrace("p1"));
    }

    @Test
    public void ARacerWhoGoesOutTakesTheirRaceDestiniesAlong() throws Exception {
        //test9: the race goes on without them: their cards are lost and they cannot be the last
        setUp(SeatPlan.Mode.FREE_FOR_ALL_4, D);
        table.playTo("p1", Phase.DEPLOY);
        start("p1");
        raceDestinies("p2", 1);
        List<PhysicalCard> own = new ArrayList<>(table.state().getStackedCards(arena));
        leaves("p2");
        assertTrue(table.state().isDuringPodrace());
        assertTrue(table.state().getLostPile("p2").containsAll(own));
        assertEquals(0, stacked("p2"));
        raceDestinies("p3", 1);
        isFarAhead("p1");
        finishes();
        assertEquals("p4", table.state().getPodraceLoser());
    }

    @Test
    public void ThePodraceEndsWithoutAWinnerWhenItsCardLeaves() throws Exception {
        //test10: p1, who owns Boonta Eve Podrace, goes out: the others get their race destinies back and nobody wins or loses
        setUp(SeatPlan.Mode.FREE_FOR_ALL_3, D);
        table.playTo("p1", Phase.DEPLOY);
        start("p1");
        raceDestinies("p1", 1);
        raceDestinies("p2", 2);
        Map<String, Integer> before = lifeForce();
        leaves("p1");
        assertFalse(table.state().isDuringPodrace());
        assertTrue(table.state().getStackedCards(arena).isEmpty());
        assertEquals(-2, lost(before, "p2"));
        assertEquals(0, lost(before, "p3"));
        assertFalse(table.state().hasWonPodrace("p2") || table.state().hasLostPodrace("p3"));
        table.playTo("p3", Phase.CONTROL);
    }

    @Test
    public void ThePageGetsEverybodysRaceTotal() throws Exception {
        //test11: -1 without a Podrace, then each player's own total, partners apart
        setUp(SeatPlan.Mode.TWO_ON_TWO, D);
        assertEquals(-1, GuiUtils.getHighestRaceTotal(table.game, "p3"), 0);
        table.playTo("p1", Phase.DEPLOY);
        start("p1");
        raceDestinies("p1", 2);
        raceDestinies("p3", 1);
        assertEquals(6, GuiUtils.getHighestRaceTotal(table.game, "p1"), 0);
        assertEquals(0, GuiUtils.getHighestRaceTotal(table.game, "p2"), 0);
        assertEquals(3, GuiUtils.getHighestRaceTotal(table.game, "p3"), 0);
    }

    @Test
    public void NeckAndNeckIsAboutTheNextControlPhaseWithARace() throws Exception {
        //test14: Neck And Neck (11_38) played in p2's deploy phase: p2's and p3's own control phases do not count, in p1's the one chosen draws nothing, a round later again
        setUp(SeatPlan.Mode.FREE_FOR_ALL_3, D);
        table.playTo("p1", Phase.DEPLOY);
        start("p1");
        table.playTo("p2", Phase.DEPLOY);
        PhysicalCard neck = table.takeFromAnywhere("p2", "11_38");
        table.state().addCardToZone(neck, Zone.HAND, "p2");
        table.playTo("p2", Phase.MOVE);
        table.picksCard("p2", neck);
        assertTrue(table.pending(), table.playUntil(() -> table.feedback.getAwaitingDecision("p2") != null
                && table.feedback.getAwaitingDecision("p2").getDecisionParameters().get("results") != null, 10));
        List<String> opponents = Arrays.asList(table.feedback.getAwaitingDecision("p2").getDecisionParameters().get("results"));
        table.answers("p2", String.valueOf(opponents.indexOf("p3")));
        assertTrue(table.pending(), table.playUntil(() -> table.messages().stream().anyMatch(message -> message.contains("p3 draw no race destiny next time")), 60));
        table.playTo("p3", Phase.CONTROL);
        table.playTo("p1", Phase.CONTROL);
        assertTrue(may("p1", DRAW));
        assertTrue(may("p2", DRAW));
        assertFalse(may("p3", DRAW));
        table.playTo("p2", Phase.CONTROL);
        table.playTo("p1", Phase.CONTROL);
        assertTrue(may("p3", DRAW));
    }

    // 'Insert' cards

    private static final String INSERT = "4_114";

    /** Whose Reserve Deck p1 may put 3,720 To 1 in, when these players' copies wait in p3's already. */
    private List<String> decksFor(boolean fromEachPlayer, String... inserted) throws Exception {
        Map<String, String> cards = new HashMap<>();
        for (String player : Arrays.asList("p1", "p2"))
            cards.put(player, INSERT + "," + INSERT);
        table = SeatsTable.withCards(SeatPlan.Mode.FREE_FOR_ALL_3, "wc96", cards, D, D, L);
        table.game.startGame();
        seats().setInsertCardFromEachPlayer(fromEachPlayer);
        table.playTo("p1", Phase.CONTROL);
        for (String player : inserted) {
            PhysicalCard card = table.take(player, INSERT);
            card.setInserted(true);
            table.state().addCardToZone(card, Zone.RESERVE_DECK, "p3");
        }
        PhysicalCard own = table.inHand("p1", INSERT);
        table.giveForce("p1", 5);
        table.playTo("p1", Phase.DEPLOY);
        String[] offered = table.feedback.getAwaitingDecision("p1").getDecisionParameters().get("cardId");
        if (!Arrays.asList(offered).contains(String.valueOf(own.getCardId())))
            return Collections.emptyList();
        table.picksCard("p1", own);
        List<String> decks = new ArrayList<>();
        table.playUntil(() -> {
            AwaitingDecision decision = table.feedback.getAwaitingDecision("p1");
            if (decision != null && "Choose player".equals(decision.getText()) && decks.isEmpty())
                decks.addAll(Arrays.asList(decision.getDecisionParameters().get("results")));
            for (String player : Arrays.asList("p2", "p3"))
                if (table.state().getReserveDeck(player, false).contains(own) && decks.isEmpty())
                    decks.add(player);
            return !decks.isEmpty();
        }, 20);
        return decks;
    }

    @Test
    public void OneInsertCardOfANameInADeck() throws Exception {
        //test12: whoever put it there, p3's deck is closed to a second one; with the option only to a second one of the same player
        assertEquals(Arrays.asList("p2", "p3"), decksFor(false));
        assertEquals(Collections.singletonList("p2"), decksFor(false, "p2"));
        assertEquals(Arrays.asList("p2", "p3"), decksFor(true, "p2"));
    }

    @Test
    public void NoSecondInsertCardOfTheSamePlayerInADeck() throws Exception {
        //test13: with and without the option
        assertFalse(decksFor(false, "p1").contains("p3"));
        assertFalse(decksFor(true, "p1").contains("p3"));
    }

    private String told() {
        table.game.getGameStats().updateGameStats(table.game);
        PodraceStats podrace = table.game.getGameStats().getPodrace();
        return podrace == null ? "nothing" : podrace.racers() + " " + podrace.controlOf() + " " + podrace.winner() + " " + podrace.losers();
    }

    @Test
    public void ThePageIsToldAboutTheRace() throws Exception {
        //test: who races, whose control phase counts (Light card: the next opponent after its owner), winner and loser while the race is finished
        setUp(SeatPlan.Mode.FREE_FOR_ALL_3, L);
        assertEquals("nothing", told());
        start("p1");
        assertEquals("[] p2 null []", told());
        raceDestinies("p3", 1);
        assertEquals("[p3] p2 null []", told());
        isFarAhead("p1");
        List<String> seen = new ArrayList<>();
        assertTrue(table.pending(), table.playUntil(() -> {
            seen.add(told());
            return !table.state().isDuringPodrace();
        }, 300));
        assertTrue(seen.toString(), seen.contains("[p1, p3] null p1 [p2]"));
        assertEquals("nothing", seen.get(seen.size() - 1));
    }

    @Test
    public void ThePageIsToldThatEverybodyElseLost() throws Exception {
        //test: with the option every opponent of the winner is named, the winner's partner is not
        setUp(SeatPlan.Mode.TWO_ON_TWO, D);
        seats().setEverybodyElseLosesPodrace(true);
        start("p1");
        assertEquals("[] p1 null []", told());
        isFarAhead("p1");
        List<String> seen = new ArrayList<>();
        assertTrue(table.pending(), table.playUntil(() -> {
            seen.add(told());
            return !table.state().isDuringPodrace();
        }, 400));
        assertTrue(seen.toString(), seen.contains("[p1] null p1 [p2, p4]"));
        assertEquals("nothing", seen.get(seen.size() - 1));
    }
}
