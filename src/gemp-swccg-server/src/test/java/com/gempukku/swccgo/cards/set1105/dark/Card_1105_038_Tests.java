package com.gempukku.swccgo.cards.set1105.dark;

import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.cards.textstates.OlderVmTexts;
import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1105_038_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("corvette", "1_140");
                    put("xwing", "1_146");
                    put("claw", "4_11");
                }},
                new HashMap<>() {{
                    put("flagship", "1105_38");
                    put("devastator", "1_301");
                    put("tatooine", "1_289");
                    put("derdram", "1105_31");
                    put("motti", "1_164");
                    put("executor", "4_167");
                    put("assault", "1_238");
                    put("trooper", "1_194");
                    put("presence", "1_227");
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
    public void FlagshipStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("flagship").getBlueprint();

        assertEquals("Flagship", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_5, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void FlagshipDeploysOnYourStarDestroyer() {
        var scn = GetScenario();
        var flagship = scn.GetDSCard("flagship");
        var devastator = scn.GetDSCard("devastator");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, devastator);
        scn.MoveCardsToDSHand(flagship);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(flagship));
        scn.DSPlayCard(flagship);
        scn.DSChooseCard(devastator);
        scn.PassAllResponses();
        assertEquals(devastator, flagship.getAttachedTo());
    }

    @Test
    public void FlagshipTakesACardWithExecutorInGameTextIntoHand() {
        var scn = GetScenario();
        var flagship = scn.GetDSCard("flagship");
        var devastator = scn.GetDSCard("devastator");
        var tatooine = scn.GetDSCard("tatooine");
        var derdram = scn.GetDSCard("derdram");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, devastator);
        scn.AttachCardsTo(devastator, flagship);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(derdram);
        assertTrue(scn.DSCardActionAvailable(flagship, "Take admiral or Executor-text card into hand"));
        scn.DSUseCardAction(flagship, "Take admiral or Executor-text card into hand");
        scn.PassAllResponses();
        scn.PassCardAndForceUseResponses();
        scn.DSChooseCard(derdram);
        scn.PassAllResponses();
        assertEquals(Zone.HAND, derdram.getZone());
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

    private void BattleDestinyAboard(String ship, boolean flagship, int draws) {
        var scn = GetScenario();
        scn.StartGame();
        var system = scn.GetDSCard("tatooine");
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scn.GetDSCard(ship), scn.GetLSCard("corvette"));
        if (flagship)
            scn.AttachCardsTo(scn.GetDSCard(ship), scn.GetDSCard("flagship"));
        scn.DSStartBattleAndSkipToWeaponsSegment(system);
        assertEquals(draws, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void FlagshipDrawsOneBattleDestinyIfUnableToOtherwise() {
        BattleDestinyAboard("devastator", true, 1);
    }

    @Test
    public void FlagshipDrawsTwoBattleDestinyIfExecutor() {
        BattleDestinyAboard("executor", true, 2);
    }

    @Test
    public void FlagshipAbsentLeavesStarDestroyerUnableToDraw() {
        BattleDestinyAboard("devastator", false, 0);
    }

    @Test
    public void FlagshipOffersAdmiralsAndExecutorCardsOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("devastator"));
        scn.AttachCardsTo(scn.GetDSCard("devastator"), scn.GetDSCard("flagship"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("presence"), scn.GetDSCard("trooper"), scn.GetDSCard("motti"));
        scn.DSUseCardAction(scn.GetDSCard("flagship"), "Take admiral");
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("motti")));
        scn.DSChooseCard(scn.GetDSCard("motti"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("motti"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("flagship")));
    }

    @Test
    public void FlagshipCancelsCounterAssault() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("devastator"));
        scn.AttachCardsTo(scn.GetDSCard("devastator"), scn.GetDSCard("flagship"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("assault"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(2);
        scn.LSForceDrainAt(scn.GetLSStartingLocation());
        // It may be played, and is canceled then: the Force drain goes on
        assertTrue(Offered(scn, scn.DS, scn.GetDSCard("assault")));
        int life = scn.GetDSLifeForceRemaining();
        scn.DSPlayCard(scn.GetDSCard("assault"));
        OlderVmTexts.stepUntil(scn, () -> OlderVmTexts.zone(scn.GetDSCard("assault")) == Zone.LOST_PILE);
        OlderVmTexts.stepUntil(scn, () -> scn.GetDSLifeForceRemaining() < life);
    }

    @Test
    public void FlagshipCancelsLandingClawHereOnlyDuringYourMovePhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("devastator"), scn.GetLSCard("xwing"));
        scn.AttachCardsTo(scn.GetDSCard("devastator"), scn.GetDSCard("flagship"));
        scn.AttachCardsTo(scn.GetLSCard("xwing"), scn.GetLSCard("claw"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(Zone.ATTACHED, scn.GetLSCard("claw").getZone());
        // Canceled, not only its game text: it is lost
        scn.SkipToPhase(Phase.MOVE);
        scn.PassAllResponses();
        assertEquals(Zone.LOST_PILE, OlderVmTexts.zone(scn.GetLSCard("claw")));
    }
}
