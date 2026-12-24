package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.GameEndReason;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.modifiers.ForceDrainModifier;
import com.gempukku.swccgo.logic.timing.GameResultListener;
import com.gempukku.swccgo.logic.timing.GameSnapshot;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** The provisional rules of docs/multiplayer.md at a real table. */
public class SeatsRulesTests {
    private static final Side D = Side.DARK, L = Side.LIGHT;

    private static SeatsTable threePlayers() {
        SeatsTable table = SeatsTable.withStockDecks(SeatPlan.Mode.FREE_FOR_ALL_3, "wc96", D, L, D);
        table.game.startGame();
        return table;
    }

    private static SeatsTable twoAgainstTwo() {
        SeatsTable table = SeatsTable.withStockDecks(SeatPlan.Mode.TWO_ON_TWO, "wc96", D, L, D, L);
        table.game.startGame();
        return table;
    }

    @Test
    public void TheBattleIsBetweenTheTwoPlayersPicked() throws Exception {
        //test1: three players at a site; the initiator picks the third one, and the second stays out
        SeatsTable table = threePlayers();
        table.playTo("p1", Phase.CONTROL);
        PhysicalCard site = table.site();
        PhysicalCard first = table.characterAt("p1", site), second = table.characterAt("p2", site), third = table.characterAt("p3", site);
        table.giveForce("p1", 5);
        table.playTo("p1", Phase.BATTLE);
        assertEquals(1, Collections.frequency(table.actions("p1"), "Initiate battle"));
        table.picks("p1", "Initiate battle");
        assertEquals(Arrays.asList("p2", "p3", "p2 and p3", "Cancel"), Arrays.asList(table.feedback.getAwaitingDecision("p1").getDecisionParameters().get("results")));
        table.answers("p1", "1");
        assertTrue(table.playUntil(() -> table.state().isDuringBattle(), 50));
        assertEquals(new HashSet<>(Arrays.asList(first, third)), new HashSet<>(table.state().getBattleState().getAllCardsParticipating()));
        assertEquals("p1", table.game.getOpponent("p3"));
        assertEquals("p3", table.game.getOpponent("p1"));
        assertTrue(table.playUntil(() -> !table.state().isDuringBattle(), 300));
        assertEquals(Zone.AT_LOCATION, second.getZone());
        assertEquals("p2", second.getOwner());
    }

    @Test
    public void OnlyThePickedOpponentLosesForceToADrain() throws Exception {
        //test2
        SeatsTable table = threePlayers();
        table.playTo("p1", Phase.ACTIVATE);
        PhysicalCard site = table.site();
        table.characterAt("p1", site);
        table.playTo("p1", Phase.CONTROL);
        int second = table.state().getPlayerLifeForce("p2"), third = table.state().getPlayerLifeForce("p3");
        table.picks("p1", "Force drain");
        table.answers("p1", "1");
        assertTrue(table.playUntil(() -> !table.state().isDuringForceDrain(), 100));
        assertEquals(second, table.state().getPlayerLifeForce("p2"));
        assertEquals(third - site.getBlueprint().getIconCount(com.gempukku.swccgo.common.Icon.LIGHT_FORCE), table.state().getPlayerLifeForce("p3"));
        //the page's log says who was drained
        assertTrue(table.messages().toString(), table.messages().stream().anyMatch(m -> m.startsWith("p1 initiates Force drain") && m.endsWith(" against p3")));
        assertTrue(table.state().getSeatsInPlay().isForceDrainedThisRound(site, "p1", "p3"));
        assertFalse(table.state().getSeatsInPlay().isForceDrainedThisRound(site, "p1", "p2"));
        assertTrue(table.playUntil(() -> table.state().getSeatsInPlay().getRound() == 2, 1000));
        assertFalse(table.state().getSeatsInPlay().isForceDrainedThisRound(site, "p1", "p3"));
    }

    @Test
    public void NobodyControlsWhileAnyOpponentIsThere() {
        //test3: control needs every opponent away, not only the one the player is facing
        SeatsTable table = threePlayers();
        table.playTo("p1", Phase.CONTROL);
        PhysicalCard site = table.site();
        table.characterAt("p1", site);
        assertTrue(Filters.controls("p1").accepts(table.game, site));
        table.characterAt("p3", site);
        assertEquals("p2", table.game.getOpponent("p1"));
        assertFalse(Filters.controls("p1").accepts(table.game, site));
        assertFalse(GameConditions.canInitiateForceDrainAtLocation(table.game, "p1", site));
    }

    @Test
    public void AConcedingPlayerLeavesAndTheOthersPlayOn() {
        //test4: p1 concedes on their own turn: their cards leave, their locations stay, p2's turn starts
        SeatsTable table = threePlayers();
        List<String> results = new ArrayList<>();
        table.game.addGameResultListener(new GameResultListener() {
            @Override
            public void gameFinished(String winner, String reason, Map<String, String> losers, String winnerSide, String loserSide) {
                results.add("two-player result");
            }

            @Override
            public void gameFinishedForSeats(SeatPlan plan, List<String> winners, String reason, Map<String, String> losers) {
                results.add(winners + " " + losers);
            }

            @Override
            public void gameCancelled() {
            }
        });
        table.playTo("p1", Phase.CONTROL);
        PhysicalCard character = table.characterAt("p1", table.site());
        int locations = table.state().getTopLocations().size();
        table.game.playerLost("p1", GameEndReason.LOSS__CONCEDED);
        table.game.carryOutPendingActionsUntilDecisionNeeded();
        assertNull(table.feedback.getAwaitingDecision("p1"));
        assertTrue(table.playUntil(() -> table.state().getCurrentPlayerId().equals("p2"), 50));
        assertTrue(character.getZone().toString(), character.getZone() == Zone.LOST_PILE || character.getZone() == Zone.TOP_OF_LOST_PILE);
        assertEquals(locations, table.state().getTopLocations().size());
        assertFalse(table.game.isFinished());
        table.playTo("p3", Phase.ACTIVATE);
        assertEquals(Collections.singletonList("p2"), table.state().getOpponents("p3"));
        assertEquals("p2", table.game.getOpponent("p3"));
        table.playTo("p2", Phase.ACTIVATE);
        table.game.playerLost("p3", GameEndReason.LOSS__DECISION_TIMEOUT);
        assertTrue(table.game.isFinished());
        assertEquals("p2", table.game.getWinner());
        assertEquals(Collections.singletonList("[p2] {p1=Conceded, p3=Decision timeout}"), results);
    }

    @Test
    public void SomeoneWhoConcedesInTheMiddleOfABattleDoesNotStopIt() throws Exception {
        //test5: the battle is finished for them, then they leave
        SeatsTable table = threePlayers();
        table.playTo("p1", Phase.CONTROL);
        PhysicalCard site = table.site();
        table.characterAt("p1", site);
        table.characterAt("p2", site);
        table.giveForce("p1", 5);
        table.playTo("p1", Phase.BATTLE);
        table.picks("p1", "Initiate battle");
        assertTrue(table.playUntil(() -> table.state().isDuringBattle(), 50));
        table.game.playerLost("p2", GameEndReason.LOSS__CONCEDED);
        table.game.carryOutPendingActionsUntilDecisionNeeded();
        assertTrue(table.playUntil(() -> !table.state().getSeatsInPlay().isLeaving("p2"), 300));
        assertFalse(table.state().isDuringBattle());
        table.playTo("p3", Phase.ACTIVATE);
        assertFalse(table.game.isFinished());
    }

    @Test
    public void ARevertBringsBackTheRoundButNotSomeoneWhoGaveUp() {
        //test6
        SeatsTable table = threePlayers();
        table.playTo("p3", Phase.DRAW);
        List<GameSnapshot> snapshots = table.game.getSnapshots();
        int snapshot = snapshots.get(snapshots.size() - 1).getId();
        table.playTo("p1", Phase.ACTIVATE);
        assertEquals(2, table.state().getSeatsInPlay().getRound());
        table.game.playerLost("p2", GameEndReason.LOSS__CONCEDED);
        table.game.carryOutPendingActionsUntilDecisionNeeded();
        table.game.requestRestoreSnapshot(snapshot);
        for (String player : table.plan.getPlayers())
            if (table.feedback.getAwaitingDecision(player) != null)
                table.feedback.participantDecided(player);
        table.game.carryOutPendingActionsUntilDecisionNeeded();
        assertEquals(1, table.state().getSeatsInPlay().getRound());
        assertEquals("p3", table.state().getCurrentPlayerId());
        assertTrue(table.playUntil(() -> table.state().getCurrentPlayerId().equals("p1"), 300));
        assertEquals(Arrays.asList("p1", "p3"), table.state().getSeatsInPlay().getPlayersIn());
    }

    @Test
    public void APartnerIsNeverAnOpponent() {
        //test7: p1 and p3 are partners
        SeatsTable table = twoAgainstTwo();
        table.playTo("p1", Phase.CONTROL);
        PhysicalCard site = table.site();
        PhysicalCard own = table.characterAt("p1", site), partners = table.characterAt("p3", site);
        assertFalse(Filters.opponents("p1").accepts(table.game, partners));
        assertFalse(Filters.opponents(own).accepts(table.game, partners));
        assertTrue(Filters.controls("p1").accepts(table.game, site));
        assertFalse(GameConditions.isOpponentsTurn(table.game, "p3"));
        assertTrue(GameConditions.isOpponentsTurn(table.game, "p2"));
        for (String player : table.plan.getPlayers())
            assertTrue(player, table.state().areOpponents(player, table.game.getOpponent(player)));
        PhysicalCard opponents = table.characterAt("p4", site);
        assertTrue(Filters.opponents("p1").accepts(table.game, opponents));
    }

    @Test
    public void ATeamWinsTogether() {
        //test8: a partner who is out wins with the one who is left
        SeatsTable table = twoAgainstTwo();
        table.playTo("p1", Phase.CONTROL);
        table.game.playerLost("p3", GameEndReason.LOSS__CONCEDED);
        table.game.carryOutPendingActionsUntilDecisionNeeded();
        table.playTo("p2", Phase.CONTROL);
        table.game.playerLost("p2", GameEndReason.LOSS__CONCEDED);
        table.game.carryOutPendingActionsUntilDecisionNeeded();
        assertFalse(table.game.isFinished());
        table.game.playerLost("p4", GameEndReason.LOSS__CONCEDED);
        assertTrue(table.game.isFinished());
        assertEquals(Arrays.asList("p1", "p3"), table.game.getWinners());
    }

    @Test
    public void EveryoneRecirculatesAtTheEndOfATurn() {
        //test9: also the player nobody faces
        SeatsTable table = threePlayers();
        table.playTo("p1", Phase.DRAW);
        PhysicalCard card = table.state().getReserveDeck("p3").get(0);
        table.state().removeCardsFromZone(Collections.singleton(card));
        table.state().addCardToTopOfZone(card, Zone.USED_PILE, "p3");
        assertEquals(1, table.state().getUsedPile("p3").size());
        table.playTo("p2", Phase.ACTIVATE);
        assertEquals(0, table.state().getUsedPile("p3").size());
    }

    @Test
    public void ADrainThatFinishesAPlayerEnds() throws Exception {
        //test10: more is drained than the player has left; the drain ends, the player leaves and the others go on
        SeatsTable table = threePlayers();
        table.playTo("p1", Phase.ACTIVATE);
        PhysicalCard site = table.site();
        PhysicalCard character = table.characterAt("p1", site);
        leaveOneForce(table, "p3");
        table.game.getModifiersEnvironment().addUntilEndOfTurnModifier(new ForceDrainModifier(character, Filters.sameCardId(site), 3, "p1"));
        table.playTo("p1", Phase.CONTROL);
        table.picks("p1", "Force drain");
        table.answers("p1", "1");
        assertTrue(table.playUntil(() -> table.state().getSeatsInPlay().getPlayersIn().equals(Arrays.asList("p1", "p2")) && !table.state().getSeatsInPlay().isLeaving("p3"), 100));
        assertFalse(table.game.isFinished());
        table.playTo("p2", Phase.ACTIVATE);
    }

    private static void leaveOneForce(SeatsTable table, String player) {
        List<PhysicalCard> deck = new ArrayList<>(table.state().getReserveDeck(player));
        deck.addAll(table.state().getForcePile(player));
        deck.addAll(table.state().getUsedPile(player));
        table.state().removeCardsFromZone(deck);
        for (PhysicalCard card : deck)
            table.state().addCardToTopOfZone(card, Zone.LOST_PILE, player);
        PhysicalCard last = table.state().getHand(player).get(0);
        table.state().removeCardsFromZone(Collections.singleton(last));
        table.state().addCardToZone(last, Zone.RESERVE_DECK, player);
    }

    @Test
    public void ABattleThatFinishesAPlayerEnds() throws Exception {
        //test12: more battle damage than the player has Force; the battle ends, the player leaves and the others go on
        SeatsTable table = threePlayers();
        table.playTo("p1", Phase.CONTROL);
        PhysicalCard site = table.site();
        for (int i = 0; i < 5; i++)
            table.characterAt("p1", site);
        table.characterAt("p2", site);
        table.giveForce("p1", 5);
        leaveOneForce(table, "p2");
        table.playTo("p1", Phase.BATTLE);
        table.picks("p1", "Initiate battle");
        assertTrue(table.playUntil(() -> !table.state().getSeatsInPlay().isIn("p2") && !table.state().getSeatsInPlay().isLeaving("p2"), 300));
        assertFalse(table.state().isDuringBattle());
        assertFalse(table.game.isFinished());
        table.playTo("p3", Phase.ACTIVATE);
    }

    @Test
    public void EveryoneAgreesToARevertAndAStateNoLongerKeptIsRefused() throws Exception {
        //test13
        SeatsTable table = threePlayers();
        table.playTo("p1", Phase.CONTROL);
        int dropped = table.game.getSnapshots().get(0).getId();
        table.playTo("p1", Phase.ACTIVATE);
        assertTrue(table.playUntil(() -> table.state().getSeatsInPlay().getRound() == 2 && table.state().getCurrentPhase() == Phase.CONTROL
                && table.feedback.getAwaitingDecision("p1") != null, 2000));
        table.game.requestRestoreSnapshot(dropped);
        assertFalse(table.game.isRestoreSnapshotPending());
        assertEquals(20, table.game.getSnapshots().size());

        String oldest = table.game.getSnapshots().get(0).getCurrentPlayerId();
        table.answers("p1", "revert");
        table.answers("p1", "0");
        table.answers("p2", "0");
        table.answers("p3", "0");
        assertTrue(table.messages().contains("Reverted to previous game state"));
        assertEquals(1, table.state().getSeatsInPlay().getRound());
        assertEquals(oldest, table.state().getCurrentPlayerId());
        assertTrue(table.playUntil(() -> table.state().getSeatsInPlay().getRound() == 2, 2000));
    }

    @Test
    public void OnlyTheLastStepsAreKeptToRevertTo() {
        //test11: also when somebody who will not have another turn is out
        SeatsTable table = threePlayers();
        table.playTo("p1", Phase.CONTROL);
        table.game.playerLost("p2", GameEndReason.LOSS__CONCEDED);
        table.game.carryOutPendingActionsUntilDecisionNeeded();
        assertTrue(table.playUntil(() -> table.state().getSeatsInPlay().getRound() == 4, 3000));
        assertTrue(table.game.getSnapshots().size() <= 20);
    }

    @Test
    public void PartnersShareALocationWithoutContestingIt() throws Exception {
        //test14: both control it and either may drain there, against an opponent, once a round for the two of them
        SeatsTable table = twoAgainstTwo();
        table.playTo("p1", Phase.ACTIVATE);
        PhysicalCard site = table.site();
        table.characterAt("p1", site);
        table.characterAt("p3", site);
        table.playTo("p1", Phase.CONTROL);
        assertTrue(Filters.controls("p1").accepts(table.game, site));
        assertTrue(Filters.controls("p3").accepts(table.game, site));
        assertFalse(Filters.controls("p2").accepts(table.game, site));
        int partner = table.state().getPlayerLifeForce("p3");
        table.picks("p1", "Force drain");
        assertEquals(Arrays.asList("p2", "p4"), Arrays.asList(table.feedback.getAwaitingDecision("p1").getDecisionParameters().get("results")));
        table.answers("p1", "0");
        assertTrue(table.playUntil(() -> !table.state().isDuringForceDrain(), 100));
        assertEquals(partner, table.state().getPlayerLifeForce("p3"));
        table.playTo("p3", Phase.CONTROL);
        assertEquals(1, table.state().getSeatsInPlay().getRound());
        // p2 was drained there this round, so p3 may only drain p4 (SeatsForceDrainTests)
        assertTrue(GameConditions.canInitiateForceDrainAtLocation(table.game, "p3", site));
    }

    @Test
    public void APartnerCannotBeBattled() throws Exception {
        //test15: partners alone at a site have nobody to battle; with an opponent there only that one can be battled
        SeatsTable table = twoAgainstTwo();
        table.playTo("p1", Phase.CONTROL);
        PhysicalCard site = table.site();
        PhysicalCard own = table.characterAt("p1", site), partners = table.characterAt("p3", site);
        table.giveForce("p1", 5);
        table.playTo("p1", Phase.BATTLE);
        assertFalse(table.actions("p1").contains("Initiate battle"));
        PhysicalCard opponents = table.characterAt("p4", site);
        assertFalse(Filters.controls("p1").accepts(table.game, site));
        table.playTo("p3", Phase.CONTROL);
        table.giveForce("p3", 5);
        table.playTo("p3", Phase.BATTLE);
        table.picks("p3", "Initiate battle");
        assertTrue(table.playUntil(() -> table.state().isDuringBattle(), 50));
        assertEquals(new HashSet<>(Arrays.asList(partners, opponents)), new HashSet<>(table.state().getBattleState().getAllCardsParticipating()));
        assertEquals(Zone.AT_LOCATION, own.getZone());
    }

    @Test
    public void AnAnswerThatDependsOnTheOpponentIsNotReusedForAnother() {
        //test16: one round of questions about p1's Force drain, facing p2, then p3, then p2 again
        SeatsTable table = threePlayers();
        table.playTo("p1", Phase.CONTROL);
        PhysicalCard site = table.site();
        PhysicalCard own = table.characterAt("p1", site);
        Condition facingSecond = (gameState, querying) -> "p2".equals(gameState.getOpponent("p1"));
        table.game.getModifiersEnvironment().addUntilEndOfTurnModifier(new ForceDrainModifier(own, Filters.sameLocation(own), facingSecond, 1, "p1"));
        List<Float> amounts = table.game.getModifiersQuerying().withQueryCache(() -> {
            List<Float> found = new ArrayList<>();
            for (String opponent : Arrays.asList("p2", "p3", "p2"))
                found.add(table.state().getSeatsInPlay().facing("p1", opponent,
                        () -> table.game.getModifiersQuerying().getForceDrainAmount(table.state(), site, "p1")));
            return found;
        });
        assertEquals(amounts.get(1) + 1, amounts.get(0), 0);
        assertEquals(amounts.get(0), amounts.get(2));
    }

    @Test
    public void CardsOnTheSideOfAPlayerWhoIsOutAreLost() {
        //test: a card deployed on somebody's side of the table goes to its owner's Lost Pile when that player is out, an opponent's and a partner's alike
        SeatsTable table = twoAgainstTwo();
        table.playTo("p1", Phase.CONTROL);
        List<PhysicalCard> onSide = new ArrayList<>();
        for (String owner : Arrays.asList("p2", "p3")) {
            PhysicalCard card = table.state().getReserveDeck(owner).get(0);
            table.state().removeCardFromZone(card);
            table.state().addCardToZone(card, Zone.SIDE_OF_TABLE, "p1");
            onSide.add(card);
        }
        PhysicalCard elsewhere = table.state().getReserveDeck("p2").get(0);
        table.state().removeCardFromZone(elsewhere);
        table.state().addCardToZone(elsewhere, Zone.SIDE_OF_TABLE, "p4");
        table.game.playerLost("p1", GameEndReason.LOSS__CONCEDED);
        table.game.carryOutPendingActionsUntilDecisionNeeded();
        assertTrue(table.playUntil(() -> !table.state().getPlayerOrder().getAllPlayers().contains("p1"), 50));
        for (PhysicalCard card : onSide) {
            assertTrue(card.getOwner() + ": " + card.getZone(), card.getZone() == Zone.LOST_PILE || card.getZone() == Zone.TOP_OF_LOST_PILE);
            assertTrue(table.state().getLostPile(card.getOwner()).contains(card));
        }
        assertEquals(Zone.SIDE_OF_TABLE, elsewhere.getZone());
    }

    @Test
    public void CardsOfAPlayerWhoIsOutThatComeBackAreLost() {
        //test: a card that would go to the Used Pile or hand of somebody who left (race destinies after the race) goes to their Lost Pile; others' cards go on as always
        SeatsTable table = twoAgainstTwo();
        table.playTo("p1", Phase.CONTROL);
        PhysicalCard late = table.state().getReserveDeck("p1").get(0), other = table.state().getReserveDeck("p2").get(0);
        table.game.playerLost("p1", GameEndReason.LOSS__CONCEDED);
        table.game.carryOutPendingActionsUntilDecisionNeeded();
        assertTrue(table.playUntil(() -> !table.state().getPlayerOrder().getAllPlayers().contains("p1"), 50));
        for (Zone zone : Arrays.asList(Zone.USED_PILE, Zone.HAND, Zone.RESERVE_DECK)) {
            table.state().removeCardFromZone(late);
            table.state().addCardToTopOfZone(late, zone, "p1");
            assertTrue(zone + ": " + late.getZone(), table.state().getLostPile("p1").contains(late));
            assertEquals(0, table.state().getPlayerLifeForce("p1") + table.state().getHand("p1").size());
        }
        table.state().removeCardFromZone(other);
        table.state().addCardToTopOfZone(other, Zone.USED_PILE, "p2");
        assertTrue(table.state().getUsedPile("p2").contains(other));
    }
}
