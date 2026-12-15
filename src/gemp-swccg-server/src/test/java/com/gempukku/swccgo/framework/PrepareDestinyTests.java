package com.gempukku.swccgo.framework;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.modifiers.AddsBattleDestinyModifier;
import org.junit.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * Framework tests for {@link ZoneManipulation#PrepareDSDestiny(int)} / {@link ZoneManipulation#PrepareLSDestiny(int)}
 * (swccg-guild/work#1669): the same destiny value can be stacked several times in a row, and mixed sequences come
 * off the Reserve Deck in reverse order of preparation (last prepared is drawn first).
 */
public class PrepareDestinyTests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("tarkin", "1_179");
                    put("trooper", "1_194");
                }}
        );
    }

    /** Destiny numbers of the top cards of the player's Reserve Deck, top first. */
    private static int[] topDestinies(VirtualTableScenario scn, String player, int count) {
        List<? extends PhysicalCard> deck = scn.GetReserveDeck(player);
        int[] result = new int[count];
        for(int i = 0; i < count; ++i) {
            result[i] = Math.round(deck.get(i).getBlueprint().getDestiny());
        }
        return result;
    }

    private static void assertDistinctCards(List<? extends PhysicalCard> cards) {
        assertEquals("prepared destinies must be distinct cards", cards.size(), new HashSet<>(cards).size());
    }

    @Test
    public void TwoIdenticalDSDestiniesAreBothStacked() {
        var scn = GetScenario();
        scn.StartGame();

        scn.PrepareDSDestiny(4);
        scn.PrepareDSDestiny(4);

        assertArrayEquals(new int[]{4, 4, 1}, topDestinies(scn, scn.DS, 3));
        var deck = scn.GetReserveDeck(scn.DS);
        assertDistinctCards(deck.subList(0, 2));
        // The canonical card is used first, so it is the lower of the two
        assertSame(scn.GetDSDestiny(4), deck.get(1));
        assertSame(scn.GetDSCard("ds-destiny-4-copy2"), deck.get(0));
    }

    @Test
    public void ThreeIdenticalLSDestiniesAreAllStacked() {
        var scn = GetScenario();
        scn.StartGame();

        scn.PrepareLSDestiny(6);
        scn.PrepareLSDestiny(6);
        scn.PrepareLSDestiny(6);

        assertArrayEquals(new int[]{6, 6, 6, 1}, topDestinies(scn, scn.LS, 4));
        assertDistinctCards(scn.GetReserveDeck(scn.LS).subList(0, 3));
    }

    @Test
    public void ThreeIdenticalDSDestiniesAreAllStacked() {
        var scn = GetScenario();
        scn.StartGame();

        scn.PrepareDSDestiny(0);
        scn.PrepareDSDestiny(0);
        scn.PrepareDSDestiny(0);

        assertArrayEquals(new int[]{0, 0, 0, 1}, topDestinies(scn, scn.DS, 4));
        assertDistinctCards(scn.GetReserveDeck(scn.DS).subList(0, 3));
    }

    @Test
    public void MixedSequencesComeOffInReverseOrderOfPreparation() {
        var scn = GetScenario();
        scn.StartGame();

        scn.PrepareDSDestiny(3);
        scn.PrepareDSDestiny(4);
        scn.PrepareDSDestiny(4);
        scn.PrepareDSDestiny(3);
        scn.PrepareDSDestiny(5);
        assertArrayEquals(new int[]{5, 3, 4, 4, 3}, topDestinies(scn, scn.DS, 5));
        assertDistinctCards(scn.GetReserveDeck(scn.DS).subList(0, 5));

        scn.PrepareLSDestiny(7);
        scn.PrepareLSDestiny(2);
        scn.PrepareLSDestiny(7);
        scn.PrepareLSDestiny(7);
        assertArrayEquals(new int[]{7, 7, 2, 7}, topDestinies(scn, scn.LS, 4));
        assertDistinctCards(scn.GetReserveDeck(scn.LS).subList(0, 4));
    }

    @Test
    public void DistinctValuesStillUseTheCanonicalCards() {
        var scn = GetScenario();
        scn.StartGame();

        scn.PrepareDSDestiny(2);
        scn.PrepareDSDestiny(6);
        scn.PrepareLSDestiny(3);

        assertSame(scn.GetDSDestiny(6), scn.GetTopOfDSReserveDeck());
        assertSame(scn.GetDSDestiny(2), scn.GetReserveDeck(scn.DS).get(1));
        assertSame(scn.GetLSDestiny(3), scn.GetTopOfLSReserveDeck());
    }

    @Test
    public void PreparingAValueAgainAfterItLeftTheReserveDeckReusesTheCanonicalCard() {
        var scn = GetScenario();
        scn.StartGame();

        scn.PrepareDSDestiny(4);
        // As if it had been drawn and lost
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSDestiny(4));
        scn.PrepareDSDestiny(4);

        assertSame(scn.GetDSDestiny(4), scn.GetTopOfDSReserveDeck());
        assertArrayEquals(new int[]{4, 1}, topDestinies(scn, scn.DS, 2));
    }

    @Test
    public void FiveIdenticalDestiniesAreAllStacked() {
        var scn = GetScenario();
        scn.StartGame();

        for(int i = 0; i < 5; ++i) {
            scn.PrepareLSDestiny(5);
        }

        assertArrayEquals(new int[]{5, 5, 5, 5, 5, 1}, topDestinies(scn, scn.LS, 6));
        assertDistinctCards(scn.GetReserveDeck(scn.LS).subList(0, 5));
    }

    @Test
    public void ExtraCopiesAreReusedOnceTheyLeaveTheReserveDeck() {
        var scn = GetScenario();
        scn.StartGame();

        scn.PrepareDSDestiny(4);
        scn.PrepareDSDestiny(4);
        var copy = scn.GetDSCard("ds-destiny-4-copy2");
        assertSame(copy, scn.GetTopOfDSReserveDeck());
        // As if both had been drawn and lost
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSDestiny(4), copy);

        scn.PrepareDSDestiny(4);
        scn.PrepareDSDestiny(4);
        var deck = scn.GetReserveDeck(scn.DS);
        assertSame(copy, deck.get(0));
        assertSame(scn.GetDSDestiny(4), deck.get(1));
        assertArrayEquals(new int[]{4, 4, 1}, topDestinies(scn, scn.DS, 3));
        // No third copy was needed
        assertThrows(IllegalArgumentException.class, () -> scn.GetDSCard("ds-destiny-4-copy3"));
    }

    /**
     * Dark's character battles Luke with enough extra battle destinies added to draw the given number; every
     * prepared identical destiny is really drawn.
     */
    private void battleWithIdenticalDestinies(int draws, int value) {
        var scn = GetScenario();
        var tarkin = scn.GetDSCard("tarkin");
        var trooper = scn.GetDSCard("trooper");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, tarkin, trooper, luke);
        // Tarkin and a stormtrooper together draw one battle destiny; add the rest
        scn.ApplyAdHocModifier(new AddsBattleDestinyModifier(tarkin, draws - 1, scn.DS, true));
        scn.SkipToDSTurn(Phase.BATTLE);

        for(int i = 0; i < draws; ++i) {
            scn.PrepareDSDestiny(value);
        }

        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        assertEquals(draws, scn.GetDSBattleDestinyCount());
        scn.SkipToPowerSegment();
        assertTrue(scn.DSDecisionAvailable("Do you want to draw " + draws + " battle destiny?"));
        scn.DSChooseYes();
        // Pass every response window of Dark's destiny draws until Dark's draws are complete
        for(int guard = 0; !scn.DecisionAvailable(scn.LS, "BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER")
                && !scn.DecisionAvailable(scn.DS, "BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER"); ++guard) {
            assertTrue("Dark's battle destiny draws never completed", guard < 100);
            if(scn.GetAwaitingDecision(scn.DS) != null)
                scn.DSPass();
            else
                scn.LSPass();
        }

        assertEquals(draws, scn.gameState().getBattleState().getNumBattleDestinyDrawn(scn.DS));
        assertEquals(draws * value, scn.GetDSTotalDestiny());
    }

    @Test
    public void TwoIdenticalPreparedBattleDestiniesAreBothDrawn() {
        battleWithIdenticalDestinies(2, 4);
    }

    @Test
    public void ThreeIdenticalPreparedBattleDestiniesAreAllDrawn() {
        battleWithIdenticalDestinies(3, 4);
    }

    private static void assertArrayEquals(int[] expected, int[] actual) {
        org.junit.Assert.assertArrayEquals("top of Reserve Deck (top first)", expected, actual);
    }
}
