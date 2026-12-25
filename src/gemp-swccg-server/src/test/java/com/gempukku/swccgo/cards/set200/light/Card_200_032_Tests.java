package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Your Insight Serves You Well (V) */
public class Card_200_032_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "200_32"); // Your Insight Serves You Well
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("crew", "1_266"); // Scanning Crew
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void YourInsightServesYouWellVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Your Insight Serves You Well", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.VIRTUAL_DEFENSIVE_SHIELD);
            add(Icon.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void YourInsightServesYouWellVCancelsScanningCrew() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("crew"));
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(1);
        scn.DSPlayCard(scn.GetDSCard("crew"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("crew"));
    }

    @Test
    public void YourInsightServesYouWellVLetsOpponentUseOnlyOneCombatCardPerTurn() {
        var scn = GetScenario();
        scn.StartGame();
        assertFalse(scn.game().getModifiersQuerying().hasFlagActive(scn.gameState(), ModifierFlag.MAY_ONLY_USE_ONE_COMBAT_CARD_PER_TURN, scn.DS));
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        assertTrue(scn.game().getModifiersQuerying().hasFlagActive(scn.gameState(), ModifierFlag.MAY_ONLY_USE_ONE_COMBAT_CARD_PER_TURN, scn.DS));
        assertFalse(scn.game().getModifiersQuerying().hasFlagActive(scn.gameState(), ModifierFlag.MAY_ONLY_USE_ONE_COMBAT_CARD_PER_TURN, scn.LS));
    }
}
