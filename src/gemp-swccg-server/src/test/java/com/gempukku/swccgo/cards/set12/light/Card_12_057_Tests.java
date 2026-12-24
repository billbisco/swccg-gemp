package com.gempukku.swccgo.cards.set12.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_12_057_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("control", "12_57");
                    put("milk", "2_46");
                    put("gooNee", "7_62");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("sense", "1_267");
                    put("alter", "1_234");
                    put("propaganda", "7_230");
                    put("herd", "7_221");
                    put("eisley", "1_295");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("sense2", "1_267");
                }}
        );
    }

    @Test
    public void ControlStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("control").getBlueprint();

        assertEquals("Control", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
            add(Icon.CORUSCANT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ControlCancelsSenseAndIsImmuneToSense() {
        var scn = GetScenario();
        var control = scn.GetLSCard("control");
        var milk = scn.GetLSCard("milk");
        var luke = scn.GetLSCard("luke");
        var sense = scn.GetDSCard("sense");
        var vader = scn.GetDSCard("vader");
        var sense2 = scn.GetDSCard("sense2");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: Sense canceled, so Blue Milk activates 1 Force
        //test2: Sense cannot be played on this Control
        scn.MoveCardsToLocation(dsSite, luke, vader);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToLSHand(milk, control);
        scn.MoveCardsToDSHand(sense, sense2);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(milk);
        scn.LSChoose("Light");
        scn.DSPlayCard(sense);
        scn.DSChooseCard(vader);
        scn.LSPlayCard(control);
        assertTrue(scn.DSDecisionAvailable("Playing"));
        assertFalse(scn.DSCardPlayAvailable(sense2)); //test2
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetLSForcePileCount()); //test1
        assertInZone(Zone.TOP_OF_LOST_PILE, control);
    }

    @Test
    public void ControlCancelsAlter() {
        var scn = GetScenario();
        var control = scn.GetLSCard("control");
        var gooNee = scn.GetLSCard("gooNee");
        var luke = scn.GetLSCard("luke");
        var alter = scn.GetDSCard("alter");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, luke, vader);
        scn.MoveCardsToLSHand(control);
        scn.MoveCardsToDSHand(alter);
        scn.MoveCardsToLSSideOfTable(gooNee);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(alter);
        scn.DSChooseCard(gooNee);
        scn.DSChooseCard(vader);
        scn.LSPlayCard(control);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, control);
        assertTrue(gooNee.getZone().isInPlay());
        assertInZone(Zone.TOP_OF_LOST_PILE, alter);
    }

    @Test
    public void ControlCancelsMobileEffectOnTable() {
        var scn = GetScenario();
        var control = scn.GetLSCard("control");
        var herd = scn.GetDSCard("herd");
        var eisley = scn.GetDSCard("eisley");

        scn.StartGame();
        scn.MoveLocationToTable(eisley);
        scn.AttachCardsTo(eisley, herd);
        scn.MoveCardsToLSHand(control);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(control);
        scn.LSChooseCard(herd);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, herd, control);
    }

    @Test
    public void ControlCancelsImmediateEffectOnTable() {
        var scn = GetScenario();
        var control = scn.GetLSCard("control");
        var propaganda = scn.GetDSCard("propaganda");
        var eisley = scn.GetDSCard("eisley");

        scn.StartGame();
        scn.MoveLocationToTable(eisley);
        scn.MoveCardsToLSHand(control);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(control));
        scn.AttachCardsTo(eisley, propaganda);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSPlayCard(control);
        scn.LSChooseCard(propaganda);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, propaganda, control);
    }

    @Test
    public void ControlCancelsMobileEffectBeingDeployed() {
        var scn = GetScenario();
        var control = scn.GetLSCard("control");
        var herd = scn.GetDSCard("herd");
        var eisley = scn.GetDSCard("eisley");

        scn.StartGame();
        scn.MoveLocationToTable(eisley);
        scn.MoveCardsToLSHand(control);
        scn.MoveCardsToDSHand(herd);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(herd);
        scn.DSChooseCard(eisley);
        scn.LSPlayCard(control);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, herd, control);
    }

    @Test
    public void ControlCancelsForceDrain() {
        var scn = GetScenario();
        var control = scn.GetLSCard("control");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, vader);
        scn.MoveCardsToLSHand(control);
        scn.SkipToPhase(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.DSForceDrainAt(lsSite);
        scn.LSPlayCard(control);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertEquals(lost + 1, scn.GetLSLostPileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, control);
    }
}
