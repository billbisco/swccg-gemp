package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_13_082_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("control", "4_48");
                    put("alter", "1_71");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("prepare", "13_82");
                    put("hoth", "3_143");
                    put("perimeter", "3_144");
                    put("ridge", "3_149");
                    put("walker", "3_155");
                    put("walker2", "3_157");
                    put("stalker", "3_152");
                    put("tie", "1_304");
                    put("vader", "1_168");
                    put("pack", "1_219");
                    put("tatooine", "1_289");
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
    public void PrepareForASurfaceAttackStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("prepare").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void HothOnTable(VirtualTableScenario scn) {
        var prepare = scn.GetDSCard("prepare");
        var hoth = scn.GetDSCard("hoth");
        var perimeter = scn.GetDSCard("perimeter");
        scn.MoveCardsToDSSideOfTable(prepare);
        scn.MoveLocationToTable(hoth);
        scn.MoveLocationToTable(perimeter);
    }

    /** Vader drains at the site while Light Side holds Control. */
    private void DSDrains(VirtualTableScenario scn, PhysicalCardImpl site) {
        var control = scn.GetLSCard("control");
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(site, vader);
        scn.MoveCardsToLSHand(control);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        scn.LSExpectDecision("ptional responses");
    }

    @Test
    public void PrepareForASurfaceAttackKeepsYourForceDrainsAtHothSitesFromBeingCanceled() {
        var scn = GetScenario();
        var control = scn.GetLSCard("control");
        var luke = scn.GetLSCard("luke");
        var perimeter = scn.GetDSCard("perimeter");
        var ridge = scn.GetDSCard("ridge");

        scn.StartGame();
        HothOnTable(scn);
        scn.MoveLocationToTable(ridge);
        scn.MoveCardsToLocation(ridge, luke);
        DSDrains(scn, perimeter);
        assertFalse(scn.LSCardPlayAvailable(control));
    }

    @Test
    public void PrepareForASurfaceAttackLetsYourForceDrainsElsewhereBeCanceled() {
        var scn = GetScenario();
        var control = scn.GetLSCard("control");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        HothOnTable(scn);
        DSDrains(scn, site);
        assertTrue(scn.LSCardPlayAvailable(control));
    }

    /** Dark Side deploys the card and stops at the responses to that. */
    private void DSDeploys(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl location, PhysicalCardImpl... inReserveDeck) {
        var prepare = scn.GetDSCard("prepare");
        scn.MoveCardsToDSHand(card);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(20);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(inReserveDeck);
        scn.DSDeployCard(card);
        scn.DSChooseCard(location);
        for (int i = 0; i < 10 && !scn.DSDecisionAvailable("just deployed"); i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
        assertTrue(scn.DSCardActionAvailable(prepare));
    }

    @Test
    public void PrepareForASurfaceAttackDeploysStarDestroyerToHothForTwoLessAfterDeployingAtAtToHothSite() {
        var scn = GetScenario();
        //test1: only a Star Destroyer may be chosen
        //test2: Stalker (deploy 8) costs 6
        var prepare = scn.GetDSCard("prepare");
        var hoth = scn.GetDSCard("hoth");
        var perimeter = scn.GetDSCard("perimeter");
        var walker = scn.GetDSCard("walker");
        var walker2 = scn.GetDSCard("walker2");
        var stalker = scn.GetDSCard("stalker");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        HothOnTable(scn);
        DSDeploys(scn, walker, perimeter, walker2, stalker, tie);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(prepare, "Star Destroyer");
        assertEquals(1, scn.DSGetSelectableCount()); //test1
        scn.DSChooseCard(stalker);
        scn.PassAllResponses();
        assertAtLocation(hoth, stalker);
        assertEquals(force - 8 + 2, scn.GetDSForcePileCount()); //test2
    }

    @Test
    public void PrepareForASurfaceAttackDeploysAtAtToHothSiteForTwoLessAfterDeployingStarDestroyerToHoth() {
        var scn = GetScenario();
        //test1: only an AT-AT may be chosen, and only a Hoth site
        //test2: Blizzard 2 (deploy 6) costs 4
        var prepare = scn.GetDSCard("prepare");
        var hoth = scn.GetDSCard("hoth");
        var perimeter = scn.GetDSCard("perimeter");
        var walker = scn.GetDSCard("walker");
        var stalker = scn.GetDSCard("stalker");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        HothOnTable(scn);
        DSDeploys(scn, stalker, hoth, walker, tie);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(prepare, "AT-AT");
        scn.DSChooseCard(walker);
        scn.PassAllResponses();
        assertAtLocation(perimeter, walker);
        assertEquals(force - 6 + 2, scn.GetDSForcePileCount()); //test2
    }

    @Test
    public void PrepareForASurfaceAttackIsNotOfferedAfterDeployingStarDestroyerElsewhere() {
        var scn = GetScenario();
        var prepare = scn.GetDSCard("prepare");
        var stalker = scn.GetDSCard("stalker");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        HothOnTable(scn);
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToDSHand(stalker);
        scn.EnsureDSForcePile(9);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(stalker);
        scn.DSChooseCard(tatooine);
        for (int i = 0; i < 10 && !scn.LSDecisionAvailable("Choose Deploy action"); i++) {
            assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(prepare));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertAtLocation(tatooine, stalker);
    }

    @Test
    public void PrepareForASurfaceAttackIsImmuneToAlter() {
        var scn = GetScenario();
        //test1: Jawa Pack may be targeted, this may not
        var alter = scn.GetLSCard("alter");
        var luke = scn.GetLSCard("luke");
        var prepare = scn.GetDSCard("prepare");
        var pack = scn.GetDSCard("pack");

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToDSSideOfTable(prepare, pack);
        scn.MoveCardsToLocation(chasm, luke);
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(alter);
        assertTrue(scn.LSHasCardChoiceAvailable(pack)); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(prepare));
    }
}
