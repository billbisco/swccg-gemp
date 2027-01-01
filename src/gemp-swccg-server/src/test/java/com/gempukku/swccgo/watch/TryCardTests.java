package com.gempukku.swccgo.watch;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.timing.DefaultUserFeedback;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.Test;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.Assert.*;

/** "Try this card": a board for any card. */
public class TryCardTests {
    private static LookCheck check(String cardId, TryCard.Start start) {
        return TryCard.of(VirtualTableScenario._cardLibrary, cardId, start);
    }

    private static DefaultUserFeedback _feedback;

    private static LookTable board(LookCheck check) {
        Map<String, SwccgDeck> decks = Map.of("Dark", LookTable.deck(check, Side.DARK), "Light", LookTable.deck(check, Side.LIGHT));
        DefaultUserFeedback feedback = new DefaultUserFeedback();
        DefaultSwccgGame game = new DefaultSwccgGame(VirtualTableScenario._formatLibrary.getFormat(LookGames.FORMAT_CODE), decks, feedback,
                VirtualTableScenario._cardLibrary, new HashMap<>(Map.of("Dark", 0, "Light", 0)), false);
        feedback.setGame(game);
        _feedback = feedback;
        LookTable table = new LookTable(game, feedback, check);
        table.setUp();
        return table;
    }

    private static PhysicalCard tried(LookTable table) {
        return table.card("tested");
    }

    @Test
    public void ACharacterStandsAmongFriendsAndEnemies() {
        LookTable table = board(check("1_168", null));
        assertSame(table.darkStart(), tried(table).getAtLocation());
        assertSame(table.darkStart(), table.card("person-1_19").getAtLocation());
        assertEquals("no second Vader", List.of(), table.gameState().getAllPermanentCards().stream()
                .filter(card -> card != tried(table) && card.getTitle().equals("Darth Vader")).toList());
        assertEquals("Dark", table.gameState().getCurrentPlayerId());
        assertEquals(Phase.CONTROL, table.gameState().getCurrentPhase());
    }

    @Test
    public void ACardWaitsInTheHandWithForceToPlayIt() {
        LookTable table = board(check("5_23", null)); // Frozen Assets, an Effect
        assertEquals(Zone.HAND, tried(table).getZone());
        assertEquals("Light", table.gameState().getCurrentPlayerId());
        assertEquals(Phase.DEPLOY, table.gameState().getCurrentPhase());
        assertTrue(table.gameState().getForcePileSize("Light") >= 15);
        // a character too, when asked for, and the game offers to deploy it
        LookTable vader = board(check("1_168", TryCard.Start.IN_HAND));
        assertEquals(Zone.HAND, tried(vader).getZone());
        assertNotNull(LookMove.use(Side.DARK, "tested", "Deploy").answer(vader, "Dark", _feedback.getAwaitingDecision("Dark")));
    }

    @Test
    public void OlderVersionsAndLargeCardsAreThatVeryCard() {
        for (String id : List.of("211_10o", "7_297~", "7_297*~")) {
            LookCheck check = check(id, null);
            assertEquals(List.of(id), check.cardIds());
            assertEquals(id, tried(board(check)).getBlueprintId(true));
        }
        assertEquals("7_297*~", check("7_297~*", null).cardIds().get(0));
    }

    @Test
    public void PlacesAndPeopleInTheTextAreThere() {
        LookTable hoth = board(check("3_55", null)); // the system itself, with starships
        assertEquals(Zone.LOCATIONS, tried(hoth).getZone());
        assertSame(tried(hoth), hoth.card("xwing").getAtLocation());
        LookTable scout = board(check("10_10", null)); // Luke Skywalker, Rebel Scout: the second Death Star in his text, in orbit at Endor
        assertEquals(Zone.LOCATIONS, scout.card("place-8_157").getZone());
        assertEquals("Endor", scout.card("place-9_142").getSystemOrbited());
        // a site of a planet that is not here waits in the hand
        assertEquals(Zone.HAND, tried(board(check("4_83", null))).getZone());
    }

    @Test
    public void WhatIsNoCardHasNoBoard() {
        for (String id : new String[]{null, "", "1_99999", "1_168_BACK", "7_297~~", "frozen-assets", "../1_168", "1_168 ", "999999_1"})
            assertNull(id, check(id, null));
    }

    /** One card in 500; every card with -DtryCard.every=1 (an hour). Lists the cards that have no board. */
    @Test
    public void EveryCardHasABoard() throws Exception {
        int from = Integer.getInteger("tryCard.from", 0), every = Integer.getInteger("tryCard.every", 500);
        Map<String, String> failed = new TreeMap<>();
        int tried = 0;
        List<String> ids = new ArrayList<>();
        try (InputStream cards = TryCard.class.getResourceAsStream("/card_blueprint_database.json")) {
            for (Object card : JSON.parseArray(new String(cards.readAllBytes(), StandardCharsets.UTF_8)))
                if (!((JSONObject) card).getString("cardId").endsWith("_BACK"))
                    ids.add(((JSONObject) card).getString("cardId"));
        }
        for (int i = from; i < ids.size(); i += every) {
            for (TryCard.Start start : TryCard.Start.values()) {
                LookCheck check = check(ids.get(i), start);
                if (check == null) {
                    failed.put(ids.get(i), "no such card");
                    continue;
                }
                if (start == TryCard.Start.IN_HAND && !TryCard.starts(VirtualTableScenario._cardLibrary.getSwccgoCardBlueprint(ids.get(i))).contains(start))
                    continue;
                tried++;
                try {
                    board(check);
                } catch (RuntimeException | StackOverflowError exp) {
                    StackTraceElement at = exp.getStackTrace().length == 0 ? null : exp.getStackTrace()[0];
                    failed.put(ids.get(i) + " " + check.title() + " " + start, exp + " " + at);
                }
            }
        }
        failed.forEach((id, why) -> System.out.println("NOBOARD " + id + ": " + why));
        System.out.println("BOARDS " + tried + ", without " + failed.size());
        assertEquals(Map.of(), failed);
    }
}
