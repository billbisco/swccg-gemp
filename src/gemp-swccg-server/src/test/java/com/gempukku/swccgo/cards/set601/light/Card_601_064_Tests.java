package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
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

public class Card_601_064_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("affect", "601_64");
                    put("strength", "13_24");
                }},
                new HashMap<>() {{
                    put("maul", "11_54");
                    put("saber", "11_99");
                    put("vader", "1_168");
                    put("plains", "12_170");
                }},
                20,
                20,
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
    public void AffectMindStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("affect").getBlueprint();

        assertEquals("Affect Mind", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
            add(Icon.LEGACY_BLOCK_D);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private int LostToForceDrainOfThree(boolean secondDarkJediOnNaboo) {
        var scn = GetScenario();
        var plains = scn.GetDSCard("plains");
        scn.StartGame();
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("affect"));
        scn.MoveCardsToLocation(plains, scn.GetDSCard("maul"));
        scn.AttachCardsTo(scn.GetDSCard("maul"), scn.GetDSCard("saber"));
        scn.MoveCardsToLocation(secondDarkJediOnNaboo ? plains : scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.DSForceDrainAt(plains);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        scn.DSUseCardAction(scn.GetDSCard("saber"));
        scn.PassAllResponses();
        while (scn.LSDecisionAvailable("Force to lose")) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return scn.GetLSLostPileCount() - lost;
    }

    @Test
    public void AffectMindLimitsForceLossToTwoWhileOpponentHasTwoDarkJediOnNaboo() {
        //test1: one Dark Jedi on Naboo; test2: two
        assertEquals(3, LostToForceDrainOfThree(false)); //test1
        assertEquals(2, LostToForceDrainOfThree(true)); //test2
    }

    @Test
    public void AffectMindLimitsOpponentToOneCombatCardPerTurnUnlessInnerStrengthOnTable() {
        var scn = GetScenario();
        var affect = scn.GetLSCard("affect");
        var strength = scn.GetLSCard("strength");

        //test1: opponent only; test2: Inner Strength on table
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(affect);
        var modifiers = scn.game().getModifiersQuerying();
        assertTrue(modifiers.hasFlagActive(scn.gameState(), ModifierFlag.MAY_ONLY_USE_ONE_COMBAT_CARD_PER_TURN, VirtualTableScenario.DS)); //test1
        assertFalse(modifiers.hasFlagActive(scn.gameState(), ModifierFlag.MAY_ONLY_USE_ONE_COMBAT_CARD_PER_TURN, VirtualTableScenario.LS)); //test1
        scn.MoveCardsToLSSideOfTable(strength);
        assertFalse(modifiers.hasFlagActive(scn.gameState(), ModifierFlag.MAY_ONLY_USE_ONE_COMBAT_CARD_PER_TURN, VirtualTableScenario.DS)); //test2
    }

    private VirtualTableScenario GetObjectiveScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("affect", "601_64");
                    put("rebel", "1_28");
                    put("droid", "1_6");
                    put("spy", "1_17");
                }},
                new HashMap<>() {{
                    put("maul", "11_54");
                    put("generator", "13_76");
                    put("core", "13_77");
                    put("hatred", "13_65");
                }},
                20, 20, new StartingSetup.StartingLocation("5_79"), new StartingSetup.StartingLocation("13_73"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    private boolean ObjectiveMayTarget(String targetName, boolean shieldOnTable) {
        var scn = GetObjectiveScenario();
        var site = scn.GetDSCard("generator");
        var objective = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.DSChoose("Left");
        if (shieldOnTable) {
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("affect"));
        }
        scn.MoveCardsToLocation(site, scn.GetDSCard("maul"), scn.GetLSCard(targetName));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSExpectDecision("ontrol");
        return scn.DSCardActionAvailable(objective);
    }

    @Test
    public void AffectMindLetThemMakeTheFirstMoveMayTargetOnlyDroidsAndSpies() {
        //test1: without the shield; test2: with it
        assertTrue(ObjectiveMayTarget("rebel", false)); //test1
        assertFalse(ObjectiveMayTarget("rebel", true)); //test2
        assertTrue(ObjectiveMayTarget("droid", true)); //test2
        assertTrue(ObjectiveMayTarget("spy", true)); //test2
    }
}
