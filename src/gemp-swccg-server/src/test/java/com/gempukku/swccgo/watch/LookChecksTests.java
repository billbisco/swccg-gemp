package com.gempukku.swccgo.watch;

import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.timing.DefaultUserFeedback;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/** Plays every look check exactly as the live page and its written steps do. */
public class LookChecksTests {
    private static final String LS = "Light";
    private static final String DS = "Dark";

    /** The board as the person finds it. */
    private static LookTable board(String id) {
        LookCheck check = LookChecks.byId(id);
        Map<String, SwccgDeck> decks = Map.of(DS, LookTable.deck(check, Side.DARK), LS, LookTable.deck(check, Side.LIGHT));
        DefaultUserFeedback feedback = new DefaultUserFeedback();
        DefaultSwccgGame game = new DefaultSwccgGame(VirtualTableScenario._formatLibrary.getFormat(LookGames.FORMAT_CODE), decks, feedback,
                VirtualTableScenario._cardLibrary, new HashMap<>(Map.of(DS, 0, LS, 0)), false);
        feedback.setGame(game);
        LookTable table = new LookTable(game, feedback, check);
        table.setUp();
        return table;
    }

    private static List<String> order(LookTable table, String... names) {
        return Arrays.stream(names)
                .sorted(Comparator.comparing((String name) -> table.card(name).getLocationZoneIndex()))
                .toList();
    }

    private static boolean inLostPile(PhysicalCard card) {
        return card.getZone() == Zone.LOST_PILE || card.getZone() == Zone.TOP_OF_LOST_PILE;
    }

    @Test
    public void FrozenAssetsFreezesTheForcePileAndIsLostAfterTheOpponentsTurn() {
        LookTable table = board("frozen-assets");
        assertEquals(5, table.gameState().getForcePileSize(DS));

        table.playStep(1);
        assertEquals(0, table.gameState().getForcePileSize(DS));
        assertEquals(5, table.gameState().getFrozenForceSize(DS));

        table.playStep(2);
        assertEquals(3, table.gameState().getForcePileSize(DS));
        assertEquals(5, table.gameState().getFrozenForceSize(DS));

        table.playStep(3);
        assertTrue(inLostPile(table.card("frozenAssets")));
        assertEquals(8, table.gameState().getForcePileSize(DS));
        assertEquals(0, table.gameState().getFrozenForceSize(DS));
    }

    @Test
    public void BesiegedBattlesTheCharactersAboardTheCapturedStarship() {
        LookTable table = board("besieged");
        assertTrue(table.card("falcon").isCapturedStarship());
        assertSame(table.card("falcon"), table.card("han").getAttachedTo());

        table.playStep(1);
        assertSame(table.card("falcon"), table.card("besieged").getAttachedTo());

        table.playStep(2);
        assertTrue(table.gameState().isDuringBesiegedBattle());
        assertTrue(table.gameState().getBattleState().getAllCardsParticipating()
                .containsAll(List.of(table.card("vader"), table.card("trooper"), table.card("han"), table.card("chewie"))));
        assertFalse(table.gameState().getBattleState().getAllCardsParticipating().contains(table.card("falcon")));
        assertFalse(table.gameState().getBattleState().getAllCardsParticipating().contains(table.card("destroyer")));
        // Han 3 and Chewbacca 6 (+1 with Han) against Vader 6 and Stormtrooper 1
        assertEquals(10, table.gameState().getBattleState().getTotalPower(table.game(), LS), 0.001);
        assertEquals(7, table.gameState().getBattleState().getTotalPower(table.game(), DS), 0.001);
    }

    @Test
    public void RetractTheBridgeMovesTheSitesWithEverybodyOnThem() {
        LookTable table = board("retract-the-bridge");
        assertEquals(6, table.gameState().getForcePileSize(DS));

        table.playAll();
        assertEquals(List.of("trashCompactor", "warRoom", "corridor", "core"),
                order(table, "core", "corridor", "warRoom", "trashCompactor"));
        assertSame(table.card("trashCompactor"), table.card("luke").getAtLocation());
        assertSame(table.card("warRoom"), table.card("tarkin").getAtLocation());
        assertSame(table.card("corridor"), table.card("vader").getAtLocation());
        assertEquals(2, table.gameState().getForcePileSize(DS));
        assertTrue(inLostPile(table.card("retract")));
    }

    @Test
    public void EveryLookCheckTellsWhatToDoAndWhatToSee() {
        for (LookCheck check : LookChecks.all()) {
            assertSame(check, LookChecks.byId(check.id()));
            assertFalse(check.cardIds().isEmpty());
            assertFalse(check.why().isEmpty());
            assertFalse(check.steps().isEmpty());
            assertFalse(check.shouldSee().isEmpty());
        }
        assertNull(LookChecks.byId("no-such-look-check"));
    }

    @Test
    public void HeartOfTheChasmMovesTheSitesWithEverybodyOnThem() {
        LookTable table = board("heart-of-the-chasm");
        table.playAll();
        assertEquals(List.of("chamber", "corridor", "dining"), order(table, "chamber", "dining", "corridor"));
        assertTrue(table.card("dining").getLocationZoneIndex() < table.lightStart().getLocationZoneIndex());
        assertSame(table.card("chamber"), table.card("vader").getAtLocation());
        assertSame(table.card("corridor"), table.card("lando").getAtLocation());
    }

    @Test
    public void LaserGateStandsBetweenTheSitesAndLetsLukePass() {
        LookTable table = board("laser-gate");
        table.playStep(1);
        assertEquals(Zone.BETWEEN_SITES, table.card("gate").getZone());

        table.playStep(2);
        assertEquals(Zone.BETWEEN_SITES, table.card("gate").getZone());
        assertSame(table.card("warRoom"), table.card("luke").getAtLocation());
        assertSame(table.card("corridor"), table.card("trooper").getAtLocation());
    }

    @Test
    public void AccessDeniedStandsBetweenTheSitesAndCostsVaderOneForceMore() {
        LookTable table = board("access-denied");
        table.playStep(1);
        assertEquals(Zone.BETWEEN_SITES, table.card("accessDenied").getZone());
        int force = table.gameState().getForcePileSize(DS);

        table.playStep(2);
        assertSame(table.card("warRoom"), table.card("vader").getAtLocation());
        assertEquals(force - 2, table.gameState().getForcePileSize(DS));
    }

    @Test
    public void RestrictedAccessIsInsertedAndLostWhenItReachesTheTop() {
        LookTable table = board("restricted-access");
        table.playStep(1);
        assertTrue(table.card("restrictedAccess").isInserted());
        assertEquals(3, table.gameState().getReserveDeck(DS, false).size());

        table.playStep(2);
        assertTrue(table.card("restrictedAccess").isInserted());

        table.playStep(3);
        assertTrue(inLostPile(table.card("restrictedAccess")));
    }

    @Test
    public void CyborgConstructStoresLukeAndDeploysHimFromThere() {
        LookTable table = board("cyborg-construct");
        table.playStep(1);
        assertSame(table.card("construct"), table.card("luke").getStackedOn());
        assertEquals(Zone.STACKED_FACE_DOWN, table.card("luke").getZone());

        table.playStep(2);
        assertSame(table.lightStart(), table.card("luke").getAtLocation());
        assertTrue(table.gameState().getStackedCards(table.card("construct")).isEmpty());
    }

    @Test
    public void LocalTroubleBattlesOnlyTheChosenCharacters() {
        LookTable table = board("local-trouble");
        table.playAll();
        assertEquals(Set.of(table.card("first"), table.card("second"), table.card("luke")),
                Set.copyOf(table.gameState().getBattleState().getAllCardsParticipating()));
    }

    @Test
    public void ThroughTheForceTurnsTheReserveDeckFaceUp() {
        LookTable table = board("through-the-force");
        assertEquals(3, table.gameState().getUsedPile(LS).size());

        table.playStep(1);
        assertEquals(0, table.gameState().getUsedPile(LS).size());
        assertEquals(3, table.gameState().getReserveDeck(LS).stream().filter(PhysicalCard::isFaceUpInReserveDeck).count());

        table.playStep(2);
        assertEquals(2, table.gameState().getReserveDeck(LS).stream().filter(PhysicalCard::isFaceUpInReserveDeck).count());
        assertEquals(1, table.gameState().getForcePileSize(LS));
    }

    @Test
    public void CombinedAttackHitsTheChosenTieWithBothDrawsTogether() {
        LookTable table = board("combined-attack");
        table.playAll();
        assertTrue(table.card("tie").isHit() || inLostPile(table.card("tie")));
        assertFalse(table.card("otherTie").isHit() || inLostPile(table.card("otherTie")));
        assertTrue(inLostPile(table.card("combinedAttack")) || table.card("combinedAttack").getZone() == Zone.TOP_OF_USED_PILE);
    }

    @Test
    public void TargetingComputerHitsTheChosenTieWithBothShotsTogether() {
        LookTable table = board("targeting-computer");
        table.playAll();
        assertTrue(table.card("tie").isHit() || inLostPile(table.card("tie")));
        assertFalse(table.card("otherTie").isHit() || inLostPile(table.card("otherTie")));
    }

    @Test
    public void BuryingMinesLosesATrooperWhenHeWalksIn() {
        LookTable table = board("burying-mines");
        table.playStep(1);
        assertTrue(table.card("mine").isBuriedMine());
        assertEquals(Zone.STACKED_FACE_DOWN, table.card("mine").getZone());

        table.playStep(2);
        assertTrue(inLostPile(table.card("mine")));
        assertEquals(1, List.of("walker", "friend").stream().filter(name -> inLostPile(table.card(name))).count());
    }

    @Test
    public void CaptiveFuryBringsTheCaptiveIntoTheBattle() {
        LookTable table = board("captive-fury");
        assertSame(table.card("boba"), table.card("chewie").getAttachedTo());

        table.playAll();
        assertSame(table.lightStart(), table.card("chewie").getAtLocation());
        assertEquals(Set.of(table.card("chewie"), table.card("boba")),
                Set.copyOf(table.gameState().getBattleState().getAllCardsParticipating()));
    }

    private static List<PhysicalCard> row(LookTable table) {
        return table.gameState().getVisualRowCardsInOrder();
    }

    private static void assertNextToEachOther(LookTable table, String... names) {
        List<PhysicalCard> cards = Arrays.stream(names).map(table::card).toList();
        List<PhysicalCard> backwards = new ArrayList<>(cards);
        Collections.reverse(backwards);
        List<PhysicalCard> row = row(table);
        assertTrue(Collections.indexOfSubList(row, cards) >= 0 || Collections.indexOfSubList(row, backwards) >= 0);
    }

    @Test
    public void FrozenAssetsIsClickedToPayBattleDamageWithFrozenForce() {
        LookTable table = board("frozen-assets-battle-damage");
        table.playStep(1);
        assertEquals(5, table.gameState().getFrozenForceSize(DS));
        assertEquals(0, table.gameState().getForcePileSize(DS));

        table.playStep(2);
        assertEquals(3, table.gameState().getFrozenForceSize(DS));
        assertFalse(inLostPile(table.card("frozenAssets")));
    }

    @Test
    public void RestrictedAccessKeepsItsPlaceWhenASiteIsDeployedBesideIt() {
        LookTable table = board("restricted-access-between");
        table.playStep(1);
        assertNextToEachOther(table, "warRoom", "restrictedAccess", "corridor");

        table.playStep(2);
        assertNextToEachOther(table, "warRoom", "conference", "restrictedAccess", "corridor");
        int force = table.gameState().getForcePileSize(LS);

        table.playStep(3);
        assertSame(table.card("conference"), table.card("luke").getAtLocation());
        assertSame(table.card("corridor"), table.card("trooper").getAtLocation());
        assertEquals(force - 2, table.gameState().getForcePileSize(LS));
    }

    @Test
    public void HeartOfTheChasmKeepsTheCardBetweenTwoSitesOnTheTable() {
        LookTable table = board("heart-of-the-chasm-between");
        table.playStep(1);
        assertNextToEachOther(table, "chamber", "accessDenied", "dining");

        table.playStep(2);
        assertEquals(List.of("corridor", "dining", "chamber"), order(table, "chamber", "dining", "corridor"));
        assertEquals(Zone.BETWEEN_SITES, table.card("accessDenied").getZone());
        assertEquals(1, Collections.frequency(row(table), table.card("accessDenied")));
        assertSame(table.card("chamber"), table.card("vader").getAtLocation());
        assertSame(table.card("corridor"), table.card("lando").getAtLocation());
    }

    @Test
    public void CyborgConstructHoldsThreeFaceDownCards() {
        LookTable table = board("cyborg-construct-examine");
        table.playAll();
        List<PhysicalCard> stored = table.gameState().getStackedCards(table.card("construct"));
        assertEquals(Set.of(table.card("luke"), table.card("leia"), table.card("han")), Set.copyOf(stored));
        assertTrue(stored.stream().allMatch(card -> card.getZone() == Zone.STACKED_FACE_DOWN));
    }

    @Test
    public void TightSqueezeLosesTwoTiesAndTheOthersPullUp() {
        LookTable table = board("tight-squeeze");
        table.playStep(1);
        for (String name : List.of("red2", "tie1", "tie2", "tie3"))
            assertSame(table.card("trench"), table.card(name).getAtLocation());

        table.playStep(2);
        assertTrue(inLostPile(table.card("squeeze")));

        table.playStep(3);
        assertTrue(inLostPile(table.card("tie1")) && inLostPile(table.card("tie2")));
        assertSame(table.card("deathStar"), table.card("red2").getAtLocation());
        assertSame(table.card("deathStar"), table.card("tie3").getAtLocation());
        assertFalse(table.card("deathStar").isBlownAway());
    }

    @Test
    public void AttackRunBlowsAwayTheDeathStarWithEverythingAtItsSites() {
        LookTable table = board("attack-run");
        table.playStep(1);
        assertNextToEachOther(table, "corridor", "accessDenied", "warRoom");

        table.playStep(2);
        assertTrue(table.card("deathStar").isBlownAway());
        assertTrue(inLostPile(table.card("tarkin")));
        assertTrue(inLostPile(table.card("accessDenied")));
        for (String site : List.of("trench", "corridor", "warRoom", "accessDenied"))
            assertFalse(row(table).contains(table.card(site)));
        assertTrue(row(table).containsAll(List.of(table.lightStart(), table.darkStart())));
    }

    @Test
    public void SetYourCourseFlipsWhenAlderaanIsBlownAway() {
        LookTable table = board("set-your-course");
        assertFalse(table.card("objective").isFlipped());

        table.playAll();
        assertTrue(table.card("alderaan").isBlownAway());
        assertTrue(table.card("objective").isFlipped());
        assertSame(table.card("deathStar"), table.card("laser").getAttachedTo());
    }

    @Test
    public void LandingClawCarriesTheXwingWithTheStarDestroyer() {
        LookTable table = board("landing-claw");
        table.playStep(1);
        assertSame(table.card("destroyer"), table.card("xwing").getAttachedTo());

        table.playStep(2);
        assertSame(table.card("roche"), table.card("destroyer").getAtLocation());
        assertSame(table.card("destroyer"), table.card("xwing").getAttachedTo());

        table.playStep(3);
        assertSame(table.card("roche"), table.card("xwing").getAtLocation());
        assertSame(table.card("xwing"), table.card("luke").getAttachedTo());
        assertSame(table.card("xwing"), table.card("claw").getAttachedTo());
    }

    @Test
    public void DoubleAgentGivesTheTonnikaSistersToTheOtherPlayer() {
        LookTable table = board("double-agent");
        table.playAll();
        assertEquals(LS, table.card("sisters").getOwner());
        assertEquals(LS, table.card("sisters").getZoneOwner());
        assertSame(table.darkStart(), table.card("sisters").getAtLocation());
    }

    @Test
    public void SlipSlidingAwayTakesLukeOffTheWeatherVane() {
        LookTable table = board("slip-sliding-away");
        assertSame(table.card("vane"), table.card("luke").getStackedOn());

        table.playAll();
        assertTrue(inLostPile(table.card("luke")));
        assertSame(table.card("darkVane"), table.card("trooper").getStackedOn());
        assertEquals(Zone.SIDE_OF_TABLE, table.card("vane").getZone());
        assertEquals(Zone.SIDE_OF_TABLE, table.card("darkVane").getZone());
    }

    @Test
    public void SecurityTowerKeepsBothCaptives() {
        LookTable table = board("security-tower");
        assertSame(table.card("boba"), table.card("han").getAttachedTo());

        table.playAll();
        for (String captive : List.of("han", "leia")) {
            assertTrue(table.card(captive).isImprisoned());
            assertSame(table.card("tower"), table.card(captive).getAttachedTo());
        }
    }

    @Test
    public void FrozenCaptiveStaysWhenHisEscortLeaves() {
        LookTable table = board("frozen-captive");
        table.playStep(1);
        assertNull(table.card("han").getEscort());

        table.playStep(2);
        assertTrue(table.card("han").isFrozen());
        assertSame(table.card("dining"), table.card("han").getAtLocation() != null ? table.card("han").getAtLocation() : table.card("han").getAttachedTo());
        assertSame(table.lightStart(), table.card("boba").getAtLocation());
    }

    @Test
    public void ConvertedSiteKeepsEverybodyThere() {
        LookTable table = board("converted-site");
        table.playAll();
        assertTrue(row(table).contains(table.card("cantina")));
        assertFalse(row(table).contains(table.card("darkCantina")));
        for (String name : List.of("luke", "vader", "trooper"))
            assertSame(table.card("cantina"), table.card(name).getAtLocation());
    }

    @Test
    public void ElisHelrotTakesTheChosenCharactersAcross() {
        LookTable table = board("elis-helrot");
        table.playAll();
        assertSame(table.lightStart(), table.card("vader").getAtLocation());
        assertSame(table.lightStart(), table.card("tarkin").getAtLocation());
        assertSame(table.card("vader"), table.card("saber").getAttachedTo());
        assertSame(table.darkStart(), table.card("boba").getAtLocation());
        assertSame(table.darkStart(), table.card("luke").getAtLocation());
    }

    @Test
    public void UndercoverSpyCrossesOverWhenHeBreaksCover() {
        LookTable table = board("undercover-spy");
        table.playStep(1);
        assertTrue(table.card("spy").isUndercover());
        assertEquals(DS, table.card("spy").getZoneOwner());

        table.playStep(2);
        assertFalse(table.card("spy").isUndercover());
        assertEquals(LS, table.card("spy").getZoneOwner());
        assertSame(table.card("corridor"), table.card("spy").getAtLocation());
    }

    @Test
    public void AratechCorporationSendsTheSpeederBikeAfterLuke() {
        LookTable table = board("aratech-corporation");
        table.playAll();
        assertSame(table.card("dark"), table.card("luke").getAtLocation());
        assertSame(table.card("dark"), table.card("bike").getAtLocation());
        assertSame(table.card("bike"), table.card("scout").getAttachedTo());
    }

    @Test
    public void JediArchivesStandsBesideTheCouncilChamber() {
        LookTable table = board("jedi-archives");
        table.playAll();
        assertNextToEachOther(table, "archives", "council");
        assertSame(table.card("council"), table.card("luke").getAtLocation());
    }

    private static boolean lostPileIsFaceDown(LookTable table, String player) {
        return table.gameState().isLostPileTurnedOver(player);
    }

    private static float hyperspeed(LookTable table, String name) {
        return table.game().getModifiersQuerying().getHyperspeed(table.gameState(), table.card(name));
    }

    @Test
    public void DetentionBlockControlRoomComesBackToTheTopWithEverybodyThere() {
        LookTable table = board("detention-block-control-room");
        assertTrue(row(table).contains(table.card("darkRoom")));
        assertFalse(row(table).contains(table.card("lightRoom")));
        int place = row(table).indexOf(table.card("darkRoom"));

        table.playAll();
        assertEquals(place, row(table).indexOf(table.card("lightRoom")));
        assertFalse(row(table).contains(table.card("darkRoom")));
        assertSame(table.card("lightRoom"), table.card("luke").getAtLocation());
        assertSame(table.card("lightRoom"), table.card("trooper").getAtLocation());
    }

    @Test
    public void TheyreTrackingUsBringsTheEndorSystemInTheOpponentsTurn() {
        LookTable table = board("theyre-tracking-us");
        table.playStep(1);
        assertTrue(row(table).contains(table.card("forest")));
        assertFalse(row(table).contains(table.card("endor")));

        table.playStep(2);
        assertEquals(DS, table.gameState().getCurrentPlayerId());
        assertTrue(row(table).containsAll(List.of(table.card("forest"), table.card("endor"), table.lightStart(), table.darkStart())));
        assertTrue(inLostPile(table.card("tracking")));
    }

    @Test
    public void Gold2IsLostAndTheXwingIsNoLongerHit() {
        LookTable table = board("gold-2");
        table.playStep(1);
        assertTrue(table.gameState().getBattleState().getAllCardsParticipating()
                .containsAll(List.of(table.card("gold2"), table.card("xwing"), table.card("tie"))));

        // Gold 2 is offered only while another starfighter there is hit
        table.playStep(2);
        assertTrue(inLostPile(table.card("gold2")));
        assertTrue(inLostPile(table.card("biggs")));
        assertFalse(table.card("xwing").isHit());
        assertSame(table.card("trench"), table.card("xwing").getAtLocation());
    }

    @Test
    public void EyesInTheDarkHidesTheOpponentsLostPileOnly() {
        LookTable table = board("eyes-in-the-dark");
        assertEquals(Zone.TOP_OF_LOST_PILE, table.card("tarkin").getZone());
        assertEquals(Zone.TOP_OF_LOST_PILE, table.card("leia").getZone());

        table.playStep(1);
        assertTrue(lostPileIsFaceDown(table, DS));
        assertFalse(lostPileIsFaceDown(table, LS));
        int lost = table.gameState().getLostPile(DS).size();

        table.playStep(2);
        assertTrue(table.gameState().getLostPile(DS).size() > lost + 1);
        assertTrue(lostPileIsFaceDown(table, DS));
        assertNull(table.gameState().getBattleState());
    }

    @Test
    public void ThisIsNotGoodSetsHyperspeedToZeroUntilTheTurnEnds() {
        LookTable table = board("this-is-not-good");
        assertEquals(5, hyperspeed(table, "xwing"), 0.001);
        int force = table.gameState().getForcePileSize(DS);

        table.playStep(1);
        assertEquals(0, hyperspeed(table, "xwing"), 0.001);
        assertEquals(3, hyperspeed(table, "flagship"), 0.001);
        assertEquals(force - 3, table.gameState().getForcePileSize(DS));

        table.playStep(2);
        assertEquals(5, hyperspeed(table, "xwing"), 0.001);
    }

    @Test
    public void Im4BringsFourStormtroopersAndEndsTheForceDrain() {
        LookTable table = board("im4-099");
        List<String> troopers = List.of("t1", "t2", "t3", "t4", "t5");
        table.playStep(1);
        assertEquals(1, troopers.stream().filter(name -> table.card(name).getAtLocation() == table.card("farm")).count());

        table.playStep(2);
        assertEquals(4, troopers.stream().filter(name -> table.card(name).getAtLocation() == table.card("farm")).count());
        assertEquals(1, table.gameState().getHand(DS).size());
        assertTrue(table.gameState().getLostPile(DS).isEmpty());
        assertNull(table.gameState().getForceDrainState());
    }

    @Test
    public void IndependentOperationTurnsOverAndBack() {
        LookTable table = board("independent-operation");
        assertFalse(table.card("objective").isFlipped());

        table.playStep(1);
        assertTrue(table.card("objective").isFlipped());

        table.playStep(2);
        assertSame(table.card("bespin"), table.card("tie").getAtLocation());
        assertFalse(table.card("objective").isFlipped());
    }

    @Test
    public void DreadedImperialStarfleetHoldsTheTieUntilItDeploys() {
        LookTable table = board("dreaded-imperial-starfleet");
        table.playStep(1);
        assertSame(table.card("starfleet"), table.card("tie").getStackedOn());
        assertEquals(Zone.STACKED, table.card("tie").getZone());
        assertTrue(table.gameState().getLostPile(DS).isEmpty());

        table.playStep(2);
        assertSame(table.darkStart(), table.card("tie").getAtLocation());
        assertTrue(table.gameState().getStackedCards(table.card("starfleet")).isEmpty());
    }

    @Test
    public void SkrillingCarriesTheStolenBlaster() {
        LookTable table = board("skrilling");
        assertSame(table.card("trooper"), table.card("blaster").getAttachedTo());

        table.playAll();
        assertTrue(inLostPile(table.card("trooper")));
        assertSame(table.card("skrilling"), table.card("blaster").getAttachedTo());
        assertEquals(DS, table.card("blaster").getOwner());
    }

    @Test
    public void QuietlyObservingGivesTheLightsaberToAurraSing() {
        LookTable table = board("quietly-observing");
        table.playAll();
        assertSame(table.card("aurra"), table.card("saber").getAttachedTo());
        assertTrue(inLostPile(table.card("observing")));
        assertSame(table.darkStart(), table.card("luke").getAtLocation());
        assertSame(table.darkStart(), table.card("aurra").getAtLocation());
    }

    @Test
    public void EWebBlasterMovesWithItsTwoWarriors() {
        LookTable table = board("e-web-blaster");
        int force = table.gameState().getForcePileSize(DS);

        table.playAll();
        assertSame(table.darkStart(), table.card("eweb").getAttachedTo());
        assertSame(table.darkStart(), table.card("first").getAtLocation());
        assertSame(table.darkStart(), table.card("second").getAtLocation());
        assertSame(table.card("cantina"), table.card("tarkin").getAtLocation());
        assertEquals(force - 3, table.gameState().getForcePileSize(DS));
    }

    @Test
    public void WhaaaaaowThrowsTheTrooperToTheNextSite() {
        LookTable table = board("whaaaaaow");
        table.playAll();
        assertSame(table.card("farm"), table.card("trooper").getAtLocation());
        assertSame(table.darkStart(), table.card("rancor").getAtLocation());
        assertNull(table.gameState().getAttackState());
    }

    @Test
    public void JabbasPalaceSabaccCountsJabbasTwoAliensAsFours() {
        LookTable table = board("jabbas-palace-sabacc");
        table.playStep(1);
        assertEquals(2, table.gameState().getSabaccHand(DS).size());

        table.playStep(2);
        assertEquals(0, table.gameState().getSabaccHand(DS).size());
        // 4 + 4 beats 3 + 3: the winner takes a card of the loser, which is no stake, so it is lost
        assertEquals(1, List.of("lightOne", "lightTwo").stream().filter(name -> inLostPile(table.card(name))).count());
    }

    @Test
    public void R2D2AndC3POLandAtDuneSeaWhenTheirStarshipIsLost() {
        LookTable table = board("r2d2-c3po-dune-sea");
        assertSame(table.card("ywing"), table.card("droids").getAttachedTo());

        table.playAll();
        assertTrue(inLostPile(table.card("ywing")));
        assertSame(table.card("dune"), table.card("droids").getAtLocation());
    }

    @Test
    public void TheShieldWillBeDownInMomentsCancelsEchoBaseSensorsAtOnce() {
        LookTable table = board("shield-will-be-down");
        table.playAll();
        assertTrue(inLostPile(table.card("sensors")));
        assertTrue(table.gameState().getAttachedCards(table.card("ridge")).isEmpty());
        assertTrue(row(table).containsAll(List.of(table.card("marker5"), table.card("ridge"), table.card("generators"))));
    }
}
