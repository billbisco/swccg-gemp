package com.gempukku.swccgo.cards.set4.light;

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

public class Card_4_048_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("control", "4_48");
                    put("mine", "2_46");
                    put("high", "1_19");
                    put("effect", "7_62");
                }},
                new HashMap<>() {{
                    put("sense", "1_267");
                    put("sense2", "1_267");
                    put("alter", "1_234");
                    put("high2", "1_168");
                    put("mobile", "6_148");
                    put("immediate", "7_230");
                    put("desert", "1_293");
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
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ControlCancelsSenseAndIsImmuneToSense() {
        var scn = GetScenario();
        var control = scn.GetLSCard("control");
        var mine = scn.GetLSCard("mine");
        var high = scn.GetLSCard("high");
        var sense = scn.GetDSCard("sense");
        var sense2 = scn.GetDSCard("sense2");
        var high2 = scn.GetDSCard("high2");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: Sense canceled, so the targeted Interrupt is not lost
        //test2: Sense cannot be played on this Control
        scn.MoveCardsToLocation(dsSite, high, high2);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToLSHand(mine, control);
        scn.MoveCardsToDSHand(sense, sense2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSPlayCard(mine);
        scn.LSChoose("Light");
        scn.DSPlayCard(sense);
        scn.DSChooseCard(high2);
        scn.LSPlayCard(control);
        assertTrue(scn.DSDecisionAvailable("Playing"));
        assertFalse(scn.DSCardPlayAvailable(sense2)); //test2
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, mine); //test1
        assertInZone(Zone.TOP_OF_LOST_PILE, control, sense);
    }

    @Test
    public void ControlCancelsAlter() {
        var scn = GetScenario();
        var control = scn.GetLSCard("control");
        var high = scn.GetLSCard("high");
        var effect = scn.GetLSCard("effect");
        var alter = scn.GetDSCard("alter");
        var high2 = scn.GetDSCard("high2");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, high, high2);
        scn.MoveCardsToLSHand(control);
        scn.MoveCardsToDSHand(alter);
        scn.MoveCardsToLSSideOfTable(effect);
        scn.DSActivateForceCheat(3);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(alter);
        scn.DSChooseCard(effect);
        scn.DSChooseCard(high2);
        scn.LSPlayCard(control);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, control, alter);
        assertTrue(effect.getZone().isInPlay());
    }

    @Test
    public void ControlCancelsImmediateEffect() {
        var scn = GetScenario();
        var control = scn.GetLSCard("control");
        var immediate = scn.GetDSCard("immediate");
        var desert = scn.GetDSCard("desert");

        scn.StartGame();
        scn.MoveLocationToTable(desert);
        scn.MoveCardsToLSHand(control);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(control));
        scn.AttachCardsTo(desert, immediate);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSPlayCard(control);
        scn.LSChooseCard(immediate);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, immediate, control);
    }

    @Test
    public void ControlCancelsMobileEffect() {
        var scn = GetScenario();
        var control = scn.GetLSCard("control");
        var mobile = scn.GetDSCard("mobile");
        var desert = scn.GetDSCard("desert");

        scn.StartGame();
        scn.MoveLocationToTable(desert);
        scn.AttachCardsTo(desert, mobile);
        scn.MoveCardsToLSHand(control);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(control);
        scn.LSChooseCard(mobile);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, mobile, control);
    }

    @Test
    public void ControlCancelsForceDrain() {
        var scn = GetScenario();
        var control = scn.GetLSCard("control");
        var high2 = scn.GetDSCard("high2");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, high2);
        scn.MoveCardsToLSHand(control);
        scn.SkipToDSTurn(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.DSForceDrainAt(lsSite);
        scn.LSPlayCard(control);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertEquals(lost + 1, scn.GetLSLostPileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, control);
    }
}
