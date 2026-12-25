package com.gempukku.swccgo.cards.set220.dark;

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

/** Ralltiir (V) */
public class Card_220_003_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("card", "220_3"); // Ralltiir
                    put("route", "601_270"); // Ralltiir: Supply Route
                    put("vader", "1_168"); // Darth Vader
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void RalltiirVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Ralltiir", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getParsec());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(0, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_20);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void RalltiirVAddsOneToDarkSideTotalPowerAtRalltiirSitesWhileControlling() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("route"));
        scn.MoveCardsToLocation(scn.GetDSCard("route"), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        float power = scn.game().getModifiersQuerying().getTotalPowerAtLocation(scn.gameState(), scn.GetDSCard("route"), scn.DS, false, false);
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("tie"));
        assertEquals(power + 1, scn.game().getModifiersQuerying().getTotalPowerAtLocation(scn.gameState(), scn.GetDSCard("route"), scn.DS, false, false), VirtualTableScenario.epsilon);
    }

    @Test
    public void RalltiirVLetsLightSideCharactersShuttleFree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("route"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(scn.GetDSCard("route"), scn.GetLSCard("luke"));
        assertEquals(0, scn.game().getModifiersQuerying().getShuttleCost(scn.gameState(), scn.GetLSCard("luke"), scn.GetDSCard("route"), scn.GetDSCard("card"), 0), VirtualTableScenario.epsilon);
    }
}
