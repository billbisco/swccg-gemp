package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Cloud City: Lower Corridor */
public class Card_5_171_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28"); // Rebel Trooper
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                    put("lsaber", "1_157"); // Obi-Wan's Lightsaber
                }},
                new HashMap<>() {{
                    put("card", "5_171"); // Cloud City: Lower Corridor
                    put("vader", "1_168"); // Darth Vader
                    put("saber", "1_314"); // Dark Jedi Lightsaber
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CloudCityLowerCorridorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Cloud City: Lower Corridor", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.LIGHT_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLOUD_CITY_LOCATION);
        }});
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
    }

    @Test
    public void CloudCityLowerCorridorDarkSideCharactersWithLightsabersPowerPlusTwoHere() {
        var scn = GetScenario();
        //test1: armed here; test2: unarmed; test3: armed elsewhere; test4: opponent's character
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("vader"), scn.GetDSCard("tarkin"), scn.GetLSCard("obiwan"));
        scn.AttachCardsTo(scn.GetLSCard("obiwan"), scn.GetLSCard("lsaber"));
        assertEquals(6, scn.GetPower(scn.GetDSCard("vader"))); //test2
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        assertEquals(6 + 2, scn.GetPower(scn.GetDSCard("vader"))); //test1
        assertEquals(4, scn.GetPower(scn.GetDSCard("tarkin"))); //test2
        assertEquals(5, scn.GetPower(scn.GetLSCard("obiwan"))); //test4
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        assertEquals(6, scn.GetPower(scn.GetDSCard("vader"))); //test3
    }

    @Test
    public void CloudCityLowerCorridorLightSideForceDrainMinusOneHereIfItControls() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("rebel"));
        assertEquals(1 - 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("card"), scn.LS), scn.epsilon);
        scn.MoveOutOfPlay(scn.GetLSCard("rebel"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("tarkin"));
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("card"), scn.DS), scn.epsilon);
    }
}
