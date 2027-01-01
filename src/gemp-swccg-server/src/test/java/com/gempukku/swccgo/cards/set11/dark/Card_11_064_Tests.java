package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Sith Probe Droid */
public class Card_11_064_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("padme", "11_8"); // Padme Naberrie
                }},
                new HashMap<>() {{
                    put("droid", "11_64"); // Sith Probe Droid
                    put("droid2", "11_64"); // Sith Probe Droid
                    put("maul", "11_54"); // Darth Maul
                    put("camp", "1_292"); // Tatooine: Jawa Camp
                    put("wastes", "1_293"); // Tatooine: Jundland Wastes
                    put("lost", "1_190"); // Ponda Baba
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SithProbeDroidStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("droid").getBlueprint();

        assertEquals("Sith Probe Droid", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getManeuver(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetTatooineScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("camp"));
        scn.MoveLocationToTable(scn.GetDSCard("wastes"));
        return scn;
    }

    @Test
    public void SithProbeDroidRetrievesOneForceWhenDeployed() {
        var scn = GetTatooineScenario();
        var lost = scn.GetDSCard("lost");
        scn.MoveCardsToTopOfOwnLostPile(scn.GetDSFiller(1), lost);
        scn.MoveCardsToDSHand(scn.GetDSCard("droid"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("droid"));
        scn.DSChooseCard(scn.GetDSCard("camp"));
        scn.PassAllResponses();

        assertAtLocation(scn.GetDSCard("camp"), scn.GetDSCard("droid"));
        assertEquals(1, scn.GetDSLostPileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, lost);
    }

    @Test
    public void SithProbeDroidMayNotDeployToLocationWithAnotherOne() {
        var scn = GetTatooineScenario();
        scn.MoveCardsToLocation(scn.GetDSCard("camp"), scn.GetDSCard("droid"));
        scn.MoveCardsToDSHand(scn.GetDSCard("droid2"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("droid2"));

        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("camp")));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("wastes")));
    }

    @Test
    public void SithProbeDroidMayNotMoveToLocationWithAnotherOne() {
        for (boolean other : new boolean[]{false, true}) {
            var scn = GetTatooineScenario();
            // the Jawa Camp's only neighbor is Jundland Wastes
            scn.MoveCardsToLocation(scn.GetDSCard("camp"), scn.GetDSCard("droid"));
            if (other)
                scn.MoveCardsToLocation(scn.GetDSCard("wastes"), scn.GetDSCard("droid2"));
            scn.SkipToPhase(Phase.MOVE);
            assertTrue(scn.AwaitingDSMovePhaseActions());
            assertEquals(!other, MayMoveTo(scn, scn.GetDSCard("droid"), scn.GetDSCard("wastes")));
        }
    }

    private boolean MayMoveTo(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl site) {
        return Filters.canMoveToUsingLandspeed(scn.DS, card, false, false, false, 0, null).accepts(scn.game(), site);
    }

    @Test
    public void SithProbeDroidIsLostWhenTwoAreAtTheSameLocation() {
        var scn = GetTatooineScenario();
        var droid = scn.GetDSCard("droid");
        var droid2 = scn.GetDSCard("droid2");
        scn.MoveCardsToLocation(scn.GetDSCard("camp"), droid, droid2);
        scn.DSActivateMaxForceAndPass();
        while (scn.DSDecisionAvailable("Required responses"))
            scn.DSDecided(0);
        if (TK(69, scn.DSHasCardChoiceAvailable(scn.GetDSCard("camp"))))
            scn.DSChooseCard(scn.GetDSCard("camp"));
        scn.DSChooseCard(droid2);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, droid2);
        assertAtLocation(scn.GetDSCard("camp"), droid);
    }

    /** The droid and Padmé at Jawa Camp, Maul at Jundland Wastes. */
    private VirtualTableScenario GetMaulScenario(boolean amidalaPresent, int force) {
        var scn = GetTatooineScenario();
        scn.MoveCardsToLocation(scn.GetDSCard("camp"), scn.GetDSCard("droid"));
        scn.MoveCardsToLocation(amidalaPresent ? scn.GetDSCard("camp") : scn.GetLSStartingLocation(), scn.GetLSCard("padme"));
        scn.MoveCardsToLocation(scn.GetDSCard("wastes"), scn.GetDSCard("maul"));
        scn.DSChooseAction("Activate Force");
        scn.DSDecided(force);
        scn.LSExpectDecision("Choose amount of Force to allow opponent to activate");
        scn.LSDecided(force);
        scn.PassActivateActions();
        scn.PassAllResponses();
        assertEquals(Phase.CONTROL, scn.GetCurrentPhase());
        assertEquals(force, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void SithProbeDroidSwapsPlacesWithMaulForThreeForceWhenPresentWithAmidala() {
        var scn = GetMaulScenario(true, 3);
        scn.DSUseCardAction(scn.GetDSCard("droid"), "Relocate");
        scn.PassAllResponses();

        assertAtLocation(scn.GetDSCard("wastes"), scn.GetDSCard("droid"));
        assertAtLocation(scn.GetDSCard("camp"), scn.GetDSCard("maul"), scn.GetLSCard("padme"));
        assertEquals(0, scn.GetDSForcePileCount());
    }

    @Test
    public void SithProbeDroidNeedsThreeForceAndAmidalaPresentToRelocate() {
        var poor = GetMaulScenario(true, 2);
        assertTrue(poor.AwaitingDSControlPhaseActions());
        assertFalse(poor.DSCardActionAvailable(poor.GetDSCard("droid")));

        var absent = GetMaulScenario(false, 3);
        assertTrue(absent.AwaitingDSControlPhaseActions());
        assertFalse(absent.DSCardActionAvailable(absent.GetDSCard("droid")));
    }

    @Test
    public void SithProbeDroidRelocatesOnlyInYourControlPhase() {
        var scn = GetMaulScenario(true, 3);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("droid")));

        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("droid")));
    }

    private static boolean TK(int n, boolean b) { System.out.println("\nTK 11_64 " + n + " " + b); return b; }
}
