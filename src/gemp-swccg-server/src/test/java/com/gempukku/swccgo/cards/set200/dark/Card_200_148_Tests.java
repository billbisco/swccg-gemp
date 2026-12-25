package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** You Cannot Hide Forever */
public class Card_200_148_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("card", "200_148");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void YouCannotHideForeverDeathStarIIStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("You Cannot Hide Forever", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
            add(Icon.VIRTUAL_DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void YouCannotHideForeverDeathStarIIOpponentMayUseOnlyOneCombatCardPerTurn() {
        var scn = GetScenario();
        scn.StartGame();
        assertFalse(scn.game().getModifiersQuerying().hasFlagActive(scn.gameState(), ModifierFlag.MAY_ONLY_USE_ONE_COMBAT_CARD_PER_TURN, VirtualTableScenario.LS));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        assertTrue(scn.game().getModifiersQuerying().hasFlagActive(scn.gameState(), ModifierFlag.MAY_ONLY_USE_ONE_COMBAT_CARD_PER_TURN, VirtualTableScenario.LS));
        assertFalse(scn.game().getModifiersQuerying().hasFlagActive(scn.gameState(), ModifierFlag.MAY_ONLY_USE_ONE_COMBAT_CARD_PER_TURN, VirtualTableScenario.DS));
    }
}
