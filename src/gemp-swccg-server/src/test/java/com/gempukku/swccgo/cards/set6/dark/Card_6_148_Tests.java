package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_148_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dune", "1_130");
                    put("cantina", "1_128");
                    put("luke", "1_19");
                    put("jawa", "1_12");
                }},
                new HashMap<>() {{
                    put("desert", "6_169");
                    put("raider", "1_196");
                    put("stormtrooper", "1_194");
                    put("whirl", "6_148");
                }},
                30, 30,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void SandwhirlStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var bp = scn.GetDSCard("whirl").getBlueprint();

        assertEquals("Sandwhirl", bp.getTitle());
        assertEquals(Side.DARK, bp.getSide());
        assertEquals(Uniqueness.DIAMOND_1, bp.getUniqueness());
        assertEquals(4, bp.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.MOBILE, bp.getCardSubtype());
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<>());
    }

    private void DeployWhirl(VirtualTableScenario scn, PhysicalCardImpl whirl, PhysicalCardImpl site) {
        scn.MoveCardsToDSHand(whirl);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(whirl);
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        scn.DSChoose("Left");
        scn.PassAllResponses();
    }

    @Test
    public void SandwhirlDeploysOnDesertAndMakesCharactersMissingExceptJawasAndTuskenRaiders() {
        var scn = GetScenario();
        var cantina = scn.GetLSCard("cantina");
        var luke = scn.GetLSCard("luke");
        var jawa = scn.GetLSCard("jawa");
        var desert = scn.GetDSCard("desert");
        var raider = scn.GetDSCard("raider");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var whirl = scn.GetDSCard("whirl");

        scn.StartGame();
        //test1: deploys only on a desert; test2: both players' characters go missing; test3: Jawa and Tusken Raider do not
        scn.MoveLocationToTable(desert);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(desert, luke, jawa, raider, stormtrooper);
        scn.MoveCardsToDSHand(whirl);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(whirl);
        assertTrue(scn.DSHasCardChoiceAvailable(desert)); //test1
        assertTrue(scn.DSHasCardChoicesNotAvailable(cantina, scn.GetDSStartingLocation()));
        scn.DSChooseCard(desert);
        scn.PassAllResponses();
        scn.DSChooseAction("Choose starting direction");
        scn.DSChoose("Right");
        scn.PassAllResponses();
        assertTrue(luke.isMissing()); //test2
        assertTrue(stormtrooper.isMissing());
        assertFalse(jawa.isMissing()); //test3
        assertFalse(raider.isMissing());
    }

    @Test
    public void SandwhirlMovesToNextSiteDuringYourControlPhaseAndReversesDirection() {
        var scn = GetScenario();
        var dune = scn.GetLSCard("dune");
        var luke = scn.GetLSCard("luke");
        var desert = scn.GetDSCard("desert");
        var whirl = scn.GetDSCard("whirl");

        scn.StartGame();
        //test1: does not move in opponent's turn; test2: moves in the chosen direction; test3: once per control phase; test4: reverses at the end of the row
        scn.MoveLocationToTable(desert);
        scn.MoveLocationToTable(dune);
        scn.MoveCardsToLocation(dune, luke);
        DeployWhirl(scn, whirl, desert);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.IsAttachedTo(desert, whirl)); //test1
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseCardAction(whirl, "Move to next site");
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(dune, whirl)); //test2
        assertTrue(luke.isMissing());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(whirl, "Move to next site")); //test3
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseCardAction(whirl, "Move to next site");
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(desert, whirl)); //test4
    }

    @Test
    public void SandwhirlIsLostWhenItMovesToInteriorSite() {
        var scn = GetScenario();
        var cantina = scn.GetLSCard("cantina");
        var luke = scn.GetLSCard("luke");
        var desert = scn.GetDSCard("desert");
        var whirl = scn.GetDSCard("whirl");

        scn.StartGame();
        //test1: moves at end of the control phase when not moved; test2: lost at an interior site; test3: nobody there goes missing
        scn.MoveLocationToTable(desert);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, luke);
        DeployWhirl(scn, whirl, desert);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, whirl); //test1 test2
        assertFalse(luke.isMissing()); //test3
    }
}
