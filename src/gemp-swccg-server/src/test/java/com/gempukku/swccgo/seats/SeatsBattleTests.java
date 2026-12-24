package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.common.GameEndReason;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.BattleSides;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.BattleThisTurnRecord;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.modifiers.AbilityRequiredForBattleDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.AddsBattleDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotBeForfeitedInBattleModifier;
import com.gempukku.swccgo.logic.modifiers.TotalPowerModifier;
import com.gempukku.swccgo.logic.timing.BattleSideStats;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Battles with several players on a side (docs/multiplayer-battles.md). p1 always attacks. */
public class SeatsBattleTests {
    private static final Side D = Side.DARK, L = Side.LIGHT;
    // Ability 1, 1, 2, 2, 4, 6 and 4
    private static final String STORMTROOPER = "1_194", TROOPER = "1_28", POPS = "1_23", JEK = "1_13", LUKE = "1_19", OBI_WAN = "1_21", MANDALORIAN = "227_26";
    private static final String GIFT = "1_82", SOMETHING_HIT_US = "4_148";

    private SeatsTable table;
    private PhysicalCard site;

    /** Everybody named has a character at one site, and p1 is about to battle. */
    private void setUp(SeatPlan.Mode mode, String... there) throws Exception {
        setUp(mode, false, there);
    }

    private void setUp(SeatPlan.Mode mode, boolean partnersMayJoin, String... there) throws Exception {
        table = SeatsTable.withStockDecks(mode, "wc96", mode.getSeats() == 3 ? new Side[]{D, L, L} : new Side[]{D, L, D, L});
        table.game.startGame();
        table.playTo("p1", Phase.CONTROL);
        site = table.site();
        for (String player : there)
            table.characterAt(player, site);
        table.giveForce("p1", 5);
        table.playTo("p1", Phase.BATTLE);
        table.state().getSeatsInPlay().setPartnersMayJoinAttack(partnersMayJoin);
        table.picks("p1", "Initiate battle");
    }

    private void isAsked(String player, String question, String... results) {
        assertTrue(table.pending(), table.playUntil(() -> table.feedback.getAwaitingDecision(player) != null
                && table.feedback.getAwaitingDecision(player).getText().endsWith(question), 40));
        assertEquals(Arrays.asList(results), Arrays.asList(parameter(player, "results")));
    }

    private String[] parameter(String player, String name) {
        return table.feedback.getAwaitingDecision(player).getDecisionParameters().get(name);
    }

    private void answers(String player, String result) throws Exception {
        AwaitingDecision decision = table.feedback.getAwaitingDecision(player);
        table.answers(player, String.valueOf(Arrays.asList(decision.getDecisionParameters().get("results")).indexOf(result)));
    }

    private BattleState battle() {
        assertTrue(table.pending(), table.playUntil(() -> table.state().isDuringBattle(), 60));
        return table.state().getBattleState();
    }

    private float power(String player) {
        return table.game.getModifiersQuerying().getTotalPowerAtLocation(table.state(), site, player, false, false);
    }

    private static void assertSides(BattleState battle, List<String> attackers, List<String> defenders) {
        assertEquals(attackers, battle.getSides().getAttackers());
        assertEquals(defenders, battle.getSides().getDefenders());
        HashSet<String> owners = new HashSet<>();
        for (PhysicalCard card : battle.getAllCardsParticipating())
            owners.add(card.getOwner());
        assertEquals(new HashSet<>(battle.getSides().getPlayers()), owners);
    }

    private void playsToTheEnd() {
        assertTrue(table.pending(), table.playUntil(() -> !table.state().isDuringBattle(), 600));
        assertFalse(table.game.isFinished());
        table.playTo("p2", Phase.ACTIVATE);
    }

    @Test
    public void TeammatesMayJoinAnAttackWhereTheTableSaysSo() throws Exception {
        //test1: 2 against 2 with the option: p3 is asked, and can only help the attacker; the defenders are not asked
        setUp(SeatPlan.Mode.TWO_ON_TWO, true, "p1", "p2", "p3", "p4");
        isAsked("p3", "join?", "Stay out", "Help p1");
        assertEquals(Arrays.asList("", "attackers"), Arrays.asList(parameter("p3", "side")));
        answers("p3", "Help p1");
        assertSides(battle(), List.of("p1", "p3"), List.of("p2", "p4"));
        playsToTheEnd();
        //test2: they may stay out
        setUp(SeatPlan.Mode.TWO_ON_TWO, true, "p1", "p2", "p3");
        isAsked("p3", "join?", "Stay out", "Help p1");
        answers("p3", "Stay out");
        assertSides(battle(), List.of("p1"), List.of("p2"));
    }

    @Test
    public void OneAgainstAllOthers() throws Exception {
        //test1: the attacker chooses both opponents; their power is added up, and in the battle they are no opponents
        setUp(SeatPlan.Mode.FREE_FOR_ALL_3, "p1", "p2", "p3");
        float second = power("p2"), third = power("p3");
        isAsked("p1", "whom?", "p2", "p3", "p2 and p3", "Cancel");
        assertEquals(Arrays.asList("p2", "p3", "p2,p3", ""), Arrays.asList(parameter("p1", "players")));
        assertEquals("battle", parameter("p1", "choose")[0]);
        answers("p1", "p2 and p3");
        BattleState battle = battle();
        assertSides(battle, List.of("p1"), List.of("p2", "p3"));
        assertEquals(second + third, battle.getTotalPower(table.game, "p2"), 0.01);
        assertEquals(second + third, battle.getTotalPower(table.game, "p3"), 0.01);
        for (PhysicalCard card : battle.getCardsParticipating("p3")) {
            assertEquals("p3", card.getOwner());
            assertFalse(Filters.opponents("p2").accepts(table.game, card));
            assertTrue(Filters.opponents("p1").accepts(table.game, card));
        }
        assertEquals("p1", table.state().getOpponent("p2"));
        assertEquals("p1", table.state().getOpponent("p3"));
        playsToTheEnd();
        assertTrue(table.state().areOpponents("p2", "p3"));
    }

    @Test
    public void TheAttackerMayChangeTheirMind() throws Exception {
        //test2: Cancel costs nothing, and p1 is asked for an action again
        setUp(SeatPlan.Mode.FREE_FOR_ALL_3, "p1", "p2", "p3");
        int force = table.state().getForcePile("p1").size();
        answers("p1", "Cancel");
        assertFalse(table.state().isDuringBattle());
        assertEquals(force, table.state().getForcePile("p1").size());
        assertTrue(table.pending(), table.actions("p1").contains("Initiate battle"));
    }

    @Test
    public void AThirdPlayerHelpsTheAttacker() throws Exception {
        //test3
        setUp(SeatPlan.Mode.FREE_FOR_ALL_3, "p1", "p2", "p3");
        float first = power("p1"), third = power("p3");
        answers("p1", "p2");
        isAsked("p3", "join?", "Stay out", "Help p1", "Help p2");
        assertEquals(Arrays.asList("", "attackers", "defenders"), Arrays.asList(parameter("p3", "side")));
        assertEquals("p1", parameter("p3", "attackers")[0]);
        assertEquals("p2", parameter("p3", "defenders")[0]);
        answers("p3", "Help p1");
        BattleState battle = battle();
        assertSides(battle, List.of("p1", "p3"), List.of("p2"));
        assertTrue(battle.getSides().hasJoined("p3"));
        assertEquals(first + third, battle.getTotalPower(table.game, "p1"), 0.01);
        assertEquals("p2", table.state().getOpponent("p3"));
        assertEquals("p1", battle.getPlayerInitiatedBattle());
        playsToTheEnd();
    }

    @Test
    public void AThirdPlayerHelpsTheDefender() throws Exception {
        //test4
        setUp(SeatPlan.Mode.FREE_FOR_ALL_3, "p1", "p2", "p3");
        answers("p1", "p3");
        isAsked("p2", "join?", "Stay out", "Help p1", "Help p3");
        answers("p2", "Help p3");
        assertSides(battle(), List.of("p1"), List.of("p3", "p2"));
        playsToTheEnd();
    }

    @Test
    public void AThirdPlayerStaysOut() throws Exception {
        //test5: their card is left out, as in a battle of two
        setUp(SeatPlan.Mode.FREE_FOR_ALL_3, "p1", "p2", "p3");
        answers("p1", "p2");
        isAsked("p3", "join?", "Stay out", "Help p1", "Help p2");
        answers("p3", "Stay out");
        BattleState battle = battle();
        assertSides(battle, List.of("p1"), List.of("p2"));
        assertTrue(table.state().isBystanderOfBattle("p3"));
        // The page is told who started it, also with one against one
        table.game.getGameStats().updateGameStats(table.game);
        assertTrue(table.game.getGameStats().getSeats().get("p1").battle().attacker());
        assertFalse(table.game.getGameStats().getSeats().get("p2").battle().attacker());
        assertNull(table.game.getGameStats().getSeats().get("p3").battle());
        assertEquals(power("p1"), battle.getTotalPower(table.game, "p1"), 0.01);
        playsToTheEnd();
    }

    @Test
    public void ATeamDefendsTogether() throws Exception {
        //test6: nobody is asked; both defenders are in the battle and the attacker's partner is not
        setUp(SeatPlan.Mode.TWO_ON_TWO, "p1", "p2", "p3", "p4");
        assertFalse(table.pending(), table.pending().contains("whom?"));
        assertSides(battle(), List.of("p1"), List.of("p2", "p4"));
        assertTrue(table.state().isBystanderOfBattle("p3"));
        playsToTheEnd();
    }

    @Test
    public void OnlyDefendersWithCardsThereAreInTheBattle() throws Exception {
        //test7
        setUp(SeatPlan.Mode.TWO_ON_TWO, "p1", "p4");
        assertSides(battle(), List.of("p1"), List.of("p4"));
        assertTrue(table.state().isBystanderOfBattle("p2"));
        playsToTheEnd();
    }

    @Test
    public void TwoAgainstTwoInAFreeForAll() throws Exception {
        //test8: one of the others helps each side; allies of the battle are opponents again after it
        setUp(SeatPlan.Mode.FREE_FOR_ALL_4, "p1", "p2", "p3", "p4");
        answers("p1", "p2");
        isAsked("p3", "join?", "Stay out", "Help p1", "Help p2");
        answers("p3", "Help p1");
        isAsked("p4", "join?", "Stay out", "Help p1 and p3", "Help p2");
        answers("p4", "Help p2");
        BattleState battle = battle();
        assertSides(battle, List.of("p1", "p3"), List.of("p2", "p4"));
        assertTrue(battle.getSides().areEnemies("p3", "p4"));
        assertTrue(battle.getSides().areAllies("p1", "p3"));
        assertEquals(new HashSet<>(List.of("p2", "p4")), new HashSet<>(battle.getSides().getDefendersInAskingOrder()));
        playsToTheEnd();
        assertTrue(table.state().areOpponents("p1", "p3"));
    }

    /** These cards at the site, p1 Dark and the others Light; p1 battles p2 and p3 together. Gives the defenders in their order. */
    private List<String> battleOf(String first, String second, String third) throws Exception {
        Map<String, String> cards = new HashMap<>();
        cards.put("p1", first + "," + SOMETHING_HIT_US);
        cards.put("p2", second + "," + GIFT);
        cards.put("p3", third + "," + GIFT);
        table = SeatsTable.withCards(SeatPlan.Mode.FREE_FOR_ALL_3, "wc96", cards, D, L, L);
        table.game.startGame();
        table.playTo("p1", Phase.CONTROL);
        site = table.site();
        for (String card : first.split(","))
            table.at(site, "p1", card);
        for (String card : second.split(","))
            table.at(site, "p2", card);
        for (String card : third.split(","))
            table.at(site, "p3", card);
        table.giveForce("p1", 5);
        table.playTo("p1", Phase.BATTLE);
        table.picks("p1", "Initiate battle");
        answers("p1", "p2 and p3");
        return new ArrayList<>(battle().getSides().getDefendersInAskingOrder());
    }

    /** Plays on until this player is asked to draw battle destiny; everybody asked before says no. Null if nobody is. */
    private String destinyQuestion(String... defenders) throws Exception {
        for (int i = 0; i < 200 && table.state().isDuringBattle() && !table.state().getBattleState().isReachedDamageSegment(); i++) {
            for (String player : defenders) {
                AwaitingDecision decision = table.feedback.getAwaitingDecision(player);
                if (decision != null && decision.getText().startsWith("Do you want to draw"))
                    return player + ": " + decision.getText();
            }
            step();
        }
        return null;
    }

    /** One answer: nobody draws a battle destiny, everything else is the simplest one. */
    private void step() throws Exception {
        String player = new ArrayList<>(table.feedback.getUsersPendingDecision()).get(0);
        if (table.feedback.getAwaitingDecision(player).getText().startsWith("Do you want to draw"))
            table.answers(player, "1");
        else
            table.playUntil(() -> false, 1);
    }

    private void playsGift(String player) throws Exception {
        table.inHand(player, GIFT);
        assertTrue(table.pending(), table.playUntil(() -> table.feedback.getAwaitingDecision(player) != null
                && table.actions(player).contains("Add two battle destiny"), 20));
        table.picks(player, "Add two battle destiny");
    }

    @Test
    public void TooLittleAbilityTogetherDrawsNothing() throws Exception {
        //test9: Bill's example: 3 ability together and no cards that add destiny, so nobody is asked
        battleOf(STORMTROOPER, POPS, TROOPER);
        assertNull(destinyQuestion("p2", "p3"));
    }

    @Test
    public void AbilityIsPooledAndTheFirstMayLeaveTheDrawToTheNext() throws Exception {
        //test10: Bill's example: 2 and 2 ability; the first says no, the next is asked the same and draws from their own deck
        List<String> order = battleOf(STORMTROOPER, POPS, JEK);
        assertEquals(order.get(0) + ": Do you want to draw 1 battle destiny?", destinyQuestion("p2", "p3"));
        assertEquals("destiny", parameter(order.get(0), "choose")[0]);
        assertEquals(order.get(1), parameter(order.get(0), "passTo")[0]);
        table.answers(order.get(0), "1");
        assertEquals(order.get(1) + ": Do you want to draw 1 battle destiny?", destinyQuestion("p2", "p3"));
        table.answers(order.get(1), "0");
        BattleState battle = table.state().getBattleState();
        assertTrue(table.playUntil(() -> battle.getNumBattleDestinyDrawn("p2") == 1, 60));
        assertEquals(1, battle.getNumBattleDestinyDrawn("p3"));
        assertEquals(order.get(1), battle.getBattleDestinyDraws("p2").get(0).getOwner());
        assertNull(destinyQuestion("p2", "p3"));
    }

    @Test
    public void OneDrawForTheAbilityOfTheSide() throws Exception {
        //test11: the first says yes, so nobody else is asked
        List<String> order = battleOf(STORMTROOPER, POPS, JEK);
        destinyQuestion("p2", "p3");
        table.answers(order.get(0), "0");
        BattleState battle = table.state().getBattleState();
        assertTrue(table.playUntil(() -> battle.getNumBattleDestinyDrawn("p2") == 1, 60));
        assertEquals(order.get(0), battle.getBattleDestinyDraws("p2").get(0).getOwner());
        assertNull(destinyQuestion("p2", "p3"));
    }

    @Test
    public void AddedDestinyIsDrawnByThePlayerOfTheCard() throws Exception {
        //test12: Bill's example: one player has Luke, the other Obi-Wan; the first draws 1 for ability, the second 2 for Gift Of The Mentor
        List<String> order = battleOf(STORMTROOPER, LUKE, OBI_WAN);
        playsGift(order.get(1));
        assertEquals(order.get(0) + ": Do you want to draw 1 battle destiny?", destinyQuestion("p2", "p3"));
        table.answers(order.get(0), "0");
        assertEquals(order.get(1) + ": Do you want to draw 2 battle destiny?", destinyQuestion("p2", "p3"));
        table.answers(order.get(1), "0");
        BattleState battle = table.state().getBattleState();
        assertTrue(table.playUntil(() -> battle.getNumBattleDestinyDrawn("p2") == 3, 80));
        List<String> owners = new ArrayList<>();
        for (PhysicalCard card : battle.getBattleDestinyDraws("p3"))
            owners.add(card.getOwner());
        assertEquals(Arrays.asList(order.get(0), order.get(1), order.get(1)), owners);
    }

    @Test
    public void LeavingTheDrawForAbilityKeepsTheOwnOnes() throws Exception {
        //test23: the first has added two; they leave the draw for ability to the next one and still draw their two
        List<String> order = battleOf(STORMTROOPER, LUKE, OBI_WAN);
        playsGift(order.get(0));
        assertEquals(order.get(0) + ": Do you want to draw 1 battle destiny?", destinyQuestion("p2", "p3"));
        table.answers(order.get(0), "1");
        assertEquals(order.get(1) + ": Do you want to draw 1 battle destiny?", destinyQuestion("p2", "p3"));
        table.answers(order.get(1), "0");
        assertEquals(order.get(0) + ": Do you want to draw 2 battle destiny?", destinyQuestion("p2", "p3"));
        assertEquals("", parameter(order.get(0), "passTo")[0]);
        table.answers(order.get(0), "0");
        BattleState battle = table.state().getBattleState();
        assertTrue(table.playUntil(() -> battle.getNumBattleDestinyDrawn("p2") == 3, 80));
        assertNull(destinyQuestion("p2", "p3"));
    }

    @Test
    public void ACardOfAnOutsiderIsAboutThoseWhoFight() throws Exception {
        //test24: First Strike of p3, "the attacker retrieves 1 Force and the defender loses 1", in a battle of p1 and p2
        table = SeatsTable.withCards(SeatPlan.Mode.FREE_FOR_ALL_3, "wc96", Map.of("p3", "7_229"), D, L, D);
        table.game.startGame();
        table.playTo("p1", Phase.CONTROL);
        site = table.site();
        table.characterAt("p1", site);
        table.characterAt("p2", site);
        table.state().addCardToZone(table.take("p3", "7_229"), Zone.SIDE_OF_TABLE, "p3");
        table.giveForce("p1", 5);
        table.playTo("p1", Phase.BATTLE);
        int second = table.state().getLostPile("p2").size(), third = table.state().getLostPile("p3").size();
        table.picks("p1", "Initiate battle");
        assertTrue(table.pending(), table.playUntil(() -> table.state().getLostPile("p2").size() > second || table.state().getLostPile("p3").size() > third, 60));
        assertEquals(second + 1, table.state().getLostPile("p2").size());
        assertEquals(third, table.state().getLostPile("p3").size());
    }

    @Test
    public void IfUnableToOtherwiseAddsNothingToOtherDraws() throws Exception {
        //test13: Bill's example: Gift Of The Mentor and ability make 3 draws; The Mandalorian & Grogu on that side add nothing
        List<String> order = battleOf(STORMTROOPER, LUKE + "," + OBI_WAN, MANDALORIAN);
        playsGift(order.get(0));
        assertEquals(order.get(0) + ": Do you want to draw 1 battle destiny?", destinyQuestion("p2", "p3"));
        table.answers(order.get(0), "0");
        assertEquals(order.get(0) + ": Do you want to draw 2 battle destiny?", destinyQuestion("p2", "p3"));
        table.answers(order.get(0), "0");
        BattleState battle = table.state().getBattleState();
        assertTrue(table.playUntil(() -> battle.getNumBattleDestinyDrawn("p2") == 3, 80));
        assertNull(destinyQuestion("p2", "p3"));
    }

    @Test
    public void IfUnableToOtherwiseWhenNobodyOfTheSideCanDraw() throws Exception {
        //test14: more ability is needed than the side has, so only the owner of The Mandalorian & Grogu is asked, for two
        battleOf(STORMTROOPER, POPS, MANDALORIAN);
        PhysicalCard source = table.state().getBattleState().getCardsParticipating("p1").iterator().next();
        for (String player : List.of("p2", "p3"))
            table.game.getModifiersEnvironment().addUntilEndOfBattleModifier(new AbilityRequiredForBattleDestinyModifier(source, Filters.sameLocation(source), 20, player));
        assertEquals("p3: Do you want to draw 2 battle destiny?", destinyQuestion("p2", "p3"));
    }

    @Test
    public void IfUnableToOtherwiseTakesTheLargerNumber() throws Exception {
        //test25: 6 ability give the side 1 draw; The Mandalorian & Grogu's player draws 2 instead, not both, and nobody else is asked
        battleOf(STORMTROOPER, POPS, MANDALORIAN);
        assertEquals("p3: Do you want to draw 2 battle destiny?", destinyQuestion("p2", "p3"));
        table.answers("p3", "0");
        BattleState battle = table.state().getBattleState();
        assertTrue(table.playUntil(() -> battle.getNumBattleDestinyDrawn("p2") == 2, 80));
        assertNull(destinyQuestion("p2", "p3"));
        //test26: with a "No" the ordinary draw is left
        List<String> order = battleOf(STORMTROOPER, POPS, MANDALORIAN);
        assertEquals("p3: Do you want to draw 2 battle destiny?", destinyQuestion("p2", "p3"));
        table.answers("p3", "1");
        assertEquals(order.get(0) + ": Do you want to draw 1 battle destiny?", destinyQuestion("p2", "p3"));
    }

    @Test
    public void NobodyIsAskedWhoseAttritionItIs() throws Exception {
        //test27: Something Hit Us, "adds 1 to attrition against opponent": attrition is the side's, so p1 is not asked which defender
        battleOf(STORMTROOPER, POPS, JEK);
        table.inHand("p1", SOMETHING_HIT_US);
        assertTrue(table.pending(), table.playUntil(() -> table.feedback.getAwaitingDecision("p1") != null
                && table.actions("p1").contains("Add 1 to attrition against opponent"), 200));
        table.picks("p1", "Add 1 to attrition against opponent");
        for (int i = 0; i < 10; i++) {
            assertFalse(table.pending(), table.pending().contains("whom?"));
            table.playUntil(() -> false, 1);
        }
    }

    @Test
    public void EverybodyOfTheLosingSideLostTheBattle() throws Exception {
        //test28: also in the record of the turn's battles, for cards that ask later
        battleOf(STORMTROOPER, POPS, JEK);
        strikes(8);
        assertTrue(table.playUntil(() -> !table.state().isDuringBattle(), 300));
        BattleThisTurnRecord record = table.game.getModifiersQuerying().getBattlesThisTurn().get(0);
        assertTrue(record.wasWonBy("p1") && record.wasLostBy("p2") && record.wasLostBy("p3"));
        assertFalse(record.wasLostBy("p1") || record.wasWonBy("p2") || record.wasWonBy("p3"));
        assertEquals(5, record.getBattleDamageFor("p3"), 0);
    }

    /** The attacker has a total battle destiny of this value, and nobody draws another. Plays until the defenders pay. */
    private void strikes(float destiny) throws Exception {
        BattleState battle = table.state().getBattleState();
        PhysicalCard drawn = table.state().getReserveDeck("p1").get(0);
        battle.increaseTotalBattleDestinyFromDraws("p1", new ArrayList<>(List.of(drawn)), new ArrayList<>(List.of(true)), new ArrayList<>(List.of(destiny)), destiny);
        for (int i = 0; i < 200 && !isPaying("p2") && !isPaying("p3"); i++)
            step();
    }

    private boolean isPaying(String player) {
        AwaitingDecision decision = table.feedback.getAwaitingDecision(player);
        return decision != null && decision.getText().matches("Choose (Force to lose or )?a card from battle to forfeit.*");
    }

    private static final String LEAVE_IT = ", or pass to ";

    @Test
    public void AttritionMayBeLeftToATeammateWhoIsAble() throws Exception {
        //test15: 3 attrition for the side; the first passes, the second has to forfeit, and that is enough for both
        List<String> order = battleOf(STORMTROOPER, POPS, JEK);
        strikes(3);
        String first = order.get(0), second = order.get(1);
        BattleState battle = table.state().getBattleState();
        assertEquals(3, battle.getAttritionRemaining(table.game, "p2"), 0);
        assertEquals(3, battle.getAttritionRemaining(table.game, "p3"), 0);
        assertTrue(table.pending(), isPaying(first));
        assertTrue(table.pending(), table.pending().contains(LEAVE_IT + second));
        PhysicalCard kept = battle.getCardsParticipating(first).iterator().next(), forfeited = battle.getCardsParticipating(second).iterator().next();
        table.answers(first, "");
        assertTrue(table.pending(), table.playUntil(() -> isPaying(second), 10));
        assertEquals("1", parameter(second, "min")[0]);
        assertFalse(table.pending(), table.pending().contains(LEAVE_IT));
        table.answers(second, String.valueOf(forfeited.getCardId()));
        assertTrue(table.playUntil(() -> !table.state().isDuringBattle(), 100));
        assertEquals(site, kept.getAtLocation());
        assertNotEquals(site, forfeited.getAtLocation());
    }

    @Test
    public void NobodyPassesToATeammateWhoCannotForfeit() throws Exception {
        //test16: the second's only card may not be forfeited (as after Captive Fury), so the first has to
        List<String> order = battleOf(STORMTROOPER, POPS, JEK);
        PhysicalCard captive = table.state().getBattleState().getCardsParticipating(order.get(1)).iterator().next();
        table.game.getModifiersEnvironment().addUntilEndOfBattleModifier(new MayNotBeForfeitedInBattleModifier(captive, captive));
        strikes(3);
        assertTrue(table.pending(), isPaying(order.get(0)));
        assertEquals("1", parameter(order.get(0), "min")[0]);
        assertFalse(table.pending(), table.pending().contains(LEAVE_IT));
    }

    @Test
    public void WhoeverPaidLastIsAskedFirstTheNextTime() throws Exception {
        //test17: 5 battle damage; the second loses 1 Force of it, 4 are left for the side; now the second is asked first and may leave it to the first
        List<String> order = battleOf(STORMTROOPER, POPS, JEK);
        strikes(8);
        String first = order.get(0), second = order.get(1);
        BattleState battle = table.state().getBattleState();
        assertEquals(5, battle.getBattleDamageRemaining(table.game, "p2"), 0);
        assertEquals("pay", parameter(first, "choose")[0]);
        assertEquals(second, parameter(first, "passTo")[0]);
        table.answers(first, "");
        assertTrue(table.pending(), table.playUntil(() -> isPaying(second), 10));
        assertEquals("", parameter(second, "passTo")[0]);
        table.answers(second, String.valueOf(table.state().getTopOfReserveDeck(second).getCardId()));
        assertTrue(table.pending(), table.playUntil(() -> isPaying(first) || isPaying(second), 30));
        assertEquals(4, battle.getBattleDamageRemaining(table.game, first), 0);
        assertEquals(4, battle.getBattleDamageRemaining(table.game, second), 0);
        assertTrue(table.pending(), isPaying(second));
        assertEquals(first, parameter(second, "passTo")[0]);
        table.answers(second, "");
        assertTrue(table.pending(), table.playUntil(() -> isPaying(first), 10));
        assertEquals("1", parameter(first, "min")[0]);
    }

    @Test
    public void PeopleAreAskedBeforeBots() {
        //test18: whatever the dice say
        for (int seed = 0; seed < 20; seed++) {
            BattleSides sides = new BattleSides("~a", List.of("~b", "c", "~d"));
            sides.join("e", true);
            sides.drawOrder(new Random(seed));
            assertEquals(List.of("e", "~a"), sides.getAttackersInAskingOrder());
            assertEquals("c", sides.getDefendersInAskingOrder().get(0));
        }
    }

    @Test
    public void ALatePartnerIsAskedBeforeTheBots() {
        //test22: somebody who 'reacts' after the order was drawn comes after the people and before the bots of the side
        for (int seed = 0; seed < 20; seed++) {
            BattleSides sides = new BattleSides("a", List.of("~b", "c"));
            sides.drawOrder(new Random(seed));
            sides.join("d", false);
            assertEquals(List.of("c", "d", "~b"), sides.getDefendersInAskingOrder());
            // In a free-for-all who was there first comes first, bot or not
            sides = new BattleSides("a", List.of("~b", "c"));
            sides.join("~e", false);
            sides.drawOrder(new Random(seed), true);
            sides.join("d", false);
            assertEquals(List.of("c", "~b", "d", "~e"), sides.getDefendersInAskingOrder());
        }
    }

    @Test
    public void AnEffectOnOpponentCountsOnceForTheSide() throws Exception {
        //test19: "opponent's total power -1", made for each opponent, is -1 for the defenders together; what each of them adds to battle destiny adds up
        setUp(SeatPlan.Mode.FREE_FOR_ALL_3, "p1", "p2", "p3");
        answers("p1", "p2 and p3");
        BattleState battle = battle();
        float before = battle.getTotalPower(table.game, "p2");
        PhysicalCard source = battle.getCardsParticipating("p1").iterator().next();
        Object line = new Object();
        for (String opponent : List.of("p2", "p3")) {
            TotalPowerModifier modifier = new TotalPowerModifier(source, Filters.sameLocation(source), -1, opponent);
            modifier.setSameLineMark(line);
            table.game.getModifiersEnvironment().addUntilEndOfBattleModifier(modifier);
        }
        assertEquals(before - 1, battle.getTotalPower(table.game, "p2"), 0.01);
        int draws = table.game.getModifiersQuerying().getNumBattleDestinyDraws(table.state(), "p2", false, false);
        for (String player : List.of("p2", "p3")) {
            PhysicalCard own = battle.getCardsParticipating(player).iterator().next();
            table.game.getModifiersEnvironment().addUntilEndOfBattleModifier(new AddsBattleDestinyModifier(own, 2, player));
        }
        assertTrue(draws <= 1);
        assertEquals(draws + 4, table.game.getModifiersQuerying().getNumBattleDestinyDraws(table.state(), "p3", false, false));
    }

    @Test
    public void ADefenderWhoConcedesDoesNotEndTheBattle() throws Exception {
        //test20: p3 fights on
        setUp(SeatPlan.Mode.FREE_FOR_ALL_3, "p1", "p2", "p3");
        answers("p1", "p2 and p3");
        BattleState battle = battle();
        table.game.playerLost("p2", GameEndReason.LOSS__CONCEDED);
        table.game.carryOutPendingActionsUntilDecisionNeeded();
        assertTrue(battle.canContinue(table.game));
        assertTrue(table.pending(), table.playUntil(() -> !table.state().isDuringBattle(), 600));
        assertTrue(table.messages().stream().anyMatch(message -> message.contains("win battle") || message.contains("wins battle") || message.contains("tie")));
        assertTrue(table.playUntil(() -> !table.state().getSeatsInPlay().isLeaving("p2"), 100));
        assertFalse(table.game.isFinished());
        table.playTo("p3", Phase.ACTIVATE);
    }

    @Test
    public void TheBattleGoesOnWhileBothSidesHaveSomebody() throws Exception {
        //test21: without anybody on the other side it is over
        setUp(SeatPlan.Mode.FREE_FOR_ALL_3, "p1", "p2", "p3");
        answers("p1", "p2 and p3");
        BattleState battle = battle();
        leaves("p2");
        assertTrue(battle.canContinue(table.game));
        leaves("p3");
        assertFalse(battle.canContinue(table.game));
    }

    /** What the page is told about a side: "p2,p3 now p3 acted p2". */
    private String told(boolean attackers) {
        table.game.getGameStats().updateGameStats(table.game);
        BattleSideStats side = table.game.getGameStats().getBattleSides().get(attackers ? 0 : 1);
        return String.join(",", side.players()) + (side.turn() == null ? "" : " now " + side.turn()) + (side.acted().isEmpty() ? "" : " acted " + String.join(",", side.acted()))
                + (side.passed().isEmpty() ? "" : " passed " + String.join(",", side.passed()));
    }

    @Test
    public void ThePageIsToldWhoIsAskedForTheSide() throws Exception {
        //test22: weapons segment, battle destiny and paying; one number of damage for the side, added destinies at their player
        List<String> order = battleOf(STORMTROOPER, POPS, JEK);
        String first = order.get(0), second = order.get(1), both = first + "," + second;
        table.game.getModifiersEnvironment().addUntilEndOfBattleModifier(new AddsBattleDestinyModifier(
                table.state().getBattleState().getCardsParticipating(second).iterator().next(), 2, second));
        assertTrue(table.pending(), table.playUntil(() -> table.pending().contains("weapons segment action") && table.feedback.getAwaitingDecision("p1") != null, 40));
        assertEquals("p1 now p1", told(true));
        assertEquals(both, told(false));
        assertEquals(0, table.game.getGameStats().getSeats().get(first).battle().addedBattleDestiny());
        assertEquals(2, table.game.getGameStats().getSeats().get(second).battle().addedBattleDestiny());
        assertTrue(table.pending(), table.playUntil(() -> table.feedback.getAwaitingDecision(second) != null && table.feedback.getAwaitingDecision(second).getText().contains("weapons segment action"), 10));
        assertEquals(both + " now " + second + " passed " + first, told(false));
        assertEquals("p1", told(true));
        assertTrue(destinyQuestion("p2", "p3").startsWith(first));
        assertEquals(both + " now " + first, told(false));
        table.answers(first, "1");
        assertTrue(destinyQuestion("p2", "p3").startsWith(second));
        assertEquals(both + " now " + second + " passed " + first, told(false));
        strikes(8);
        assertEquals(both + " now " + first, told(false));
        assertEquals("p1", told(true));
        BattleSideStats defenders = table.game.getGameStats().getBattleSides().get(1);
        assertEquals(table.state().getBattleState().getBattleDamageRemaining(table.game, first), defenders.damageRemaining(), 0);
        table.answers(first, "");
        assertTrue(table.playUntil(() -> isPaying(second), 10));
        assertEquals(both + " now " + second + " passed " + first, told(false));
        //test23: a battle of one against one has no sides on the page
        assertTrue(table.playUntil(() -> !table.state().isDuringBattle(), 200));
        table.game.getGameStats().updateGameStats(table.game);
        assertTrue(table.game.getGameStats().getBattleSides().isEmpty());
    }

    private void leaves(String player) {
        List<PhysicalCard> cards = new ArrayList<>(table.state().getBattleState().getCardsParticipating(player));
        assertNotEquals(Collections.emptyList(), cards);
        for (PhysicalCard card : cards) {
            table.state().removeCardsFromZone(Collections.singleton(card));
            table.state().addCardToZone(card, Zone.LOST_PILE, player);
        }
        table.state().getBattleState().updateParticipants(table.game);
    }
}
