package com.gempukku.swccgo.cards.set3.light;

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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Hoth: North Ridge (4th Marker) */
public class Card_3_062_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "3_62"); // Hoth: North Ridge (4th Marker)
                    put("perimeter", "3_56"); // Hoth: Defensive Perimeter (3rd Marker)
                }},
                new HashMap<>(),
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HothNorthRidgeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Hoth: North Ridge (4th Marker)", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetLSCard("card")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.HOTH);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MARKER_4);
        }});
    }

    @Test
    public void HothNorthRidgeDoesNotCountWhenCalculatingEpicEvents() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("perimeter"));
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        assertTrue(scn.game().getModifiersQuerying().ignoreDuringEpicEventCalculation(scn.gameState(), scn.GetLSCard("card"), false));
        assertFalse(scn.game().getModifiersQuerying().ignoreDuringEpicEventCalculation(scn.gameState(), scn.GetLSCard("perimeter"), false));
    }
}
