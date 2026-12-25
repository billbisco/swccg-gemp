package com.gempukku.swccgo.cards.set5.light;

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

import static org.junit.Assert.assertEquals;

/** Bespin: Cloud City */
public class Card_5_077_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "1_143"); // Millennium Falcon
                    put("car", "5_88"); // Cloud Car
                    put("pilot", "1_11"); // Han Solo
                    put("pilot2", "2_23"); // Wedge Antilles
                    put("luke", "1_19"); // Luke Skywalker
                    put("card", "5_77"); // Bespin: Cloud City
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                    put("car", "5_178"); // Cloud Car
                    put("pilot", "1_180"); // Imperial Pilot
                    put("pilot2", "1_180"); // Imperial Pilot
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BespinCloudCityStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Bespin: Cloud City", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLOUD_CITY_LOCATION);
            add(Keyword.CLOUD_SECTOR);
        }});
    }

    private float GetPowerAtTheSite(String player, boolean inTheSector) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        boolean dark = player.equals(scn.DS);
        var ship = dark ? scn.GetDSCard("tie") : scn.GetLSCard("falcon");
        var vehicle = dark ? scn.GetDSCard("car") : scn.GetLSCard("car");
        var place = inTheSector ? scn.GetLSCard("card") : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(place, ship, vehicle);
        scn.BoardAsPilot(ship, dark ? scn.GetDSCard("pilot") : scn.GetLSCard("pilot"));
        scn.BoardAsPilot(vehicle, dark ? scn.GetDSCard("pilot2") : scn.GetLSCard("pilot2"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        return dark ? scn.GetDSTotalPower() : scn.GetLSTotalPower();
    }

    /** One starship and one vehicle in the sector: total power +2 in a battle at a Cloud City site. */
    @Test
    public void BespinCloudCityAddsOneToTotalPowerForEachOfYourStarshipsAndVehiclesHere() {
        for (String player : new String[]{VirtualTableScenario.DS, VirtualTableScenario.LS})
            assertEquals(player, GetPowerAtTheSite(player, false) + 2, GetPowerAtTheSite(player, true), VirtualTableScenario.epsilon);
    }

    @Test
    public void BespinCloudCityDoesNothingIfYouDoNotControlTheSector() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        var sector = scn.GetLSCard("card");
        scn.MoveLocationToTable(sector);
        scn.MoveCardsToLocation(sector, scn.GetDSCard("tie"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("pilot"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("pilot"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        assertEquals(scn.GetPower(scn.GetDSCard("vader")), scn.GetDSTotalPower(), VirtualTableScenario.epsilon);
        assertEquals(scn.GetPower(scn.GetLSCard("luke")), scn.GetLSTotalPower(), VirtualTableScenario.epsilon);
    }
}
