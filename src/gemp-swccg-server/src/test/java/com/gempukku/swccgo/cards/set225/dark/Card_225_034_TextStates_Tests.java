package com.gempukku.swccgo.cards.set225.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.cards.textstates.TableStepper.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TableStepper.offeredUntil;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Tracked Fleet: 225_34o (as released, 8 August 2025), 225_34o1 (the image of 7 August 2025) and the current 225_34. */
public class Card_225_034_TextStates_Tests {
    private static final String TEXT = "Deploy on D'Qar system (only at start of game). Tied To The End Of A String: You may not deploy starships here. Supremacy moves to here for free. There Will Be No Surrender: Three times per game, at start of opponent's move phase, opponent may stack a card from hand face down on this card to relocate it to %s system within 3 parsecs. Fire At Will!: At the start of your turn, if you control this system, Tracked Fleet is 'annihilated' (placed out of play).";

    private VirtualTableScenario Start(String id) {
        var scn = new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("fleet", id);
                    put("dqar", "211_19"); // D'Qar (parsec 5)
                    put("jakku", "204_51"); // Jakku (parsec 4, Episode VII)
                    put("starkiller", "208_51"); // Starkiller Base (parsec 1)
                    put("yavin4", "1_296"); // Yavin 4 (parsec 4, not Episode VII)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
        scn.StartGame();
        for (String system : new String[]{"dqar", "jakku", "starkiller", "yavin4"})
            scn.MoveLocationToTable(scn.GetDSCard(system));
        scn.AttachCardsTo(scn.GetDSCard("dqar"), scn.GetDSCard("fleet"));
        return scn;
    }

    @Test
    public void TrackedFleetTextStatesAreCorrect() {
        var first = Start("225_34o").GetDSCard("fleet").getBlueprint();
        assertEquals(TEXT.formatted("an [Episode VII]"), first.getGameText());
        assertTextState(first, "225_34", "Printed", LocalDate.of(2025, 8, 8), LocalDate.of(2026, 5, 11));
        var playtest = Start("225_34o1").GetDSCard("fleet").getBlueprint();
        assertEquals(TEXT.formatted("another"), playtest.getGameText());
        assertTextState(playtest, "225_34", "Playtest", LocalDate.of(2025, 8, 7), LocalDate.of(2025, 8, 8));
        for (var card : List.of(first, playtest)) {
            assertEquals("Tracked Fleet", card.getTitle());
            assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
            assertTrue(card.getCardTypes().contains(CardType.EPIC_EVENT));
            assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        }
    }

    /** At the start of Light Side's move phase, with these cards in hand and Lost Pile, is stacking a card offered? */
    private boolean RelocationOffered(VirtualTableScenario scn, boolean hand) {
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.SkipToPhase(Phase.BATTLE);
        while (!scn.gameState().getHand(scn.LS).isEmpty())
            scn.MoveCardsToTopOfLSLostPile((com.gempukku.swccgo.game.PhysicalCardImpl) scn.gameState().getHand(scn.LS).getFirst());
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("luke"));
        if (hand)
            scn.MoveCardsToLSHand(scn.GetLSCard("han"));
        return offeredUntil(scn, VirtualTableScenario.LS, scn.GetDSCard("fleet"), null, () -> scn.GetCurrentPhase() == Phase.DRAW);
    }

    @Test
    public void TrackedFleetOldTextsStackFromHandOnly() {
        assertFalse(RelocationOffered(Start("225_34o"), false));
        assertFalse(RelocationOffered(Start("225_34o1"), false));
        assertTrue(RelocationOffered(Start("225_34"), false));
    }

    @Test
    public void TrackedFleetPlaytestTextRelocatesToAnySystemWithinThreeParsecs() {
        for (String id : new String[]{"225_34o", "225_34o1"}) {
            var scn = Start(id);
            var fleet = scn.GetDSCard("fleet");
            assertTrue(RelocationOffered(scn, true));
            scn.LSUseCardAction(fleet);
            boolean anySystem = id.equals("225_34o1");
            // The first text has one system to choose here (Jakku); the playtest text also has Yavin 4
            assertEquals(anySystem, scn.LSHasCardChoiceAvailable(scn.GetDSCard("yavin4")));
            assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("starkiller"))); // 4 parsecs away
            var destination = scn.GetDSCard(anySystem ? "yavin4" : "jakku");
            if (scn.LSHasCardChoiceAvailable(destination))
                scn.LSChooseCard(destination);
            scn.PassAllResponses();
            if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("han")))
                scn.LSChooseCard(scn.GetLSCard("han"));
            scn.PassAllResponses();
            assertTrue(scn.IsAttachedTo(destination, fleet));
            assertTrue(scn.IsStackedOn(fleet, scn.GetLSCard("han")));
        }
    }
}
