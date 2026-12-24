package com.gempukku.swccgo.game;

import com.gempukku.swccgo.logic.modifiers.ForceDrainsMayNotBeReducedModifier;
import com.gempukku.swccgo.logic.modifiers.TotalPowerModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.timing.DefaultUserFeedback;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * swccg-guild/work#176, same-side games (Bill 2026-11-05): a coin toss decides who takes the Light Side seat; the "Light
 * Side goes first" cards read seat-neutrally (Death Star: your opponent goes first; Massassi Throne Room: you go first);
 * claims in opposite directions tie and a coin toss decides who goes first (Bill 2026-11-07); a location's icons face the player who deployed it (#1730); uniqueness is per player.
 */
public class SameSideGameTests {
    static final String A = "alice";
    static final String B = "bob";

    static SwccgDeck deck(String name, String startingLocation, String... extra) {
        SwccgDeck deck = new SwccgDeck(name);
        deck.addCard(startingLocation);
        for (String card : extra)
            deck.addCard(card);
        boolean light = VirtualTableScenario._cardLibrary.getSwccgoCardBlueprint(startingLocation).getSide() == com.gempukku.swccgo.common.Side.LIGHT;
        for (int i = 0; i < 40; i++)
            deck.addCard(light ? "1_28" : "1_194");
        return deck;
    }

    static class Game {
        DefaultSwccgGame game;
        DefaultUserFeedback feedback;
        GameState state() { return game.getGameState(); }
    }

    static Game start(SwccgDeck a, SwccgDeck b, long seed) {
        Game g = new Game();
        g.feedback = new DefaultUserFeedback();
        Map<String, SwccgDeck> decks = new HashMap<>();
        decks.put(A, a);
        decks.put(B, b);
        g.game = new DefaultSwccgGame(VirtualTableScenario._formatLibrary.getFormat("anything_goes"), decks, g.feedback,
                VirtualTableScenario._cardLibrary, new HashMap<>(Map.of(A, 0, B, 0)), false);
        g.feedback.setGame(g.game);
        g.game.getGameState().setRandomSeed(seed);
        g.game.startGame();
        return g;
    }

    static String answer(AwaitingDecision d) {
        var p = d.getDecisionParameters();
        if (p.containsKey("cardId") && p.get("cardId").length > 0) return p.get("cardId")[0];
        if (p.containsKey("results")) return "0";
        if (p.containsKey("actionId")) return "";
        if (p.containsKey("min")) return p.get("min")[0];
        return "0";
    }

    /** Answers every decision with its first choice (passing optional actions) until the first turn starts. */
    static void toFirstTurn(Game g) {
        for (int i = 0; i < 200; i++) {
            if (g.state().getCurrentPhase() != null && g.state().getCurrentPhase() != Phase.PLAY_STARTING_CARDS
                    && g.state().getPlayersLatestTurnNumber(g.state().getCurrentPlayerId()) >= 1)
                return;
            boolean any = false;
            for (String p : List.of(A, B)) {
                AwaitingDecision d = g.feedback.getAwaitingDecision(p);
                if (d == null) continue;
                any = true;
                g.feedback.participantDecided(p);
                try {
                    d.decisionMade(answer(d));
                } catch (Exception e) {
                    throw new RuntimeException(d.getText(), e);
                }
                g.game.carryOutPendingActionsUntilDecisionNeeded();
                break;
            }
            if (!any) break;
        }
    }

    static String log(Game g) {
        return String.join("\n", g.state().getLastMessages());
    }

    // seeds whose coin toss seats alice on the Dark Side seat (7) and on the Light Side seat (1000)
    static final long ALICE_DARK = 7;
    static final long ALICE_LIGHT = 1000;

    static boolean logHas(Game g, String text) {
        return g.state().getLastMessages().stream().anyMatch(m -> m.contains(text));
    }

    @Test
    public void CoinTossSeatsTheSameSidePlayers() {
        Game g = start(deck("a", "2_143"), deck("b", "12_176"), ALICE_DARK);
        assertEquals(A, g.state().getDarkPlayer());
        assertEquals(B, g.state().getLightPlayer());
        assertTrue(g.state().isSameSideGame());
        assertTrue(log(g), logHas(g, "coin toss: bob takes the Light Side seat"));
        Game h = start(deck("a", "2_143"), deck("b", "12_176"), ALICE_LIGHT);
        assertEquals(A, h.state().getLightPlayer());
    }

    @Test
    public void DeathStarStarterLetsTheOpponentGoFirstFromEitherSeat() {
        for (long seed : new long[]{ALICE_DARK, ALICE_LIGHT}) {
            Game g = start(deck("a", "2_143"), deck("b", "12_176"), seed);
            toFirstTurn(g);
            assertEquals("seed " + seed + "\n" + log(g), B, g.state().getCurrentPlayerId());
            assertTrue(logHas(g, "bob goes first"));
        }
    }

    @Test
    public void MassassiThroneRoomStarterGoesFirstFromEitherSeat() {
        for (long seed : new long[]{ALICE_DARK, ALICE_LIGHT}) {
            Game g = start(deck("a", "1_138"), deck("b", "5_79"), seed);
            toFirstTurn(g);
            assertEquals("seed " + seed + "\n" + log(g), A, g.state().getCurrentPlayerId());
        }
    }

    @Test
    public void WithoutSuchCardsTheDarkSideSeatGoesFirst() {
        Game g = start(deck("a", "12_176"), deck("b", "4_154"), ALICE_LIGHT);
        toFirstTurn(g);
        assertEquals(log(g), g.state().getDarkPlayer(), g.state().getCurrentPlayerId());
    }

    // swccg-guild/work#1730 (Bill 2026-12-22): a location faces the player who deployed it, whatever their seat

    static float generation(Game g, String player) {
        return g.game.getModifiersQuerying().getTotalForceGeneration(g.state(), player);
    }

    static PhysicalCard location(Game g, String blueprintId) {
        for (PhysicalCard c : g.state().getTopLocations())
            if (c.getBlueprintId(true).equals(blueprintId)) return c;
        throw new AssertionError(blueprintId + " is not on the table");
    }

    /** Puts a card from the player's deck at the location. */
    static PhysicalCard place(Game g, String player, String blueprintId, PhysicalCard location) {
        for (PhysicalCard c : g.state().getAllPermanentCards())
            if (c.getBlueprintId(true).equals(blueprintId) && c.getOwner().equals(player)) {
                g.state().removeCardsFromZone(List.of(c));
                g.state().playCardToLocation(c, location, player);
                g.state().reapplyAffectingForCard(g.game, c);
                return c;
            }
        throw new AssertionError(blueprintId + " is not in " + player + "'s deck");
    }

    @Test
    public void DarkVsDarkLocationIconsFaceThePlayerWhoDeployedIt() {
        // Death Star: 3 Dark Side icons, none on the Light Side; Marketplace: 1 and 1
        for (long seed : new long[]{ALICE_DARK, ALICE_LIGHT}) {
            Game g = start(deck("a", "2_143"), deck("b", "12_176"), seed);
            toFirstTurn(g);
            assertEquals("seed " + seed, 3f, generation(g, A) - generation(g, B), 0.001f);
        }
    }

    @Test
    public void LightVsLightIconsDrainsDeploymentAndGameTextFollowTheFacing() {
        // Massassi Throne Room: 1 Light Side icon, none on the Dark Side; the Dark half reads "If you control, Force drain +1 here."
        for (long seed : new long[]{ALICE_DARK, ALICE_LIGHT}) {
            Game g = start(deck("a", "1_138"), deck("b", "5_79"), seed);
            toFirstTurn(g);
            var q = g.game.getModifiersQuerying();
            PhysicalCard throneRoom = location(g, "1_138");
            assertEquals(1f, q.getForceGenerationFromLocation(g.state(), throneRoom, A), 0.001f);
            assertEquals(0f, q.getForceGenerationFromLocation(g.state(), throneRoom, B), 0.001f);
            assertEquals(0f, q.getForceDrainAmount(g.state(), throneRoom, A), 0.001f);
            assertEquals(1f, q.getForceDrainAmount(g.state(), throneRoom, B), 0.001f);
            for (PhysicalCard c : g.state().getAllPermanentCards())
                if (c.getBlueprintId(true).equals("1_28"))
                    assertEquals(c.getOwner(), c.getOwner().equals(A),
                            Filters.sufficientPresenceOrForceIconsToDeployTo(c).accepts(g.game, throneRoom));

            place(g, B, "1_28", throneRoom);
            assertEquals("the far half is bob's", 2f, q.getForceDrainAmount(g.state(), throneRoom, B), 0.001f);
            assertEquals(0f, q.getForceDrainAmount(g.state(), throneRoom, A), 0.001f);
        }
    }

    @Test
    public void AConvertedLocationFacesThePlayerWhoConvertedIt() {
        for (long seed : new long[]{ALICE_DARK, ALICE_LIGHT}) {
            Game g = start(deck("a", "2_143"), deck("b", "2_143"), seed);
            toFirstTurn(g);
            assertEquals(1, g.state().getTopLocations().size());
            String owner = location(g, "2_143").getOwner();
            assertEquals("seed " + seed, 3f, generation(g, owner) - generation(g, g.state().getOpponent(owner)), 0.001f);
        }
    }

    @Test
    public void TheOtherSidesIconsOnACardAreTheOpponentsIcons() {
        for (long seed : new long[]{ALICE_DARK, ALICE_LIGHT})
            for (String player : List.of(A, B)) {
                // Sleen (Dark) absorbs one Light Side icon present: the opponent's
                Game dark = start(deck("a", "2_143", "4_111"), deck("b", "12_176", "4_111"), seed);
                assertOpponentLosesAnIcon(dark, player, "4_111", "12_176");
                // Nudj (Light) absorbs one Dark Side icon present: the opponent's
                Game light = start(deck("a", "1_138", "4_5"), deck("b", "1_129", "4_5"), seed);
                assertOpponentLosesAnIcon(light, player, "4_5", "1_129");
            }
    }

    static void assertOpponentLosesAnIcon(Game g, String player, String creature, String site) {
        toFirstTurn(g);
        String opponent = g.state().getOpponent(player);
        float mine = generation(g, player), theirs = generation(g, opponent);
        place(g, player, creature, location(g, site));
        assertEquals(creature + " " + player, mine, generation(g, player), 0.001f);
        assertEquals(creature + " " + player, theirs - 1, generation(g, opponent), 0.001f);
    }

    @Test
    public void AnIconNamedAfterTheCardsOwnSideIsItsPlayersIcon() {
        // Daughter Of Skywalker (Light) adds one Light Side icon at an exterior site
        for (long seed : new long[]{ALICE_DARK, ALICE_LIGHT})
            for (String player : List.of(A, B)) {
                Game g = start(deck("a", "1_138", "8_8"), deck("b", "1_130", "8_8"), seed);
                toFirstTurn(g);
                String opponent = g.state().getOpponent(player);
                float mine = generation(g, player), theirs = generation(g, opponent);
                place(g, player, "8_8", location(g, "1_130"));
                assertEquals(mine + 1, generation(g, player), 0.001f);
                assertEquals(theirs, generation(g, opponent), 0.001f);
            }
    }

    @Test
    public void AJediMasterIconGivesForceToTheCharactersOwnPlayer() {
        for (long seed : new long[]{ALICE_DARK, ALICE_LIGHT})
            for (String player : List.of(A, B)) {
                Game g = start(deck("a", "2_143", "10_51"), deck("b", "12_176", "10_51"), seed);
                toFirstTurn(g);
                String opponent = g.state().getOpponent(player);
                float mine = generation(g, player), theirs = generation(g, opponent);
                place(g, player, "10_51", location(g, "12_176"));
                assertEquals(mine + 1, generation(g, player), 0.001f);
                assertEquals(theirs, generation(g, opponent), 0.001f);
            }
    }

    @Test
    public void LightVsDarkIconsAreUnchanged() {
        // Light Kessel: 2 Dark Side icons and 1 Light Side icon, whoever deployed it
        Game g = start(deck("a", "2_143"), deck("b", "1_126"), ALICE_DARK);
        toFirstTurn(g);
        var q = g.game.getModifiersQuerying();
        assertEquals(2f, q.getForceGenerationFromLocation(g.state(), location(g, "1_126"), A), 0.001f);
        assertEquals(1f, q.getForceGenerationFromLocation(g.state(), location(g, "1_126"), B), 0.001f);
        assertEquals(3f, q.getForceGenerationFromLocation(g.state(), location(g, "2_143"), A), 0.001f);
        assertEquals(0f, q.getForceGenerationFromLocation(g.state(), location(g, "2_143"), B), 0.001f);
    }

    @Test
    public void UniquenessIsPerPlayer() {
        // Jawa Pack (a unique Effect) on alice's side does not block bob's copy
        Game g = start(deck("a", "2_143", "1_219"), deck("b", "12_176", "1_219"), ALICE_DARK);
        toFirstTurn(g);
        PhysicalCard alices = null, bobs = null;
        for (PhysicalCard c : g.state().getAllPermanentCards())
            if (c.getBlueprintId(true).equals("1_219")) {
                if (c.getOwner().equals(A)) alices = c; else bobs = c;
            }
        assertNotNull(alices);
        assertNotNull(bobs);
        g.state().removeCardsFromZone(List.of(alices));
        g.state().addCardToZone(alices, com.gempukku.swccgo.common.Zone.SIDE_OF_TABLE, A);
        assertTrue("alice's copy is on the table", alices.getZone().isInPlay());
        assertFalse("bob may still deploy his own copy",
                g.game.getModifiersQuerying().isUniquenessOnTableLimitReached(g.state(), bobs));
    }
    /**
     * Both players' claims tie (Bill 2026-11-07): a coin toss with the game's seeded random decides who goes first. Over
     * a range of seeds the toss must go both ways, to both seats and to both players, and the same seed must give the
     * same result.
     */
    static void assertTieDecidedByCoinToss(String startA, String startB) {
        java.util.Set<String> winners = new java.util.HashSet<>();
        java.util.Set<Boolean> darkSeatWon = new java.util.HashSet<>();
        for (long seed = 1; seed <= 12; seed++) {
            Game g = start(deck("a", startA), deck("b", startB), seed);
            toFirstTurn(g);
            String winner = g.state().getFirstTurnCoinTossWinner();
            assertNotNull("seed " + seed + "\n" + log(g), winner);
            assertEquals("seed " + seed + "\n" + log(g), winner, g.state().getCurrentPlayerId());
            assertTrue(log(g), logHas(g, "the claims tie; a coin toss decides who goes first: " + winner + " wins the toss"));
            assertTrue(log(g), logHas(g, winner + " goes first"));
            assertFalse(log(g), logHas(g, "they cancel"));
            // the seeded outcome is reproducible
            Game again = start(deck("a", startA), deck("b", startB), seed);
            toFirstTurn(again);
            assertEquals("seed " + seed, winner, again.state().getFirstTurnCoinTossWinner());
            assertEquals("seed " + seed, winner, again.state().getCurrentPlayerId());
            winners.add(winner);
            darkSeatWon.add(winner.equals(g.state().getDarkPlayer()));
        }
        assertEquals("both players win the toss for some seed", 2, winners.size());
        assertEquals("both seats win the toss for some seed", 2, darkSeatWon.size());
    }

    @Test
    public void BothStartingAtDeathStarTieSoACoinTossDecides() {
        // the second Death Star converts the first (PC rules); each claimed the first turn for the other player
        assertTieDecidedByCoinToss("2_143", "2_143");
    }

    @Test
    public void BothStartingAtMassassiThroneRoomTieSoACoinTossDecides() {
        assertTieDecidedByCoinToss("1_138", "1_138");
    }

    @Test
    public void SingleClaimsMakeNoCoinToss() {
        for (long seed : new long[]{ALICE_DARK, ALICE_LIGHT}) {
            Game ds = start(deck("a", "2_143"), deck("b", "12_176"), seed);
            toFirstTurn(ds);
            assertEquals(B, ds.state().getCurrentPlayerId());
            assertNull(ds.state().getFirstTurnCoinTossWinner());
            assertFalse(log(ds), logHas(ds, "coin toss decides who goes first"));
            Game mtr = start(deck("a", "1_138"), deck("b", "5_79"), seed);
            toFirstTurn(mtr);
            assertEquals(A, mtr.state().getCurrentPlayerId());
            assertNull(mtr.state().getFirstTurnCoinTossWinner());
            assertFalse(log(mtr), logHas(mtr, "coin toss decides who goes first"));
        }
    }

    @Test
    public void NormalGamesAreUnchanged() {
        // Light vs Dark: no seating toss, Dark Side goes first unless Death Star / Massassi Throne Room says Light
        for (long seed : new long[]{ALICE_DARK, ALICE_LIGHT}) {
            Game plain = start(deck("a", "4_154"), deck("b", "5_79"), seed);
            assertFalse(plain.state().isSameSideGame());
            assertEquals(A, plain.state().getDarkPlayer());
            toFirstTurn(plain);
            assertEquals(log(plain), A, plain.state().getCurrentPlayerId());
            assertTrue(logHas(plain, "Dark Side goes first"));
            assertNull(plain.state().getFirstTurnCoinTossWinner());

            Game ds = start(deck("a", "2_143"), deck("b", "5_79"), seed);
            toFirstTurn(ds);
            assertEquals(log(ds), B, ds.state().getCurrentPlayerId());
            assertTrue(logHas(ds, "Light Side goes first"));
            assertNull(ds.state().getFirstTurnCoinTossWinner());

            Game both = start(deck("a", "2_143"), deck("b", "1_138"), seed);
            toFirstTurn(both);
            assertEquals(log(both), B, both.state().getCurrentPlayerId());
            assertNull(both.state().getFirstTurnCoinTossWinner());
            assertFalse(logHas(both, "coin toss decides who goes first"));
        }
    }

    @Test
    public void CardDetailsNameThePlayerInsteadOfTheSide() {
        Game g = start(deck("a", "2_143"), deck("b", "12_176"), ALICE_DARK);
        String[][] texts = {{"Dark side total power +2", "alice's total power +2"}, {"Dark Side: Add 1 battle destiny", "alice: Add 1 battle destiny"},
                {"Dark side may not initiate battle", "alice may not initiate battle"}, {"Each dark side battle destiny +1", "For alice: each battle destiny +1"},
                {"Attrition against dark side +1", "Attrition against alice +1"}, {"Dark Side's Force retrieval +1", "alice's Force retrieval +1"},
                {"May not modify  dark side's Force drain", "May not modify alice's Force drain"}, {"Dark side draws no battle destiny", "alice draws no battle destiny"},
                {"Dark side initiates battle for free", "alice initiates battle for free"}, {"Only affects Dark Side Death Star sites", "Only affects Dark Side Death Star sites"}, {"Power +1", "Power +1"}};
        for (String[] text : texts)
            assertEquals(text[1], g.state().nameSide(A, text[0]));
        assertEquals("for both", "Dark side total power +2", g.state().nameSide(null, "Dark side total power +2"));

        Modifier power = new TotalPowerModifier(g.state().getReserveDeck(A).get(0), Filters.any, 2, B), drains = new ForceDrainsMayNotBeReducedModifier(g.state().getReserveDeck(A).get(0), Filters.any, A, B);
        assertEquals("bob's total power +2", power.getTextWithNames(g.state(), g.game.getModifiersQuerying(), null));
        assertTrue(drains.getTextWithNames(g.state(), g.game.getModifiersQuerying(), null).matches("(alice may not reduce bob's|bob may not reduce alice's) Force drain"));

        Game other = start(deck("a", "2_143"), deck("b", "1_138"), ALICE_DARK);
        assertFalse(other.state().isSameSideGame());
        assertEquals("Dark against Light stays as it was", "Dark side total power +2", other.state().nameSide(A, "Dark side total power +2"));
    }
}
