package com.gempukku.swccgo.cards.set225.dark;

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

/** Supremacy: Bridge */
public class Card_225_028_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("fighter", "204_34"); // Stolen First Order TIE Fighter
                    put("poe", "204_8"); // Poe Dameron
                    put("kessel", "7_116"); // Coruscant
                }},
                new HashMap<>() {{
                    put("card", "225_28"); // Supremacy: Bridge
                    put("supremacy", "225_27"); // Supremacy
                    put("kuat", "1_288"); // Kessel
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SupremacyBridgeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Supremacy: Bridge", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERIOR_SITE);
            add(Icon.STARSHIP_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_25);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    /** The Supremacy is at Kessel with its Bridge on table. */
    private VirtualTableScenario GetBridge() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("kuat"));
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetDSCard("kuat"), scn.GetDSCard("supremacy"));
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        return scn;
    }

    @Test
    public void SupremacyBridgeAddsThreeToPowerOfSupremacyWhileControlling() {
        var scn = GetBridge();
        int power = scn.GetPower(scn.GetDSCard("supremacy"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("vader"));
        assertEquals(power + 3, scn.GetPower(scn.GetDSCard("supremacy")));
    }

    @Test
    public void SupremacyBridgeReducesLightSideForceDrainUnlessPilotedResistanceStarshipAtSystem() {
        var scn = GetBridge();
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("luke"));
        float drain = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("card"), scn.LS);
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("fighter"));
        scn.BoardAsPilot(scn.GetLSCard("fighter"), scn.GetLSCard("poe"));
        assertEquals(drain + 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("card"), scn.LS), VirtualTableScenario.epsilon);
    }
}
