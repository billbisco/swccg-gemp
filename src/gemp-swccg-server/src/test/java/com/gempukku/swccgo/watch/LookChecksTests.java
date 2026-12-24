package com.gempukku.swccgo.watch;

import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.timing.DefaultUserFeedback;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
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
        return java.util.Arrays.stream(names)
                .sorted(java.util.Comparator.comparing((String name) -> table.card(name).getLocationZoneIndex()))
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
}
