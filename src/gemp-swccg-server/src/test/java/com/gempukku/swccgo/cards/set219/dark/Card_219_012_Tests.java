package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_219_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28"); // Rebel Trooper
                    put("bike", "8_83"); // Speeder Bike
                }},
                new HashMap<>() {{
                    put("card", "219_12");
                    put("complex", "219_13"); // Lothal: Imperial Complex
                    put("rukh", "215_26"); // Rukh
                    put("storm", "1_194"); // Stormtrooper
                    put("fo", "204_40"); // First Order Stormtrooper
                    put("atst", "8_172"); // Tempest Scout 1
                    put("dsbike", "8_169"); // Speeder Bike
                    put("atstpilot", "8_91"); // AT-ST Pilot
                    put("bikepilot", "1_173"); // DS-61-2
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void LothalCapitalCityStatsAreCorrect() {
        /**
         * Title: Lothal: Capital City
         * Side: Dark
         * Type: Location
         * Subtype: Site
         * Uniqueness: UNIQUE
         * Icons: Dark Force x2, Light Force x2, Interior Site, Exterior Site, Planet, Scomp Link, Virtual Set 19
         * Set: Virtual Set 19
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Lothal: Capital City", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(2, scn.GetIconCount(scn.GetDSCard("card"), Icon.DARK_FORCE));
        assertEquals(2, scn.GetIconCount(scn.GetDSCard("card"), Icon.LIGHT_FORCE));
        assertEquals(ExpansionSet.SET_19, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_19);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void LothalCapitalCityAddsOneToPowerAndDefenseValueOfNamedCardsHere() {
        //test1: Rukh, Imperials, AT-STs, speeder bikes (also the opponent's) here; test2: not other characters; test3: not elsewhere
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        PhysicalCardImpl[] named = {scn.GetDSCard("rukh"), scn.GetDSCard("storm"), scn.GetDSCard("atst"), scn.GetDSCard("dsbike"), scn.GetLSCard("bike")};
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), named);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("fo"), scn.GetLSCard("trooper"));
        int[] defense = new int[named.length];
        for (int i = 0; i < named.length; i++) defense[i] = scn.GetDefense(named[i]);
        assertEquals(1, scn.GetPower(scn.GetDSCard("storm"))); //test3
        assertEquals(4, scn.GetPower(scn.GetDSCard("rukh")));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), named);
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("fo"), scn.GetLSCard("trooper"));
        for (int i = 0; i < named.length; i++) assertEquals(defense[i] + 1, scn.GetDefense(named[i])); //test1
        assertEquals(4 + 1, scn.GetPower(scn.GetDSCard("rukh")));
        assertEquals(1 + 1, scn.GetPower(scn.GetDSCard("storm")));
        assertEquals(1, scn.GetPower(scn.GetLSCard("trooper"))); //test2
        assertEquals(2, scn.GetPower(scn.GetDSCard("fo")));
        assertEquals(1, scn.GetDefense(scn.GetDSCard("fo")));
    }

    private VirtualTableScenario Vehicles(boolean here) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(here ? scn.GetDSCard("card") : scn.GetDSStartingLocation(), scn.GetDSCard("atst"), scn.GetDSCard("dsbike"));
        scn.BoardAsPilot(scn.GetDSCard("atst"), scn.GetDSCard("atstpilot"));
        scn.BoardAsPilot(scn.GetDSCard("dsbike"), scn.GetDSCard("bikepilot"));
        return scn;
    }

    @Test
    public void LothalCapitalCityAddsOneToPowerOfPilotedATSTAndSpeederBikeHere() {
        var here = Vehicles(true);
        var elsewhere = Vehicles(false);
        for (String vehicle : List.of("atst", "dsbike")) {
            assertEquals(elsewhere.GetPower(elsewhere.GetDSCard(vehicle)) + 1, here.GetPower(here.GetDSCard(vehicle)));
        }
    }

    @Test
    public void LothalCapitalCityCancelsLightSideImperialComplexGameTextOnlyWhileLightSideOccupies() {
        //test1: canceled only while you occupy; test2: the opponent's side stays
        for (boolean occupy : new boolean[]{false, true}) {
            var scn = Start();
            scn.MoveLocationToTable(scn.GetDSCard("card"));
            scn.MoveLocationToTable(scn.GetDSCard("complex"));
            scn.MoveCardsToLocation(occupy ? scn.GetDSCard("card") : scn.GetDSStartingLocation(), scn.GetLSCard("trooper"));
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(occupy, scn.game().getModifiersQuerying().isLocationGameTextCanceledForPlayer(scn.gameState(), scn.GetDSCard("complex"), VirtualTableScenario.LS)); //test1
            assertFalse(scn.game().getModifiersQuerying().isLocationGameTextCanceledForPlayer(scn.gameState(), scn.GetDSCard("complex"), VirtualTableScenario.DS)); //test2
        }
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }
}
