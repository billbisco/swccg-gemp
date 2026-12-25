package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Scarif: Beach */
public class Card_209_024_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "209_24"); // Scarif: Beach
                    put("scout", "8_1"); // Captain Yutani
                    put("spy", "1_17"); // Leia Organa
                    put("luke", "1_19"); // Luke Skywalker
                    put("walker", "3_69"); // Snowspeeder
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("bast", "1_165"); // Chief Bast
                    put("atat", "3_155"); // Blizzard 2
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ScarifBeachStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Scarif: Beach", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_9);
        }});
        assertEquals(2, card.getIconCount(Icon.LIGHT_FORCE));
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ScarifBeachYourCombatVehiclesScoutsAndSpiesArePowerPlusOneHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("scout"), scn.GetLSCard("spy"), scn.GetLSCard("luke"), scn.GetLSCard("walker"));
        int scout = scn.GetPower(scn.GetLSCard("scout"));
        int spy = scn.GetPower(scn.GetLSCard("spy"));
        int luke = scn.GetPower(scn.GetLSCard("luke"));
        int walker = scn.GetPower(scn.GetLSCard("walker"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("scout"), scn.GetLSCard("spy"), scn.GetLSCard("luke"), scn.GetLSCard("walker"));
        assertEquals(scout + 1, scn.GetPower(scn.GetLSCard("scout")));
        assertEquals(spy + 1, scn.GetPower(scn.GetLSCard("spy")));
        assertEquals(luke, scn.GetPower(scn.GetLSCard("luke")));
        assertEquals(walker + 1, scn.GetPower(scn.GetLSCard("walker")));
    }

    @Test
    public void ScarifBeachAddsOneToYourForceDrainHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        assertEquals(1 + 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("card"), VirtualTableScenario.LS), scn.epsilon);
    }

    @Test
    public void ScarifBeachDarkSidesCombatVehiclesAndImperialTroopersAreForfeitPlusOneHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("trooper"), scn.GetDSCard("bast"), scn.GetDSCard("atat"));
        assertEquals(2 + 1, scn.GetForfeit(scn.GetDSCard("trooper")));
        assertEquals(3, scn.GetForfeit(scn.GetDSCard("bast")));
        assertEquals(6 + 1, scn.GetForfeit(scn.GetDSCard("atat")));
    }
}
