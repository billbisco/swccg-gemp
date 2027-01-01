package com.gempukku.swccgo.cards.set1108.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1108_042_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("nizuc", "1108_42");
                    put("trooper", "1_194");
                    put("juice", "1_220");
                    put("response", "9_121");
                    put("presence", "1_227");
                    put("filler", "1_194");
                    put("swamp", "6_163");
                    put("cantina", "1_290");
                }},
                20,
                20,
                StartingSetup.LSStartingLocation("1_125"),
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void NizucBekStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("nizuc").getBlueprint();

        assertEquals("Nizuc Bek", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GUARD);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.JABBAS_PALACE);        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void NizucBekRetrievesForceWhenOpponentDrainsAtNonBattleground() {
        var scn = GetScenario();
        var nizuc = scn.GetDSCard("nizuc");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetDSStartingLocation();
        var trash = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, nizuc);
        scn.MoveCardsToLocation(trash, luke);
        scn.MoveCardsToTopOfDSLostPile(trooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSForceDrainAvailable(trash));
        scn.LSForceDrainAt(trash);
        assertTrue(scn.DSCardActionAvailable(nizuc, "Retrieve"));
        scn.DSUseCardAction(nizuc, "Retrieve");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, trooper);
    }

    /** Passes optional responses until the card has one to offer the player. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            if (scn.GetDecidingPlayer().equals(player) && scn.ActionAvailable(player, card, null))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    private VirtualTableScenario OpponentDrains(boolean battleground) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSCard(battleground ? "cantina" : "swamp");
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("nizuc"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("leia"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("filler"), scn.GetDSCard("presence"));
        scn.MoveCardsToDSHand(scn.GetDSCard("juice"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        return scn;
    }

    @Test
    public void NizucBekMayRetrieveOneForceWhenOpponentDrainsAtNonBattleground() {
        var scn = OpponentDrains(false);
        assertTrue(Offered(scn, scn.DS, scn.GetDSCard("nizuc")));
        scn.DSUseCardAction(scn.GetDSCard("nizuc"), "Retrieve 1 Force");
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSLostPileCount() - scn.GetForceDrainPaidSoFar());
    }

    @Test
    public void NizucBekDoesNotRetrieveForDrainAtBattleground() {
        var scn = OpponentDrains(true);
        assertTrue(Offered(scn, scn.DS, scn.GetDSCard("nizuc")));
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("nizuc"), "Retrieve 1 Force"));
    }

    @Test
    public void NizucBekMayPlaceJuriJuiceOnForcePileToCancelDrain() {
        var scn = OpponentDrains(true);
        assertTrue(Offered(scn, scn.DS, scn.GetDSCard("nizuc")));
        scn.DSUseCardAction(scn.GetDSCard("nizuc"), "Juri Juice");
        scn.PassAllResponses();
        assertEquals(scn.GetDSCard("juice"), scn.GetTopOfDSForcePile());
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertEquals(2, scn.GetDSLostPileCount());
    }

    @Test
    public void NizucBekNeedsJuriJuiceInHandToCancelDrain() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("nizuc"));
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetLSCard("leia"));
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSCard("juice"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSCard("cantina"));
        assertFalse(Offered(scn, scn.DS, scn.GetDSCard("nizuc")));
    }

    @Test
    public void NizucBekDeploysEffectWithMatchingInGameTextFromReserveDeck() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("nizuc"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("presence"), scn.GetDSCard("filler"), scn.GetDSCard("response"));
        scn.DSUseCardAction(scn.GetDSCard("nizuc"), "Deploy Effect");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("response"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("response"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("nizuc")));
    }
}
