package com.gempukku.swccgo.cards.set1116.dark;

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

public class Card_1116_063_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(Map.ofEntries(
                        Map.entry("drainer", "1_19"),
                        Map.entry("saber", "1_155"),
                        Map.entry("other", "1_28"),
                        Map.entry("filler2", "1_28"),
                        Map.entry("insert", "4_27"),
                        Map.entry("high1", "1_16"),
                        Map.entry("high2", "1_27"),
                        Map.entry("war", "1_139"),
                        Map.entry("cantina", "1_128"))),
                new HashMap<>(Map.ofEntries(
                        Map.entry("shield", "1116_63"),
                        Map.entry("trooper1", "1_194"),
                        Map.entry("trooper2", "1_194"),
                        Map.entry("vader", "1_168"),
                        Map.entry("dark", "1_287"))),
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ResistanceIsADefensiveShieldWithThePrintedStats() {
        var scn = GetScenario();
        var card = scn.GetDSCard("shield").getBlueprint();
        assertEquals("Resistance", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("Oola had to choose between giving in to Jabba's constant advances or resisting him and inciting his wrath.", card.getLore());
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
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        return scn;
    }

    /**
     * Opponent Force drains for 3 at a site that is not a battleground and returns the Force you lose.
     * @param youOccupy the number of battlegrounds you occupy
     * @param opponentOccupies true if opponent also occupies a battleground
     */
    private int ForceLostToADrainOfThree(int youOccupy, boolean opponentOccupies) {
        var scn = Started();
        var site = scn.GetDSCard("dark");
        var battlegrounds = List.of(scn.GetLSStartingLocation(), scn.GetDSStartingLocation(), scn.GetLSCard("cantina"));
        var yours = List.of("vader", "trooper1", "trooper2");
        for (int i = 0; i < youOccupy; i++) scn.MoveCardsToLocation(battlegrounds.get(i), scn.GetDSCard(yours.get(i)));
        if (opponentOccupies) scn.MoveCardsToLocation(battlegrounds.get(0), scn.GetLSCard("other"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("drainer"));
        scn.AttachCardsTo(scn.GetLSCard("drainer"), scn.GetLSCard("saber"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        for (int i = 0; i < 12 && !scn.AwaitingDSForceLossPayment(); i++) {
            if (scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("saber"))) scn.LSUseCardAction(scn.GetLSCard("saber"));
            else if (scn.LSAnyDecisionsAvailable()) scn.LSPass();
            else scn.DSPass();
        }
        int before = scn.GetDSLostPileCount();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        return scn.GetDSLostPileCount() - before;
    }

    @Test
    public void ResistanceLimitsForceDrainToTwoWhileOpponentOccupiesNoBattleground() {
        assertEquals(2, ForceLostToADrainOfThree(0, false));
    }

    @Test
    public void ResistanceLimitsForceDrainToTwoWhileYouOccupyThreeBattlegrounds() {
        assertEquals(2, ForceLostToADrainOfThree(3, true));
    }

    @Test
    public void ResistanceDoesNotLimitForceDrainWhileYouOccupyTwoBattlegroundsAndOpponentOne() {
        assertEquals(3, ForceLostToADrainOfThree(2, true));
    }

    /** Opponent's insert card costs you the difference between destiny totals; returns the Force you lose. */
    private int ForceLostToInsert(boolean opponentOccupiesBattleground) {
        var scn = Started();
        var insert = scn.GetLSCard("insert");
        var revealer = scn.GetLSCard("filler2");
        var site = scn.GetLSCard("war");
        scn.MoveCardsToLocation(site, scn.GetLSCard("high1"), scn.GetLSCard("high2"));
        if (opponentOccupiesBattleground) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("other"));
        scn.MoveCardsToHand(insert, revealer);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(6);
        scn.LSDeployCard(insert);
        scn.PassAllResponses();
        for (var card : new ArrayList<>(scn.gameState().getReserveDeck(scn.DS, false))) {
            if (!card.isInserted()) scn.MoveCardsToTopOfDSUsedPile((PhysicalCardImpl) card);
        }
        scn.DSPass();
        scn.LSDeployCard(revealer);
        scn.LSChooseCard(site);
        for (int i = 0; i < 12 && !scn.AwaitingDSForceLossPayment(); i++) scn.PassAllResponses();
        int lost = 0;
        while (scn.AwaitingDSForceLossPayment()) {
            scn.DSPayForceLossFromUsedPile();
            scn.PassAllResponses();
            lost++;
        }
        return lost;
    }

    @Test
    public void ResistanceLimitsInsertCardToTwoWhileOpponentOccupiesNoBattleground() {
        assertEquals(2, ForceLostToInsert(false));
    }

    @Test
    public void ResistanceDoesNotLimitInsertCardWhileOpponentOccupiesABattleground() {
        assertTrue(ForceLostToInsert(true) > 2);
    }
}
