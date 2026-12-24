package com.gempukku.swccgo.cards.set106.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_106_018_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("canyon", "106_18");
                    put("stick", "1_315");
                    put("vader", "1_168");
                    put("tusken", "1_196");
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
    public void TuskenCanyonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("canyon").getBlueprint();

        assertEquals("Tatooine: Tusken Canyon", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.OTSD, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("canyon")));
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("canyon")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CANYON);
        }});
    }

    private float DarkDrain(VirtualTableScenario scn) {
        var canyon = scn.GetDSCard("canyon");
        return scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), canyon, scn.DS);
    }

    @Test
    public void TuskenCanyonDarkSideForceDrainIsOneMoreOrTwoWithGaderffiiStickPresent() {
        var scn = GetScenario();
        //test1: controlling: +1
        //test2: +2 with a Gaderffii Stick there
        var canyon = scn.GetDSCard("canyon");
        var stick = scn.GetDSCard("stick");
        var vader = scn.GetDSCard("vader");
        var tusken = scn.GetDSCard("tusken");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(canyon);
        scn.MoveCardsToLocation(canyon, vader);
        assertEquals(1 + 1, DarkDrain(scn), scn.epsilon); //test1
        scn.MoveCardsToLocation(dsLocation, vader);
        scn.MoveCardsToLocation(canyon, tusken);
        assertEquals(1 + 1, DarkDrain(scn), scn.epsilon);
        scn.AttachCardsTo(tusken, stick);
        assertEquals(1 + 2, DarkDrain(scn), scn.epsilon); //test2
        scn.MoveCardsToLocation(dsLocation, tusken);
        scn.MoveCardsToLocation(canyon, vader);
        assertEquals(1 + 1, DarkDrain(scn), scn.epsilon);
    }

    @Test
    public void TuskenCanyonDoesNotAddToLightSideForceDrain() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var canyon = scn.GetDSCard("canyon");

        scn.StartGame();
        scn.MoveLocationToTable(canyon);
        scn.MoveCardsToLocation(canyon, luke);
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), canyon, scn.LS), scn.epsilon);
    }
}
