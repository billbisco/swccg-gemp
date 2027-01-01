package com.gempukku.swccgo.cards.set1106.light;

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

public class Card_1106_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("atrocity", "1106_11");
                    put("atrocity2", "1106_11");
                    put("atrocity3", "1106_11");
                    put("warRoom", "1_139");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("saber", "1_324");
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
    public void ImperialAtrocityStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("atrocity").getBlueprint();

        assertEquals("Imperial Atrocity", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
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

    /** Vader (with his lightsaber: +1) drains at the given site; returns the Force lost with the given Effects on table. */
    private int forceLostToVadersDrain(VirtualTableScenario scn, PhysicalCardImpl site, PhysicalCardImpl... onTable) {
        startVadersDrain(scn, site, onTable);
        scn.PassAllResponses();
        while (scn.DSDecisionAvailable("Required responses")) {
            scn.DSDecided(0);
            scn.PassAllResponses();
        }
        int lost = scn.GetLSLostPileCount();
        while (scn.AwaitingLSForceLossPayment()) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return scn.GetLSLostPileCount() - lost;
    }

    private void startVadersDrain(VirtualTableScenario scn, PhysicalCardImpl site, PhysicalCardImpl... onTable) {
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");

        scn.MoveCardsToLSSideOfTable(onTable);
        scn.MoveCardsToLocation(site, vader);
        scn.AttachCardsTo(vader, saber);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        scn.LSPass();
        scn.DSUseCardAction(saber);
    }


    @Test
    public void ImperialAtrocityLeavesForceDrainAloneWhenNotOnTable() {
        var scn = GetScenario();
        var warRoom = scn.GetLSCard("warRoom");

        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        int drain = Math.round(scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), warRoom, scn.DS));
        assertEquals(drain + 1, forceLostToVadersDrain(scn, warRoom)); //+1 for his lightsaber
    }

    @Test
    public void ImperialAtrocityReducesForceDrainAtANonBattlegroundByOne() {
        var scn = GetScenario();
        var atrocity = scn.GetLSCard("atrocity");
        var warRoom = scn.GetLSCard("warRoom");

        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        int drain = Math.round(scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), warRoom, scn.DS));
        assertEquals(drain, forceLostToVadersDrain(scn, warRoom, atrocity)); //+1 for his lightsaber, -1
    }

    @Test
    public void ImperialAtrocityIsCumulativeToAMinimumOfOne() {
        var scn = GetScenario();
        var atrocity = scn.GetLSCard("atrocity");
        var atrocity2 = scn.GetLSCard("atrocity2");
        var atrocity3 = scn.GetLSCard("atrocity3");
        var warRoom = scn.GetLSCard("warRoom");

        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        assertEquals(1, forceLostToVadersDrain(scn, warRoom, atrocity, atrocity2, atrocity3));
    }

    @Test
    public void ImperialAtrocityDoesNotReduceForceDrainAtABattleground() {
        var scn = GetScenario();
        var atrocity = scn.GetLSCard("atrocity");

        scn.StartGame();
        var battleground = scn.GetDSStartingLocation();
        int withoutIt = Math.round(scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), battleground, scn.DS));
        assertTrue(withoutIt >= 1);
        assertEquals(withoutIt + 1, forceLostToVadersDrain(scn, battleground, atrocity));
    }

    @Test
    public void ImperialAtrocityDeploysToReduceForceLossByTwoEvenAtABattleground() {
        var scn = GetScenario();
        var atrocity = scn.GetLSCard("atrocity");

        scn.StartGame();
        scn.MoveCardsToLSHand(atrocity);
        startVadersDrain(scn, scn.GetDSStartingLocation());
        scn.PassResponses("FORCE_DRAIN_ENHANCED_BY_WEAPON");
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        scn.PassResponses("FORCE_LOSS_INITIATED");
        int lost = scn.GetLSLostPileCount();
        scn.LSExpectDecision("About to lose 2 Force");
        scn.LSPlayCard(atrocity);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, atrocity);
        assertEquals(lost, scn.GetLSLostPileCount());
        assertFalse(scn.IsActiveForceDrain());
    }

    @Test
    public void ImperialAtrocityMayStayInHandWhileYouLoseForce() {
        var scn = GetScenario();
        var atrocity = scn.GetLSCard("atrocity");

        scn.StartGame();
        scn.MoveCardsToLSHand(atrocity);
        assertEquals(2, forceLostToVadersDrain(scn, scn.GetDSStartingLocation()));
        assertInHand(atrocity);
    }

    @Test
    public void ImperialAtrocityCannotDeployBeforeYouAreAboutToLoseForce() {
        var scn = GetScenario();
        var atrocity = scn.GetLSCard("atrocity");

        scn.StartGame();
        scn.MoveCardsToLSHand(atrocity);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(atrocity));
    }
}
