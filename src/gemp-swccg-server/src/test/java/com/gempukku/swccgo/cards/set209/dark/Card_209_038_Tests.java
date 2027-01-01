package com.gempukku.swccgo.cards.set209.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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
import static org.junit.Assert.assertTrue;

public class Card_209_038_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("card", "209_38");
                    put("executor", "4_167");
                    put("fear", "1_216");
                    put("star", "1_301");
                    put("tatooine", "1_289");
                    put("vader", "1_168");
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
    public void LieutenantVenkaVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Lieutenant Venka", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_9);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void LieutenantVenkaVAddsOneToArmorOfCapitalStarshipHeIsAboard() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("executor"), scn.GetDSCard("star"));
        int armor = (int) scn.game().getModifiersQuerying().getArmor(scn.gameState(), scn.GetDSCard("star"));
        scn.BoardAsPassenger(scn.GetDSCard("star"), scn.GetDSCard("card"));
        assertEquals(armor + 1, scn.game().getModifiersQuerying().getArmor(scn.gameState(), scn.GetDSCard("star")), scn.epsilon);
    }

    @Test
    public void LieutenantVenkaVCostsOneLessAboardExecutor() {
        for (int force : new int[]{0, 1}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
            scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("executor"), scn.GetDSCard("star"));
            scn.MoveCardsToDSHand(scn.GetDSCard("card"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.DrainDSForcePileTo(force);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(force == 1, scn.DSDeployAvailable(scn.GetDSCard("card")));
        }
    }

    @Test
    public void LieutenantVenkaVMakesOpponentLoseTwoForceWhenImperialWinsBattleAtRelatedSiteWithFearHere() {
        for (boolean fear : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
            scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("star"));
            scn.BoardAsPilot(scn.GetDSCard("star"), scn.GetDSCard("card"));
            if (fear)
                scn.AttachCardsTo(scn.GetDSCard("star"), scn.GetDSCard("fear"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("rebel"));
            scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
            scn.SkipToDamageSegment(false);
            scn.PassAllResponses();
            assertEquals(!fear, scn.AwaitingLSBattleDamagePayment());
        }
    }
}
