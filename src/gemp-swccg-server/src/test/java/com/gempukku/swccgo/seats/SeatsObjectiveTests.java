package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.effects.HitCardEffect;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import com.gempukku.swccgo.logic.effects.TriggeringResultEffect;
import com.gempukku.swccgo.logic.modifiers.CrossOverAttemptTotalModifier;
import com.gempukku.swccgo.logic.modifiers.DuelTotalModifier;
import com.gempukku.swccgo.logic.timing.results.EatenResult;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** What Objectives do with several opponents: docs/multiplayer-study/objectives.md. */
public class SeatsObjectiveTests extends SeatsCardScenario {
    private static final String VADER = "1_168";

    /** p1's Objective on its side of the table, whatever it needs to start. */
    private PhysicalCard objective(String blueprintId, boolean flipped) {
        PhysicalCard card = table.takeFromAnywhere("p1", blueprintId);
        table.state().addCardToZone(card, Zone.SIDE_OF_TABLE, "p1");
        card.setObjectiveDeploymentComplete(true);
        if (flipped)
            table.state().flipCard(table.game, card, true);
        return card;
    }

    @Test
    public void LukeIsCapturedByWhoeverHasTheImperial() throws Exception {
        //test1: There Is Good In Him, "Luke captured by an Imperial (opponent's choice)": p3 has the trooper beside Luke, p2 has none
        freeForAll(new Side[]{L, D, D}, "p1", "9_61," + LUKE, "p3", TROOPER);
        objective("9_61", false);
        PhysicalCard site = table.site(), luke = table.at(site, "p1", LUKE);
        PhysicalCard trooper = table.at(site, "p3", TROOPER);
        boolean[] askedWhom = {false};
        assertTrue(table.pending(), table.playUntil(() -> {
            askedWhom[0] |= asked("p1", "whom?");
            return luke.isCaptive();
        }, 100));
        assertFalse(askedWhom[0]);
        assertEquals(trooper, luke.getEscort());
    }

    @Test
    public void TheEatenCharactersPlayerLosesForce() throws Exception {
        //test2: I Shall Enjoy Watching You Die, "opponent loses Force equal to forfeit value of each opponent's character eaten": p3's Luke
        freeForAll(new Side[]{D, L, L}, "p1", "110_6,6_139", "p3", LUKE);
        objective("110_6", true);
        PhysicalCard site = table.site(), luke = table.at(site, "p3", LUKE), rancor = table.at(site, "p1", "6_139");
        int[] before = lost();
        table.willPerform("p1", rancor, action -> new TriggeringResultEffect(action, new EatenResult(luke, 3f, null, 2, false, rancor, site)));
        assertTrue(table.pending(), table.playUntil(() -> lost()[1] == before[1] + 2, 60));
        assertEquals(before[0], lost()[0]);
    }

    @Test
    public void TheHitCharactersPlayerLosesForce() throws Exception {
        //test3: Hunt Down And Destroy The Jedi (V), "opponent loses 2 Force when a character hit by Vader's Lightsaber leaves table": p3's
        for (boolean flipped : new boolean[]{false, true}) {
            freeForAll(new Side[]{D, L, L}, "p1", "601_87,1_324," + VADER, "p3", TROOPER_L);
            objective("601_87", flipped);
            PhysicalCard site = table.site(), target = table.at(site, "p3", TROOPER_L), vader = table.at(site, "p1", VADER), saber = table.take("p1", "1_324");
            table.state().attachCard(saber, vader);
            int[] before = lost();
            table.willPerform("p1", vader, action -> new HitCardEffect(action, target, saber, null, vader));
            assertTrue(table.playUntil(() -> target.isHit() || lost()[1] > before[1], 30));
            if (target.getZone().isInPlay())
                table.willPerform("p1", vader, action -> new LoseCardFromTableEffect(action, target));
            // The character and 2 Force
            assertTrue(table.pending() + Arrays.toString(lost()), table.playUntil(() -> lost()[1] == before[1] + 3, 60));
            assertEquals(before[0], lost()[0]);
        }
    }

    private static final String TROOPER_L = "1_28";

    private int[] lost() {
        return new int[]{table.state().getLostPile("p2").size(), table.state().getLostPile("p3").size()};
    }

    @Test
    public void VadersPlayerIsMeantByICanSaveHim() throws Exception {
        //test4: I Can Save Him: p3 has Vader, so only p3 may transfer Luke to Vader, and p3's Life Force is depleted when Vader crosses over
        freeForAll(new Side[]{L, D, D}, "p1", "9_61," + LUKE, "p3", VADER + "," + TROOPER);
        objective("9_61", true);
        PhysicalCard site = table.site(), luke = table.at(site, "p1", LUKE);
        PhysicalCard vader = table.at(site, "p3", VADER), trooper = table.at(site, "p3", TROOPER);
        table.state().seizeCharacter(table.game, luke, trooper);
        table.game.getModifiersEnvironment().addUntilEndOfGameModifier(new CrossOverAttemptTotalModifier(vader, Filters.Vader, 20));
        table.playTo("p2", Phase.CONTROL);
        assertFalse(table.pending(), isOffered("p2", "Transfer Luke to Vader"));
        int[] before = lost();
        // At the end of p2's turn p2 pays, at the end of p3's turn p3
        table.playTo("p3", Phase.CONTROL);
        assertTrue(table.pending(), isOffered("p3", "Transfer Luke to Vader"));
        assertEquals(before[0] + 2, lost()[0]);
        assertEquals(before[1], lost()[1]);
        table.playTo("p1", Phase.CONTROL);
        assertTrue(table.pending(), isOffered("p1", "Shuffle Reserve Deck and draw destiny"));
        table.picks("p1", "Shuffle Reserve Deck and draw destiny");
        boolean[] askedWhom = {false};
        assertTrue(table.pending() + table.messages(), table.playUntil(() -> {
            askedWhom[0] |= asked("p1", "whom?");
            return lifeForce("p3") == 0;
        }, 60));
        assertFalse(askedWhom[0]);
        assertTrue(lifeForce("p2") > 0);
    }

    @Test
    public void TheDuelIsWithWhoeverHasLuke() throws Exception {
        //test5: Take Your Father's Place: p3 has the Luke whom Vader duels, so p3 draws duel destiny and loses the 3 Force
        freeForAll(new Side[]{D, L, L}, "p1", "9_151,9_147,9_109," + VADER, "p3", LUKE);
        objective("9_151", true);
        PhysicalCard throneRoom = location("p1", "9_147"), luke = table.at(throneRoom, "p3", LUKE), vader = table.at(throneRoom, "p1", VADER);
        table.at(throneRoom, "p1", "9_109");
        table.game.getModifiersEnvironment().addUntilEndOfGameModifier(new DuelTotalModifier(vader, vader, 50));
        table.playTo("p1", Phase.DEPLOY);
        assertTrue(table.pending(), isOffered("p1", "Initiate a Luke/Vader duel"));
        int[] before = lost();
        int said = table.messages().size();
        table.picks("p1", "Initiate a Luke/Vader duel");
        boolean[] askedWhom = {false};
        assertTrue(table.pending() + Arrays.toString(lost()) + table.messages(), table.playUntil(() -> {
            askedWhom[0] |= asked("p1", "whom?");
            return lost()[1] >= before[1] + 3;
        }, 400));
        assertFalse(askedWhom[0]);
        assertEquals(before[0], lost()[0]);
        assertEquals(before[1] + 3, lost()[1]);
        // Still p1's turn: the Force went to the duel and to nothing later
        assertEquals("p1", table.state().getCurrentPlayerId());
        String draws = String.join("\n", table.messages().subList(said, table.messages().size()));
        assertTrue(draws, draws.contains("p1 draws") && draws.contains("p3 draws"));
        assertFalse(draws, draws.contains("p2 draws"));
    }

    @Test
    public void AnotherPlayersLukeDeploysFromLostPileWithoutReshufflingIt() throws Exception {
        //test6: Take Your Father's Place: while p2's Luke is present with Vader, p3 deploys his own Luke from Lost Pile; the other lost cards stay in order
        freeForAll(new Side[]{D, L, L}, "p1", "9_151,9_147," + VADER, "p2", LUKE, "p3", LUKE);
        PhysicalCard objective = objective("9_151", true);
        PhysicalCard throneRoom = location("p1", "9_147");
        table.at(throneRoom, "p1", VADER);
        table.at(throneRoom, "p2", LUKE);

        PhysicalCard luke = table.take("p3", LUKE);
        for (int i = 0; i < 12; i++) {
            PhysicalCard card = table.state().getReserveDeck("p3").get(0);
            table.state().removeCardsFromZone(Collections.singleton(card));
            table.state().addCardToTopOfZone(card, Zone.LOST_PILE, "p3");
        }
        table.state().addCardToTopOfZone(luke, Zone.LOST_PILE, "p3");
        table.playTo("p3", Phase.CONTROL);
        table.giveForce("p3", 10);
        table.playTo("p3", Phase.DEPLOY);
        assertTrue(objective.isFlipped());
        List<PhysicalCard> others = new ArrayList<>(table.state().getLostPile("p3"));
        others.remove(luke);
        assertTrue(table.pending(), isOffered("p3", "Deploy Luke from Lost Pile"));
        table.picks("p3", "Deploy Luke from Lost Pile");
        for (int i = 0; i < 12 && !Filters.in_play.accepts(table.game, luke); i++) {
            var decision = table.feedback.getAwaitingDecision("p3");
            if (decision != null && decision.getDecisionParameters().get("cardId") != null && decision.getText().startsWith("Choose")) {
                var ids = Arrays.asList(decision.getDecisionParameters().get("cardId"));
                String lukeId = String.valueOf(luke.getCardId());
                table.answers("p3", ids.contains(lukeId) ? lukeId : ids.get(0));
            } else
                table.playUntil(() -> asked("p3", "Choose") || Filters.in_play.accepts(table.game, luke), 5);
        }
        assertTrue(table.pending() + table.messages(), Filters.in_play.accepts(table.game, luke));
        assertEquals(others, new ArrayList<>(table.state().getLostPile("p3")));
    }

    private int lifeForce(String player) {
        return table.state().getReserveDeck(player).size() + table.state().getForcePile(player).size() + table.state().getUsedPile(player).size();
    }
}
