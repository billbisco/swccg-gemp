package com.gempukku.swccgo.watch;

import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.timing.DefaultUserFeedback;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.Test;

import java.util.Arrays;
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
}
