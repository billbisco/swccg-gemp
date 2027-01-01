package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_7_133_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("station", "7_133");
                    put("obi", "1_21");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void ToscheStationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("station").getBlueprint();

        assertEquals("Tatooine: Tosche Station", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("station")));
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetLSCard("station")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private float ForceGeneration(VirtualTableScenario scn, String player) {
        var station = scn.GetLSCard("station");
        return scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), station, player);
    }

    @Test
    public void ToscheStationLightSideGeneratesForceEqualToPowerOfHighestForfeitCharacterHere() {
        var scn = GetScenario();
        //test1: nobody here
        //test2: Leia (power 3, forfeit 6)
        //test3: Obi-Wan (power 5, forfeit 9) instead of Leia
        var station = scn.GetLSCard("station");
        var obi = scn.GetLSCard("obi");
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        scn.MoveLocationToTable(station);
        assertEquals(1, ForceGeneration(scn, scn.LS), scn.epsilon); //test1
        scn.MoveCardsToLocation(station, leia);
        assertEquals(1 + 3, ForceGeneration(scn, scn.LS), scn.epsilon); //test2
        scn.MoveCardsToLocation(station, obi);
        assertEquals(1 + 5, ForceGeneration(scn, scn.LS), scn.epsilon); //test3
        assertEquals(1, ForceGeneration(scn, scn.DS), scn.epsilon);
    }

    @Test
    public void ToscheStationDarkSideCancelsLightSideTextWhileOccupying() {
        var scn = GetScenario();
        //test1: also while Light Side is there too
        var station = scn.GetLSCard("station");
        var leia = scn.GetLSCard("leia");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveLocationToTable(station);
        scn.MoveCardsToLocation(station, leia);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(station.isLocationGameTextCanceledForPlayer(scn.LS));
        scn.MoveCardsToLocation(station, vader);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(station.isLocationGameTextCanceledForPlayer(scn.LS)); //test1
        assertFalse(station.isLocationGameTextCanceledForPlayer(scn.DS));
        assertEquals(1, ForceGeneration(scn, scn.LS), scn.epsilon);
    }
}
