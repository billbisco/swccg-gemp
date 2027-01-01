package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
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

/** Blockade Flagship: Hallway (printed) */
public class Card_13_057o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "13_57o"); // ?
                    put("flagship", "14_114"); // Blockade Flagship
                    put("naboo", "12_169"); // Naboo
                    put("storm", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BlockadeFlagshipHallwayPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Blockade Flagship: Hallway", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
            add(Icon.INTERIOR_SITE);
            add(Icon.STARSHIP_SITE);
            add(Icon.MOBILE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    /** The Blockade Flagship is at Naboo with its Hallway on table. */
    private VirtualTableScenario GetHallway() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("naboo"));
        scn.MoveCardsToLocation(scn.GetDSCard("naboo"), scn.GetDSCard("flagship"));
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        return scn;
    }

    @Test
    public void BlockadeFlagshipHallwayPrintedMakesLightSideJediDeployPlusTwoHere() {
        var scn = GetHallway();
        scn.MoveCardsToLSHand(scn.GetLSCard("obiwan"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        int cost = scn.GetDeployCost(scn.GetLSCard("obiwan"));
        scn.LSDeployCardAndPassResponses(scn.GetLSCard("obiwan"), scn.GetDSCard("card"));
        assertEquals(force - cost - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void BlockadeFlagshipHallwayPrintedAddsOneToDarkSideForceGenerationWhileOccupying() {
        var scn = GetHallway();
        float generation = scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetDSCard("card"), scn.DS);
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("storm"));
        assertEquals(generation + 1, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetDSCard("card"), scn.DS), scn.epsilon);
    }
}
