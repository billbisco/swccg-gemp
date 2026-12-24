package com.gempukku.swccgo.cards.set1116.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1116_038_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(Map.ofEntries(
                        Map.entry("shield", "1116_38"),
                        Map.entry("luke", "1_19"),
                        Map.entry("rebel1", "1_28"),
                        Map.entry("rebel2", "1_28"),
                        Map.entry("war", "1_139"),
                        Map.entry("cantina", "1_128"))),
                new HashMap<>(Map.ofEntries(
                        Map.entry("drainer", "1_168"),
                        Map.entry("saber", "1_324"),
                        Map.entry("other", "1_194"),
                        Map.entry("filler2", "1_194"),
                        Map.entry("insert", "4_114"),
                        Map.entry("high1", "6_100"),
                        Map.entry("high2", "6_100"),
                        Map.entry("dark", "1_287"))),
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void UltimatumIsADefensiveShieldWithThePrintedStats() {
        var scn = GetScenario();
        var card = scn.GetLSCard("shield").getBlueprint();
        assertEquals("Ultimatum", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("'Jabba! This is your last chance. Free us or die.'", card.getLore());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.DEFENSIVE_SHIELD)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.DEFENSIVE_SHIELD, Icon.JABBAS_PALACE)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Started() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("war"));
        scn.MoveLocationToTable(scn.GetDSCard("dark"));
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        return scn;
    }

    /**
     * Opponent Force drains for 3 at a site that is not a battleground and returns the Force you lose.
     * @param youOccupy the number of battlegrounds you occupy
     * @param opponentOccupies true if opponent also occupies a battleground
     */
    private int ForceLostToADrainOfThree(int youOccupy, boolean opponentOccupies) {
        var scn = Started();
        var site = scn.GetLSCard("war");
        var battlegrounds = List.of(scn.GetLSStartingLocation(), scn.GetDSStartingLocation(), scn.GetLSCard("cantina"));
        var yours = List.of("luke", "rebel1", "rebel2");
        for (int i = 0; i < youOccupy; i++) scn.MoveCardsToLocation(battlegrounds.get(i), scn.GetLSCard(yours.get(i)));
        if (opponentOccupies) scn.MoveCardsToLocation(battlegrounds.get(0), scn.GetDSCard("other"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("drainer"));
        scn.AttachCardsTo(scn.GetDSCard("drainer"), scn.GetDSCard("saber"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        for (int i = 0; i < 12 && !scn.AwaitingLSForceLossPayment(); i++) {
            if (scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("saber"))) scn.DSUseCardAction(scn.GetDSCard("saber"));
            else if (scn.DSAnyDecisionsAvailable()) scn.DSPass();
            else scn.LSPass();
        }
        int before = scn.GetLSLostPileCount();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        return scn.GetLSLostPileCount() - before;
    }

    @Test
    public void UltimatumLimitsForceDrainToTwoWhileOpponentOccupiesNoBattleground() {
        assertEquals(2, ForceLostToADrainOfThree(0, false));
    }

    @Test
    public void UltimatumLimitsForceDrainToTwoWhileYouOccupyThreeBattlegrounds() {
        assertEquals(2, ForceLostToADrainOfThree(3, true));
    }

    @Test
    public void UltimatumDoesNotLimitForceDrainWhileYouOccupyTwoBattlegroundsAndOpponentOne() {
        assertEquals(3, ForceLostToADrainOfThree(2, true));
    }

    /** Opponent's insert card costs you the difference between destiny totals; returns the Force you lose. */
    private int ForceLostToInsert(boolean opponentOccupiesBattleground) {
        var scn = Started();
        var insert = scn.GetDSCard("insert");
        var revealer = scn.GetDSCard("filler2");
        var site = scn.GetDSCard("dark");
        scn.MoveCardsToLocation(site, scn.GetDSCard("high1"), scn.GetDSCard("high2"));
        if (opponentOccupiesBattleground) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("other"));
        scn.MoveCardsToHand(insert, revealer);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(6);
        scn.DSDeployCard(insert);
        scn.PassAllResponses();
        for (var card : new ArrayList<>(scn.gameState().getReserveDeck(scn.LS, false))) {
            if (!card.isInserted()) scn.MoveCardsToTopOfLSUsedPile((PhysicalCardImpl) card);
        }
        scn.LSPass();
        scn.DSDeployCard(revealer);
        scn.DSChooseCard(site);
        for (int i = 0; i < 12 && !scn.AwaitingLSForceLossPayment(); i++) scn.PassAllResponses();
        int lost = 0;
        while (scn.AwaitingLSForceLossPayment()) {
            scn.LSPayForceLossFromUsedPile();
            scn.PassAllResponses();
            lost++;
        }
        return lost;
    }

    @Test
    public void UltimatumLimitsInsertCardToTwoWhileOpponentOccupiesNoBattleground() {
        assertEquals(2, ForceLostToInsert(false));
    }

    @Test
    public void UltimatumDoesNotLimitInsertCardWhileOpponentOccupiesABattleground() {
        assertTrue(ForceLostToInsert(true) > 2);
    }
}
