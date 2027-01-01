package com.gempukku.swccgo.cards.set1106.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1106_039_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("saber", "3_71");
                }},
                new HashMap<>() {{
                    put("propaganda", "1106_39");
                    put("propaganda2", "1106_39");
                    put("propaganda3", "1106_39");
                    put("warRoom", "1_287");
                }},
                40, 40,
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
    public void ImperialPropagandaStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("propaganda").getBlueprint();

        assertEquals("Imperial Propaganda", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_6, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    /** Luke (with his lightsaber: +1) drains at the given site; returns the Force lost with the given Effects on table. */
    private int forceLostToLukesDrain(VirtualTableScenario scn, PhysicalCardImpl site, PhysicalCardImpl... onTable) {
        startLukesDrain(scn, site, onTable);
        scn.PassAllResponses();
        while (scn.LSDecisionAvailable("Required responses")) {
            scn.LSDecided(0);
            scn.PassAllResponses();
        }
        int lost = scn.GetDSLostPileCount();
        while (scn.AwaitingDSForceLossPayment()) {
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return scn.GetDSLostPileCount() - lost;
    }

    private void startLukesDrain(VirtualTableScenario scn, PhysicalCardImpl site, PhysicalCardImpl... onTable) {
        var luke = scn.GetLSCard("luke");
        var saber = scn.GetLSCard("saber");

        scn.MoveCardsToDSSideOfTable(onTable);
        scn.MoveCardsToLocation(site, luke);
        scn.AttachCardsTo(luke, saber);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        scn.DSPass();
        scn.LSUseCardAction(saber);
    }


    @Test
    public void ImperialPropagandaLeavesForceDrainAloneWhenNotOnTable() {
        var scn = GetScenario();
        var warRoom = scn.GetDSCard("warRoom");

        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        int drain = Math.round(scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), warRoom, scn.LS));
        assertEquals(drain + 1, forceLostToLukesDrain(scn, warRoom)); //+1 for his lightsaber
    }

    @Test
    public void ImperialPropagandaReducesForceDrainAtANonBattlegroundByOne() {
        var scn = GetScenario();
        var propaganda = scn.GetDSCard("propaganda");
        var warRoom = scn.GetDSCard("warRoom");

        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        int drain = Math.round(scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), warRoom, scn.LS));
        assertEquals(drain, forceLostToLukesDrain(scn, warRoom, propaganda)); //+1 for his lightsaber, -1
    }

    @Test
    public void ImperialPropagandaIsCumulativeToAMinimumOfOne() {
        var scn = GetScenario();
        var propaganda = scn.GetDSCard("propaganda");
        var propaganda2 = scn.GetDSCard("propaganda2");
        var propaganda3 = scn.GetDSCard("propaganda3");
        var warRoom = scn.GetDSCard("warRoom");

        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        assertEquals(1, forceLostToLukesDrain(scn, warRoom, propaganda, propaganda2, propaganda3));
    }

    @Test
    public void ImperialPropagandaDoesNotReduceForceDrainAtABattleground() {
        var scn = GetScenario();
        var propaganda = scn.GetDSCard("propaganda");

        scn.StartGame();
        var battleground = scn.GetLSStartingLocation();
        int withoutIt = Math.round(scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), battleground, scn.LS));
        assertTrue(withoutIt >= 1);
        assertEquals(withoutIt + 1, forceLostToLukesDrain(scn, battleground, propaganda));
    }

    @Test
    public void ImperialPropagandaDeploysToReduceForceLossByTwoEvenAtABattleground() {
        var scn = GetScenario();
        var propaganda = scn.GetDSCard("propaganda");

        scn.StartGame();
        scn.MoveCardsToDSHand(propaganda);
        startLukesDrain(scn, scn.GetLSStartingLocation());
        scn.PassResponses("FORCE_DRAIN_ENHANCED_BY_WEAPON");
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        scn.PassResponses("FORCE_LOSS_INITIATED");
        int lost = scn.GetDSLostPileCount();
        scn.DSExpectDecision("About to lose 2 Force");
        scn.DSPlayCard(propaganda);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, propaganda);
        assertEquals(lost, scn.GetDSLostPileCount());
        assertFalse(scn.IsActiveForceDrain());
    }

    @Test
    public void ImperialPropagandaMayStayInHandWhileYouLoseForce() {
        var scn = GetScenario();
        var propaganda = scn.GetDSCard("propaganda");

        scn.StartGame();
        scn.MoveCardsToDSHand(propaganda);
        assertEquals(2, forceLostToLukesDrain(scn, scn.GetLSStartingLocation()));
        assertInHand(propaganda);
    }

    @Test
    public void ImperialPropagandaCannotDeployBeforeYouAreAboutToLoseForce() {
        var scn = GetScenario();
        var propaganda = scn.GetDSCard("propaganda");

        scn.StartGame();
        scn.MoveCardsToDSHand(propaganda);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(propaganda));
    }
}
