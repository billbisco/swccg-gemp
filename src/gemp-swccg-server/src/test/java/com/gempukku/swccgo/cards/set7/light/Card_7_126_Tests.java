package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Spaceport Docking Bay */
public class Card_7_126_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bay", "1_129"); // Tatooine: Docking Bay 94
                    put("xwing", "1_146"); // X-wing
                    put("falcon", "1_143"); // Millennium Falcon
                    put("luke", "1_19"); // Luke Skywalker
                    put("endor", "8_68"); // Endor
                    put("kessel", "1_126"); // Kessel
                    put("bespin", "5_76"); // Bespin
                    put("card", "7_126"); // Spaceport Docking Bay
                }},
                new HashMap<>() {{
                    put("pilot", "1_180"); // Imperial Pilot
                    put("trooper", "1_194"); // Stormtrooper
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SpaceportDockingBayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Spaceport Docking Bay", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DOCKING_BAY);
            add(Keyword.SPACEPORT_SITE);
        }});
    }

    /** The docking bay is on Kessel and Docking Bay 94 is on Tatooine; it is Light Side's deploy phase. */
    private VirtualTableScenario OnKessel() {
        var scn = GetScenario();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.StartGame();
        for (String location : new String[] {"kessel", "endor", "bespin", "bay"})
            scn.MoveLocationToTable(scn.GetLSCard(location));
        scn.LSActivateForceCheat(12);
        scn.DSActivateForceCheat(12);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("endor"), scn.GetLSCard("bespin")));
        scn.LSChooseCard(scn.GetLSCard("kessel"));
        scn.PassAllResponses();
        scn.DSPass();
        assertEquals("Kessel", scn.GetLSCard("card").getPartOfSystem());
        return scn;
    }

    private int LightCost(VirtualTableScenario scn, String name) {
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(scn.GetLSCard(name), scn.GetLSCard("card"));
        scn.DSPass();
        return force - scn.GetLSForcePileCount();
    }

    private int DarkCost(VirtualTableScenario scn, String name) {
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard(name), scn.GetLSCard("card"));
        scn.LSPass();
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void SpaceportDockingBayLightSideStarfightersDeployForOneLessAndFreightersForTwoLess() {
        var scn = OnKessel();
        scn.MoveCardsToLSHand(scn.GetLSCard("xwing"), scn.GetLSCard("falcon"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertEquals(3, LightCost(scn, "luke"));
        assertEquals(2 - 1, LightCost(scn, "xwing"));
        assertEquals(3 - 2, LightCost(scn, "falcon"));
    }

    @Test
    public void SpaceportDockingBayDarkSidePilotsDeployForOneMore() {
        var scn = OnKessel();
        scn.MoveCardsToDSHand(scn.GetDSCard("pilot"), scn.GetDSCard("trooper"), scn.GetDSCard("tie"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertEquals(1, DarkCost(scn, "trooper"));
        assertEquals(2 + 1, DarkCost(scn, "pilot"));
        assertEquals(1, DarkCost(scn, "tie"));
    }

    @Test
    public void SpaceportDockingBayTransitFromHereCostsLightSideTwoAndDarkSideThree() {
        var scn = OnKessel();
        var bay = scn.GetLSCard("card");
        scn.MoveCardsToLocation(bay, scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(bay, "Docking bay transit");
        scn.LSChooseCard(scn.GetLSCard("bay"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("bay"), scn.GetLSCard("luke"));
        assertEquals(force - 2, scn.GetLSForcePileCount());
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToLocation(bay, scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.MOVE);
        force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(bay, "Docking bay transit");
        scn.DSChooseCard(scn.GetLSCard("bay"));
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("bay"), scn.GetDSCard("trooper"));
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }
}
