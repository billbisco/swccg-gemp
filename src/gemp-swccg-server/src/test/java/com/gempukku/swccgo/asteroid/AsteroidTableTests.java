package com.gempukku.swccgo.asteroid;

import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.logic.asteroid.AsteroidEvent;
import com.gempukku.swccgo.logic.asteroid.AsteroidTable;
import com.gempukku.swccgo.logic.asteroid.DogfightCard;
import com.gempukku.swccgo.logic.asteroid.Dogfighter;
import org.junit.Test;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static com.gempukku.swccgo.asteroid.Dogfight.DARK;
import static com.gempukku.swccgo.asteroid.Dogfight.LIGHT;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Asteroid Dogfights played headless on the real game engine: every pairing to the end, the rules, and what each card does. */
public class AsteroidTableTests {

    /** A game in which both ships have arrived, at the start of this player's turn, with nothing in either hand. */
    private static Dogfight at(String light, String dark, String active) {
        Dogfight game = new Dogfight(light, dark, 5);
        game.hand(LIGHT);
        game.hand(DARK);
        if (LIGHT.equals(active)) {
            game.top(LIGHT, 1);
            game.until(DARK, "turn");
            game.choose(DARK, "end", null);
        }
        assertEquals("activate", game.table.getAsk(active));
        game.hand(LIGHT);
        game.hand(DARK);
        return game;
    }

    private static AsteroidEvent last(Dogfight game, String type) {
        AsteroidEvent found = null;
        for (AsteroidEvent event : game.table.getEvents())
            if (event.getType().equals(type))
                found = event;
        return found;
    }

    // ---- whole games

    @Test
    public void everyPairingPlaysToTheEnd() {
        for (AsteroidShips.Entry light : AsteroidShips.get().all())
            if (light.getSide() == Side.LIGHT)
                for (AsteroidShips.Entry dark : AsteroidShips.get().opponentsOf(light)) {
                    Dogfight game = new Dogfight(light.getId(), dark.getId(), 11);
                    game.playOut();
                    assertNotNull(game.table.getSummary());
                    for (int seed = 0; seed < 4; seed++) {
                        Dogfight random = new Dogfight(light.getId(), dark.getId(), seed);
                        random.playRandomly(new Random(seed));
                        assertTrue(random.table.getTurn() <= AsteroidTable.MOST_TURNS);
                        assertEquals(random.table.getWinner(), random.game.getWinner());
                    }
                }
    }

    @Test
    public void firstGameDoesNotEndByAnAsteroidSectorAtOnce() {
        for (int seed = 0; seed < 20; seed++) {
            Dogfight game = new Dogfight("han", "fel", seed, true, true, true);
            assertTrue(game.state().getHand(LIGHT).stream().anyMatch(card -> DogfightCard.forBlueprint(card.getBlueprintId(true)) == DogfightCard.ASTEROID_FIELD_LIGHT));
            game.playOut();
            assertFalse("turn " + game.table.getTurn(), "sector".equals(game.table.getCause()) && game.table.getTurn() <= 2);
        }
    }

    // ---- the ships are as printed

    @Test
    public void shipsAreAsPrinted() {
        Set<String> seats = new HashSet<>();
        for (AsteroidShips.Entry ship : AsteroidShips.get().all()) {
            SwccgCardBlueprint blueprint = Dogfight.LIBRARY.getSwccgoCardBlueprint(ship.getShip());
            assertEquals(ship.getId(), ship.getSide(), blueprint.getSide());
            assertEquals("every ship has the same hull", 3, ship.getHull());
            assertTrue(ship.getId() + " maneuver", ship.getManeuver() >= blueprint.getManeuver());
            assertEquals(ship.getId(), 24, ship.getCards().size());
            assertTrue(seats.add(ship.getSeatId()));
            for (String card : ship.getCards())
                assertEquals(ship.getId() + " " + card, ship.getSide(), Dogfight.LIBRARY.getSwccgoCardBlueprint(card).getSide());
        }
        for (DogfightCard card : DogfightCard.values())
            assertNotNull(card.name(), Dogfight.LIBRARY.getSwccgoCardBlueprint(card.getBlueprintId()));
    }

    // ---- turns

    @Test
    public void darkGoesFirstAndTheAsteroidsComeAtOnce() {
        Dogfight game = new Dogfight("han", "fel", 3);
        assertEquals(DARK, game.asked());
        assertTrue(game.fighter(LIGHT).hasArrived() && game.fighter(DARK).hasArrived());
        game.hand(DARK);
        game.hand(LIGHT);
        game.top(LIGHT, 1);
        game.until(DARK, "turn");
        assertEquals(DARK, last(game, "asteroidDestiny").getExtra().get("target"));
    }

    @Test
    public void forceComesFromTheIconsOnTable() {
        Dogfight game = at("luke", "fel", DARK);
        assertEquals("the Big One has an icon for the Light Side only", 2, game.table.getForceGeneration(game.fighter(DARK)));
        assertEquals("Luke adds 1", 4, game.table.getForceGeneration(game.fighter(LIGHT)));
        game.sectors(3);
        assertEquals(4, game.table.getForceGeneration(game.fighter(DARK)));
        assertEquals(6, game.table.getForceGeneration(game.fighter(LIGHT)));
    }

    @Test
    public void everythingHasItsPhase() {
        Dogfight game = at("han", "fel", LIGHT);
        game.hand(LIGHT, DogfightCard.ASTEROID_FIELD_LIGHT, DogfightCard.STEADY_AIM);
        game.force(LIGHT, 2);
        game.top(DARK, 1);
        game.until(LIGHT, "turn");
        assertEquals("control", game.table.getPhase());
        assertTrue(game.can(LIGHT, "return", null));
        for (String later : new String[]{"deploy", "fire", "draw", "end"})
            assertFalse(later, game.can(LIGHT, later, null));
        game.phase(LIGHT, "deploy");
        assertTrue(game.can(LIGHT, "deploy", DogfightCard.ASTEROID_FIELD_LIGHT));
        assertFalse("the control phase is over", game.can(LIGHT, "return", null));
        game.choose(LIGHT, "deploy", DogfightCard.ASTEROID_FIELD_LIGHT);
        assertEquals("nothing else to deploy", "battle", game.table.getPhase());
        assertTrue(game.can(LIGHT, "fire", null));
        game.choose(LIGHT, "next", null);
        assertEquals("the Falcon does nothing in its move phase", "draw", game.table.getPhase());
        assertFalse(game.can(LIGHT, "fire", null));
        assertTrue(game.can(LIGHT, "draw", null) && game.can(LIGHT, "end", null));
    }

    @Test
    public void aCardThatCannotBePlayedSaysWhy() {
        Dogfight game = at("han", "fel", LIGHT);
        game.hand(LIGHT, DogfightCard.ASTEROID_FIELD_LIGHT, DogfightCard.STEADY_AIM, DogfightCard.A_FEW_MANEUVERS);
        game.top(DARK, 1);
        game.until(LIGHT, "turn");
        assertEquals(Set.of("Deploy phase", "When you fire"), new HashSet<>(game.table.getWhyNot(LIGHT).values()));
    }

    @Test
    public void maneuversMayBePlayedAtAnyTime() {
        Dogfight game = at("dash", "mianda", DARK);
        game.hand(DARK, DogfightCard.DARK_MANEUVERS, DogfightCard.DARK_MANEUVERS, DogfightCard.TALLON_ROLL);
        game.top(LIGHT, 1);
        game.until(DARK, "turn");
        game.top(DARK, 1);
        game.top(LIGHT, 2);
        game.phase(DARK, "battle");
        game.choose(DARK, "play", DogfightCard.DARK_MANEUVERS);
        assertEquals(6, game.fighter(DARK).getManeuver());
        assertFalse("not cumulative", game.can(DARK, "play", DogfightCard.DARK_MANEUVERS));
        // 1 + power 4 + maneuver 6 against 2 + power 6
        game.choose(DARK, "play", DogfightCard.TALLON_ROLL);
        assertEquals(2, game.fighter(LIGHT).getHull());
    }

    @Test
    public void aUniqueInterruptIsPlayedOnceATurn() {
        Dogfight game = at("han", "fel", DARK);
        game.hand(DARK, DogfightCard.CLOSE_CALL, DogfightCard.CLOSE_CALL);
        game.top(LIGHT, 0, 0);
        game.answer(DARK, 0);
        game.choose(DARK, "play", DogfightCard.CLOSE_CALL);
        assertEquals("the second copy does not help in the same turn", LIGHT, game.table.getWinner());
    }

    @Test
    public void theComputerKeepsADestinyThatHits() {
        Dogfight game = at("han", "mianda", LIGHT);
        game.top(DARK, 1);
        game.force(LIGHT, 2);
        game.until(LIGHT, "turn");
        game.top(LIGHT, 5, 6);
        game.choose(LIGHT, "fire", null);
        assertTrue(game.can(LIGHT, "redraw", null));
        int answer = Integer.parseInt(game.players.get(LIGHT).decide(LIGHT, game.feedback.getAwaitingDecision(LIGHT), game.state()));
        assertEquals("pass", game.table.getOptions(LIGHT).get(answer).action());
    }

    // ---- asteroid destiny

    @Test
    public void eachFurtherSectorAddsOne() {
        for (int sectors = 1; sectors <= 4; sectors++) {
            Dogfight game = at("dash", "fel", LIGHT);
            game.sectors(sectors);
            game.top(DARK, 4);
            game.until(LIGHT, "turn");
            // maneuver 4: destiny 4 is a near miss alone, and a hit with any further sector
            assertEquals(4f + sectors - 1, (Float) last(game, "asteroidDestiny").getExtra().get("total"), 0);
            assertEquals(sectors == 1 ? 3 : 2, game.fighter(LIGHT).getHull());
        }
    }

    @Test
    public void anAsteroidSectorDestroysTheShipWhateverItsHull() {
        Dogfight game = at("han", "fel", LIGHT);
        game.fighter(LIGHT).strengthen(50);
        game.fighter(LIGHT).changeManeuver("test", 50);
        game.top(DARK, 0);
        game.answer(LIGHT, 0);
        assertEquals(DARK, game.table.getWinner());
        assertEquals("sector", game.table.getCause());
        assertEquals(DARK, game.game.getWinner());
    }

    @Test
    public void blueMilkMovesAPlannedSectorAway() {
        Dogfight game = at("han", "fel", LIGHT);
        game.hand(LIGHT, DogfightCard.BLUE_MILK);
        game.top(DARK, 0, 1);
        game.answer(LIGHT, 0);
        game.choose(LIGHT, "other", DogfightCard.BLUE_MILK);
        game.until(LIGHT, "turn");
        assertNull(game.table.getWinner());
        assertEquals(3, game.fighter(LIGHT).getHull());
    }

    @Test
    public void brokenConcentrationBuriesAPlannedSector() {
        Dogfight game = at("han", "fel", DARK);
        game.hand(DARK, DogfightCard.BROKEN_CONCENTRATION);
        game.top(LIGHT, 1);
        game.until(DARK, "turn");
        game.choose(DARK, "deploy", DogfightCard.BROKEN_CONCENTRATION);
        game.choose(DARK, "end", null);
        game.top(DARK, 1);
        game.until(LIGHT, "turn");
        game.choose(LIGHT, "end", null);
        game.force(DARK, 2);
        game.force(LIGHT, 1);
        game.top(LIGHT, 0);
        game.answer(DARK, 0);
        game.choose(DARK, "concentrate", null);
        game.until(DARK, "turn");
        assertNull(game.table.getWinner());
        assertEquals("the Force is used", 0, game.state().getForcePile(DARK).size());
    }

    @Test
    public void closeCallDrawsAgainAndCloserCancelsIt() {
        Dogfight game = at("han", "fel", DARK);
        game.hand(DARK, DogfightCard.CLOSE_CALL);
        game.top(LIGHT, 0, 1);
        game.answer(DARK, 0);
        game.choose(DARK, "play", DogfightCard.CLOSE_CALL);
        assertNull(game.table.getWinner());
        assertEquals(1f, (Float) last(game, "asteroidDestiny").getExtra().get("total"), 0);

        game = at("han", "fel", DARK);
        game.hand(DARK, DogfightCard.CLOSE_CALL);
        game.hand(LIGHT, DogfightCard.CLOSER);
        game.top(LIGHT, 0, 1);
        game.answer(DARK, 0);
        game.choose(DARK, "play", DogfightCard.CLOSE_CALL);
        game.choose(LIGHT, "play", DogfightCard.CLOSER);
        assertEquals(LIGHT, game.table.getWinner());
    }

    @Test
    public void closeCallMayAlsoSpoilTheOthersLuck() {
        Dogfight game = at("dash", "fel", LIGHT);
        game.hand(DARK, DogfightCard.CLOSE_CALL);
        game.top(DARK, 1, 6);
        game.answer(LIGHT, 0);
        game.choose(DARK, "play", DogfightCard.CLOSE_CALL);
        assertEquals(2, game.fighter(LIGHT).getHull());
    }

    @Test
    public void takeEvasiveActionSubtractsThreeAndIsLost() {
        Dogfight game = at("han", "rhymer", DARK);
        game.hand(DARK, DogfightCard.TAKE_EVASIVE_ACTION);
        game.force(DARK, 1);
        game.top(LIGHT, 5);
        game.answer(DARK, 0);
        game.choose(DARK, "play", DogfightCard.TAKE_EVASIVE_ACTION);
        game.until(DARK, "turn");
        assertEquals("5 - 3 against maneuver 2", 3, game.fighter(DARK).getHull());
        assertEquals(1, game.state().getLostPile(DARK).size());
    }

    @Test
    public void theydBeCrazyAddsTwo() {
        Dogfight game = at("dash", "fel", DARK);
        game.hand(LIGHT, DogfightCard.THEYD_BE_CRAZY);
        game.force(LIGHT, 1);
        game.top(LIGHT, 6);
        game.answer(DARK, 0);
        game.choose(LIGHT, "play", DogfightCard.THEYD_BE_CRAZY);
        game.until(DARK, "turn");
        assertEquals("6 + 2 against maneuver 6", 2, game.fighter(DARK).getHull());
    }

    @Test
    public void corellianSlipLowersTheManeuverForTheTurn() {
        Dogfight game = at("dash", "fel", DARK);
        game.hand(LIGHT, DogfightCard.CORELLIAN_SLIP);
        game.top(LIGHT, 6);
        game.answer(DARK, 0);
        game.choose(LIGHT, "play", DogfightCard.CORELLIAN_SLIP);
        game.until(DARK, "turn");
        assertEquals("6 against maneuver 6 - 1", 2, game.fighter(DARK).getHull());
        game.choose(DARK, "end", null);
        assertEquals(6, game.fighter(DARK).getManeuver());
    }

    @Test
    public void maneuversWorkAfterTheDraw() {
        Dogfight game = at("dash", "fel", LIGHT);
        game.hand(LIGHT, DogfightCard.A_FEW_MANEUVERS);
        game.top(DARK, 6);
        game.answer(LIGHT, 0);
        game.choose(LIGHT, "play", DogfightCard.A_FEW_MANEUVERS);
        assertEquals("6 against maneuver 4 + 2", 3, game.fighter(LIGHT).getHull());
        assertEquals(6, game.fighter(LIGHT).getManeuver());
    }

    @Test
    public void maneuversCanBeCanceled() {
        Dogfight game = at("dash", "fel", LIGHT);
        game.hand(LIGHT, DogfightCard.A_FEW_MANEUVERS);
        game.hand(DARK, DogfightCard.TOO_FAST);
        game.top(DARK, 6);
        game.answer(LIGHT, 0);
        game.choose(LIGHT, "play", DogfightCard.A_FEW_MANEUVERS);
        game.choose(DARK, "play", DogfightCard.TOO_FAST);
        assertEquals(2, game.fighter(LIGHT).getHull());
        assertEquals("a canceled card is lost", 1, game.state().getLostPile(LIGHT).size());

        game = at("dash", "rhymer", DARK);
        game.hand(DARK, DogfightCard.DARK_MANEUVERS);
        game.hand(LIGHT, DogfightCard.DIRECT_ASSAULT);
        game.top(LIGHT, 4);
        game.answer(DARK, 0);
        game.choose(DARK, "play", DogfightCard.DARK_MANEUVERS);
        game.choose(LIGHT, "play", DogfightCard.DIRECT_ASSAULT);
        assertEquals(2, game.fighter(DARK).getHull());
    }

    // ---- weapons

    /** The Light ship is about to act, unharmed, with this much Force. */
    private static Dogfight toFire(String light, String dark, int force) {
        Dogfight game = at(light, dark, LIGHT);
        game.top(DARK, 1);
        game.force(LIGHT, force);
        game.until(LIGHT, "turn");
        return game;
    }

    @Test
    public void aTotalOverTheManeuverTakesOneHull() {
        Dogfight game = toFire("han", "mianda", 1);
        game.top(LIGHT, 5);
        game.choose(LIGHT, "fire", null);
        game.until(LIGHT, "turn");
        assertEquals("5 + 1 against maneuver 4: 1 hull, by however much it is over", 2, game.fighter(DARK).getHull());
        assertFalse("one shot each turn", game.can(LIGHT, "fire", null));
    }

    @Test
    public void lukesCannonsAddTheForceUsed() {
        Dogfight game = toFire("luke", "fel", 3);
        game.top(LIGHT, 5);
        game.answer(LIGHT, indexOfShot(game, 3));
        game.until(LIGHT, "turn");
        assertEquals("5 + 3 against maneuver 6", 2, game.fighter(DARK).getHull());
        assertEquals(0, game.state().getForcePile(LIGHT).size());
    }

    private static int indexOfShot(Dogfight game, int x) {
        var options = game.table.getOptions(LIGHT);
        for (int i = 0; i < options.size(); i++)
            if (options.get(i).action().equals("fire") && options.get(i).value() == x)
                return i;
        throw new AssertionError(options.toString());
    }

    @Test
    public void saberOneAddsThreeForOneForce() {
        Dogfight game = at("han", "fel", DARK);
        game.top(LIGHT, 1);
        game.until(DARK, "turn");
        game.force(DARK, 1);
        game.choose(DARK, "end", null);
        game.top(DARK, 1);
        game.until(LIGHT, "turn");
        game.choose(LIGHT, "end", null);
        game.force(DARK, 1);
        game.top(LIGHT, 1);
        game.answer(DARK, 0);
        game.until(DARK, "turn");
        long three = game.table.getOptions(DARK).stream().filter(option -> option.action().equals("fire") && option.value() == 3 && option.cost() == 1).count();
        assertEquals(1, three);
    }

    @Test
    public void aimingBracingAndTheLastPoint() {
        Dogfight game = toFire("dash", "fel", 2);
        game.hand(LIGHT, DogfightCard.STEADY_AIM, DogfightCard.DONT_TREAD_ON_ME);
        game.top(LIGHT, 2);
        game.choose(LIGHT, "fire", null);
        game.choose(LIGHT, "playLost", DogfightCard.STEADY_AIM);
        game.choose(LIGHT, "play", DogfightCard.DONT_TREAD_ON_ME);
        assertEquals("2 + 1 + 4 + 1 against maneuver 6", 2, game.fighter(DARK).getHull());
        assertEquals(1, game.state().getLostPile(LIGHT).size());

        game = at("dash", "fett", DARK);
        game.hand(LIGHT, DogfightCard.HOLD_TOGETHER);
        game.top(LIGHT, 1);
        game.until(DARK, "turn");
        game.top(DARK, 5);
        game.choose(DARK, "fire", null);
        game.choose(LIGHT, "play", DogfightCard.HOLD_TOGETHER);
        game.until(DARK, "turn");
        assertEquals("5 - 2 + 1 against maneuver 4", 3, game.fighter(LIGHT).getHull());
    }

    @Test
    public void hanDrawsAgain() {
        Dogfight game = toFire("han", "mianda", 2);
        game.top(LIGHT, 1, 5);
        game.choose(LIGHT, "fire", null);
        game.choose(LIGHT, "redraw", null);
        game.until(LIGHT, "turn");
        assertEquals(2, game.fighter(DARK).getHull());
    }

    @Test
    public void staySharpIsAFreeShotBeforeTheShot() {
        Dogfight game = at("han", "mianda", LIGHT);
        game.hand(LIGHT, DogfightCard.STAY_SHARP);
        game.top(DARK, 1);
        game.until(LIGHT, "turn");
        game.top(LIGHT, 2);
        game.choose(LIGHT, "play", DogfightCard.STAY_SHARP);
        game.until(LIGHT, "turn");
        assertEquals("2 + 1 + 2 for Han against maneuver 4", 2, game.fighter(DARK).getHull());
    }

    @Test
    public void scytheOneFiresAgainInTheMovePhase() {
        Dogfight game = at("dash", "mianda", DARK);
        game.top(LIGHT, 1);
        game.answer(DARK, 2);
        game.until(DARK, "turn");
        game.top(DARK, 1, 1);
        assertFalse(game.can(DARK, "moveFire", null));
        game.choose(DARK, "fire", null);
        game.until(DARK, "turn");
        assertTrue(game.can(DARK, "moveFire", null));
        game.choose(DARK, "moveFire", null);
        game.until(DARK, "turn");
        assertFalse(game.can(DARK, "moveFire", null));
    }

    @Test
    public void onTheLeaderAddsOneToEachShotOfTheTurn() {
        Dogfight game = at("dash", "mianda", DARK);
        game.hand(DARK, DogfightCard.ON_THE_LEADER);
        game.top(LIGHT, 1);
        game.until(DARK, "turn");
        int before = game.table.getWeaponBonus(game.fighter(DARK));
        game.choose(DARK, "play", DogfightCard.ON_THE_LEADER);
        assertEquals(before + 1, game.table.getWeaponBonus(game.fighter(DARK)));
        assertEquals(1, game.state().getLostPile(DARK).size());
    }

    @Test
    public void tallonRollComparesAndTheLoserTakesAHit() {
        Dogfight game = at("dash", "mianda", DARK);
        game.hand(DARK, DogfightCard.TALLON_ROLL);
        game.top(LIGHT, 1);
        game.until(DARK, "turn");
        game.top(DARK, 2);
        game.top(LIGHT, 1);
        game.choose(DARK, "play", DogfightCard.TALLON_ROLL);
        // 2 + power 4 + maneuver 4 against 1 + power 6
        assertEquals(2, game.fighter(LIGHT).getHull());

        game = at("dash", "mianda", DARK);
        game.hand(DARK, DogfightCard.TALLON_ROLL);
        game.hand(LIGHT, DogfightCard.CORELLIAN_SLIP);
        game.top(LIGHT, 1);
        game.until(DARK, "turn");
        game.top(DARK, 2);
        game.top(LIGHT, 1);
        game.choose(DARK, "play", DogfightCard.TALLON_ROLL);
        game.choose(LIGHT, "play", DogfightCard.CORELLIAN_SLIP);
        // and maneuver 4 and ability 3 for the Light Side
        assertEquals(2, game.fighter(DARK).getHull());
        assertEquals(3, game.fighter(LIGHT).getHull());

        game = at("lando", "mianda", DARK);
        game.hand(DARK, DogfightCard.TALLON_ROLL);
        game.top(LIGHT, 1);
        game.until(DARK, "turn");
        assertFalse("Gold Squadron 1 is immune", game.can(DARK, "play", DogfightCard.TALLON_ROLL));
    }

    // ---- the Big One and the Space Slug

    @Test
    public void theBigOneIsThereFromTheStart() {
        Dogfight game = new Dogfight("han", "fel", 3);
        assertEquals(1, game.table.getSectors().size());
        assertEquals("Big One", game.table.getSectors().get(0).getBlueprint().getTitle());
        assertEquals("one sector alone adds nothing", 0, game.table.getSectorBonus());
    }

    /** The Dark player has just deployed a Space Slug, and these destinies are on top of their deck. */
    private static Dogfight slug(String light, String dark, int... destinies) {
        Dogfight game = at(light, dark, DARK);
        game.hand(DARK, DogfightCard.SPACE_SLUG_DARK);
        game.top(LIGHT, 1);
        game.answer(DARK, 2);
        game.until(DARK, "turn");
        game.phase(DARK, "deploy");
        game.top(DARK, destinies);
        game.choose(DARK, "deploy", DogfightCard.SPACE_SLUG_DARK);
        return game;
    }

    @Test
    public void spaceSlugNeedsTwoForce() {
        Dogfight game = slug("han", "fel", 1, 1);
        assertEquals(0, game.state().getForcePile(DARK).size());
        assertNotNull(game.fighter(DARK).getSlug());

        game = at("han", "fel", DARK);
        game.hand(DARK, DogfightCard.SPACE_SLUG_DARK);
        game.top(LIGHT, 1);
        game.answer(DARK, 1);
        game.until(DARK, "turn");
        assertFalse(game.can(DARK, "deploy", DogfightCard.SPACE_SLUG_DARK));
    }

    @Test
    public void spaceSlugDrawsTwoDestinyAgainstPower() {
        Dogfight game = slug("han", "fel", 3, 3);
        game.choose(DARK, "slug", null);
        assertEquals("3 + 3 against power 5", 2, game.fighter(LIGHT).getHull());
        assertFalse("once in a battle phase", game.can(DARK, "slug", null));
        assertEquals("maneuver does not matter", 6, game.fighter(LIGHT).getManeuver());

        game = slug("han", "fel", 2, 3);
        game.choose(DARK, "slug", null);
        assertEquals("a tie is no hit", 3, game.fighter(LIGHT).getHull());
    }

    @Test
    public void spaceSlugAttacksBeforeTheBattlePhaseEnds() {
        Dogfight game = slug("han", "fel", 3, 3);
        game.choose(DARK, "next", null);
        assertEquals(2, game.fighter(LIGHT).getHull());
        assertEquals("draw", game.table.getPhase());
    }

    @Test
    public void abilityFourAddsADestinyToThePower() {
        Dogfight game = slug("luke", "fel", 4, 4);
        game.top(LIGHT, 2);
        game.choose(DARK, "slug", null);
        assertEquals("slug", game.table.getAsk(LIGHT));
        game.choose(LIGHT, "destiny", null);
        assertEquals("8 against 6 + 2", 3, game.fighter(LIGHT).getHull());

        game = slug("luke", "fel", 4, 4);
        game.top(LIGHT, 1);
        game.choose(DARK, "slug", null);
        game.choose(LIGHT, "destiny", null);
        assertEquals("8 against 6 + 1", 2, game.fighter(LIGHT).getHull());
    }

    @Test
    public void spaceSlugCanEatAShip() {
        Dogfight game = slug("han", "fel", 6, 6);
        game.fighter(LIGHT).damage(2);
        game.choose(DARK, "slug", null);
        assertEquals(DARK, game.table.getWinner());
        assertEquals("slug", game.table.getCause());
    }

    @Test
    public void aShipMayAttackTheSpaceSlugInsteadOfFiring() {
        Dogfight game = slug("dash", "fel", 1, 1);
        game.until(LIGHT, "activate");
        game.hand(LIGHT);
        game.top(DARK, 1);
        game.until(LIGHT, "turn");
        game.choose(LIGHT, "attackSlug", null);
        assertNull(game.fighter(DARK).getSlug());
        assertEquals(1, game.state().getLostPile(DARK).size());
        assertFalse("that was the shot of the turn", game.can(LIGHT, "fire", null));
    }

    @Test
    public void rhymerIsTooWeakForTheSpaceSlug() {
        Dogfight game = at("han", "rhymer", LIGHT);
        game.hand(LIGHT, DogfightCard.SPACE_SLUG_LIGHT);
        game.top(DARK, 1);
        game.answer(LIGHT, 2);
        game.until(LIGHT, "turn");
        game.choose(LIGHT, "deploy", DogfightCard.SPACE_SLUG_LIGHT);
        game.top(LIGHT, 1, 1, 1);
        game.until(DARK, "turn");
        game.phase(DARK, "battle");
        assertFalse("power 3 is not more than 3", game.can(DARK, "attackSlug", null));
    }

    @Test
    public void twoSpaceSlugsFight() {
        for (int[] lights : new int[][]{{6, 6}, {1, 1}, {3, 2}}) {
            Dogfight game = slug("han", "fel", 1, 1);
            game.until(LIGHT, "activate");
            game.hand(LIGHT, DogfightCard.SPACE_SLUG_LIGHT);
            game.top(DARK, 1);
            game.answer(LIGHT, 2);
            game.until(LIGHT, "turn");
            game.phase(LIGHT, "deploy");
            game.top(DARK, 3, 2);
            game.top(LIGHT, lights);
            game.choose(LIGHT, "deploy", DogfightCard.SPACE_SLUG_LIGHT);
            int sum = lights[0] + lights[1];
            assertEquals(sum > 5, game.fighter(LIGHT).getSlug() != null);
            assertEquals("a tie: both are lost", sum < 5, game.fighter(DARK).getSlug() != null);
        }
    }

    @Test
    public void shooShooNeedsADroidAndCancelsTheAttack() {
        Dogfight game = slug("dash", "fel", 6, 6);
        game.hand(LIGHT, DogfightCard.SHOO_SHOO);
        game.choose(DARK, "slug", null);
        game.choose(LIGHT, "play", DogfightCard.SHOO_SHOO);
        assertEquals(3, game.fighter(LIGHT).getHull());
        assertNotNull("the slug stays", game.fighter(DARK).getSlug());

        game = slug("han", "fel", 6, 6);
        game.hand(LIGHT, DogfightCard.SHOO_SHOO);
        game.choose(DARK, "slug", null);
        assertEquals("no droid aboard the Falcon", 2, game.fighter(LIGHT).getHull());
    }

    @Test
    public void theComputerMakesUseOfTheSpaceSlug() {
        int deployed = 0, attacked = 0, drivenOff = 0;
        for (int seed = 0; seed < 40; seed++) {
            Dogfight game = new Dogfight("mirax", "vader", seed);
            game.playOut();
            deployed += last(game, "slug") != null ? 1 : 0;
            attacked += last(game, "slugAttack") != null ? 1 : 0;
            drivenOff += last(game, "slugAttacked") != null ? 1 : 0;
        }
        assertTrue(deployed + " " + attacked + " " + drivenOff, deployed >= 10 && attacked >= 10 && drivenOff >= 5);
    }

    // ---- cards on table and in the piles

    @Test
    public void specialModificationsStay() {
        Dogfight game = at("han", "fel", LIGHT);
        game.hand(LIGHT, DogfightCard.SPECIAL_MODIFICATIONS);
        game.top(DARK, 1);
        game.answer(LIGHT, 2);
        game.until(LIGHT, "turn");
        game.choose(LIGHT, "deploy", DogfightCard.SPECIAL_MODIFICATIONS);
        assertEquals(8, game.fighter(LIGHT).getManeuver());
        game.choose(LIGHT, "end", null);
        assertEquals(8, game.fighter(LIGHT).getManeuver());
    }

    @Test
    public void returnedCardsComeBackInTheOrderTheyLie() {
        Dogfight game = at("han", "fel", LIGHT);
        game.hand(LIGHT, DogfightCard.ASTEROID_FIELD_LIGHT);
        game.top(DARK, 1);
        game.until(LIGHT, "turn");
        int reserve = game.state().getReserveDeckSize(LIGHT);
        game.choose(LIGHT, "return", DogfightCard.ASTEROID_FIELD_LIGHT);
        game.choose(LIGHT, "end", null);
        var card = game.state().getReserveDeck(LIGHT).get(reserve);
        assertEquals(DogfightCard.ASTEROID_FIELD_LIGHT.getBlueprintId(), card.getBlueprintId(true));
        Dogfighter light = game.fighter(LIGHT);
        assertTrue("its player knows where it is", light.isKnown(card, false));
        assertFalse("the other one does not know what it is", light.isKnown(card, true));
        assertTrue("but saw that a card was put back", light.isReturned(card));
    }

    @Test
    public void onlyThreeAsteroidFieldsBesideTheBigOne() {
        Dogfight game = at("han", "fel", LIGHT);
        game.sectors(3);
        game.hand(LIGHT, DogfightCard.ASTEROID_FIELD_LIGHT);
        game.top(DARK, 1);
        game.until(LIGHT, "turn");
        game.choose(LIGHT, "deploy", DogfightCard.ASTEROID_FIELD_LIGHT);
        assertEquals("the field reaches +3", 3, game.table.getSectorBonus());

        game = at("han", "fel", LIGHT);
        game.sectors(4);
        game.hand(LIGHT, DogfightCard.ASTEROID_FIELD_LIGHT);
        game.top(DARK, 1);
        game.until(LIGHT, "turn");
        assertFalse(game.can(LIGHT, "deploy", DogfightCard.ASTEROID_FIELD_LIGHT));
    }

    @Test
    public void defensiveFireTakesACardUnseen() {
        Dogfight game = at("han", "fel", DARK);
        game.hand(DARK, DogfightCard.DEFENSIVE_FIRE);
        game.hand(LIGHT, DogfightCard.STAY_SHARP);
        game.top(LIGHT, 1);
        game.until(DARK, "turn");
        game.choose(DARK, "play", DogfightCard.DEFENSIVE_FIRE);
        assertTrue(game.state().getHand(LIGHT).isEmpty());
        AsteroidEvent taken = last(game, "taken");
        assertTrue(taken.isOnlyForSeat());
        assertFalse(taken.getText().contains("Stay Sharp"));
        assertTrue(taken.getOwnText().contains("Stay Sharp"));
    }

    @Test
    public void ebbOfBattleActivates() {
        Dogfight game = at("han", "fel", DARK);
        game.hand(DARK, DogfightCard.EBB_OF_BATTLE);
        game.top(LIGHT, 1);
        game.answer(DARK, 0);
        int force = game.state().getForcePile(DARK).size();
        game.choose(DARK, "self", DogfightCard.EBB_OF_BATTLE);
        assertEquals(force + 1, game.state().getForcePile(DARK).size());
    }

    @Test
    public void miraxPutsACardUnderTheUsedPile() {
        Dogfight game = at("mirax", "fel", LIGHT);
        game.hand(LIGHT, DogfightCard.ASTEROID_FIELD_LIGHT, DogfightCard.STAY_SHARP);
        game.top(DARK, 1);
        game.answer(LIGHT, 2);
        game.until(LIGHT, "turn");
        game.choose(LIGHT, "swap", null);
        game.choose(LIGHT, "swap", DogfightCard.ASTEROID_FIELD_LIGHT);
        var used = game.state().getUsedPile(LIGHT);
        assertEquals(DogfightCard.ASTEROID_FIELD_LIGHT.getBlueprintId(), used.get(used.size() - 1).getBlueprintId(true));
        assertEquals(2, game.state().getHand(LIGHT).size());
        assertFalse("once per turn", game.can(LIGHT, "swap", null));
    }
}
