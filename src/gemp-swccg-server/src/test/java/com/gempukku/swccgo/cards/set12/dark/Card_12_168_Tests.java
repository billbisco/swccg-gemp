package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_12_168_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chewie", "1_19");
                    put("falcon", "1_143");
                }},
                new HashMap<>() {{
                    put("malastare", "12_168");
                    put("box", "11_75");
                    put("arena", "11_94");
                    put("tie", "1_304");
                    put("pilot", "1_180");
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
    public void MalastareStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("malastare").getBlueprint();

        assertEquals("Malastare", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void MalastareHasTwoDarkAndOneLightForceIcons() {
        var scn = GetScenario();
        var malastare = scn.GetDSCard("malastare");

        scn.StartGame();
        scn.MoveLocationToTable(malastare);
        assertEquals(2, scn.GetDSIconsOnLocation(malastare));
        assertEquals(1, scn.GetLSIconsOnLocation(malastare));
    }

    /** Malastare is on table with a piloted TIE/ln (Dark controls) or the Falcon (Light controls). */
    private void Setup(VirtualTableScenario scn, boolean darkControls) {
        scn.StartGame();
        var malastare = scn.GetDSCard("malastare");
        scn.MoveLocationToTable(malastare);
        if (darkControls) {
            scn.MoveCardsToLocation(malastare, scn.GetDSCard("tie"));
            scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("pilot"));
        }
        else {
            scn.MoveCardsToLocation(malastare, scn.GetLSCard("falcon"));
            scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("chewie"));
        }
    }

    /** Dark Side has a race total of 1. */
    private void GiveDarkARaceTotal(VirtualTableScenario scn) {
        var arena = scn.GetDSCard("arena");
        scn.MoveLocationToTable(arena);
        var destiny = scn.GetDSDestiny(1);
        scn.StackCardsOn(arena, destiny);
        destiny.setRaceDestinyForPlayer(scn.DS);
    }

    @Test
    public void MalastareDeploysWattosBoxDuringControlPhaseWhileYouControlRegardlessOfRaceTotal() {
        var scn = GetScenario();
        var box = scn.GetDSCard("box");

        Setup(scn, true);
        GiveDarkARaceTotal(scn);
        scn.MoveCardsToDSHand(box);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSDeployAvailable(box));
        scn.DSDeployCard(box);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, box);
    }

    @Test
    public void MalastareDoesNotLetWattosBoxIgnoreRaceTotalInDeployPhase() {
        var scn = GetScenario();
        var box = scn.GetDSCard("box");

        Setup(scn, true);
        GiveDarkARaceTotal(scn);
        scn.MoveCardsToDSHand(box);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSDeployAvailable(box));
    }

    @Test
    public void MalastareDoesNotDeployWattosBoxDuringControlPhaseWithoutControl() {
        var scn = GetScenario();
        var malastare = scn.GetDSCard("malastare");
        var box = scn.GetDSCard("box");

        scn.StartGame();
        scn.MoveLocationToTable(malastare);
        scn.MoveCardsToDSHand(box);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSDeployAvailable(box));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(box));
    }

    @Test
    public void MalastareLetsLightSideUseFourForceToCancelWattosBoxWhileTheyControl() {
        var scn = GetScenario();
        var malastare = scn.GetDSCard("malastare");
        var box = scn.GetDSCard("box");

        Setup(scn, false);
        scn.MoveCardsToDSSideOfTable(box);
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(malastare, "Cancel");
        scn.LSChooseCard(box);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, box);
        assertEquals(force - 4, scn.GetLSForcePileCount());
    }

    @Test
    public void MalastareLetsLightSideCancelWattosBoxAsItIsPlayed() {
        var scn = GetScenario();
        var malastare = scn.GetDSCard("malastare");
        var box = scn.GetDSCard("box");

        Setup(scn, false);
        scn.MoveCardsToDSHand(box);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.DSDeployCard(box);
        scn.LSUseCardAction(malastare, "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, box);
        assertEquals(force - 4, scn.GetLSForcePileCount());
    }

    @Test
    public void MalastareDoesNotLetLightSideCancelWattosBoxWithThreeForce() {
        var scn = GetScenario();
        var malastare = scn.GetDSCard("malastare");
        var box = scn.GetDSCard("box");

        Setup(scn, false);
        scn.MoveCardsToDSSideOfTable(box);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(3);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(malastare, "Cancel"));
    }

    @Test
    public void MalastareDoesNotLetLightSideCancelWattosBoxWithoutControl() {
        var scn = GetScenario();
        var malastare = scn.GetDSCard("malastare");
        var box = scn.GetDSCard("box");

        scn.StartGame();
        scn.MoveLocationToTable(malastare);
        scn.MoveCardsToDSSideOfTable(box);
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(malastare, "Cancel"));
    }
}
