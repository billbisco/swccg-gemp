package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_8_162_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lsbike", "8_83");
                    put("glider", "8_82");
                    put("fambaa", "14_59");
                    put("speeder", "1_151");
                    put("xwing", "1_146");
                    put("endor", "8_68");
                    put("scout", "8_5");
                }},
                new HashMap<>() {{
                    put("forest", "8_162");
                    put("clearing", "8_164");
                    put("bike", "8_169");
                    put("atst", "8_171");
                    put("bantha", "1_307");
                    put("atat", "3_155");
                    put("trooper", "1_194");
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
    public void EndorDenseForestStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("forest").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FOREST);
        }});
        assertEquals(Title.Endor, card.getSystemName());
    }

    @Test
    public void EndorDenseForestHasTwoDarkSideForceIconsAndOneLightSideForceIcon() {
        var scn = GetScenario();
        var forest = scn.GetDSCard("forest");

        scn.StartGame();
        scn.MoveLocationToTable(forest);
        assertEquals(2, scn.GetDSIconsOnLocation(forest));
        assertEquals(1, scn.GetLSIconsOnLocation(forest));
    }

    /** Whether the forest is offered as a place to deploy the card, which also has another site to go to. */
    private boolean DSMayDeployHere(VirtualTableScenario scn, PhysicalCardImpl card) {
        var forest = scn.GetDSCard("forest");
        scn.MoveCardsToDSHand(card);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(card);
        scn.DSExpectDecision("Choose where to deploy");
        return scn.DSHasCardChoiceAvailable(forest);
    }

    /** The same for Light Side. */
    private boolean LSMayDeployHere(VirtualTableScenario scn, PhysicalCardImpl card) {
        var forest = scn.GetDSCard("forest");
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(card);
        scn.LSExpectDecision("Choose where to deploy");
        return scn.LSHasCardChoiceAvailable(forest);
    }

    private void DSOccupies(VirtualTableScenario scn) {
        var forest = scn.GetDSCard("forest");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, trooper);
        scn.MoveCardsToLocation(site, scn.GetDSFiller(1));
    }

    private void LSOccupies(VirtualTableScenario scn) {
        var scout = scn.GetLSCard("scout");
        var forest = scn.GetDSCard("forest");
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, scout);
        scn.MoveCardsToLocation(site, scn.GetLSFiller(1));
    }

    @Test
    public void EndorDenseForestAllowsDarkSideSpeederBike() {
        var scn = GetScenario();
        var bike = scn.GetDSCard("bike");

        scn.StartGame();
        DSOccupies(scn);
        assertTrue(DSMayDeployHere(scn, bike));
    }

    @Test
    public void EndorDenseForestAllowsAtSt() {
        var scn = GetScenario();
        var atst = scn.GetDSCard("atst");

        scn.StartGame();
        DSOccupies(scn);
        assertTrue(DSMayDeployHere(scn, atst));
    }

    @Test
    public void EndorDenseForestAllowsDarkSideCreatureVehicle() {
        var scn = GetScenario();
        var bantha = scn.GetDSCard("bantha");

        scn.StartGame();
        DSOccupies(scn);
        assertTrue(DSMayDeployHere(scn, bantha));
    }

    @Test
    public void EndorDenseForestAllowsLightSideSpeederBike() {
        var scn = GetScenario();
        var lsbike = scn.GetLSCard("lsbike");

        scn.StartGame();
        LSOccupies(scn);
        assertTrue(LSMayDeployHere(scn, lsbike));
    }

    @Test
    public void EndorDenseForestAllowsEwokGlider() {
        var scn = GetScenario();
        var glider = scn.GetLSCard("glider");

        scn.StartGame();
        LSOccupies(scn);
        assertTrue(LSMayDeployHere(scn, glider));
    }

    @Test
    public void EndorDenseForestAllowsLightSideCreatureVehicle() {
        var scn = GetScenario();
        var fambaa = scn.GetLSCard("fambaa");

        scn.StartGame();
        LSOccupies(scn);
        assertTrue(LSMayDeployHere(scn, fambaa));
    }

    @Test
    public void EndorDenseForestBarsOtherDarkSideVehicles() {
        var scn = GetScenario();
        var atat = scn.GetDSCard("atat");

        scn.StartGame();
        DSOccupies(scn);
        assertFalse(DSMayDeployHere(scn, atat));
    }

    @Test
    public void EndorDenseForestBarsOtherLightSideVehicles() {
        var scn = GetScenario();
        var speeder = scn.GetLSCard("speeder");

        scn.StartGame();
        LSOccupies(scn);
        assertFalse(LSMayDeployHere(scn, speeder));
    }

    @Test
    public void EndorDenseForestBarsStarshipsFromLanding() {
        var scn = GetScenario();
        //test1: the X-wing may land at another exterior site, not here
        var xwing = scn.GetLSCard("xwing");
        var endor = scn.GetLSCard("endor");
        var forest = scn.GetDSCard("forest");
        var clearing = scn.GetDSCard("clearing");

        scn.StartGame();
        scn.MoveLocationToTable(endor);
        scn.MoveLocationToTable(forest);
        scn.MoveLocationToTable(clearing);
        scn.MoveCardsToLocation(endor, xwing);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.EnsureLSForcePile(3);
        scn.LSUseCardAction(xwing);
        assertTrue(scn.LSHasCardChoiceAvailable(clearing)); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(forest));
    }
}
