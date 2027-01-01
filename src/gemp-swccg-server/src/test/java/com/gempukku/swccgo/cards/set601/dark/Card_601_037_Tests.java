package com.gempukku.swccgo.cards.set601.dark;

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

public class Card_601_037_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quigon", "11_10");
                    put("saber", "11_49");
                    put("obiwan", "1_21");
                    put("plains", "12_79");
                }},
                new HashMap<>() {{
                    put("shield", "601_37");
                    put("hatred", "13_65");
                    put("trooper", "1_194");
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
    public void IFindYourLackOfFaithDisturbingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("shield").getBlueprint();

        assertEquals("I Find Your Lack Of Faith Disturbing", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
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

    private int LostToForceDrainOfThree(boolean secondJediOnNaboo) {
        var scn = GetScenario();
        var plains = scn.GetLSCard("plains");
        scn.StartGame();
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        scn.MoveCardsToLocation(plains, scn.GetLSCard("quigon"));
        scn.AttachCardsTo(scn.GetLSCard("quigon"), scn.GetLSCard("saber"));
        scn.MoveCardsToLocation(secondJediOnNaboo ? plains : scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(plains);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        scn.LSUseCardAction(scn.GetLSCard("saber"));
        scn.PassAllResponses();
        while (scn.DSDecisionAvailable("Force to lose")) {
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return scn.GetDSLostPileCount() - lost;
    }

    @Test
    public void IFindYourLackOfFaithDisturbingLimitsForceLossToTwoWhileOpponentHasTwoJediOnNaboo() {
        //test1: one Jedi on Naboo; test2: two
        assertEquals(3, LostToForceDrainOfThree(false)); //test1
        assertEquals(2, LostToForceDrainOfThree(true)); //test2
    }

    @Test
    public void IFindYourLackOfFaithDisturbingLimitsOpponentToOneCombatCardPerTurnUnlessDeepHatredOnTable() {
        var scn = GetScenario();
        var shield = scn.GetDSCard("shield");
        var hatred = scn.GetDSCard("hatred");

        //test1: opponent only; test2: Deep Hatred on table
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(shield);
        var modifiers = scn.game().getModifiersQuerying();
        assertTrue(modifiers.hasFlagActive(scn.gameState(), ModifierFlag.MAY_ONLY_USE_ONE_COMBAT_CARD_PER_TURN, VirtualTableScenario.LS)); //test1
        assertFalse(modifiers.hasFlagActive(scn.gameState(), ModifierFlag.MAY_ONLY_USE_ONE_COMBAT_CARD_PER_TURN, VirtualTableScenario.DS)); //test1
        scn.MoveCardsToDSSideOfTable(hatred);
        assertFalse(modifiers.hasFlagActive(scn.gameState(), ModifierFlag.MAY_ONLY_USE_ONE_COMBAT_CARD_PER_TURN, VirtualTableScenario.LS)); //test2
    }

    private VirtualTableScenario GetObjectiveScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quigon", "11_10");
                    put("generator", "13_31");
                    put("core", "13_32");
                    put("strength", "13_24");
                }},
                new HashMap<>() {{
                    put("shield", "601_37");
                    put("trooper", "1_194");
                    put("droid", "4_91");
                    put("spy", "6_110");
                }},
                20, 20, new StartingSetup.StartingLocation("13_46"), new StartingSetup.StartingLocation("12_176"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    private boolean ObjectiveMayTarget(String targetName, boolean shieldOnTable) {
        var scn = GetObjectiveScenario();
        var site = scn.GetLSCard("generator");
        var objective = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.LSChoose("Left");
        if (shieldOnTable) {
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        }
        scn.MoveCardsToLocation(site, scn.GetLSCard("quigon"), scn.GetDSCard(targetName));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSExpectDecision("ontrol");
        return scn.LSCardActionAvailable(objective);
    }

    @Test
    public void IFindYourLackOfFaithDisturbingWellHandleThisMayTargetOnlyDroidsAndSpies() {
        //test1: without the shield; test2: with it
        assertTrue(ObjectiveMayTarget("trooper", false)); //test1
        assertFalse(ObjectiveMayTarget("trooper", true)); //test2
        assertTrue(ObjectiveMayTarget("droid", true)); //test2
        assertTrue(ObjectiveMayTarget("spy", true)); //test2
    }
}
