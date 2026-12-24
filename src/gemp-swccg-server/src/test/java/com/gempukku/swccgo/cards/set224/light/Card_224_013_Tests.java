package com.gempukku.swccgo.cards.set224.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_224_013_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corridor", "224_13");
                    put("luke", "1_19");
                    put("leia", "201_5"); // Princess Leia ([Cloud City] Rebel)
                    put("han", "225_38"); // Captain Han Solo
                    put("trooper", "1_28");
                    put("interrupt", "1_72");
                    put("oldCorridor", "5_82"); // Cloud City: Lower Corridor
                    put("rey", "204_9");
                }},
                new HashMap<>() {{
                    put("convert", "5_171"); // Cloud City: Lower Corridor
                    put("barrier", "1_249");
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CloudCityLowerCorridorStatsAreCorrect() {
        /**
         * Title: Cloud City: Lower Corridor
         * Side: Light
         * Type: Location
         * Subtype: Site
         * Uniqueness: UNIQUE
         * Dark Side icons: 2
         * Light Side icons: 2
         * Icons: Cloud City, Interior Site, Mobile, Scomp Link, Virtual Set 24
         * Set: Virtual Set 24
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("corridor").getBlueprint();

        assertEquals("Cloud City: Lower Corridor", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(ExpansionSet.SET_24, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.CLOUD_CITY);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_24);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLOUD_CITY_LOCATION);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("corridor"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"), scn.GetLSCard("trooper"));
        return scn;
    }

    private void CheckRebels(VirtualTableScenario scn, int bonus) {
        for (String name : new String[]{"leia", "trooper"}) {
            var card = scn.GetLSCard(name);
            int plus = name.equals("leia") ? bonus : 0;
            assertEquals(card.getBlueprint().getDestiny() + plus, scn.GetDestiny(card), scn.epsilon);
            assertEquals(card.getBlueprint().getPower() + plus, scn.GetPower(card), scn.epsilon);
            assertEquals(card.getBlueprint().getForfeit() + plus, scn.GetForfeit(card), scn.epsilon);
        }
    }

    @Test
    public void CloudCityLowerCorridorHasTwoForceIconsForEachPlayer() {
        var scn = Start();
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetLSCard("corridor")));
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("corridor")));
    }

    @Test
    public void CloudCityLowerCorridorBoostsCloudCityRebelsWhileLukeAloneHere() {
        //test1: Luke alone here, and only [Cloud City] Rebels; test2: Luke not here; test3: Luke not alone; test4: Rey instead of Luke
        var scn = Start();
        CheckRebels(scn, 0); //test2
        scn.MoveCardsToLocation(scn.GetLSCard("corridor"), scn.GetLSCard("luke"));
        CheckRebels(scn, 1); //test1
        scn.MoveCardsToLocation(scn.GetLSCard("corridor"), scn.GetLSCard("rey"));
        CheckRebels(scn, 0); //test3
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        CheckRebels(scn, 0); //test4
    }

    private void CheckInterrupts(VirtualTableScenario scn, int change) {
        assertEquals(scn.GetDSCard("barrier").getBlueprint().getDestiny() + change, scn.GetDestiny(scn.GetDSCard("barrier")), scn.epsilon);
        assertEquals(scn.GetDSCard("st1").getBlueprint().getDestiny(), scn.GetDestiny(scn.GetDSCard("st1")), scn.epsilon);
        assertEquals(scn.GetLSCard("interrupt").getBlueprint().getDestiny(), scn.GetDestiny(scn.GetLSCard("interrupt")), scn.epsilon);
    }

    @Test
    public void CloudCityLowerCorridorReducesDarkSideInterruptsWhileLukeOrReyAloneHere() {
        for (String name : new String[]{"luke", "rey"}) {
            var scn = Start();
            CheckInterrupts(scn, 0);
            scn.MoveCardsToLocation(scn.GetLSCard("corridor"), scn.GetLSCard(name));
            CheckInterrupts(scn, -1);
            scn.MoveCardsToLocation(scn.GetLSCard("corridor"), scn.GetLSCard("trooper"));
            CheckInterrupts(scn, 0);
        }
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("corridor"), scn.GetLSCard("han"));
        CheckInterrupts(scn, 0);
    }

    private boolean MayConvert(String site) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard(site));
        scn.MoveCardsToDSHand(scn.GetDSCard("convert"));
        scn.SkipToPhase(Phase.DEPLOY);
        return scn.DSDeployAvailable(scn.GetDSCard("convert"));
    }

    @Test
    public void CloudCityLowerCorridorMayNotBeConverted() {
        assertFalse(MayConvert("corridor"));
        assertTrue(MayConvert("oldCorridor"));
    }
}
