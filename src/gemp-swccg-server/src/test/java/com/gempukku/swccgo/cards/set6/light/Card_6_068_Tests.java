package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_6_068_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trick", "6_68");
                    put("luke", "1_19");
                    put("jedi", "9_24");
                    put("han", "1_11");
                    put("controlRoom", "1_123");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("veers", "3_87");
                    put("trooper", "1_194");
                    put("corridor", "1_284");
                    put("cantina", "1_290");
                    put("eisley", "1_295");
                }}
        );
    }

    @Test
    public void JediMindTrickStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("trick").getBlueprint();

        assertEquals("Jedi Mind Trick", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void JediMindTrickCancelsForceDrainWhenLukeIsAtAdjacentSite() {
        var scn = GetScenario();
        var trick = scn.GetLSCard("trick");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var cantina = scn.GetDSCard("cantina");
        var eisley = scn.GetDSCard("eisley");

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveLocationToTable(eisley);
        assertTrue(scn.IsAdjacentTo(cantina, eisley));
        scn.MoveCardsToLocation(eisley, vader);
        scn.MoveCardsToLocation(cantina, luke);
        scn.MoveCardsToLSHand(trick);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(eisley);
        scn.LSPlayCard(trick);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertEquals(0, scn.GetLSLostPileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, trick);
    }

    @Test
    public void JediMindTrickDoesNotCancelForceDrainWhenLukeIsElsewhere() {
        var scn = GetScenario();
        var trick = scn.GetLSCard("trick");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var cantina = scn.GetDSCard("cantina");
        var eisley = scn.GetDSCard("eisley");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveLocationToTable(eisley);
        scn.MoveCardsToLocation(eisley, vader);
        scn.MoveCardsToLocation(lsSite, luke);
        scn.MoveCardsToLSHand(trick);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(eisley);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSForceLossPayment());
        assertInHand(trick);
    }

    @Test
    public void JediMindTrickReleasesCaptiveFromRelatedPrison() {
        var scn = GetScenario();
        var trick = scn.GetLSCard("trick");
        var jedi = scn.GetLSCard("jedi");
        var han = scn.GetLSCard("han");
        var controlRoom = scn.GetLSCard("controlRoom");
        var veers = scn.GetDSCard("veers");
        var trooper = scn.GetDSCard("trooper");
        var corridor = scn.GetDSCard("corridor");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(controlRoom);
        scn.MoveCardsToLocation(controlRoom, jedi, veers, trooper);
        scn.gameState().imprisonCharacter(scn.game(), han, corridor);
        scn.MoveCardsToLSHand(trick);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(trick);
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        scn.DSExpectDecision("lose 2 Force");

        scn.DSChooseNo();
        scn.PassAllResponses();
        assertFalse(han.isCaptive());
        for (String p : new String[]{"Dark","Light"}) { var q = p.equals("Dark") ? scn.DSGetDecision() : scn.LSGetDecision(); if (q != null) System.out.println("DBG " + p + ": " + q.getText().replaceAll("<[scn.>]*>","") + " " + java.util.Arrays.toString(q.getDecisionParameters().get("actionText")) + java.util.Arrays.toString(q.getDecisionParameters().get("results"))+" sel="+java.util.Arrays.toString(q.getDecisionParameters().get("selectable"))+" min="+java.util.Arrays.toString(q.getDecisionParameters().get("min"))); }
        assertInZone(Zone.TOP_OF_LOST_PILE, trick);
    }

    @Test
    public void JediMindTrickIsCanceledIfOpponentLosesTwoForce() {
        var scn = GetScenario();
        var trick = scn.GetLSCard("trick");
        var jedi = scn.GetLSCard("jedi");
        var han = scn.GetLSCard("han");
        var controlRoom = scn.GetLSCard("controlRoom");
        var veers = scn.GetDSCard("veers");
        var trooper = scn.GetDSCard("trooper");
        var corridor = scn.GetDSCard("corridor");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(controlRoom);
        scn.MoveCardsToLocation(controlRoom, jedi, veers, trooper);
        scn.gameState().imprisonCharacter(scn.game(), han, corridor);
        scn.MoveCardsToLSHand(trick);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(trick);
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        scn.DSExpectDecision("lose 2 Force");

        int lost = scn.GetDSLostPileCount();
        scn.DSChooseYes();
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetDSLostPileCount());
        assertTrue(han.isImprisoned());
    }

    @Test
    public void JediMindTrickNeedsAnOpponentsLeaderPresent() {
        var scn = GetScenario();
        var trick = scn.GetLSCard("trick");
        var jedi = scn.GetLSCard("jedi");
        var han = scn.GetLSCard("han");
        var controlRoom = scn.GetLSCard("controlRoom");
        var trooper = scn.GetDSCard("trooper");
        var corridor = scn.GetDSCard("corridor");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(controlRoom);
        scn.MoveCardsToLocation(controlRoom, jedi, trooper);
        scn.gameState().imprisonCharacter(scn.game(), han, corridor);
        scn.MoveCardsToLSHand(trick);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(trick));
    }
}
