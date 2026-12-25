package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Bespin */
public class Card_5_076_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("biggs", "1_3"); // Biggs Darklighter
                    put("luke", "1_19"); // Luke Skywalker
                    put("card", "5_76"); // Bespin
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                    put("pilot", "1_180"); // Imperial Pilot
                    put("trooper", "1_194"); // Stormtrooper
                    put("trooper2", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BespinStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Bespin", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    /** What a stormtrooper (deploy 1) costs Dark Side at the Chasm Walkway in Cloud City, and at the Marketplace. */
    private int GetStormtrooperCost(String controller, boolean cloudCity) {
        var scn = GetScenario();
        scn.StartGame();
        var system = scn.GetLSCard("card");
        scn.MoveLocationToTable(system);
        if (controller.equals("light")) {
            scn.MoveCardsToLocation(system, scn.GetLSCard("xwing"));
            scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("biggs"));
        }
        if (controller.equals("dark")) {
            scn.MoveCardsToLocation(system, scn.GetDSCard("tie"));
            scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("pilot"));
        }
        scn.MoveCardsToDSHand(scn.GetDSCard("trooper"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("trooper"), cloudCity ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation());
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void BespinChangesDarkSidesDeployCostToCloudCityForThePlayerInControl() {
        assertEquals(1, GetStormtrooperCost("nobody", true));
        assertEquals(2, GetStormtrooperCost("light", true));
        assertEquals(1, GetStormtrooperCost("light", false));
        assertEquals(0, GetStormtrooperCost("dark", true));
        assertEquals(1, GetStormtrooperCost("dark", false));
    }
}
