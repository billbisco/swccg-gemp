package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Bothawui */
public class Card_7_110_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("spy", "7_5"); // Bothan Spy
                    put("spy2", "7_5"); // Bothan Spy
                    put("xwing", "1_146"); // X-wing
                    put("luke", "1_19"); // Luke Skywalker
                    put("city", "7_125"); // Spaceport City
                    put("undercover", "2_40"); // Undercover
                    put("boushh", "110_1"); // Boushh
                    put("card", "7_110"); // Bothawui
                }},
                new HashMap<>() {{
                    put("smooch", "6_155"); // Hutt Smooch
                    put("tie", "1_304"); // TIE Fighter
                    put("pilot", "1_180"); // Imperial Pilot
                }},
                20, 20,
                StartingSetup.LSStartingLocation("6_087"), StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BothawuiStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Bothawui", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    @Test
    public void BothawuiDarkForceDrainIsReducedByEachSpyOpponentHasOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        var system = scn.GetLSCard("card");
        scn.MoveLocationToTable(system);
        var querying = scn.game().getModifiersQuerying();
        assertEquals(2, querying.getForceDrainAmount(scn.gameState(), system, scn.DS), VirtualTableScenario.epsilon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("spy"));
        assertEquals(1, querying.getForceDrainAmount(scn.gameState(), system, scn.DS), VirtualTableScenario.epsilon);
        // An Undercover spy counts
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("spy2"));
        scn.MakeCardGoUndercover(scn.GetLSCard("spy2"));
        assertEquals(0, querying.getForceDrainAmount(scn.gameState(), system, scn.DS), VirtualTableScenario.epsilon);
        assertEquals(1, querying.getForceDrainAmount(scn.gameState(), system, scn.LS), VirtualTableScenario.epsilon);
    }

    @Test
    public void BothawuiUndercoverCharactersAreImmuneToHuttSmoochIfYouControl() {
        for (boolean control : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            var system = scn.GetLSCard("card");
            var spy = scn.GetLSCard("spy");
            scn.MoveLocationToTable(system);
            if (control) {
                scn.MoveCardsToLocation(system, scn.GetLSCard("xwing"));
                scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("luke"));
            }
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), spy);
            scn.AttachCardsTo(spy, scn.GetLSCard("undercover"));
            scn.MakeCardGoUndercover(spy);
            scn.MoveCardsToDSHand(scn.GetDSCard("smooch"));
            scn.SkipToDSTurn(Phase.CONTROL);
            assertEquals(!control, scn.DSCardPlayAvailable(scn.GetDSCard("smooch")));
        }
    }
}
