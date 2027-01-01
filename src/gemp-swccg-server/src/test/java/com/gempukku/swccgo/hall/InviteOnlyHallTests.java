package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.db.DeckDAO;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.guest.GuestDecks;
import com.gempukku.swccgo.guest.PlayNowSide;
import com.gempukku.swccgo.PrivateInformationException;
import com.gempukku.swccgo.chat.ChatRoomMediator;
import com.gempukku.swccgo.game.ParticipantCommunicationVisitor;
import com.gempukku.swccgo.game.SwccgGameMediator;
import org.junit.Test;
import org.junit.function.ThrowingRunnable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class InviteOnlyHallTests {
    private PlayNowTestServer server() throws Exception {
        PlayNowTestServer s = new PlayNowTestServer();
        s.hallServer.setOperational();
        var field = SwccgoServer.class.getDeclaredField("_deckDao");
        field.setAccessible(true);
        var dao = (DeckDAO) field.get(s.swccgoServer);
        when(dao.getDeckForPlayer(any(Player.class), eq("light"))).thenReturn(GuestDecks.deck(PlayNowSide.LIGHT));
        when(dao.getDeckForPlayer(any(Player.class), eq("dark"))).thenReturn(GuestDecks.deck(PlayNowSide.DARK));
        return s;
    }

    @Test
    public void InviteOnlyHallMarksTheInviteeAndRefusesOtherJoiners() throws Exception {
        //test1: the invitee's hall row is invite-only and invitedYou
        //test2: a third player's row is invite-only and not invitedYou
        //test3: the host is already seated, so playing is true and invitedYou is false
        //test4: a third player cannot join
        //test5: the invited player can join
        PlayNowTestServer s = server();
        Player host = s.member(1, "inviteHost");
        Player invitee = s.member(2, "inviteGuest");
        Player other = s.member(3, "inviteOther");
        s.hallServer.createNewTable("premiere_reflections_gold", host, "light", false, "inviteGuest", false, null,
                false, null, null, false, "default", true, null);

        HallInfoVisitor inviteeView = mock(HallInfoVisitor.class);
        s.hallServer.processHall(invitee, inviteeView);
        var inviteeRow = mockingDetails(inviteeView).getInvocations().stream()
                .filter(i -> i.getMethod().getName().equals("visitTable")).findFirst().orElseThrow();
        assertEquals(Boolean.TRUE, inviteeRow.getArgument(21)); //test1
        assertEquals(Boolean.TRUE, inviteeRow.getArgument(22)); //test1
        assertEquals(Boolean.FALSE, inviteeRow.getArgument(12)); // not seated

        HallInfoVisitor otherView = mock(HallInfoVisitor.class);
        s.hallServer.processHall(other, otherView);
        var otherRow = mockingDetails(otherView).getInvocations().stream()
                .filter(i -> i.getMethod().getName().equals("visitTable")).findFirst().orElseThrow();
        assertEquals(Boolean.TRUE, otherRow.getArgument(21)); //test2
        assertEquals(Boolean.FALSE, otherRow.getArgument(22)); //test2

        HallInfoVisitor hostView = mock(HallInfoVisitor.class);
        s.hallServer.processHall(host, hostView);
        var hostRow = mockingDetails(hostView).getInvocations().stream()
                .filter(i -> i.getMethod().getName().equals("visitTable")).findFirst().orElseThrow();
        assertEquals(Boolean.TRUE, hostRow.getArgument(12)); //test3
        assertEquals(Boolean.TRUE, hostRow.getArgument(21));
        assertEquals(Boolean.FALSE, hostRow.getArgument(22)); //test3

        try {
            s.hallServer.joinTableAsPlayer(otherRow.getArgument(0), other, "dark", false, null);
            fail();
        } catch (HallException ignored) {
        } //test4
        assertTrue(s.hallServer.joinTableAsPlayer(inviteeRow.getArgument(0), invitee, "dark", false, null)); //test5
    }

    private static final String FORMAT = "premiere_reflections_gold";

    private static TableAccess join(String names) {
        return new TableAccess(true, names, TableAccess.Watch.ANYONE, null);
    }

    private static TableAccess watch(TableAccess.Watch watch, String names) {
        return new TableAccess(false, null, watch, names);
    }

    private static void open(PlayNowTestServer s, Player host, String desc, TableAccess access) throws Exception {
        s.hallServer.createNewTable(FORMAT, host, "light", false, desc, access, null, false, null, null, false, null);
    }

    private static Map<String, String> row(PlayNowTestServer s, Player viewer) {
        Map<String, Map<String, String>> rows = new LinkedHashMap<>();
        HallChannelVisitor visitor = mock(HallChannelVisitor.class);
        doAnswer(i -> {
            Map<String, String> row = new LinkedHashMap<>(i.<Map<String, String>>getArgument(1));
            row.put("id", i.getArgument(0));
            return rows.put(i.getArgument(0), row);
        }).when(visitor).addTable(any(), any());
        s.hallServer.signupUserForHall(viewer, visitor);
        assertEquals(1, rows.size());
        return rows.values().iterator().next();
    }

    private static String refusal(ThrowingRunnable what) {
        return assertThrows(HallException.class, what).getMessage();
    }

    private static Player typed(PlayNowTestServer s, int id, String name, String type) {
        Player p = new Player(id, name, "x", type, null, null, null, null);
        when(s.playerDAO.getPlayer(name)).thenReturn(p);
        return p;
    }

    @Test
    public void ThreeNamedPlayersMayJoinATableForTwoAndNobodyElse() throws Exception {
        PlayNowTestServer s = server();
        Player host = s.member(1, "Host"), leia = s.member(2, "Leia"), han = s.member(3, "Han Solo"), luke = s.member(4, "Luke"), other = s.member(5, "Other");
        Player admin = typed(s, 6, "Admin", "a");
        when(s.playerDAO.getPlayer("LUKE")).thenReturn(luke);
        //test1: a name that isn't a player is refused by name, and no table is made
        assertTrue(refusal(() -> open(s, host, "", join("Leia, Lukke"))).contains("no player named 'Lukke'"));
        assertTrue(refusal(() -> open(s, host, "", join(""))).contains("at least one"));
        //test2: names in any letter case; the description is free text and says nothing about who may join
        open(s, host, "Other", join("Leia, Han Solo, LUKE"));
        String id = row(s, host).get("id");
        for (Player invited : List.of(leia, han, luke))
            assertEquals("true", row(s, invited).get("invitedYou"));
        //test3: everybody sees the table and who is invited; the others can't join, an administrator neither
        for (Player stranger : List.of(other, admin)) {
            assertEquals("true", row(s, stranger).get("isInviteOnly"));
            assertEquals("Leia, Han Solo, Luke", row(s, stranger).get("invited"));
            assertNull(row(s, stranger).get("invitedYou"));
            assertTrue(refusal(() -> s.hallServer.joinTableAsPlayer(id, stranger, "dark", false, null)).contains("you are not invited"));
        }
        //test4: only the host may invite more, and then they may join
        assertEquals("true", row(s, host).get("youAreHost"));
        assertTrue(refusal(() -> s.hallServer.invitePlayers(id, leia, "Other")).contains("Only the host"));
        assertTrue(refusal(() -> s.hallServer.invitePlayers(id, host, "Nobody Here")).contains("no player named"));
        s.hallServer.invitePlayers(id, host, "Other");
        assertEquals("true", row(s, other).get("invitedYou"));
        assertTrue(s.hallServer.joinTableAsPlayer(id, other, "dark", false, null));
        //test5: once it has started nobody can be invited
        assertTrue(refusal(() -> s.hallServer.invitePlayers(id, host, "Leia")).contains("already taken"));
        //test6: who may join says nothing about who may watch
        assertEquals("true", row(s, leia).get("watchable"));
        assertTrue(game(s, host).canWatch(admin) && game(s, host).canWatch(leia));
    }

    private static SwccgGameMediator game(PlayNowTestServer s, Player viewer) {
        return s.swccgoServer.getGameById(row(s, viewer).get("gameId"));
    }

    private static void sees(PlayNowTestServer s, Player player, boolean allowed) throws Exception {
        SwccgGameMediator game = game(s, player);
        ChatRoomMediator chat = s.chatServer.getChatRoom(SwccgoServer.getChatRoomName(game.getGameId()));
        assertEquals(player.getName(), String.valueOf(allowed), row(s, player).get("watchable"));
        if (allowed) {
            game.signupUserForGame(player, mock(ParticipantCommunicationVisitor.class));
            chat.joinUser(player.getName(), player.hasType(Player.Type.ADMIN), false);
        } else {
            // the direct link of the game, its polls, its cards and its chat
            assertThrows(PrivateInformationException.class, () -> game.signupUserForGame(player, mock(ParticipantCommunicationVisitor.class)));
            assertThrows(PrivateInformationException.class, () -> game.getCommunicationChannel(player, 1));
            assertEquals("", game.produceCardInfo(player, game.getGameState().getAllPermanentCards().get(0).getCardId()));
            assertThrows(PrivateInformationException.class, () -> chat.joinUser(player.getName(), false, false));
            assertThrows(PrivateInformationException.class, () -> chat.sendMessage(player.getName(), "hello", false));
        }
    }

    @Test
    public void WhoCanWatchIsAnyoneNamedPlayersOrNobody() throws Exception {
        for (TableAccess.Watch watch : TableAccess.Watch.values()) {
            PlayNowTestServer s = server();
            Player host = s.member(1, "Host"), rival = s.member(2, "Rival"), friend = s.member(3, "Friend"), other = s.member(4, "Other");
            Player admin = typed(s, 5, "Admin", "a"), commentator = typed(s, 6, "Commentator", "c");
            open(s, host, "", watch(watch, "Friend"));
            //test1: the waiting table says so, and anyone may join it
            assertEquals(watch == TableAccess.Watch.ANYONE ? null : watch.name().toLowerCase(), row(s, other).get("watch"));
            assertTrue(s.hallServer.joinTableAsPlayer(row(s, rival).get("id"), rival, "dark", false, null));
            //test2: the hall, the link of the game and its chat agree
            sees(s, other, watch == TableAccess.Watch.ANYONE);
            sees(s, commentator, watch == TableAccess.Watch.ANYONE);
            sees(s, friend, watch != TableAccess.Watch.NOBODY);
            sees(s, admin, true);
            //test3: who plays always sees the game
            assertTrue(game(s, host).canWatch(host) && game(s, host).canWatch(rival));
        }
    }

    @Test
    public void NamedWatchersAreChecked() throws Exception {
        PlayNowTestServer s = server();
        Player host = s.member(1, "Host");
        s.member(2, "Leia");
        assertTrue(refusal(() -> open(s, host, "", watch(TableAccess.Watch.NAMED, "Lea"))).contains("no player named 'Lea'"));
        assertTrue(refusal(() -> open(s, host, "", watch(TableAccess.Watch.NAMED, " , "))).contains("at least one"));
        //test2: a word the server doesn't know closes the game rather than opening it
        assertEquals(TableAccess.Watch.NOBODY, TableAccess.watchOf("friends"));
        assertEquals(TableAccess.Watch.ANYONE, TableAccess.watchOf(null));
    }

    @Test
    public void WithoutChoicesATableIsOpenAsBefore() throws Exception {
        PlayNowTestServer s = server();
        Player host = s.member(1, "Host"), other = s.member(2, "Other");
        open(s, host, "come and play", TableAccess.OPEN);
        Map<String, String> row = row(s, other);
        assertEquals("Casual - come and play", row.get("tournament"));
        assertEquals("false", row.get("isInviteOnly"));
        for (String more : List.of("invited", "invitedYou", "watch", "youAreHost"))
            assertFalse(more, row.containsKey(more));
        assertTrue(refusal(() -> s.hallServer.invitePlayers(row.get("id"), host, "Other")).contains("Anyone can join"));
    }

    @Test
    public void ABotTableIsNotInviteOnly() throws Exception {
        PlayNowTestServer s = server();
        Player host = s.member(1, "Host");
        s.member(2, "Leia");
        assertTrue(refusal(() -> s.hallServer.createNewTable(FORMAT, host, "light", false, "", join("Leia"), null, true, "BEGINNER", "dark", false, null))
                .contains("Bot games cannot be invite-only"));
    }
}
