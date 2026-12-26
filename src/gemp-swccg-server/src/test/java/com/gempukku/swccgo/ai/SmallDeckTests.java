package com.gempukku.swccgo.ai;

import com.gempukku.swccgo.ai.HeadlessBotVsBotRunner.AiSkill;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.db.DeckSerialization;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.DeckInvalidException;
import com.gempukku.swccgo.game.DeckSize;
import com.gempukku.swccgo.game.SwccgFormat;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.game.setup.GameOptions;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.timing.GameResultListener;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/** swccg-guild/work#80: decks of 10 to 39 cards in Anything Goes. */
public class SmallDeckTests {
    private static final SwccgoFormatLibrary FORMATS = VirtualTableScenario._formatLibrary;
    private static final SwccgFormat ANYTHING_GOES = FORMATS.getFormat("anything_goes");
    private static final String DARK = HeadlessBotVsBotRunner.DS_PLAYER;
    private static final String LIGHT = HeadlessBotVsBotRunner.LS_PLAYER;

    /**
     * Bill's deck of 10: Set Your Course For Alderaan with Death Star, Alderaan and Docking Bay 327; Prepared Defenses with
     * Crush The Rebellion, No Escape and A Million Voices Crying Out; Knowledge And Defense; and Darth Vader.
     */
    private static final String TEN_CARDS = "111_6,2_143,1_281,1_285,9_139,109_9,112_16,11_68,200_110,1_168|";

    private static SwccgDeck deck(String contents) {
        return DeckSerialization.buildDeckFromContents("deck", contents, VirtualTableScenario._cardLibrary);
    }

    private static SwccgDeck light(int size) {
        return deck(LargeDeckBenchmark.scaled(HeadlessBotVsBotRunner.WC96_ANH_LIGHT, size));
    }

    private static void refused(SwccgFormat format, SwccgDeck deck, String because) {
        DeckInvalidException refusal = assertThrows(DeckInvalidException.class, () -> format.validateDeck(deck));
        assertTrue(refusal.getMessage(), refusal.getMessage().contains(because));
    }

    @Test
    public void SmallDecksAreLegalInAnythingGoesOnly() throws Exception {
        for (int size : new int[] {DeckSize.HARD_MIN, 24, 39, 40, 60})
            ANYTHING_GOES.validateDeck(light(size));
        ANYTHING_GOES.validateDeck(deck(TEN_CARDS));
        refused(ANYTHING_GOES, light(DeckSize.HARD_MIN - 1), "10-60");
        refused(ANYTHING_GOES, light(61), "10-60");
        for (SwccgFormat format : FORMATS.getAllFormats().values()) {
            if (format != ANYTHING_GOES) {
                assertEquals(format.getCode(), DeckSize.MIN_SUPPORTED, DeckSize.minFor(format));
                assertTrue(format.getCode(), format.getMinimumDeckSize() >= DeckSize.MIN_SUPPORTED);
            }
        }
    }

    @Test
    public void ASmallDeckIsCheckedLikeAnyOther() {
        SwccgDeck mixed = light(20);
        mixed.addCard("1_168");
        assertThrows("both sides of the Force", DeckInvalidException.class, () -> ANYTHING_GOES.validateDeck(mixed));
        SwccgDeck unknown = light(20);
        unknown.addCard("999_1");
        refused(ANYTHING_GOES, unknown, "unrecognizable card");
    }

    @Test
    public void ASmallSizeCanBeChosenAtSetup() throws Exception {
        assertEquals(DeckSize.HARD_MIN, GameOptions.get(GameOptions.DECK_SIZE).getMin(ANYTHING_GOES));
        assertEquals(DeckSize.MIN_SUPPORTED, GameOptions.get(GameOptions.DECK_SIZE).getMin(FORMATS.getFormat("open")));
        assertEquals("anything_goes@24", FORMATS.codeWithDeckSize("anything_goes", 24));
        SwccgFormat sized = FORMATS.getFormat("anything_goes@24");
        assertNotNull(sized);
        assertEquals("the size keeps the format's own limit", DeckSize.HARD_MIN, DeckSize.minFor(sized));
        sized.validateDeck(light(24));
        assertThrows(DeckInvalidException.class, () -> sized.validateDeck(light(25)));
        assertNull(FORMATS.getFormat("anything_goes@" + (DeckSize.HARD_MIN - 1)));
        assertNull("no other format allows it", FORMATS.getFormat("open@24"));
        assertTrue(assertThrows(IllegalArgumentException.class, () -> FORMATS.codeWithDeckSize("anything_goes", 9))
                .getMessage().contains("from 10 to 1000"));
    }

    private static final class Seen {
        final List<String> piles = new ArrayList<>();
        boolean emptyReserveWithForce;
        HeadlessBotVsBotRunner.Result result;
    }

    /** Plays the game out and notes Dark's hand, Reserve Deck and Life Force after each decision before the first Control phase. */
    private static Seen play(String dark, String light) {
        Seen seen = new Seen();
        var config = new HeadlessBotVsBotRunner.Config();
        config.formatName = "anything_goes";
        config.darkAi = AiSkill.BEGINNER;
        config.lightAi = AiSkill.BEGINNER;
        config.darkDeckContents = dark;
        config.lightDeckContents = light;
        config.afterDecision = (game, count) -> {
            GameState state = game.getGameState();
            if (state == null)
                return;
            if (state.getCurrentPhase() == Phase.ACTIVATE && seen.piles.isEmpty())
                seen.piles.add(state.getHand(DARK).size() + " " + state.getReserveDeckSize(DARK) + " " + state.getPlayerLifeForce(DARK));
            if (!game.isFinished() && state.getReserveDeckSize(DARK) == 0 && state.getPlayerLifeForce(DARK) > 0)
                seen.emptyReserveWithForce = true;
        };
        seen.result = HeadlessBotVsBotRunner.playOneGame(config, VirtualTableScenario._cardLibrary, FORMATS);
        return seen;
    }

    @Test
    public void TenCardsStartWithTheLastOneInTheReserveDeck() {
        Seen seen = play(TEN_CARDS, LargeDeckBenchmark.scaled(HeadlessBotVsBotRunner.WC96_ANH_LIGHT, 10));
        assertEquals("hand, Reserve Deck and Life Force at the first turn", List.of("0 1 1"), seen.piles);
        assertTrue("an empty Reserve Deck with a card in the Force Pile is no loss", seen.emptyReserveWithForce);
        assertTrue(seen.result.toString(), seen.result.finished);
        assertEquals(0, seen.result.invalidAnswerCount);
        assertEquals(LIGHT, seen.result.winner);
        assertEquals("Dark ran out of Life Force", 0, seen.result.darkLifeForce);
    }

    @Test
    public void SmallDecksArePlayedToTheEnd() {
        for (int size : new int[] {12, 24, 39}) {
            Seen seen = play(LargeDeckBenchmark.scaled(HeadlessBotVsBotRunner.WC96_ANH_DARK, size),
                    LargeDeckBenchmark.scaled(HeadlessBotVsBotRunner.WC96_ANH_LIGHT, size));
            assertTrue("a starting hand of 8, as always: " + size + " " + seen.piles, seen.piles.get(0).startsWith("8 "));
            assertTrue(size + ": " + seen.result, seen.result.finished);
            assertFalse(seen.result.cancelled);
            assertEquals(size + ": " + seen.result.failureNotes, 0, seen.result.invalidAnswerCount);
        }
    }

    @Test
    public void NoLifeForceLeftIsALoss() {
        var scn = new VirtualTableScenario(new HashMap<>(), new HashMap<>(), ANYTHING_GOES);
        scn.StartGame();
        String[] reason = new String[1];
        scn.game().addGameResultListener(new GameResultListener() {
            @Override
            public void gameFinished(String winnerPlayerId, String winReason, Map<String, String> losers, String winnerSide, String loserSide) {
                reason[0] = losers.get(scn.LS);
            }

            @Override
            public void gameCancelled() {
            }
        });
        scn.game().checkLifeForceDepleted();
        assertFalse(scn.game().isFinished());
        GameState state = scn.game().getGameState();
        for (var pile : List.of(state.getReserveDeck(scn.LS, false), state.getForcePile(scn.LS),
                state.getUsedPile(scn.LS)))
            state.removeCardsFromZone(new ArrayList<>(pile));
        scn.game().checkLifeForceDepleted();
        assertTrue(scn.game().isFinished());
        assertEquals(scn.DS, scn.game().getWinner());
        assertEquals("Life Force depleted", reason[0]);
    }
}
