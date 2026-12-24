package com.gempukku.swccgo.cards.set10.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_10_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("combo", "10_4");
                    put("combo2", "10_4");
                    put("luke", "1_19");
                    put("traffic", "1_66");
                }},
                new HashMap<>() {{
                    put("sense", "1_267");
                    put("sense2", "1_267");
                    put("alter", "1_234");
                    put("vader", "1_168");
                    put("bureaucrat", "12_133");
                    put("herd", "7_221");
                    put("blastdoor", "1_210");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ControlAndTunnelVisionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("combo").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_II);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ControlAndTunnelVisionCancelsSenseAndIsImmuneToSense() {
        var scn = GetScenario();
        //test1: the Sense is canceled, so the first copy still resolves
        //test2: the second copy may not be targeted by another Sense
        var combo = scn.GetLSCard("combo");
        var combo2 = scn.GetLSCard("combo2");
        var sense = scn.GetDSCard("sense");
        var sense2 = scn.GetDSCard("sense2");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToLSHand(combo, combo2);
        scn.MoveCardsToDSHand(sense, sense2);
        scn.SkipToLSTurn(Phase.CONTROL);
        var wanted = scn.GetTopOfLSForcePile();
        scn.LSPlayCard(combo, "Force Pile");
        scn.DSPlayCard(sense);
        scn.DSChooseCard(vader);
        scn.LSPlayCard(combo2);
        assertFalse(scn.DSCardPlayAvailable(sense2)); //test2
        scn.PassAllResponses();
        scn.LSChooseCard(wanted); //test1
        scn.PassAllResponses();
        assertInHand(wanted);
        assertInZone(Zone.LOST_PILE, combo, combo2);
    }

    @Test
    public void ControlAndTunnelVisionCancelsAlter() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        var traffic = scn.GetLSCard("traffic");
        var alter = scn.GetDSCard("alter");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToLSSideOfTable(traffic);
        scn.MoveCardsToLSHand(combo);
        scn.MoveCardsToDSHand(alter);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(1);
        scn.DSPlayCard(alter);
        scn.DSChooseCard(traffic);
        scn.DSChooseCard(vader);
        scn.LSPlayCard(combo);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, traffic);
        assertInZone(Zone.LOST_PILE, combo);
    }

    @Test
    public void ControlAndTunnelVisionCancelsImmediateEffectOrMobileEffectOnTableButNotOtherEffects() {
        var scn = GetScenario();
        //test1: the Immediate Effect and the Mobile Effect may be chosen, the ordinary Effect may not
        //test2: only the chosen one is canceled
        //test3: this function is not immune to Sense
        var combo = scn.GetLSCard("combo");
        var bureaucrat = scn.GetDSCard("bureaucrat");
        var herd = scn.GetDSCard("herd");
        var blastdoor = scn.GetDSCard("blastdoor");
        var sense = scn.GetDSCard("sense");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, vader);
        scn.AttachCardsTo(site, bureaucrat, herd);
        scn.MoveCardsToDSSideOfTable(blastdoor);
        scn.MoveCardsToLSHand(combo);
        scn.MoveCardsToDSHand(sense);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(combo, "Immediate Effect");
        assertTrue(scn.LSHasCardChoicesAvailable(bureaucrat, herd)); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(blastdoor));
        scn.LSChooseCard(herd);
        assertTrue(scn.DSCardPlayAvailable(sense)); //test3
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, herd); //test2
        assertInZone(Zone.ATTACHED, bureaucrat);
    }

    @Test
    public void ControlAndTunnelVisionCancelsForceDrain() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, vader);
        scn.MoveCardsToLSHand(combo);
        scn.SkipToDSTurn(Phase.CONTROL);
        int lifeForce = scn.GetLSLifeForceRemaining();
        scn.DSForceDrainAt(site);
        scn.LSPlayCard(combo, "Cancel Force drain");
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertEquals(lifeForce, scn.GetLSLifeForceRemaining());
        assertInZone(Zone.LOST_PILE, combo);
    }

    @Test
    public void ControlAndTunnelVisionTakesOneCardIntoHandFromForcePile() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");

        scn.StartGame();
        scn.MoveCardsToLSHand(combo);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        int force = scn.GetLSForcePileCount();
        int hand = scn.GetLSHandCount();
        var wanted = scn.GetTopOfLSForcePile();
        scn.LSPlayCard(combo, "Force Pile");
        scn.PassAllResponses();
        scn.LSChooseCard(wanted);
        scn.PassAllResponses();
        assertInHand(wanted);
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertEquals(hand, scn.GetLSHandCount());
        assertInZone(Zone.LOST_PILE, combo);
    }

    @Test
    public void ControlAndTunnelVisionCannotTakeCardFromEmptyForcePile() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");

        scn.StartGame();
        scn.MoveCardsToLSHand(combo);
        scn.SkipToLSTurn();
        scn.LSActivateMaxForceAndPass();
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(combo));
        scn.LSPass();
        scn.DSPass();
        scn.LSUseForceCheat(scn.GetLSForcePileCount());
        scn.LSPass();
        scn.DSPass();
        assertTrue(scn.AwaitingLSMovePhaseActions() || scn.AwaitingLSBattlePhaseActions());
        assertFalse(scn.LSCardPlayAvailable(combo));
    }
}
