package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** The card a player targets tells which opponent is meant; the player is asked only when no card does. p1 is Dark. */
public class SeatsTargetTests {
    private static final Side D = Side.DARK, L = Side.LIGHT;
    private static final String BOUNTY_HUNTER = "4_91", SMUGGLER = "2_23", ABILITY_ONE = "6_105", JABBAS_INFLUENCE = "7_231";
    private static final String DARK_BIKE = "8_169", LIGHT_BIKE = "8_83", SCOUT = "8_102", OUTFLANK = "8_145";
    private static final String RELENTLESS_TRACKING = "8_130", RADAR_SCANNER = "1_104", SITE = "1_293";

    /** p1, p2 and the last player: in 2 against 2 the opponents are p2 and p4, and p3 is a partner. */
    private static SeatsTable table(SeatPlan.Mode mode, String own, String partners, String opponents) {
        Map<String, String> cards = new HashMap<>();
        cards.put("p1", SITE + "," + own);
        cards.put("p2", opponents);
        cards.put(last(mode), opponents);
        if (mode.isTeams())
            cards.put("p3", partners);
        SeatsTable table = mode.isTeams() ? SeatsTable.withCards(mode, "wc96", cards, D, L, D, L) : SeatsTable.withCards(mode, "wc96", cards, D, L, L);
        table.game.startGame();
        table.playTo("p1", Phase.ACTIVATE);
        return table;
    }

    private static String last(SeatPlan.Mode mode) {
        return mode.isTeams() ? "p4" : "p3";
    }

    private static PhysicalCard at(SeatsTable table, String player, String blueprintId, PhysicalCard site) {
        PhysicalCard card = table.take(player, blueprintId);
        table.state().playCardToLocation(card, site, player);
        return card;
    }

    private static void assertChoosesAmong(SeatsTable table, PhysicalCard... cards) {
        AwaitingDecision decision = table.feedback.getAwaitingDecision("p1");
        assertEquals(decision.getText(), AwaitingDecisionType.CARD_SELECTION, decision.getDecisionType());
        Set<String> expected = new HashSet<>();
        for (PhysicalCard card : cards)
            expected.add(String.valueOf(card.getCardId()));
        assertEquals(expected, new HashSet<>(Arrays.asList(decision.getDecisionParameters().get("cardId"))));
    }

    private static SeatPlan.Mode[] modes() {
        return new SeatPlan.Mode[]{SeatPlan.Mode.FREE_FOR_ALL_3, SeatPlan.Mode.TWO_ON_TWO};
    }

    @Test
    public void TheOwnerOfTheTargetPays() throws Exception {
        //test1: Jabba's Influence, "target opponent's smuggler; opponent must use 5 Force or that character returns to hand"
        for (SeatPlan.Mode mode : modes()) {
            SeatsTable table = table(mode, BOUNTY_HUNTER + "," + JABBAS_INFLUENCE, ABILITY_ONE, SMUGGLER);
            PhysicalCard site = table.location("p1", SITE);
            table.state().attachCard(table.take("p1", JABBAS_INFLUENCE), at(table, "p1", BOUNTY_HUNTER, site));
            PhysicalCard second = at(table, "p2", SMUGGLER, site), others = at(table, last(mode), SMUGGLER, site);
            if (mode.isTeams())
                at(table, "p3", ABILITY_ONE, site);
            table.giveForce("p1", 5);
            table.giveForce(last(mode), 5);
            table.playTo("p1", Phase.CONTROL);
            table.picks("p1", "Target a character");
            assertChoosesAmong(table, second, others);
            table.answers("p1", String.valueOf(others.getCardId()));
            assertTrue(table.playUntil(() -> table.feedback.getAwaitingDecision(last(mode)) != null
                    && table.feedback.getAwaitingDecision(last(mode)).getText().startsWith("Choose effect"), 20));
            table.answers(last(mode), "1");
            assertTrue(table.playUntil(() -> others.getZone() == Zone.HAND, 20));
            assertEquals(last(mode), others.getZoneOwner());
            assertEquals(Zone.AT_LOCATION, second.getZone());
            assertEquals(last(mode), table.game.getOpponent("p1"));
        }
    }

    @Test
    public void CancelingTheTargetCostsNothing() throws Exception {
        //test2: "Done" without a target; p1 can use the same card again
        SeatsTable table = table(SeatPlan.Mode.FREE_FOR_ALL_3, BOUNTY_HUNTER + "," + JABBAS_INFLUENCE, SCOUT, SMUGGLER);
        PhysicalCard site = table.location("p1", SITE);
        table.state().attachCard(table.take("p1", JABBAS_INFLUENCE), at(table, "p1", BOUNTY_HUNTER, site));
        at(table, "p2", SMUGGLER, site);
        at(table, "p3", SMUGGLER, site);
        table.giveForce("p1", 5);
        table.playTo("p1", Phase.CONTROL);
        int force = table.state().getForcePile("p1").size();
        table.picks("p1", "Target a character");
        table.answers("p1", "");
        assertEquals(force, table.state().getForcePile("p1").size());
        assertTrue(table.actions("p1").contains("Target a character"));
    }

    @Test
    public void AfterTheOwnCardTheOpponentsCardTells() throws Exception {
        //test3: Outflank, "target two vehicles (one yours, one opponent's); both players draw destiny"
        for (SeatPlan.Mode mode : modes()) {
            SeatsTable table = table(mode, DARK_BIKE + "," + SCOUT + "," + OUTFLANK, DARK_BIKE, LIGHT_BIKE);
            PhysicalCard site = table.location("p1", SITE);
            PhysicalCard own = at(table, "p1", DARK_BIKE, site);
            table.state().attachCardInPilotCapacitySlot(table.take("p1", SCOUT), own);
            PhysicalCard second = at(table, "p2", LIGHT_BIKE, site), others = at(table, last(mode), LIGHT_BIKE, site);
            if (mode.isTeams())
                at(table, "p3", DARK_BIKE, site);
            PhysicalCard interrupt = table.inHand("p1", OUTFLANK);
            table.playTo("p1", Phase.CONTROL);
            table.picksCard("p1", interrupt);
            assertChoosesAmong(table, own);
            table.answers("p1", String.valueOf(own.getCardId()));
            assertChoosesAmong(table, second, others);
            table.answers("p1", String.valueOf(others.getCardId()));
            assertTrue(table.playUntil(() -> table.messages().stream().anyMatch(message -> message.startsWith(last(mode) + "'s total:")), 100));
            assertTrue(table.messages().stream().noneMatch(message -> message.startsWith("p2's total:")));
        }
    }

    @Test
    public void ACardOnAnOpponentsCardIsAgainstItsOwner() throws Exception {
        //test4: Relentless Tracking on a character: "during your control phase opponent loses 2 Force"
        for (SeatPlan.Mode mode : modes()) {
            SeatsTable table = table(mode, SCOUT + "," + RELENTLESS_TRACKING, SCOUT, SMUGGLER);
            PhysicalCard site = table.location("p1", SITE);
            PhysicalCard scout = at(table, "p1", SCOUT, site);
            table.state().attachCard(table.take("p1", RELENTLESS_TRACKING), at(table, last(mode), SMUGGLER, site));
            table.playTo("p1", Phase.CONTROL);
            int second = table.state().getPlayerLifeForce("p2"), others = table.state().getPlayerLifeForce(last(mode));
            table.picks("p1", "Make opponent lose Force");
            assertChoosesAmong(table, scout);
            table.answers("p1", String.valueOf(scout.getCardId()));
            assertTrue(table.playUntil(() -> table.state().getPlayerLifeForce(last(mode)) == others - 2, 30));
            assertEquals(second, table.state().getPlayerLifeForce("p2"));
        }
    }

    @Test
    public void ThePlayerIsAskedWhenNoCardTells() throws Exception {
        //test5: Radar Scanner looks at a hand; only the opponents are offered
        SeatsTable table = SeatsTable.withCards(SeatPlan.Mode.TWO_ON_TWO, "wc96", Map.of("p1", RADAR_SCANNER), L, D, L, D);
        table.game.startGame();
        table.playTo("p1", Phase.ACTIVATE);
        PhysicalCard starship = table.state().getReserveDeck("p1").stream().filter(card -> Filters.starship.accepts(table.game, card)).findFirst().get();
        table.state().removeCardsFromZone(java.util.Collections.singleton(starship));
        table.state().playCardToLocation(starship, table.site(), "p1");
        table.inHand("p1", RADAR_SCANNER);
        table.giveForce("p1", 3);
        table.playTo("p1", Phase.CONTROL);
        table.picks("p1", "Peek at opponent's hand");
        String question = table.feedback.getAwaitingDecision("p1").getText();
        assertTrue(question, question.matches(".*Radar Scanner.* - Peek at opponent's hand: whom\\?"));
        assertEquals(Arrays.asList("p2", "p4"), Arrays.asList(table.feedback.getAwaitingDecision("p1").getDecisionParameters().get("results")));
    }

    @Test
    public void AWeaponIsFiredInAnAttackOnACreature() throws Exception {
        //test6: a Jawa Blaster may hit a creature of p1 or an opponent's character there; the shot is fired at the card chosen
        for (boolean creatureOfOpponent : new boolean[]{true, false}) {
            String creatureOwner = creatureOfOpponent ? "p2" : "p1", womprat = "7_215";
            Map<String, String> cards = new HashMap<>();
            cards.put("p1", SITE + ",1_182,2_159,1_168," + womprat);
            cards.put("p2", womprat);
            SeatsTable table = SeatsTable.withCards(SeatPlan.Mode.FREE_FOR_ALL_3, "wc96", cards, D, D, L);
            table.game.startGame();
            table.playTo("p1", Phase.ACTIVATE);
            PhysicalCard site = table.location("p1", SITE);
            PhysicalCard jawa = at(table, "p1", "1_182", site);
            table.state().attachCard(table.take("p1", "2_159"), jawa);
            PhysicalCard creature = at(table, creatureOwner, womprat, site);
            table.playTo("p1", Phase.BATTLE);
            table.picks("p1", "Initiate attack on creature");
            assertTrue(table.pending(), table.playUntil(() -> table.state().getAttackState() != null && table.feedback.getAwaitingDecision("p1") != null
                    && table.actions("p1").contains("Fire Jawa Blaster"), 40));
            table.picks("p1", "Fire Jawa Blaster");
            if (table.feedback.getAwaitingDecision("p1") != null && table.feedback.getAwaitingDecision("p1").getDecisionType() == AwaitingDecisionType.CARD_SELECTION)
                table.answers("p1", String.valueOf(creature.getCardId()));
            assertFalse(table.pending(), table.pending().contains("Choose an opponent"));
            assertTrue(table.playUntil(() -> table.messages().stream().anyMatch(message -> message.contains("weapon destiny")), 40));
            assertTrue(table.playUntil(() -> table.state().getAttackState() == null, 200));
        }
    }
}
