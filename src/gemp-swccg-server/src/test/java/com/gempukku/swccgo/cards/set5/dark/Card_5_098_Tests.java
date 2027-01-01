package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_098_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("rebel", "1_28");
                    put("rebel2", "1_28");
                    put("rebel3", "1_28");
                }},
                new HashMap<>() {{
                    put("dainsom", "5_98");
                    put("bay", "1_285");
                    put("corridor", "1_284");
                    put("warRoom", "1_287");
                    put("executorBay", "7_282");
                    put("comm", "4_159");
                    put("control", "4_160");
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
    public void ImperialTrooperGuardDainsomStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("dainsom").getBlueprint();

        assertEquals("Imperial Trooper Guard Dainsom", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.IMPERIAL_TROOPER_GUARD);
        }});
    }

    @Test
    public void ImperialTrooperGuardDainsomDeploysOnlyAboardExecutorOrToDeathStarSites() {
        var scn = GetScenario();
        var dainsom = scn.GetDSCard("dainsom");
        var warRoom = scn.GetDSCard("warRoom");
        var comm = scn.GetDSCard("comm");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        scn.MoveLocationToTable(comm);
        scn.MoveCardsToDSHand(dainsom);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(dainsom);
        assertTrue(scn.DSHasCardChoicesAvailable(warRoom, comm));
        assertTrue(scn.DSHasCardChoiceNotAvailable(dsSite));
        scn.DSChooseCard(warRoom);
        scn.PassAllResponses();
        assertAtLocation(warRoom, dainsom);
    }

    @Test
    public void ImperialTrooperGuardDainsomMayNotMove() {
        var scn = GetScenario();
        var dainsom = scn.GetDSCard("dainsom");
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("warRoom");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(warRoom);
        scn.MoveCardsToLocation(warRoom, dainsom);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSMoveAvailable(dainsom));
    }

    @Test
    public void ImperialTrooperGuardDainsomMayCancelForceDrainsAtAdjacentDeathStarSite() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var dainsom = scn.GetDSCard("dainsom");
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("warRoom");

        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(warRoom, dainsom);
        scn.MoveCardsToLocation(corridor, trooper);
        assertTrue(scn.IsAdjacentTo(warRoom, corridor));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(corridor);
        scn.DSUseCardAction(dainsom, "Cancel Force drain");
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertEquals(0, scn.GetDSLostPileCount());
    }

    @Test
    public void ImperialTrooperGuardDainsomMayNotCancelForceDrainAtANonAdjacentSite() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var dainsom = scn.GetDSCard("dainsom");
        var warRoom = scn.GetDSCard("warRoom");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        scn.MoveCardsToLocation(warRoom, dainsom);
        scn.MoveCardsToLocation(dsSite, trooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(dsSite);
        assertFalse(scn.DSCardActionAvailable(dainsom));
    }
}
