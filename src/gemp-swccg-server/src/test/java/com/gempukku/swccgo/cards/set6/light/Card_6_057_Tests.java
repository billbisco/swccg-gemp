package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_057_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dune", "1_130");
                    put("cantina", "1_128");
                    put("luke", "1_19");
                    put("jawa", "1_12");
                    put("whirl", "6_57");
                }},
                new HashMap<>() {{
                    put("desert", "6_169");
                    put("raider", "1_196");
                    put("stormtrooper", "1_194");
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
        var bp = scn.GetLSCard("whirl").getBlueprint();

        assertEquals("Sandwhirl", bp.getTitle());
        assertEquals(Side.LIGHT, bp.getSide());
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
        scn.MoveCardsToLSHand(whirl);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(whirl);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        scn.LSChoose("Left");
        scn.PassAllResponses();
    }

    @Test
    public void SandwhirlDeploysOnDesertAndMakesCharactersMissingExceptJawasAndTuskenRaiders() {
        var scn = GetScenario();
        var cantina = scn.GetLSCard("cantina");
        var luke = scn.GetLSCard("luke");
        var jawa = scn.GetLSCard("jawa");
        var whirl = scn.GetLSCard("whirl");
        var desert = scn.GetDSCard("desert");
        var raider = scn.GetDSCard("raider");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        //test1: deploys only on a desert; test2: both players' characters go missing; test3: Jawa and Tusken Raider do not
        scn.MoveLocationToTable(desert);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(desert, luke, jawa, raider, stormtrooper);
        scn.MoveCardsToLSHand(whirl);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(whirl);
        assertTrue(scn.LSHasCardChoiceAvailable(desert)); //test1
        assertTrue(scn.LSHasCardChoicesNotAvailable(cantina, scn.GetDSStartingLocation()));
        scn.LSChooseCard(desert);
        scn.PassAllResponses();
        scn.LSChooseAction("Choose starting direction");
        scn.LSChoose("Right");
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
        var whirl = scn.GetLSCard("whirl");
        var desert = scn.GetDSCard("desert");

        scn.StartGame();
        //test1: does not move in opponent's turn; test2: moves in the chosen direction; test3: once per control phase; test4: reverses at the end of the row
        scn.MoveLocationToTable(desert);
        scn.MoveLocationToTable(dune);
        scn.MoveCardsToLocation(dune, luke);
        DeployWhirl(scn, whirl, desert);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.IsAttachedTo(desert, whirl)); //test1
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(whirl, "Move to next site");
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(dune, whirl)); //test2
        assertTrue(luke.isMissing());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(whirl, "Move to next site")); //test3
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(whirl, "Move to next site");
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(desert, whirl)); //test4
    }

    @Test
    public void SandwhirlIsLostWhenItMovesToInteriorSite() {
        var scn = GetScenario();
        var cantina = scn.GetLSCard("cantina");
        var luke = scn.GetLSCard("luke");
        var whirl = scn.GetLSCard("whirl");
        var desert = scn.GetDSCard("desert");

        scn.StartGame();
        //test1: moves at end of the control phase when not moved; test2: lost at an interior site; test3: nobody there goes missing
        scn.MoveLocationToTable(desert);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, luke);
        DeployWhirl(scn, whirl, desert);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, whirl); //test1 test2
        assertFalse(luke.isMissing()); //test3
    }
}
