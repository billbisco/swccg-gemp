package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Return To Base */
public class Card_7_239_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corvette", "1_140"); // Corellian Corvette
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("returnToBase", "7_239");
                    put("tie", "1_304"); // TIE Fighter
                    put("tie2", "1_304"); // TIE Fighter
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("kessel", "1_288"); // Kessel
                    put("storm", "1_194"); // Stormtrooper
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
    public void ReturnToBaseStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("returnToBase").getBlueprint();
        
        assertEquals("Return To Base", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ReturnToBaseUsesFourForceToDeploy() {
        var scn = GetScenario();
        var returnToBase = scn.GetDSCard("returnToBase");
        scn.StartGame();
        scn.MoveCardsToDSHand(returnToBase);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(returnToBase);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, returnToBase);
        assertEquals(force - 4, scn.GetDSForcePileCount());
    }

    /** Dark Side loses a battle at Kessel and forfeits a TIE Fighter. */
    private void ForfeitsTIE(VirtualTableScenario scn) {
        var corvette = scn.GetLSCard("corvette");
        var returnToBase = scn.GetDSCard("returnToBase");
        var tie = scn.GetDSCard("tie");
        var tie2 = scn.GetDSCard("tie2");
        var kessel = scn.GetDSCard("kessel");
        scn.MoveCardsToDSSideOfTable(returnToBase);
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, tie, tie2, corvette);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(kessel);
        scn.SkipToDamageSegment(false);
        scn.DSChooseCard(tie);
        while (!scn.DSDecisionAvailable("Optional responses") || !scn.DSCardActionAvailable(returnToBase)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }

    @Test
    public void ReturnToBaseHoldsOneOfYourStarshipsJustLost() {
        var scn = GetScenario();
        //test1: may decline
        //test2: only one at a time
        var returnToBase = scn.GetDSCard("returnToBase");
        var tie = scn.GetDSCard("tie");
        var tie2 = scn.GetDSCard("tie2");
        scn.StartGame();
        ForfeitsTIE(scn);
        scn.DSUseCardAction(returnToBase);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(returnToBase, tie));
        scn.DSChooseCard(tie2);
        while (!(tie2.getZone() == Zone.LOST_PILE || tie2.getZone() == Zone.TOP_OF_LOST_PILE)) {
            assertFalse(scn.DSDecisionAvailable("Optional responses") && scn.DSCardActionAvailable(returnToBase));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }

    @Test
    public void ReturnToBaseStarshipIsLostIfNotPlacedHere() {
        var scn = GetScenario();
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        ForfeitsTIE(scn);
        scn.DSPass();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, tie);
    }

    @Test
    public void ReturnToBaseBringsStarshipToHandForItsDeployCostDuringYourDeployPhase() {
        var scn = GetScenario();
        //test1: not during your control phase
        //test2: deploy cost of 8
        //test3: not with 7 Force
        var returnToBase = scn.GetDSCard("returnToBase");
        var destroyer = scn.GetDSCard("destroyer");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(returnToBase);
        scn.StackCardsOn(returnToBase, destroyer);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(9);
        scn.DrainDSForcePileTo(8);
        assertFalse(scn.DSCardActionAvailable(returnToBase)); //test1
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(8, scn.GetDSForcePileCount());
        scn.DSUseCardAction(returnToBase);
        scn.PassAllResponses();
        assertInHand(destroyer);
        assertEquals(0, scn.GetDSForcePileCount()); //test2
    }

    @Test
    public void ReturnToBaseMayNotBringStarshipToHandWithTooLittleForce() {
        var scn = GetScenario();
        var returnToBase = scn.GetDSCard("returnToBase");
        var destroyer = scn.GetDSCard("destroyer");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(returnToBase);
        scn.StackCardsOn(returnToBase, destroyer);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.DrainDSForcePileTo(7);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(returnToBase));
    }
}
