package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.BattleSides;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.logic.modifiers.MayNotApplyAbilityForBattleDestinyModifier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Cards that start a battle by themselves, and cards about the defender, in a free-for-all. */
public class SeatsBattleFromCardTests {
    private static final Side D = Side.DARK, L = Side.LIGHT;
    private static final String LUKE = "1_19", TROOPER = "1_194", CANTINA = "1_290";

    private static SeatsTable table(String... playersAndCards) {
        Map<String, String> cards = new HashMap<>();
        for (int i = 0; i < playersAndCards.length; i += 2)
            cards.put(playersAndCards[i], playersAndCards[i + 1]);
        SeatsTable table = SeatsTable.withCards(SeatPlan.Mode.FREE_FOR_ALL_3, "wc96", cards, D, L, L);
        table.game.startGame();
        table.playTo("p1", Phase.CONTROL);
        return table;
    }

    /** A location of p1; the player may have started with it. */
    private static PhysicalCard location(SeatsTable table, String blueprintId) {
        for (PhysicalCard onTable : table.state().getTopLocations()) {
            if (onTable.getBlueprintId(true).equals(blueprintId))
                return onTable;
        }
        return table.location("p1", blueprintId);
    }

    private static boolean asked(SeatsTable table, String player, String text) {
        return table.feedback.getAwaitingDecision(player) != null && table.feedback.getAwaitingDecision(player).getText().contains(text);
    }

    private static boolean isOffered(SeatsTable table, String player, String action) {
        return table.feedback.getAwaitingDecision(player) != null && table.actions(player).contains(action);
    }

    private static void waitFor(SeatsTable table, String player, String text) {
        assertTrue(table.pending(), table.playUntil(() -> asked(table, player, text), 60));
    }

    /** Answers a question that has a list of texts to choose from. */
    private static void says(SeatsTable table, String player, String result) throws Exception {
        List<String> results = Arrays.asList(table.feedback.getAwaitingDecision(player).getDecisionParameters().get("results"));
        assertTrue(result + " is not one of " + results, results.contains(result));
        table.answers(player, String.valueOf(results.indexOf(result)));
    }

    private static String ids(PhysicalCard... cards) {
        List<String> ids = new ArrayList<>();
        for (PhysicalCard card : cards)
            ids.add(String.valueOf(card.getCardId()));
        return String.join(",", ids);
    }

    @Test
    public void LocalTroubleIsAgainstTheOwnerOfTheCharacter() throws Exception {
        //test1: Local Trouble (V), "opponent takes no battle damage here": p1 picks p3's character; p2 is there too and is not in it
        SeatsTable table = table("p1", "1102_41," + CANTINA + "," + TROOPER + "," + TROOPER, "p2", LUKE, "p3", LUKE);
        PhysicalCard cantina = location(table, CANTINA);
        PhysicalCard first = table.at(cantina, "p1", TROOPER), second = table.at(cantina, "p1", TROOPER);
        PhysicalCard other = table.at(cantina, "p2", LUKE), attacked = table.at(cantina, "p3", LUKE);
        table.inHand("p1", "1102_41");
        table.giveForce("p1", 5);
        assertTrue(table.pending(), table.playUntil(() -> isOffered(table, "p1", "Initiate Local Trouble battle"), 100));
        table.picks("p1", "Initiate Local Trouble battle");
        says(table, "p1", "p3");
        table.answers("p1", ids(first, second));
        // There is one character to choose
        if (asked(table, "p1", "opponent's character"))
            table.answers("p1", ids(attacked));
        assertTrue(table.pending(), table.playUntil(() -> table.state().isDuringBattle(), 50));
        BattleSides sides = table.state().getBattleState().getSides();
        assertEquals(Collections.singletonList("p1"), sides.getAttackers());
        assertEquals(Collections.singletonList("p3"), sides.getDefenders());
        assertTrue(Filters.participatingInBattle.accepts(table.game, attacked));
        assertFalse(Filters.participatingInBattle.accepts(table.game, other));
        assertTrue(table.game.getModifiersQuerying().isTakesNoBattleDamage(table.state(), "p3"));
        assertFalse(table.game.getModifiersQuerying().isTakesNoBattleDamage(table.state(), "p1"));
        assertTrue(table.playUntil(() -> !table.state().isDuringBattle(), 300));
    }

    @Test
    public void BesiegedIsAgainstTheOwnersOfTheCharactersAboard() throws Exception {
        //test2: Besieged on p2's captured Falcon with p2's character aboard; p3 has somebody in the Launch Bay and is not in it
        SeatsTable table = table("p1", "2_117,2_155,2_115,4_165,1_289," + TROOPER, "p2", "1_143," + LUKE, "p3", LUKE);
        PhysicalCard system = location(table, "1_289");
        // A captured starship escapes from a Star Destroyer without a tractor beam
        table.state().attachCard(table.take("p1", "2_115"), table.at(system, "p1", "2_155"));
        PhysicalCard bay = table.location("p1", "4_165");
        PhysicalCard falcon = table.at(system, "p2", "1_143");
        table.state().captureStarship(table.game, falcon, bay);
        PhysicalCard aboard = table.take("p2", LUKE);
        table.state().attachCardInPassengerCapacitySlot(aboard, falcon);
        PhysicalCard mine = table.at(bay, "p1", TROOPER), outside = table.at(bay, "p3", LUKE);
        table.state().attachCard(table.take("p1", "2_117"), falcon);
        table.giveForce("p1", 5);
        table.playTo("p1", Phase.BATTLE);
        table.picks("p1", "Initiate Besieged battle");
        table.answers("p1", ids(mine));
        assertTrue(table.pending(), table.playUntil(() -> table.state().isDuringBattle(), 50));
        BattleSides sides = table.state().getBattleState().getSides();
        assertEquals(Collections.singletonList("p1"), sides.getAttackers());
        assertEquals(Collections.singletonList("p2"), sides.getDefenders());
        assertTrue(Filters.participatingInBattle.accepts(table.game, aboard));
        assertFalse(Filters.participatingInBattle.accepts(table.game, outside));
        assertTrue(table.playUntil(() -> !table.state().isDuringBattle(), 300));
    }

    @Test
    public void CounterattackTurnsTheBattleRound() throws Exception {
        //test3: p2 attacks p1; when it has ended p1 attacks p2 with Counterattack. p3 stays out both times and
        // may not play the same card for the Light Side, Here We Go Again
        SeatsTable table = table("p1", "8_138", "p3", "8_54," + LUKE);
        PhysicalCard site = table.site();
        for (int i = 0; i < 4; i++) {
            table.characterAt("p1", site);
            table.characterAt("p2", site);
        }
        PhysicalCard outside = table.at(site, "p3", LUKE);
        PhysicalCard counterattack = table.take("p1", "8_138"), hereWeGoAgain = table.take("p3", "8_54");
        table.playTo("p2", Phase.CONTROL);
        table.giveForce("p1", 5);
        table.giveForce("p2", 5);
        table.giveForce("p3", 5);
        table.playTo("p2", Phase.BATTLE);
        table.picks("p2", "Initiate battle");
        says(table, "p2", "p1");
        assertTrue(table.pending(), table.playUntil(() -> table.state().isDuringBattle(), 50));
        assertEquals(Collections.singletonList("p1"), table.state().getBattleState().getSides().getDefenders());
        boolean[] offeredToP3 = {false};
        assertTrue(table.pending() + " " + counterattack.getZone(), table.playUntil(() -> {
            // The simplest answers pay battle damage with cards from hand
            if (table.state().isDuringBattle()) {
                keepInHand(table, counterattack);
                keepInHand(table, hereWeGoAgain);
            }
            offeredToP3[0] |= isOffered(table, "p3", "Initiate a new battle");
            return isOffered(table, "p1", "Initiate a new battle");
        }, 300));
        assertFalse(table.state().isDuringBattle());
        table.picks("p1", "Initiate a new battle");
        assertTrue(table.pending(), table.playUntil(() -> {
            offeredToP3[0] |= isOffered(table, "p3", "Initiate a new battle");
            return table.state().isDuringBattle();
        }, 50));
        BattleSides sides = table.state().getBattleState().getSides();
        assertEquals(Collections.singletonList("p1"), sides.getAttackers());
        assertEquals(Collections.singletonList("p2"), sides.getDefenders());
        assertFalse(Filters.participatingInBattle.accepts(table.game, outside));
        assertFalse(offeredToP3[0]);
        for (String player : Arrays.asList("p1", "p2"))
            assertTrue(player, table.game.getModifiersQuerying().isTakesNoBattleDamage(table.state(), player));
        assertTrue(table.playUntil(() -> !table.state().isDuringBattle(), 300));
    }

    private static void keepInHand(SeatsTable table, PhysicalCard card) {
        if (card.getZone() == Zone.HAND)
            return;
        if (table.state().getLostPile(card.getOwner()).contains(card))
            table.state().removeCardsFromZone(Collections.singleton(card));
        table.state().addCardToZone(card, Zone.HAND, card.getOwner());
    }

    @Test
    public void OneOfTheDefendersLosesForceToFirstStrike() throws Exception {
        //test4: First Strike, "defender loses 1 Force": p1 attacks p2 and p3 and chooses which of them
        SeatsTable table = table("p1", "7_229");
        PhysicalCard site = table.site();
        for (String player : Arrays.asList("p1", "p2", "p3"))
            table.characterAt(player, site);
        table.state().addCardToZone(table.take("p1", "7_229"), Zone.SIDE_OF_TABLE, "p1");
        table.giveForce("p1", 5);
        table.playTo("p1", Phase.BATTLE);
        table.picks("p1", "Initiate battle");
        says(table, "p1", "p2 and p3");
        waitFor(table, "p1", "Choose who loses Force");
        int[] lost = {table.state().getLostPile("p2").size(), table.state().getLostPile("p3").size()};
        says(table, "p1", "p3");
        assertTrue(table.pending(), table.playUntil(() -> table.pending().contains("weapons segment"), 60));
        assertEquals(Arrays.asList(lost[0], lost[1] + 1), Arrays.asList(table.state().getLostPile("p2").size(), table.state().getLostPile("p3").size()));
    }

    @Test
    public void EachPlayerInTheBattleTargetsForBriefLossOfControl() throws Exception {
        //test5: Brief Loss Of Control, "each player to target one of that player's characters involved in the battle"
        SeatsTable table = table("p1", "5_133");
        PhysicalCard site = table.site();
        Map<String, PhysicalCard> characters = new HashMap<>();
        for (String player : Arrays.asList("p1", "p2", "p3"))
            characters.put(player, table.characterAt(player, site));
        table.inHand("p1", "5_133");
        table.giveForce("p1", 6);
        table.playTo("p1", Phase.BATTLE);
        table.picks("p1", "Initiate battle");
        says(table, "p1", "p2 and p3");
        assertTrue(table.pending(), table.playUntil(() -> isOffered(table, "p1", "Target characters"), 60));
        table.picks("p1", "Target characters");
        for (String player : Arrays.asList("p1", "p2", "p3")) {
            // Whoever has only one character is not asked
            if (asked(table, player, "Choose character to not apply ability"))
                table.answers(player, ids(characters.get(player)));
        }
        assertTrue(table.pending(), table.playUntil(() -> characters.values().stream().anyMatch(character -> isStopped(table, character)), 60));
        for (PhysicalCard character : characters.values())
            assertTrue(character.getOwner(), isStopped(table, character));
    }

    private static boolean isStopped(SeatsTable table, PhysicalCard character) {
        return table.game.getModifiersQuerying().getModifiersAffecting(table.state(), character).stream()
                .anyMatch(modifier -> modifier instanceof MayNotApplyAbilityForBattleDestinyModifier);
    }

    @Test
    public void CounterattackKeepsTheSamePlayers() throws Exception {
        //test6: p3 helped p1 against p2; in the battle Counterattack starts p3 is on p1's side again and nobody is asked to join
        SeatsTable table = table("p1", "8_138", "p3", LUKE);
        PhysicalCard site = table.site();
        for (int i = 0; i < 4; i++) {
            table.characterAt("p1", site);
            table.characterAt("p2", site);
            table.characterAt("p3", site);
        }
        PhysicalCard counterattack = table.take("p1", "8_138");
        for (String player : Arrays.asList("p1", "p2", "p3"))
            table.giveForce(player, 5);
        table.playTo("p2", Phase.BATTLE);
        table.picks("p2", "Initiate battle");
        says(table, "p2", "p1");
        waitFor(table, "p3", "join?");
        says(table, "p3", "Help p1");
        assertTrue(table.pending(), table.playUntil(() -> table.state().isDuringBattle(), 50));
        assertTrue(table.pending(), table.playUntil(() -> {
            if (table.state().isDuringBattle())
                keepInHand(table, counterattack);
            return isOffered(table, "p1", "Initiate a new battle");
        }, 400));
        table.picks("p1", "Initiate a new battle");
        boolean[] asked = {false};
        assertTrue(table.pending(), table.playUntil(() -> {
            asked[0] |= asked(table, "p3", "join?") || asked(table, "p1", "whom?");
            return table.state().isDuringBattle();
        }, 50));
        assertFalse(asked[0]);
        BattleSides sides = table.state().getBattleState().getSides();
        assertEquals(Arrays.asList("p1", "p3"), sides.getAttackers());
        assertEquals(Collections.singletonList("p2"), sides.getDefenders());
        assertTrue(table.playUntil(() -> !table.state().isDuringBattle(), 400));
    }

    @Test
    public void ABattleForFreeIsAnOrdinaryBattle() throws Exception {
        //test7: You Overestimate Their Chances (V), "initiate a battle for free": p1 chooses whom to battle, p3 may join and
        // p1 pays nothing
        SeatsTable table = table("p1", "601_268");
        PhysicalCard site = table.site();
        for (String player : Arrays.asList("p1", "p2", "p3"))
            table.characterAt(player, site);
        table.inHand("p1", "601_268");
        table.playTo("p1", Phase.BATTLE);
        int force = table.state().getForcePile("p1").size();
        table.picks("p1", "USED: Initiate a battle for free");
        table.answers("p1", ids(site));
        waitFor(table, "p1", "whom?");
        assertEquals(Arrays.asList("p2", "p3", "p2 and p3"), Arrays.asList(table.feedback.getAwaitingDecision("p1").getDecisionParameters().get("results")));
        says(table, "p1", "p2");
        waitFor(table, "p3", "join?");
        says(table, "p3", "Help p2");
        assertTrue(table.pending(), table.playUntil(() -> table.state().isDuringBattle(), 50));
        BattleSides sides = table.state().getBattleState().getSides();
        assertEquals(Collections.singletonList("p1"), sides.getAttackers());
        assertEquals(Arrays.asList("p2", "p3"), sides.getDefenders());
        assertEquals(force, table.state().getForcePile("p1").size());
        assertTrue(table.playUntil(() -> !table.state().isDuringBattle(), 400));
    }
}
