package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_5_165_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                    put("rebel", "1_28");
                    put("bespin", "5_76");
                }},
                new HashMap<>() {{
                    put("sector", "5_165");
                    put("tie", "1_304");
                    put("tie2", "1_304");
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
    public void BespinCloudCityStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("sector").getBlueprint();

        assertEquals("Bespin: Cloud City", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertArrayEquals(new int[]{2, 1}, new int[]{card.getIconCount(Icon.DARK_FORCE), card.getIconCount(Icon.LIGHT_FORCE)});
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLOUD_CITY_LOCATION);
            add(Keyword.CLOUD_SECTOR);
        }});
    }

    /** A battle at Cloud City: Chasm Walkway or at the other site, with these starfighters at the sector. */
    private VirtualTableScenario Battle(boolean atCloudCity, String[] light, String[] dark) {
        var scn = GetScenario();
        var sector = scn.GetDSCard("sector");
        var site = atCloudCity ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bespin"));
        scn.MoveLocationToTable(sector);
        scn.MoveCardsToLocation(site, scn.GetLSCard("rebel"), scn.GetDSCard("trooper"));
        for (String name : light)
        scn.MoveCardsToLocation(sector, scn.GetLSCard(name));
        for (String name : dark)
        scn.MoveCardsToLocation(sector, scn.GetDSCard(name));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSActivateForceCheat(1);
        scn.DSInitiateBattle(site);
        return scn;
    }

    @Test
    public void BespinCloudCityAddsOneToYourTotalPowerInCloudCitySiteBattlesForEachOfYourStarshipsIfYouControl() {
        //test1: Dark Side controls with two; test2: Light Side controls with two
        var scn = Battle(true, new String[]{}, new String[]{"tie", "tie2"});
        assertEquals(1 + 2, scn.GetDSTotalPower()); //test1
        assertEquals(1, scn.GetLSTotalPower());
        scn = Battle(true, new String[]{"xwing", "xwing2"}, new String[]{});
        assertEquals(1, scn.GetDSTotalPower()); //test2
        assertEquals(1 + 2, scn.GetLSTotalPower());
    }

    @Test
    public void BespinCloudCityAddsNothingIfYouDoNotControlOrAtOtherSites() {
        //test1: both players occupy the sector; test2: battle at a Tatooine site
        var scn = Battle(true, new String[]{"xwing"}, new String[]{"tie", "tie2"});
        assertEquals(1, scn.GetDSTotalPower()); //test1
        assertEquals(1, scn.GetLSTotalPower());
        scn = Battle(false, new String[]{}, new String[]{"tie", "tie2"});
        assertEquals(1, scn.GetDSTotalPower()); //test2
    }
}
