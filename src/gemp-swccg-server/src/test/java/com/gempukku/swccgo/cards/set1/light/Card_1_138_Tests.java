package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Yavin 4: Massassi Throne Room */
public class Card_1_138_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_138"); // Yavin 4: Massassi Throne Room
                }},
                new HashMap<>() {{
                    put("storm", "1_194"); // Stormtrooper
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
    public void Yavin4MassassiThroneRoomStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Yavin 4: Massassi Throne Room", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    @Test
    public void Yavin4MassassiThroneRoomDarkSideForceDrainIsPlusOneIfDarkSideControls() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        assertEquals(scn.DS, scn.GetCurrentPlayer());
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("storm"));
        var modifiers = scn.game().getModifiersQuerying();
        assertEquals(2, modifiers.getForceDrainAmount(scn.gameState(), scn.GetLSCard("card"), scn.DS), scn.epsilon);
        assertEquals(0, modifiers.getForceDrainAmount(scn.gameState(), scn.GetLSCard("card"), scn.LS), scn.epsilon);
    }
    @Test
    public void Yavin4MassassiThroneRoomAsStartingLocationLetsLightSideGoFirst() {
        var scn = new VirtualTableScenario(new HashMap<>(), new HashMap<>(), 40, 40,
        StartingSetup.LSStartingLocation("1_138"),
        StartingSetup.DefaultDSGroundLocation,
        StartingSetup.NoLSStartingInterrupts,
        StartingSetup.NoDSStartingInterrupts,
        StartingSetup.NoLSShields,
        StartingSetup.NoDSShields,
        VirtualTableScenario.Open
        );
        scn.StartGame();
        assertEquals(scn.LS, scn.GetCurrentPlayer());
        assertEquals(0, scn.GetDSTurnCount());
    }
}
