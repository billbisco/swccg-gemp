package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.db.DeckDAO;
import com.gempukku.swccgo.db.DeckSerialization;
import com.gempukku.swccgo.db.PlayerDAO;
import com.gempukku.swccgo.db.PublicDeckDAO;
import com.gempukku.swccgo.db.PublicDeckDAO.PublicDeck;
import com.gempukku.swccgo.decks.DeckFinder;
import com.gempukku.swccgo.decks.DeckMatch;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.guest.GuestDecks;
import com.gempukku.swccgo.guest.PlayNowSide;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** "Play this deck": which found decks can be played against each other, and the game or the table they start. Nobody's saved decks are touched. */
public class FoundDeckHallTests {
    private static final long YEAR = 365L * 86400000;
    private final List<PublicDeck> _public = new ArrayList<>();
    private PlayNowTestServer _server;
    private DeckDAO _saved;
    private Player _leia, _han, _luke;
    private DeckMatch _match;

    @Before
    public void setUp() throws Exception {
        _server = new PlayNowTestServer();
        _server.hallServer.setOperational();
        var field = SwccgoServer.class.getDeclaredField("_deckDao");
        field.setAccessible(true);
        _saved = (DeckDAO) field.get(_server.swccgoServer);
        when(_server.gameRecorder.recordGame(any(), any(), any(), any())).thenReturn(mock(GameRecorder.GameRecordingInProgress.class));
        when(_server.gameRecorder.recordGame(any(), any(), any(), any(), any())).thenReturn(mock(GameRecorder.GameRecordingInProgress.class));
        _leia = _server.member(1, "Leia");
        _han = _server.member(2, "Han");
        _luke = _server.member(3, "Luke");
        String light = DeckSerialization.buildContentsFromDeck(GuestDecks.deck(PlayNowSide.LIGHT)), dark = DeckSerialization.buildContentsFromDeck(GuestDecks.deck(PlayNowSide.DARK));
        add("t1", "cup", 31, dark);
        add("t2", "other", 31, light);
        add("t3", "cup", 31, light);
        add("t4", "old", 20, light);
        add("t5", "cup", 31, light + ",9999_1");
        add("t6", "cup", 31, "1_19");
        PublicDeckDAO decks = mock(PublicDeckDAO.class);
        when(decks.tournamentDecks(anyInt())).thenReturn(_public);
        _match = new DeckMatch(new DeckFinder(decks, mock(DeckDAO.class), mock(PlayerDAO.class), VirtualTableScenario._cardLibrary, null, List::of, code -> code, null), VirtualTableScenario._formatLibrary);
    }

    private void add(String id, String event, int year, String contents) {
        _public.add(new PublicDeck(id, false, "Deck " + id, "P" + id, event, "Event " + event, "open", year * YEAR + 200L * 86400000, contents, 0));
    }

    private AwaitingTable open(String deck, String other, String aiSkill, TableAccess access) throws HallException {
        DeckMatch.Playable one = _match.look(deck), two = _match.look(other);
        return _server.hallServer.createTableWithDecks(_match.format(one, two), _leia, one.cards(), two.cards(), aiSkill, access);
    }

    private String[] offer(Player viewer) {
        String[] offer = new String[2];
        _server.hallServer.processHall(viewer, mock(HallInfoVisitor.class, call -> {
            if (call.getMethod().getName().equals("visitTable"))
                offer[0] = call.getArgument(0);
            if (call.getMethod().getName().equals("visitOfferedDeck"))
                offer[1] = call.getArgument(1);
            return null;
        }));
        return offer;
    }

    @Test
    public void TheOtherSideComesFromTheSameEventFirst() {
        assertEquals("[t3 event, t2 year, t4 null]", _match.opponents(_match.look("t1"), "", 12).stream().map(one -> one.deck().deck().id() + " " + one.same()).toList().toString());
        assertEquals(1, _match.opponents(_match.look("t1"), "", 1).size());
        assertEquals("[t4]", _match.opponents(_match.look("t1"), "event OLD", 12).stream().map(one -> one.deck().deck().id()).toList().toString());
    }

    @Test
    public void ADeckThatCannotBeBuiltSaysWhy() {
        for (String id : List.of("t5", "t6")) {
            DeckMatch.Playable deck = _match.look(id);
            assertNull(deck.cards());
            assertTrue(deck.problem(), deck.problem().contains("can't be played") && !deck.problem().contains("<"));
        }
        assertNull(_match.look("t99"));
        assertNull(_match.look(null));
    }

    @Test
    public void AgainstTheComputer() throws Exception {
        AwaitingTable table = open("t1", "t3", "BEGINNER", TableAccess.OPEN);
        SwccgGameMediator game = _server.swccgoServer.getGameById(table.getStartedGameId());
        assertNotNull(game);
        game.getPlayersPlaying().forEach(player -> assertEquals(player.getPlayerId().equals("Leia") ? "Deck t1" : "Deck t3", player.getDeck().getDeckName()));
        verifyNoInteractions(_saved);
    }

    @Test
    public void AFriendJoinsWithTheOfferedDeck() throws Exception {
        open("t1", "t3", null, new TableAccess(true, "Han", TableAccess.Watch.ANYONE, null));
        String[] offer = offer(_han);
        assertEquals("Deck t3", offer[1]);
        assertThrows(HallException.class, () -> _server.hallServer.joinTableWithOfferedDeck(offer[0], _luke));
        _server.hallServer.joinTableWithOfferedDeck(offer[0], _han);
        verifyNoInteractions(_saved);
        //test2: the table is gone, and with it the offer
        assertNull(offer(_luke)[1]);
    }

    @Test
    public void AFriendMayPlayTheirOwnDeckInstead() throws Exception {
        SwccgDeck own = GuestDecks.deck(PlayNowSide.LIGHT);
        when(_saved.getDeckForPlayer(any(Player.class), eq("mine"))).thenReturn(own);
        AwaitingTable table = open("t1", "t3", null, TableAccess.OPEN);
        _server.hallServer.joinTableAsPlayer(offer(_han)[0], _han, "mine", false, null);
        assertTrue(table.getPlayers().stream().anyMatch(player -> player.getPlayerId().equals("Han") && player.getDeck().getDeckName().equals(own.getDeckName())));
        verify(_saved, never()).saveDeckForPlayer(any(), any(), any());
    }

    @Test
    public void WhatTheHallRefuses() throws Exception {
        //test1: two decks of one side
        assertThrows(HallException.class, () -> open("t2", "t3", null, TableAccess.OPEN));
        assertThrows(HallException.class, () -> open("t2", "t3", "BEGINNER", TableAccess.OPEN));
        //test2: an unknown friend
        assertThrows(HallException.class, () -> open("t1", "t3", null, new TableAccess(true, "Nobody", TableAccess.Watch.ANYONE, null)));
        assertNull(offer(_han)[0]);
        //test3: a table without a deck to offer
        when(_saved.getDeckForPlayer(any(Player.class), eq("mine"))).thenReturn(GuestDecks.deck(PlayNowSide.LIGHT));
        _server.hallServer.createNewTable("open", _leia, "mine", false, null, TableAccess.OPEN, null, false, null, null, false, null);
        String id = offer(_han)[0];
        assertThrows(HallException.class, () -> _server.hallServer.joinTableWithOfferedDeck(id, _han));
    }
}
