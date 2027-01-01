package com.gempukku.swccgo.odds;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.logic.odds.OddsEvent;
import com.gempukku.swccgo.logic.odds.OddsOption;
import com.gempukku.swccgo.logic.odds.OddsPiece;
import com.gempukku.swccgo.logic.odds.OddsTable;
import com.gempukku.swccgo.logic.timing.processes.odds.OddsGameProcess;
import org.junit.Test;

import java.util.List;
import java.util.Map;

import static com.gempukku.swccgo.odds.OddsGame.DARK;
import static com.gempukku.swccgo.odds.OddsGame.LIGHT;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Never Tell Me The Odds played headless on the real game engine: the insert, Force drains, and what each card does. */
public class OddsTableTests {
    private static final String HAN = "1_11", LEIA = "1_17", JANSE = "8_6", SCOUT = "8_10", R4_E1 = "1_25", R5_D4 = "2_15", EIGHT_D8 = "6_1", C_3PO = "1_5";
    private static final String ODDS = "4_27", PLAN = "8_35", A280 = "8_84", MESS = "2_57", WILDERNESS = "8_57", NABRUN = "1_97", GRENADE = "3_73";
    private static final String VADER = "1_168", TARKIN = "1_179", NAVY = "8_107", R4_M9 = "1_193", R5_A2 = "2_101";
    private static final String LUKE = "9_24", ARTOO = "6_3", R2_D2 = "2_14", LIN = "1_18", MINE = "1_162", EMPEROR = "9_109", TECH = "2_105", LIN_DARK = "1_186", MINE_DARK = "1_322";
    private static final String TO_1 = "4_114", ORDER = "8_118", RIFLE = "1_311", SNIPER = "2_139", STOMACH = "8_135", ELIS = "1_243", TRAP = "2_124";

    /**
     * A game laid out for a test: Han Solo with R4-E1 and Grand Moff Tarkin with R4-M9 at the middle site, no Battle Plan
     * or Battle Order (a test that wants the cost of a Force drain puts one back), and empty hands. The Dark player is
     * asked how much to activate.
     */
    private static OddsGame fresh() {
        OddsGame game = new OddsGame(5);
        game.piece(LIGHT, HAN, OddsTable.MIDDLE);
        game.piece(LIGHT, R4_E1, OddsTable.MIDDLE);
        game.piece(DARK, TARKIN, OddsTable.MIDDLE);
        game.piece(DARK, R4_M9, OddsTable.MIDDLE);
        game.noPlan();
        game.hand(LIGHT);
        game.hand(DARK);
        assertEquals("activate", game.table.getAsk(DARK));
        return game;
    }

    /** The same, where this player is asked how much to activate: the moment to lay the table and the hands out. */
    private static OddsGame before(String seat) {
        OddsGame game = fresh();
        game.until(seat, "activate");
        return game;
    }

    /** Activates nothing and comes to this player's turn, with what has been laid out. */
    private static void go(OddsGame game, String seat) {
        assertEquals("activate", game.table.getAsk(seat));
        game.answer(seat, 0);
        game.until(seat, "turn");
    }

    /** At this player's turn after nothing was activated, with empty hands. */
    private static OddsGame turnOf(String seat) {
        OddsGame game = before(seat);
        go(game, seat);
        return game;
    }

    private static OddsOption option(OddsGame game, String seat, String action, String blueprintId, int target) {
        for (OddsOption option : game.table.getOptions(seat))
            if (option.action().equals(action) && (blueprintId == null || option.card() != null && option.card().blueprintId().equals(blueprintId)) && (target == 0 || option.target() == target))
                return option;
        throw new AssertionError(seat + " can't " + action + " " + blueprintId + " on " + target + ": " + game.table.getOptions(seat));
    }

    private static void answer(OddsGame game, String seat, OddsOption option) {
        game.answer(seat, game.table.getOptions(seat).indexOf(option));
    }

    // ---- the decks and the table

    @Test
    public void theDecksAreOfOneSizeWithSixInserts() {
        for (OddsDecks.Entry deck : OddsDecks.get().all()) {
            assertEquals(34, deck.getCards().size());
            int inserts = 0, plans = 0;
            for (String card : deck.getCards()) {
                SwccgCardBlueprint blueprint = OddsGame.LIBRARY.getSwccgoCardBlueprint(card);
                assertNotNull(card, blueprint);
                assertEquals(card, deck.getSide(), blueprint.getSide());
                inserts += card.equals(ODDS) || card.equals(TO_1) ? 1 : 0;
                plans += card.equals(PLAN) || card.equals(ORDER) ? 1 : 0;
            }
            assertEquals(6, inserts);
            assertEquals("Battle Plan and Battle Order are out of the decks", 0, plans);
        }
    }

    @Test
    public void theSitesHaveTheirPrintedForceIcons() {
        for (int site = 0; site < OddsTable.SITES; site++) {
            SwccgCardBlueprint blueprint = OddsGame.LIBRARY.getSwccgoCardBlueprint(OddsTable.SITE_CARDS[site]);
            assertEquals(OddsTable.SITE_NAMES[site], OddsTable.ICONS[site][0], blueprint.getIconCount(Icon.LIGHT_FORCE));
            assertEquals(OddsTable.SITE_NAMES[site], OddsTable.ICONS[site][1], blueprint.getIconCount(Icon.DARK_FORCE));
            assertTrue(blueprint.getTitle(), blueprint.getTitle().endsWith(OddsTable.SITE_NAMES[site]));
        }
    }

    @Test
    public void theGameBeginsWithNobodyOnTable() {
        OddsGame game = new OddsGame(9);
        for (String seat : List.of(LIGHT, DARK)) {
            assertTrue(game.side(seat).getPieces().isEmpty());
            assertEquals(0, game.side(seat).getTotal());
            assertEquals(OddsTable.STARTING_HAND, game.state().getHand(seat).size());
            assertEquals("no insert is in a deck yet", -1, OddsTable.depth(game.state(), seat));
            assertNull(game.side(seat).getTicking());
            assertNull(game.side(seat).getPlan());
            assertEquals(6, game.table.getForceGeneration(game.side(seat)));
            // 34 cards, less the eight in hand
            assertEquals(26, game.life(seat));
        }
        assertEquals("a Force drain is free", 0, game.table.getDrainCost());
        assertEquals("the Dark Side goes first", DARK, game.asked());
    }

    @Test
    public void aFirstGameBeginsWithCardsToLearnFrom() {
        OddsGame game = new OddsGame(3, true, true, true);
        List<String> hand = game.state().getHand(LIGHT).stream().map(card -> card.getBlueprintId(true)).sorted().toList();
        assertEquals(List.of(EIGHT_D8, R5_D4, R4_E1, SCOUT, ODDS, LIN, MINE, WILDERNESS).stream().sorted().toList(), hand);
    }

    // ---- the insert

    @Test
    public void theInsertComesUpWhenForceIsActivated() {
        OddsGame game = fresh();
        game.piece(LIGHT, R5_D4, 1);
        game.insertAt(DARK, 2);
        int life = game.life(DARK);
        game.answer(DARK, 3);
        OddsEvent insert = game.last("insert");
        assertNotNull(insert);
        assertEquals(DARK, insert.getExtra().get("loser"));
        assertEquals(4, insert.getExtra().get("amount"));
        assertEquals(Map.of(DARK, 5, LIGHT, 9), insert.getExtra().get("totals"));
        assertNull("it is lost", game.side(LIGHT).getTicking());
        assertEquals("lose", game.table.getAsk(DARK));
        game.choose(DARK, "loseAll", null);
        assertEquals(life - 4, game.life(DARK));
        assertEquals(4, game.table.getLost(DARK, "insert"));
        // the third Force is activated after it
        game.until(DARK, "turn");
        assertEquals(3, game.state().getForcePile(DARK).size());
    }

    @Test
    public void theInsertComesUpWhenDestinyIsDrawn() {
        OddsGame game = before(DARK);
        game.piece(LIGHT, R5_D4, 1);
        game.hand(DARK, ELIS);
        game.force(DARK, 5);
        go(game, DARK);
        game.top(DARK, 2);
        game.insertAt(DARK, 1);
        game.choose(DARK, "transport", ELIS);
        assertTrue(game.last("insert").getId() > game.last("destiny").getId());
        assertEquals("the insert before the destiny is used", "lose", game.table.getAsk(DARK));
    }

    @Test
    public void theInsertComesUpWhenForceIsLostFromTheReserveDeck() {
        OddsGame game = before(LIGHT);
        game.piece(LIGHT, SCOUT, 0);
        game.piece(LIGHT, R5_D4, 1);
        go(game, LIGHT);
        game.insertAt(DARK, 1);
        assertNull(game.last("insert"));
        // the one Force of the drain can only come from the Reserve Deck, so nothing is asked about it
        game.choose(LIGHT, "drain", null, 0);
        assertEquals(1, game.table.getLost(DARK, "drain"));
        assertNotNull("the next card came up", game.last("insert"));
        assertEquals("and what the insert takes is asked", "lose", game.table.getAsk(DARK));
    }

    @Test
    public void upToTheThreeLowestNumbersAreTotaled() {
        OddsGame game = fresh();
        assertEquals("Han 1 and R4-E1 4", 5, game.side(LIGHT).getTotal());
        game.piece(LIGHT, R5_D4, 0);
        assertEquals("three: every one counts", 9, game.side(LIGHT).getTotal());
        game.piece(LIGHT, EIGHT_D8, 0);
        assertEquals("four: the 5 does not count", 9, game.side(LIGHT).getTotal());
        assertEquals(3, game.side(LIGHT).getCounted().size());
        game.piece(LIGHT, LEIA, 2);
        assertEquals("another 1 pushes a 4 out", 6, game.side(LIGHT).getTotal());
        game.clear(LIGHT);
        assertEquals(0, game.side(LIGHT).getTotal());
    }

    @Test
    public void aMissingCharacterDoesNotCount() {
        OddsGame game = fresh();
        OddsPiece droid = game.piece(LIGHT, R5_D4, 0);
        assertEquals(9, game.side(LIGHT).getTotal());
        droid.setMissing(true);
        assertEquals(5, game.side(LIGHT).getTotal());
        // with four out, a low number gone missing makes the total higher
        game.piece(LIGHT, EIGHT_D8, 0);
        game.piece(LIGHT, R4_E1, 0);
        assertEquals(9, game.side(LIGHT).getTotal());
        game.side(LIGHT).getPieces().get(0).setMissing(true);
        assertEquals("Han, the 1, is missing", 13, game.side(LIGHT).getTotal());
    }

    @Test
    public void aTieCostsNobodyForce() {
        OddsGame game = fresh();
        game.insertAt(DARK, 1);
        int light = game.life(LIGHT), dark = game.life(DARK);
        game.answer(DARK, 2);
        assertEquals(0, game.last("insert").getExtra().get("amount"));
        assertNull(game.last("insert").getExtra().get("loser"));
        game.until(DARK, "turn");
        assertEquals(light, game.life(LIGHT));
        assertEquals(dark, game.life(DARK));
    }

    @Test
    public void theOwnerLosesForceWhenTheOwnersTotalIsLower() {
        OddsGame game = fresh();
        game.piece(DARK, R5_A2, 1);
        game.insertAt(DARK, 1);
        game.answer(DARK, 1);
        assertEquals("Light's insert, in Dark's deck", LIGHT, game.last("insert").getExtra().get("loser"));
        assertEquals("lose", game.table.getAsk(LIGHT));
        assertEquals(4, game.last("insert").getExtra().get("amount"));
    }

    @Test
    public void anInsertFromHandGoesIntoTheOtherDeckOneAtATime() {
        OddsGame game = before(LIGHT);
        game.hand(LIGHT, ODDS, ODDS);
        go(game, LIGHT);
        assertNull(game.side(LIGHT).getTicking());
        game.choose(LIGHT, "insert", ODDS);
        assertNotNull(game.side(LIGHT).getTicking());
        assertTrue("shuffled in, not on top", OddsTable.depth(game.state(), DARK) >= 1);
        assertEquals("it is not Life Force of the deck it is in", 0, game.state().getReserveDeck(DARK).stream().filter(PhysicalCard::isInserted).count());
        assertFalse("one at a time", game.can(LIGHT, "insert", ODDS));
        assertEquals("Your insert is in their Reserve Deck already. One at a time.", OddsGameProcess.whyNot(game.table, game.state(), game.side(LIGHT), game.state().getHand(LIGHT).get(0)));
    }

    @Test
    public void everybodyKnowsTheOddsAndNobodyThePlace() {
        OddsGame game = fresh();
        assertEquals(0, OddsTable.places(game.state(), DARK));
        assertEquals(0, OddsTable.chance(game.state(), DARK, 3));
        game.insertAt(DARK, 12);
        int cards = game.state().getReserveDeck(DARK, false).size();
        // the insert is never the top card: it may be in any of the places under it
        assertEquals(cards - 1, OddsTable.places(game.state(), DARK));
        assertEquals(Math.round(100f * 3 / (cards - 1)), OddsTable.chance(game.state(), DARK, 3));
        game.insertAt(DARK, 2);
        assertEquals("where it is changes nothing", cards - 1, OddsTable.places(game.state(), DARK));
        assertEquals(100, OddsTable.chance(game.state(), DARK, cards));
        assertEquals(0, OddsTable.places(game.state(), LIGHT));
    }

    @Test
    public void aDroidAloneGivesNoForceDrainAndStopsNone() {
        OddsGame game = before(LIGHT);
        game.piece(LIGHT, R5_D4, 0);
        game.piece(LIGHT, SCOUT, 2);
        game.piece(DARK, R5_A2, 2);
        go(game, LIGHT);
        assertEquals("a droid alone does not drain", -1, game.find(LIGHT, "drain", null, 0));
        assertTrue("a droid does not stop a drain", game.find(LIGHT, "drain", null, 2) >= 0);
        assertEquals("both have presence at the middle", -1, game.find(LIGHT, "drain", null, 1));
    }

    @Test
    public void aForceDrainTakesTheOtherPlayersForceIconsAtTheSite() {
        OddsGame game = before(LIGHT);
        game.piece(LIGHT, SCOUT, 0);
        game.piece(LIGHT, SCOUT, 2);
        go(game, LIGHT);
        assertEquals("one Dark icon at Dense Forest", 1, game.table.getOptions(LIGHT).get(game.find(LIGHT, "drain", null, 0)).value());
        assertEquals("two Dark icons at Ancient Forest", 2, game.table.getOptions(LIGHT).get(game.find(LIGHT, "drain", null, 2)).value());
        int life = game.life(DARK);
        game.choose(LIGHT, "drain", null, 2);
        game.choose(DARK, "loseAll", null);
        assertEquals(life - 2, game.life(DARK));
        assertEquals("a site is drained once a turn", -1, game.find(LIGHT, "drain", null, 2));
        // and the Dark player takes the Light icons
        OddsGame other = before(DARK);
        other.piece(DARK, NAVY, 0);
        go(other, DARK);
        assertEquals("two Light icons at Dense Forest", 2, other.table.getOptions(DARK).get(other.find(DARK, "drain", null, 0)).value());
    }

    @Test
    public void battlePlanOrBattleOrderOnTableMakesEveryForceDrainCostThreeForce() {
        OddsGame game = new OddsGame(5);
        game.hand(LIGHT);
        game.hand(DARK);
        game.until(LIGHT, "activate");
        game.piece(LIGHT, SCOUT, 0);
        game.force(LIGHT, 2);
        go(game, LIGHT);
        assertEquals("free without one", 0, game.table.getOptions(LIGHT).get(game.find(LIGHT, "drain", null, 0)).cost());
        game.choose(LIGHT, "end", null);
        game.until(LIGHT, "activate");
        PhysicalCard order = game.create(DARK, ORDER);
        game.state().addCardToZone(order, Zone.SIDE_OF_TABLE, DARK);
        game.side(DARK).setPlan(order);
        game.force(LIGHT, 2);
        go(game, LIGHT);
        assertEquals("not with 2 Force", -1, game.find(LIGHT, "drain", null, 0));
        game.until(LIGHT, "activate");
        game.force(LIGHT, 4);
        go(game, LIGHT);
        assertEquals(OddsTable.DRAIN_TAX, game.table.getOptions(LIGHT).get(game.find(LIGHT, "drain", null, 0)).cost());
        game.choose(LIGHT, "drain", null, 0);
        assertEquals(1, game.state().getForcePile(LIGHT).size());
    }

    @Test
    public void lostInTheWildernessCancelsAForceDrainAndMayMakeACharacterMissing() {
        OddsGame game = before(DARK);
        OddsPiece trooper = game.piece(DARK, NAVY, 0);
        game.hand(LIGHT, WILDERNESS);
        go(game, DARK);
        game.top(LIGHT, 2);
        int life = game.life(LIGHT);
        game.choose(DARK, "drain", null, 0);
        assertEquals("cancel", game.table.getAsk(LIGHT));
        game.choose(LIGHT, "cancel", WILDERNESS);
        assertEquals("no Force is lost", life, game.life(LIGHT));
        assertTrue("destiny 2 is over the one character there", trooper.isMissing());
        assertFalse("missing: no presence", game.side(DARK).hasPresence(0));
        assertEquals(WILDERNESS, game.state().getLostPile(LIGHT).get(0).getBlueprintId(true));
    }

    @Test
    public void nobodyGoesMissingUnlessDestinyIsOverTheCharactersThere() {
        OddsGame game = before(DARK);
        OddsPiece trooper = game.piece(DARK, NAVY, 0);
        game.piece(DARK, R5_A2, 0);
        game.hand(LIGHT, WILDERNESS);
        go(game, DARK);
        game.top(LIGHT, 2);
        game.choose(DARK, "drain", null, 0);
        game.choose(LIGHT, "cancel", WILDERNESS);
        assertFalse("2 is not over two characters", trooper.isMissing());
        assertNotNull(game.last("found"));
        assertNotNull(game.last("drainCanceled"));
    }

    @Test
    public void alwaysThinkingWithYourStomachLetsItsPlayerChooseWhoGoesMissing() {
        OddsGame game = before(LIGHT);
        game.clear(LIGHT);
        game.piece(LIGHT, SCOUT, 2);
        OddsPiece droid = game.piece(LIGHT, R5_D4, 2);
        game.hand(DARK, STOMACH);
        go(game, LIGHT);
        game.top(DARK, 5);
        game.choose(LIGHT, "drain", null, 2);
        game.choose(DARK, "cancel", STOMACH);
        assertEquals("missing", game.table.getAsk(DARK));
        assertEquals(2, game.table.getOptions(DARK).size());
        assertEquals(7, game.side(LIGHT).getTotal());
        answer(game, DARK, option(game, DARK, "missing", null, droid.getCard().getCardId()));
        assertTrue(droid.isMissing());
        assertEquals("the droid's 4 no longer counts", 3, game.side(LIGHT).getTotal());
        assertTrue("the scout still has presence", game.side(LIGHT).hasPresence(2));
    }

    // ---- weapons

    @Test
    public void aWeaponFiresOnceATurnAndADroidIsAlwaysHit() {
        OddsGame game = before(LIGHT);
        OddsPiece scout = game.piece(LIGHT, SCOUT, 0);
        game.attach(LIGHT, A280, scout, false);
        OddsPiece droid = game.piece(DARK, R5_A2, 1);
        OddsPiece other = game.piece(DARK, R5_A2, 1);
        go(game, LIGHT);
        game.top(LIGHT, 1);
        OddsOption shot = option(game, LIGHT, "fire", A280, droid.getCard().getCardId());
        assertEquals("the A280 is free to fire", 0, shot.cost());
        assertEquals("alone, at an adjacent site: +2", 2, shot.value());
        answer(game, LIGHT, shot);
        assertNull("destiny 1 + 2 is over 0", game.side(DARK).getPiece(droid.getCard().getCardId()));
        assertEquals("the droid is in the Lost Pile", R5_A2, game.state().getLostPile(DARK).get(0).getBlueprintId(true));
        assertFalse("once a turn", game.can(LIGHT, "fire", null));
        game.choose(LIGHT, "end", null);
        game.until(LIGHT, "activate");
        go(game, LIGHT);
        assertNotNull("and again in the next", option(game, LIGHT, "fire", A280, other.getCard().getCardId()));
    }

    @Test
    public void aShotHitsOnlyOverTheTargetsAbility() {
        OddsGame game = before(DARK);
        OddsPiece trooper = game.piece(DARK, NAVY, 2), second = game.piece(DARK, NAVY, 2);
        game.attach(DARK, RIFLE, trooper, false);
        game.attach(DARK, RIFLE, second, false);
        OddsPiece leia = game.piece(LIGHT, LEIA, 2);
        game.force(DARK, 4);
        go(game, DARK);
        game.top(DARK, 2, 3);
        int target = leia.getCard().getCardId();
        OddsOption shot = option(game, DARK, "fire", RIFLE, target);
        assertEquals("the Assault Rifle costs 2 Force to fire", 2, shot.cost());
        assertEquals("and adds 1", 1, shot.value());
        answer(game, DARK, shot);
        assertNotNull("2 + 1 is not over ability 3", game.side(LIGHT).getPiece(target));
        assertNotNull(game.last("missed"));
        assertEquals(2, game.state().getForcePile(DARK).size());
        answer(game, DARK, option(game, DARK, "fire", RIFLE, target));
        assertNull("the other trooper: 3 + 1 is over ability 3", game.side(LIGHT).getPiece(target));
    }

    @Test
    public void aRifleReachesTheNextSiteButNoFurtherAndTheA280GoesOnlyOnAScout() {
        OddsGame game = before(LIGHT);
        OddsPiece janse = game.piece(LIGHT, JANSE, 0);
        game.piece(LIGHT, R5_D4, 0);
        game.attach(LIGHT, A280, janse, false);
        OddsPiece far = game.piece(DARK, R5_A2, 2);
        game.hand(LIGHT, A280);
        game.force(LIGHT, 4);
        go(game, LIGHT);
        List<OddsOption> options = game.table.getOptions(LIGHT);
        assertTrue("nobody at Ancient Forest can be hit from Dense Forest", options.stream().noneMatch(o -> o.action().equals("fire") && o.target() == far.getCard().getCardId()));
        assertEquals("Janse adds 1; not alone, so no 2 more", 1, option(game, LIGHT, "fire", A280, 0).value());
        // Han is a warrior but no scout, and Janse has a rifle already
        assertTrue(options.stream().noneMatch(o -> o.action().equals("deploy") && o.card() != null && o.card().blueprintId().equals(A280)));
        assertEquals("Needs one of your scouts without a weapon.", OddsGameProcess.whyNot(game.table, game.state(), game.side(LIGHT), game.state().getHand(LIGHT).get(0)));
        game.choose(LIGHT, "end", null);
        game.until(LIGHT, "activate");
        OddsPiece scout = game.piece(LIGHT, SCOUT, 1);
        game.force(LIGHT, 4);
        go(game, LIGHT);
        assertEquals(scout.getCard().getCardId(), option(game, LIGHT, "deploy", A280, 0).target());
        assertEquals(2, option(game, LIGHT, "deploy", A280, 0).cost());
    }

    @Test
    public void hanAddsOneWithSorryAboutTheMessOnly() {
        OddsGame game = fresh();
        OddsPiece han = game.side(LIGHT).getPieces().get(0);
        assertTrue(han.isHan());
        game.attach(LIGHT, A280, han, false);
        OddsPiece tarkin = game.side(DARK).getPieces().get(0);
        assertEquals(1, OddsGameProcess.bonus(game.side(LIGHT), han, tarkin, game.create(LIGHT, MESS)));
        assertEquals(0, OddsGameProcess.bonus(game.side(LIGHT), han, tarkin, game.create(DARK, SNIPER)));
    }

    @Test
    public void nobodyInsertsInTheFirstTurnOfTheGame() {
        OddsGame game = new OddsGame(5);
        game.hand(DARK, TO_1);
        game.answer(DARK, 0);
        game.until(DARK, "turn");
        assertEquals(1, game.table.getTurn());
        assertFalse(game.can(DARK, "insert", TO_1));
        assertEquals("Not in the first turn of the game: they have had no chance to deploy.", OddsGameProcess.whyNot(game.table, game.state(), game.side(DARK), game.state().getHand(DARK).get(0)));
        game.choose(DARK, "end", null);
        game.hand(LIGHT, ODDS);
        game.until(LIGHT, "turn");
        assertTrue("the second player may, in the second turn", game.can(LIGHT, "insert", ODDS));
    }

    // ---- who is who: numbers, ability, both

    @Test
    public void theFirstThreeCharactersAddToATotalAndAfterThatALowNumberPullsItDown() {
        OddsGame game = new OddsGame(5);
        assertEquals(0, game.side(LIGHT).getTotal());
        game.piece(LIGHT, EIGHT_D8, 0);
        assertEquals(5, game.side(LIGHT).getTotal());
        game.piece(LIGHT, R5_D4, 0);
        game.piece(LIGHT, R4_E1, 0);
        assertEquals(13, game.side(LIGHT).getTotal());
        game.piece(LIGHT, HAN, 0);
        assertEquals("Han Solo is a 1: 1 + 4 + 4", 9, game.side(LIGHT).getTotal());
    }

    @Test
    public void lukeAndTheEmperorAndTechMorHaveAHighNumberAndAbility() {
        OddsGame game = new OddsGame(5);
        OddsPiece luke = game.piece(LIGHT, LUKE, 0), emperor = game.piece(DARK, EMPEROR, 2), tech = game.piece(DARK, TECH, 2);
        for (OddsPiece star : List.of(luke, emperor, tech)) {
            assertEquals(star.getTitle(), 6, star.getDestiny());
            assertTrue(star.getTitle(), star.getAbility() >= 1);
        }
        assertTrue(game.table.controls(game.side(LIGHT), 0));
        assertEquals("deploys -3 to Endor", 5, OddsPiece.deployCost(luke.getCard()));
    }

    @Test
    public void artooAndR2D2UseTheirHigherNumberAndAreOneDroid() {
        OddsGame game = before(LIGHT);
        OddsPiece artoo = game.piece(LIGHT, ARTOO, 0);
        assertEquals("1 or 6", 6, artoo.getDestiny());
        assertEquals("2 or 5", 5, OddsPiece.destiny(game.create(LIGHT, R2_D2)));
        assertFalse("not on R2-D2", artoo.canBeTrapped());
        game.hand(LIGHT, R2_D2);
        game.force(LIGHT, 6);
        go(game, LIGHT);
        assertFalse(game.can(LIGHT, "deploy", R2_D2));
        assertEquals("R2-D2 is on table already: Artoo and R2-D2 are the same droid.", OddsGameProcess.whyNot(game.table, game.state(), game.side(LIGHT), game.state().getHand(LIGHT).get(0)));
    }

    @Test
    public void theEmperorNeverDeploysOrMovesToASiteTheyOccupy() {
        OddsGame game = before(DARK);
        game.piece(LIGHT, SCOUT, 0);
        game.piece(LIGHT, R5_D4, 2);
        game.hand(DARK, EMPEROR);
        game.force(DARK, 6);
        go(game, DARK);
        assertEquals("not where a scout is", -1, game.find(DARK, "deploy", EMPEROR, 0));
        assertEquals("nor at the middle, where Han Solo is", -1, game.find(DARK, "deploy", EMPEROR, 1));
        assertTrue("a droid alone occupies nothing", game.find(DARK, "deploy", EMPEROR, 2) >= 0);
        game.choose(DARK, "deploy", EMPEROR, 2);
        assertTrue(game.table.getOptions(DARK).stream().noneMatch(o -> o.action().equals("move") && o.card() != null && o.card().blueprintId().equals(EMPEROR)));
    }

    // ---- Timer Mine

    @Test
    public void aTimerMineGoesWhereAMiningDroidIsAndExplodesAtTheBeginningOfTheNextTurn() {
        OddsGame game = before(LIGHT);
        game.hand(LIGHT, MINE);
        go(game, LIGHT);
        assertFalse("no mining droid", game.can(LIGHT, "deploy", MINE));
        assertEquals("Needs one of your mining droids (LIN) on table: it goes at that site.", OddsGameProcess.whyNot(game.table, game.state(), game.side(LIGHT), game.state().getHand(LIGHT).get(0)));
        game.choose(LIGHT, "end", null);
        game.until(LIGHT, "activate");
        game.piece(LIGHT, LIN, 1);
        go(game, LIGHT);
        assertEquals("only at the site of the droid", -1, game.find(LIGHT, "deploy", MINE, 0));
        game.choose(LIGHT, "deploy", MINE, 1);
        assertEquals(1, game.table.getMines().size());
        game.choose(LIGHT, "end", null);
        assertEquals("nothing in their turn", 2, game.side(DARK).getAt(1).size());
        game.until(DARK, "turn");
        // Light's next turn begins: destiny 1, so one of the two is lost, and its owner chooses which
        game.top(LIGHT, 1);
        game.choose(DARK, "end", null);
        assertEquals("mine", game.table.getAsk(DARK));
        assertEquals(2, game.table.getOptions(DARK).size());
        game.choose(DARK, "mine", TARKIN);
        assertEquals(1, game.side(DARK).getAt(1).size());
        assertEquals(R4_M9, game.side(DARK).getAt(1).get(0).getCard().getBlueprintId(true));
        assertTrue("the mine is lost too", game.table.getMines().isEmpty());
        assertEquals("their own there are not touched", 3, game.side(LIGHT).getAt(1).size());
    }

    @Test
    public void aMineWithAHighDestinyTakesEverybodyThere() {
        OddsGame game = before(DARK);
        game.piece(DARK, LIN_DARK, 1);
        game.hand(DARK, MINE_DARK);
        go(game, DARK);
        game.choose(DARK, "deploy", MINE_DARK, 1);
        game.choose(DARK, "end", null);
        game.until(LIGHT, "turn");
        game.choose(LIGHT, "end", null);
        game.top(DARK, 5);
        game.until(DARK, "activate");
        assertTrue("Han Solo and R4-E1: both, and nobody is asked", game.side(LIGHT).getAt(1).isEmpty());
    }

    @Test
    public void aMiningDroidDefusesAMineAtItsSiteForOneForce() {
        OddsGame game = before(DARK);
        game.piece(DARK, LIN_DARK, 1);
        game.hand(DARK, MINE_DARK);
        go(game, DARK);
        game.choose(DARK, "deploy", MINE_DARK, 1);
        game.choose(DARK, "end", null);
        game.until(LIGHT, "activate");
        game.force(LIGHT, 1);
        go(game, LIGHT);
        assertFalse("no mining droid of their own there", game.can(LIGHT, "defuse", null));
        game.choose(LIGHT, "end", null);
        game.until(LIGHT, "activate");
        assertTrue("it went off meanwhile", game.table.getMines().isEmpty());
        // again, with a LIN droid there
        game.piece(DARK, LIN_DARK, 0);
        game.piece(LIGHT, LIN, 0);
        game.until(DARK, "activate");
        game.hand(DARK, MINE_DARK);
        go(game, DARK);
        game.choose(DARK, "deploy", MINE_DARK, 0);
        game.choose(DARK, "end", null);
        game.until(LIGHT, "activate");
        game.force(LIGHT, 1);
        go(game, LIGHT);
        game.choose(LIGHT, "defuse", null);
        assertTrue(game.table.getMines().isEmpty());
        assertEquals(0, game.state().getForcePile(LIGHT).size());
        assertEquals(1, game.side(LIGHT).getAt(0).size());
    }

    // ---- the odds

    @Test
    public void activatingShowsTheChanceThatTheInsertComesUp() {
        OddsGame game = fresh();
        game.insertAt(DARK, 9);
        int places = OddsTable.places(game.state(), DARK);
        List<OddsOption> options = game.table.getOptions(DARK);
        // the ask was made before the insert went in: ask again
        game.answer(DARK, 0);
        game.until(DARK, "activate");
        options = game.table.getOptions(DARK);
        assertEquals(0, options.get(0).by());
        assertEquals(Math.round(100f * 4 / places), options.get(4).by());
        assertTrue(options.get(4).detail(), options.get(4).detail().endsWith("% that the insert comes up"));
    }

    // ---- Program Trap

    @Test
    public void programTrapExplodesOnADestinyThatMatchesTheCharactersThere() {
        OddsGame game = before(DARK);
        OddsPiece droid = game.piece(LIGHT, R5_D4, 0);
        game.piece(LIGHT, SCOUT, 0);
        OddsPiece threepio = game.piece(LIGHT, C_3PO, 2);
        game.hand(DARK, TRAP, TRAP, ELIS);
        game.force(DARK, 6);
        go(game, DARK);
        List<OddsOption> options = game.table.getOptions(DARK);
        assertTrue("not on C-3PO", options.stream().noneMatch(o -> o.action().equals("deploy") && o.target() == threepio.getCard().getCardId()));
        OddsOption theirs = option(game, DARK, "deploy", TRAP, droid.getCard().getCardId());
        assertEquals("2 Force on their droid", 2, theirs.cost());
        assertEquals("1 Force on the own R4-M9", 1, option(game, DARK, "deploy", TRAP, game.side(DARK).getPieces().get(1).getCard().getCardId()).cost());
        answer(game, DARK, theirs);
        assertNotNull(droid.getTrap());
        assertFalse("unique: one on table", game.can(DARK, "deploy", TRAP));
        assertEquals("Program Trap is unique (\u2022) and on table already.", OddsGameProcess.whyNot(game.table, game.state(), game.side(DARK), game.state().getHand(DARK).get(0)));
        // a destiny of 2, for the two characters at Dense Forest
        game.top(DARK, 2);
        game.choose(DARK, "transport", ELIS);
        assertNotNull(game.last("explode"));
        assertTrue("everybody there is lost", game.side(LIGHT).getAt(0).isEmpty());
        assertTrue("Program Trap goes to its owner's Lost Pile", game.state().getLostPile(DARK).stream().anyMatch(card -> card.getBlueprintId(true).equals(TRAP)));
        assertNotNull(game.side(LIGHT).getPiece(threepio.getCard().getCardId()));
    }

    @Test
    public void programTrapDoesNothingOnAnyOtherNumber() {
        OddsGame game = before(DARK);
        OddsPiece droid = game.piece(LIGHT, R5_D4, 0);
        game.attach(DARK, TRAP, droid, true);
        game.hand(DARK, ELIS);
        game.force(DARK, 6);
        go(game, DARK);
        game.top(DARK, 3);
        game.choose(DARK, "transport", ELIS);
        assertNull(game.last("explode"));
        assertNotNull(game.side(LIGHT).getPiece(droid.getCard().getCardId()));
    }

    // ---- relocating

    @Test
    public void nabrunLeidsRelocatesForTheDestinyDrawnInForce() {
        OddsGame game = before(LIGHT);
        game.hand(LIGHT, NABRUN);
        game.force(LIGHT, 5);
        go(game, LIGHT);
        game.top(LIGHT, 3);
        game.choose(LIGHT, "transport", NABRUN, 2);
        assertEquals("pay", game.table.getAsk(LIGHT));
        game.choose(LIGHT, "pay", null);
        assertEquals("from the middle straight to Ancient Forest", 2, game.side(LIGHT).getAt(2).size());
        assertEquals(2, game.state().getForcePile(LIGHT).size());
        assertTrue("a Used Interrupt", game.state().getUsedPile(LIGHT).stream().anyMatch(card -> card.getBlueprintId(true).equals(NABRUN)));
    }

    @Test
    public void withoutTheForceTheInterruptIsLostAndNobodyMoves() {
        OddsGame game = before(DARK);
        game.hand(DARK, ELIS);
        game.force(DARK, 2);
        go(game, DARK);
        game.top(DARK, 3);
        game.choose(DARK, "transport", ELIS, 0);
        assertEquals(2, game.side(DARK).getAt(1).size());
        assertEquals(ELIS, game.state().getLostPile(DARK).get(0).getBlueprintId(true));
        assertEquals("nothing was paid", 2, game.state().getForcePile(DARK).size());
        assertNotNull(game.last("transportFailed"));
    }

    @Test
    public void theOtherPlayerMayRelocateBeforeTheControlPhase() {
        OddsGame game = fresh();
        game.hand(LIGHT, NABRUN);
        game.answer(DARK, 0);
        assertEquals("before", game.table.getAsk(LIGHT));
        assertTrue(game.can(LIGHT, "transport", NABRUN));
        game.answer(LIGHT, game.table.getOptions(LIGHT).size() - 1);
        assertEquals("turn", game.table.getAsk(DARK));
    }

    // ---- deploying, moving, drawing

    @Test
    public void aUniqueCharacterIsOnTableOnce() {
        OddsGame game = before(LIGHT);
        game.hand(LIGHT, HAN, R4_E1);
        game.force(LIGHT, 6);
        go(game, LIGHT);
        assertFalse("Han Solo is on table", game.can(LIGHT, "deploy", HAN));
        assertEquals("Han Solo is unique (\u2022): one on table at a time.", OddsGameProcess.whyNot(game.table, game.state(), game.side(LIGHT), game.state().getHand(LIGHT).get(0)));
        assertTrue("R4-E1 is not unique", game.can(LIGHT, "deploy", R4_E1));
        assertNull(OddsGameProcess.whyNot(game.table, game.state(), game.side(LIGHT), game.state().getHand(LIGHT).get(1)));
        game.choose(LIGHT, "deploy", R4_E1, 0);
        assertEquals(1, game.side(LIGHT).getAt(0).size());
        assertEquals("deploy cost 1", 5, game.state().getForcePile(LIGHT).size());
        assertEquals("deploy", game.table.getPhase());
    }

    @Test
    public void aCardThatCostsMoreThanTheForcePileSaysSo() {
        OddsGame game = before(DARK);
        game.hand(DARK, VADER);
        game.force(DARK, 5);
        go(game, DARK);
        assertFalse(game.can(DARK, "deploy", VADER));
        assertEquals("Needs 6 Force. You have 5.", OddsGameProcess.whyNot(game.table, game.state(), game.side(DARK), game.state().getHand(DARK).get(0)));
    }

    @Test
    public void aCharacterMovesOnceATurnToTheNextSiteForOneForce() {
        OddsGame game = before(LIGHT);
        game.force(LIGHT, 3);
        go(game, LIGHT);
        OddsPiece han = game.side(LIGHT).getPieces().get(0);
        OddsOption move = game.table.getOptions(LIGHT).stream().filter(o -> o.action().equals("move") && o.by() == han.getCard().getCardId() && o.site() == 0).findFirst().orElseThrow();
        assertEquals(1, move.cost());
        answer(game, LIGHT, move);
        assertEquals(0, han.getSite());
        assertEquals(2, game.state().getForcePile(LIGHT).size());
        assertTrue("not again this turn", game.table.getOptions(LIGHT).stream().noneMatch(o -> o.action().equals("move") && o.by() == han.getCard().getCardId()));
        assertTrue("Han controls Dense Forest now", game.table.controls(game.side(LIGHT), 0));
        assertEquals("move", game.table.getPhase());
    }

    @Test
    public void afterMovingNothingIsDeployed() {
        OddsGame game = before(LIGHT);
        game.hand(LIGHT, R4_E1);
        game.force(LIGHT, 3);
        go(game, LIGHT);
        assertTrue(game.can(LIGHT, "deploy", R4_E1));
        answer(game, LIGHT, option(game, LIGHT, "move", null, 0));
        assertFalse(game.can(LIGHT, "deploy", R4_E1));
        assertEquals("Your deploy phase is over this turn.", OddsGameProcess.whyNot(game.table, game.state(), game.side(LIGHT), game.state().getHand(LIGHT).get(0)));
    }

    @Test
    public void cardsAreDrawnFromTheForcePileAndAreNoLifeForceInHand() {
        OddsGame game = before(DARK);
        game.force(DARK, 2);
        go(game, DARK);
        int life = game.life(DARK);
        game.choose(DARK, "draw", null);
        assertEquals(1, game.state().getHand(DARK).size());
        assertEquals(1, game.state().getForcePile(DARK).size());
        assertEquals(life - 1, game.life(DARK));
    }

    @Test
    public void forceIsLostFromHandOrFromTheTopOfAPile() {
        OddsGame game = before(LIGHT);
        game.piece(LIGHT, SCOUT, 2);
        game.hand(DARK, R5_A2);
        game.force(DARK, 1);
        go(game, LIGHT);
        int life = game.life(DARK);
        game.choose(LIGHT, "drain", null, 2);
        assertEquals("the Reserve Deck, all from it, the Force Pile, and the card in hand", 4, game.table.getOptions(DARK).size());
        game.choose(DARK, "lose", R5_A2);
        assertEquals("a card from hand is no Life Force lost", life, game.life(DARK));
        assertEquals(0, game.state().getHand(DARK).size());
        game.choose(DARK, "lose", null, 1);
        assertEquals(life - 1, game.life(DARK));
        assertEquals(0, game.state().getForcePile(DARK).size());
    }

    // ---- the end

    @Test
    public void theLastLifeForceLostEndsTheGame() {
        OddsGame game = before(LIGHT);
        game.piece(LIGHT, SCOUT, 2);
        go(game, LIGHT);
        for (PhysicalCard card : new java.util.ArrayList<>(game.state().getReserveDeck(DARK)))
            game.state().removeCardsFromZone(List.of(card));
        game.top(DARK, 3, 3);
        assertEquals(2, game.life(DARK));
        game.choose(LIGHT, "drain", null, 2);
        game.choose(DARK, "loseAll", null);
        assertEquals(LIGHT, game.table.getWinner());
        assertEquals("drain", game.table.getCause());
        assertEquals(LIGHT, game.game.getWinner());
    }

    @Test
    public void afterTheLastTurnMoreLifeForceWins() {
        OddsGame game = fresh();
        game.table.setMostTurns(2);
        game.state().removeCardsFromZone(List.of(game.state().getTopOfReserveDeck(DARK)));
        game.until(LIGHT, "turn");
        assertNull(game.table.getWinner());
        game.choose(LIGHT, "end", null);
        assertEquals(LIGHT, game.table.getWinner());
        assertEquals("time", game.table.getCause());
        assertTrue(game.table.getSummary(), game.table.getSummary().contains("more Life Force"));
    }

    @Test
    public void theViewShowsAHandOnlyToItsPlayerAndTheOddsToAll() {
        OddsGame game = new OddsGame(11);
        Map<String, Object> mine = OddsView.build(game.game, game.table, null, DARK, game.feedback.getAwaitingDecision(DARK));
        Map<String, Object> theirs = OddsView.build(game.game, game.table, null, LIGHT, game.feedback.getAwaitingDecision(LIGHT));
        Map<String, Object> watching = OddsView.build(game.game, game.table, null, "somebody", null);
        @SuppressWarnings("unchecked") Map<String, Object> me = ((List<Map<String, Object>>) mine.get("sides")).get(0);
        @SuppressWarnings("unchecked") Map<String, Object> asSeenByLight = ((List<Map<String, Object>>) theirs.get("sides")).get(1);
        assertEquals("the viewer's own side comes first", DARK, me.get("seat"));
        assertEquals(DARK, asSeenByLight.get("seat"));
        assertNotNull(me.get("hand"));
        assertEquals(0, me.get("places"));
        assertNull(asSeenByLight.get("hand"));
        assertEquals("the odds are no secret", 0, asSeenByLight.get("places"));
        assertEquals(OddsTable.STARTING_HAND, asSeenByLight.get("handCount"));
        assertNotNull(mine.get("decision"));
        assertNull(theirs.get("decision"));
        assertEquals("spectator", watching.get("role"));
        String json = com.alibaba.fastjson.JSON.toJSONString(mine);
        assertFalse("nobody is told where an insert is", json.contains("depth"));
        assertTrue(json.contains("\"mostTurns\":" + OddsTable.MOST_TURNS));
    }
}
