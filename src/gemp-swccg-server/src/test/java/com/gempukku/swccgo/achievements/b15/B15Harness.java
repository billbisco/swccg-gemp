package com.gempukku.swccgo.achievements.b15;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Shared setup for the batch 15 starship tests (copied from batch 12). The table is put in place with the scenario helpers; every battle is
 * initiated, fought and paid through the game's own actions. No battle destiny is drawn: power alone decides the battle,
 * so each test names the powers that make the damage.
 */
final class B15Harness {
    private B15Harness() {
    }

    /** A game with the given cards, 40-card decks, Open format. Call {@code scn.StartGame()} next. */
    static VirtualTableScenario scenario(Map<String, String> light, Map<String, String> dark) {
        return new VirtualTableScenario(
                new HashMap<>(light),
                new HashMap<>(dark),
                40,
                40,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /**
     * Light initiates a battle at {@code location} in its battle phase, nobody draws battle destiny, Light wins on power
     * and Dark pays exactly {@code damage} (the difference in power) from its Reserve Deck.
     */
    static void lightWinsBattle(VirtualTableScenario scn, PhysicalCardImpl location, int damage) {
        scn.SkipToLSTurn(Phase.BATTLE);
        lightWinsBattleThisPhase(scn, location, damage);
    }

    /** As {@link #lightWinsBattle}, when Light is already in its battle phase. */
    static void lightWinsBattleThisPhase(VirtualTableScenario scn, PhysicalCardImpl location, int damage) {
        scn.LSActivateForceCheat(2);
        scn.LSInitiateBattle(location);
        scn.SkipToDamageSegment(false);
        assertTrue(scn.LSWonBattle());
        assertEquals(damage, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    /**
     * Dark initiates a battle at {@code location} in its battle phase, nobody draws battle destiny, Dark wins on power
     * and Light pays exactly {@code damage} (the difference in power) from its Reserve Deck.
     */
    static void darkWinsBattle(VirtualTableScenario scn, PhysicalCardImpl location, int damage) {
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(2);
        scn.DSInitiateBattle(location);
        scn.SkipToDamageSegment(false);
        assertTrue(scn.DSWonBattle());
        assertEquals(damage, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    /**
     * Death Star II orbiting Endor, its Reactor Core with That Thing's Operational, and the Superlaser Mark II (9_182)
     * on Death Star II. Light's Mon Calamari Star Cruiser (9_79, armor 5) faces Dark's Imperial-Class Star Destroyer
     * (1_302) carrying a Turbolaser Battery (1_323) at the Death Star II system. Call {@link #darkFiresInBattle} next.
     */
    static VirtualTableScenario deathStarII() {
        var scn = scenario(
                Map.of("cruiser", "9_79"),
                Map.of("endor", "8_157", "deathStarII", "9_142", "reactor", "9_146", "operational", "9_135",
                        "superlaser", "9_182", "destroyer", "1_302", "battery", "1_323"));
        scn.StartGame();
        var deathStarII = scn.GetDSCard("deathStarII");
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveLocationToTable(deathStarII);
        scn.MoveLocationToTable(scn.GetDSCard("reactor"));
        scn.AttachCardsTo(scn.GetDSCard("reactor"), scn.GetDSCard("operational"));
        scn.AttachCardsTo(deathStarII, scn.GetDSCard("superlaser"));
        scn.MoveCardsToLocation(deathStarII, scn.GetLSCard("cruiser"), scn.GetDSCard("destroyer"));
        scn.AttachCardsTo(scn.GetDSCard("destroyer"), scn.GetDSCard("battery"));
        return scn;
    }

    /**
     * Dark initiates a battle at {@code location} and, in the weapons segment, fires {@code weapon} at {@code target}.
     * {@code destinies} are the weapon destinies in the order they are drawn. Both players pass every response to the
     * shot; Light then has the next weapons segment action.
     */
    static void darkFiresInBattle(VirtualTableScenario scn, PhysicalCardImpl location, PhysicalCardImpl weapon,
                                  PhysicalCardImpl target, int... destinies) {
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(6);
        scn.DSInitiateBattle(location);
        darkFiresAgain(scn, weapon, target, destinies);
    }

    /** Dark fires another weapon in the weapons segment it already has the action in. */
    static void darkFiresAgain(VirtualTableScenario scn, PhysicalCardImpl weapon, PhysicalCardImpl target, int... destinies) {
        scn.DSExpectDecision("Choose weapons segment action to play or Pass");
        prepareDS(scn, destinies);
        scn.DSUseCardAction(weapon);
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose weapons segment action to play or Pass");
    }

    /** As {@link #darkFiresInBattle}, for Light. Dark then has the next weapons segment action. */
    static void lightFiresInBattle(VirtualTableScenario scn, PhysicalCardImpl location, PhysicalCardImpl weapon,
                                   PhysicalCardImpl target, int... destinies) {
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(8);
        scn.LSInitiateBattle(location);
        lightFiresAgain(scn, weapon, target, destinies);
    }

    /** Light fires another weapon in the weapons segment it already has the action in. */
    static void lightFiresAgain(VirtualTableScenario scn, PhysicalCardImpl weapon, PhysicalCardImpl target, int... destinies) {
        scn.LSExpectDecision("Choose weapons segment action to play or Pass");
        prepareLS(scn, destinies);
        scn.LSUseCardAction(weapon);
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose weapons segment action to play or Pass");
    }

    /** Puts Dark's destinies on its Reserve Deck so that they are drawn in the order given. */
    static void prepareDS(VirtualTableScenario scn, int... destinies) {
        for (int i = destinies.length - 1; i >= 0; i--)
            scn.PrepareDSDestiny(destinies[i]);
    }

    /** Puts Light's destinies on its Reserve Deck so that they are drawn in the order given. */
    static void prepareLS(VirtualTableScenario scn, int... destinies) {
        for (int i = destinies.length - 1; i >= 0; i--)
            scn.PrepareLSDestiny(destinies[i]);
    }

    /**
     * Death Star II orbiting Endor with its Coolant Shaft sector (9_144, Dark): Light's Corellian Corvette (1_140, no
     * maneuver) sits in the Coolant Shaft. Call {@link #corvetteLeavesTheCoolantShaft} next.
     */
    static VirtualTableScenario coolantShaft() {
        var scn = scenario(Map.of("corvette", "1_140"), Map.of("endor", "8_157", "deathStarII", "9_142", "shaft", "9_144"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveLocationToTable(scn.GetDSCard("deathStarII"));
        scn.MoveLocationToTable(scn.GetDSCard("shaft"));
        scn.MoveCardsToLocation(scn.GetDSCard("shaft"), scn.GetLSCard("corvette"));
        return scn;
    }

    /**
     * In Light's move phase the Corvette moves from the Coolant Shaft to the Death Star II system (sector movement).
     * The Coolant Shaft has Light draw movement destiny: "Add maneuver (if any). If total destiny < 1, starship is lost."
     */
    static void corvetteLeavesTheCoolantShaft(VirtualTableScenario scn, int destiny) {
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSActivateForceCheat(2);
        scn.PrepareLSDestiny(destiny);
        scn.LSMoveCard(scn.GetLSCard("corvette"), scn.GetDSCard("deathStarII"));
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Move action or Pass");
    }

    /**
     * Hoth (3_55) with two Asteroid Field sectors (4_81). Light's Corellian Corvette (1_140) controls the first, which
     * carries Light's Asteroid Sanctuary (4_17). With {@code tieInSecondField}, Dark's TIE Fighter (1_304) occupies the
     * second. Call {@link #sanctuaryDrains} next.
     */
    static VirtualTableScenario asteroidSanctuary(boolean tieInSecondField) {
        var scn = scenario(
                Map.of("hoth", "3_55", "field1", "4_81", "field2", "4_81", "corvette", "1_140", "sanctuary", "4_17"),
                Map.of("tie", "1_304"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("hoth"));
        scn.MoveLocationToTable(scn.GetLSCard("field1"));
        scn.MoveLocationToTable(scn.GetLSCard("field2"));
        scn.MoveCardsToLocation(scn.GetLSCard("field1"), scn.GetLSCard("corvette"));
        scn.AttachCardsTo(scn.GetLSCard("field1"), scn.GetLSCard("sanctuary"));
        if (tieInSecondField)
            scn.MoveCardsToLocation(scn.GetLSCard("field2"), scn.GetDSCard("tie"));
        return scn;
    }

    /**
     * In Light's control phase Asteroid Sanctuary makes Dark lose X Force, X = asteroid sectors at Hoth not occupied by
     * Dark. Dark pays from its Reserve Deck. Returns how many cards Dark lost.
     */
    static int sanctuaryDrains(VirtualTableScenario scn, int x) {
        scn.SkipToLSTurn(Phase.CONTROL);
        int lostBefore = scn.GetDSLostPileCount();
        scn.LSUseCardAction(scn.GetLSCard("sanctuary"), "Make Dark Side Player lose " + x + " Force");
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        return scn.GetDSLostPileCount() - lostBefore;
    }
}
