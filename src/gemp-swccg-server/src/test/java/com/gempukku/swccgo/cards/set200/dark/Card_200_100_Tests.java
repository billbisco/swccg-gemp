package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_200_100_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("aggression", "4_16");
                    put("jedi", "12_13");
                }},
                new HashMap<>() {{
                    put("hide", "200_100");
                    put("droid", "1_163");
                    put("stormtrooper", "1_194");
                    put("hatred", "13_65");
                }},
                20, 20,
                HandleThis(),
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void YouCannotHideForeverStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("hide").getBlueprint();

        assertEquals("You Cannot Hide Forever", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
            add(Icon.VIRTUAL_DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private static StartingSetup HandleThis() {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>() {{
                    put("objective", "13_46"); // We'll Handle This
                    put("core", "13_32"); // Naboo: Theed Palace Generator Core
                    put("generator", "13_31"); // Naboo: Theed Palace Generator
                    put("strength", "13_24"); // Inner Strength
                }};
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
                scn.LSChoose("Left");
            }
        };
    }

    /** Anger, Fear, Aggression comes up in Dark Side's Reserve Deck and Dark Side does not battle; whether that costs Force. */
    private boolean LosesForceToInsertCard(boolean shieldOnTable) {
        var scn = GetScenario();
        var hide = scn.GetDSCard("hide");
        var aggression = scn.GetLSCard("aggression");
        scn.StartGame();
        if (shieldOnTable) scn.MoveCardsToDSSideOfTable(hide);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(aggression);
        aggression.setInserted(true);
        scn.SkipToPhase(Phase.BATTLE);
        assertInZone(Zone.TOP_OF_LOST_PILE, aggression);
        scn.PassBattleActions();
        scn.PassAllResponses();
        return scn.AwaitingDSForceLossPayment();
    }

    @Test
    public void YouCannotHideForeverCancelsInsertCardJustRevealed() {
        assertTrue(LosesForceToInsertCard(false));
        assertFalse(LosesForceToInsertCard(true));
    }

    /** Whether We'll Handle This may target the Dark Side character present with Mace Windu. */
    private boolean MayBeHandled(String name, boolean shieldOnTable) {
        var scn = GetScenario();
        var hide = scn.GetDSCard("hide");
        var objective = scn.GetLSCard("objective");
        var core = scn.GetLSCard("core");
        var jedi = scn.GetLSCard("jedi");
        scn.StartGame();
        if (shieldOnTable) scn.MoveCardsToDSSideOfTable(hide);
        scn.MoveCardsToLocation(core, jedi, scn.GetDSCard(name));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn.LSCardActionAvailable(objective, "Target character");
    }

    @Test
    public void YouCannotHideForeverWellHandleThisMayTargetOnly5D6RA7AndUndercoverSpies() {
        assertTrue(MayBeHandled("stormtrooper", false));
        assertFalse(MayBeHandled("stormtrooper", true));
        assertTrue(MayBeHandled("droid", true));
    }

    @Test
    public void YouCannotHideForeverLimitsOpponentToOneCombatCardPerTurnUnlessDeepHatredOnTable() {
        var scn = GetScenario();
        var hide = scn.GetDSCard("hide");
        var hatred = scn.GetDSCard("hatred");
        scn.StartGame();
        var query = scn.game().getModifiersQuerying();
        scn.MoveCardsToDSSideOfTable(hide);
        assertTrue(query.hasFlagActive(scn.gameState(), ModifierFlag.MAY_ONLY_USE_ONE_COMBAT_CARD_PER_TURN, VirtualTableScenario.LS));
        assertFalse(query.hasFlagActive(scn.gameState(), ModifierFlag.MAY_ONLY_USE_ONE_COMBAT_CARD_PER_TURN, VirtualTableScenario.DS));
        scn.MoveCardsToDSSideOfTable(hatred);
        assertFalse(query.hasFlagActive(scn.gameState(), ModifierFlag.MAY_ONLY_USE_ONE_COMBAT_CARD_PER_TURN, VirtualTableScenario.LS));
    }
}
