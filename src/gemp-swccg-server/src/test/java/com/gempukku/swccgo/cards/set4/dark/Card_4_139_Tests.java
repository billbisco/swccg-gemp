package com.gempukku.swccgo.cards.set4.dark;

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

public class Card_4_139_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sense", "1_109");
                    put("sense2", "1_109");
                    put("alter", "1_71");
                    put("high2", "1_19");
                    put("mobile", "6_57");
                    put("immediate", "7_65");
                    put("desert", "1_130");
                }},
                new HashMap<>() {{
                    put("control", "4_139");
                    put("mine", "5_153");
                    put("high", "1_168");
                    put("effect", "7_242");
                }}
        );
    }

    @Test
    public void ControlStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("control").getBlueprint();

        assertEquals("Control", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ControlCancelsSenseAndIsImmuneToSense() {
        var scn = GetScenario();
        var sense = scn.GetLSCard("sense");
        var sense2 = scn.GetLSCard("sense2");
        var high2 = scn.GetLSCard("high2");
        var control = scn.GetDSCard("control");
        var mine = scn.GetDSCard("mine");
        var high = scn.GetDSCard("high");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: Sense canceled, so the targeted Interrupt is not lost
        //test2: Sense cannot be played on this Control
        scn.MoveCardsToLocation(dsSite, high, high2);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToDSHand(mine, control);
        scn.MoveCardsToLSHand(sense, sense2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(mine);
        scn.DSChooseCard(lsSite);
        scn.LSPlayCard(sense);
        scn.LSChooseCard(high2);
        scn.DSPlayCard(control);
        assertTrue(scn.LSDecisionAvailable("Playing"));
        assertFalse(scn.LSCardPlayAvailable(sense2)); //test2
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, mine); //test1
        assertInZone(Zone.TOP_OF_LOST_PILE, control, sense);
    }

    @Test
    public void ControlCancelsAlter() {
        var scn = GetScenario();
        var alter = scn.GetLSCard("alter");
        var high2 = scn.GetLSCard("high2");
        var control = scn.GetDSCard("control");
        var high = scn.GetDSCard("high");
        var effect = scn.GetDSCard("effect");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, high, high2);
        scn.MoveCardsToDSHand(control);
        scn.MoveCardsToLSHand(alter);
        scn.MoveCardsToDSSideOfTable(effect);
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(alter);
        scn.LSChooseCard(effect);
        scn.LSChooseCard(high2);
        scn.DSPlayCard(control);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, control, alter);
        assertTrue(effect.getZone().isInPlay());
    }

    @Test
    public void ControlCancelsImmediateEffect() {
        var scn = GetScenario();
        var immediate = scn.GetLSCard("immediate");
        var desert = scn.GetLSCard("desert");
        var control = scn.GetDSCard("control");

        scn.StartGame();
        scn.MoveLocationToTable(desert);
        scn.MoveCardsToDSHand(control);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(control));
        scn.AttachCardsTo(desert, immediate);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(control);
        scn.DSChooseCard(immediate);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, immediate, control);
    }

    @Test
    public void ControlCancelsMobileEffect() {
        var scn = GetScenario();
        var mobile = scn.GetLSCard("mobile");
        var desert = scn.GetLSCard("desert");
        var control = scn.GetDSCard("control");

        scn.StartGame();
        scn.MoveLocationToTable(desert);
        scn.AttachCardsTo(desert, mobile);
        scn.MoveCardsToDSHand(control);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(control);
        scn.DSChooseCard(mobile);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, mobile, control);
    }

    @Test
    public void ControlCancelsForceDrain() {
        var scn = GetScenario();
        var high2 = scn.GetLSCard("high2");
        var control = scn.GetDSCard("control");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, high2);
        scn.MoveCardsToDSHand(control);
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(dsSite);
        scn.DSPlayCard(control);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, control);
    }
}
