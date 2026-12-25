package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Ysanne Isard */
public class Card_200_092_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("spy", "3_11");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("card", "200_92");
                    put("garindan", "1_177");
                    put("guard", "1_194");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void YsanneIsardStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Ysanne Isard", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
            add(Icon.A_NEW_HOPE);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.LEADER);
            add(Keyword.SPY);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.YSANNE_ISARD);
        }});
    }

    /** Light Side battles Ysanne Isard, who is with this other card. Her power in the battle. */
    private int GetPowerWith(String player, String other) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard(other), scn.GetLSCard("luke"));
        if (player.equals(VirtualTableScenario.LS))
            scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        else
            scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn.GetPower(scn.GetDSCard("card"));
    }

    @Test
    public void YsanneIsardIsPowerPlusThreeOnlyWhileDefendingBattleWithSpy() {
        assertEquals(2 + 3, GetPowerWith(VirtualTableScenario.LS, "garindan"));
        assertEquals(2, GetPowerWith(VirtualTableScenario.LS, "guard"));
        assertEquals(2, GetPowerWith(VirtualTableScenario.DS, "garindan"));
    }

    /** The attrition against Light Side in a battle at another site with destiny 3 while Ysanne Isard is with a captive or not. */
    private int GetAttrition(boolean withCaptive, boolean frozen) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("guard"));
        if (withCaptive) {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"));
            scn.CaptureCardWith(scn.GetDSCard("guard"), scn.GetLSCard("leia"));
            if (frozen)
                scn.FreezeCard(scn.GetLSCard("leia"));
        }
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        scn.PrepareDSDestiny(3);
        scn.SkipToDamageSegment(true);
        return scn.GetUnpaidLSAttrition();
    }

    @Test
    public void YsanneIsardAddsTwoToAttritionEverywhereWhileWithNonFrozenCaptive() {
        //Vader adds 1 to his battle destiny draws
        assertEquals(3 + 1, GetAttrition(false, false));
        assertEquals(3 + 1 + 2, GetAttrition(true, false));
        assertEquals(3 + 1, GetAttrition(true, true));
    }

    @Test
    public void YsanneIsardUsesOneForceToBreakCoverOfUndercoverSpyHereInYourMovePhaseAndIsImmune() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("spy"));
        scn.MakeCardGoUndercover(scn.GetLSCard("spy"));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.game().getGameState(), scn.GetDSCard("card")), scn.epsilon);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"));
        if (scn.DSDecisionAvailable("Target"))
            scn.DSChooseCard(scn.GetLSCard("spy"));
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("spy").isUndercover());
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }
}
