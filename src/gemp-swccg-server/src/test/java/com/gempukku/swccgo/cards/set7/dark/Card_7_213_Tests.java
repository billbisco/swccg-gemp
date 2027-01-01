package com.gempukku.swccgo.cards.set7.dark;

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

public class Card_7_213_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("canyon", "7_132");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("rockWart", "7_213");
                    put("bluffs", "2_150");
                    put("warRoom", "1_287");
                    put("mosEisley", "1_295");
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
    public void RockWartStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("rockWart").getBlueprint();

        assertEquals("Rock Wart", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.F, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getForfeit(), scn.epsilon);
        assertEquals(2, card.getFerocity(), scn.epsilon);
        assertEquals(0, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.CREATURE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.CREATURE);
            add(Icon.SELECTIVE_CREATURE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void RockWartDeploysOnlyToPlanetSites() {
        var scn = GetScenario();
        var rockWart = scn.GetDSCard("rockWart");
        var warRoom = scn.GetDSCard("warRoom");
        var mosEisley = scn.GetDSCard("mosEisley");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        scn.MoveLocationToTable(mosEisley);
        scn.MoveCardsToDSHand(rockWart);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(rockWart);
        assertTrue(scn.DSHasCardChoicesAvailable(dsSite, mosEisley));
        assertTrue(scn.DSHasCardChoiceNotAvailable(warRoom));
    }

    @Test
    public void RockWartHasLandspeedTwoAndIsFerocityPlusTwoAtBluffsOrACanyon() {
        var scn = GetScenario();
        var canyon = scn.GetLSCard("canyon");
        var rockWart = scn.GetDSCard("rockWart");
        var bluffs = scn.GetDSCard("bluffs");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(bluffs);
        scn.MoveLocationToTable(canyon);
        scn.MoveCardsToLocation(dsSite, rockWart);
        assertEquals(2, scn.GetLandspeed(rockWart));
        assertEquals(2, scn.game().getModifiersQuerying().getFerocity(scn.gameState(), rockWart, null), scn.epsilon);
        scn.MoveCardsToLocation(bluffs, rockWart);
        assertEquals(4, scn.game().getModifiersQuerying().getFerocity(scn.gameState(), rockWart, null), scn.epsilon);
        scn.MoveCardsToLocation(canyon, rockWart);
        assertEquals(4, scn.game().getModifiersQuerying().getFerocity(scn.gameState(), rockWart, null), scn.epsilon);
    }
}
