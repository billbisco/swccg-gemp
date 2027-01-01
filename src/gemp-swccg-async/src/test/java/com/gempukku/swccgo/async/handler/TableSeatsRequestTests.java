package com.gempukku.swccgo.async.handler;

import com.gempukku.polling.LongPollingSystem;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgFormat;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.game.seats.Multiplayer;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.setup.GameOptions;
import com.gempukku.swccgo.hall.AwaitingTable;
import com.gempukku.swccgo.hall.HallException;
import com.gempukku.swccgo.hall.TableAccess;
import com.gempukku.swccgo.hall.TableSeats;
import com.gempukku.swccgo.league.LeagueService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** The requests of tables for more than two players (docs/multiplayer.md); the hall itself is SeatsHallTests. */
public class TableSeatsRequestTests {
    private GuestHandlerFixture f;
    private HallRequestHandler handler;
    private String cookie;

    @BeforeEach
    public void setup() throws Exception {
        f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        cookie = f.member("Bill");
        var library = new SwccgCardBlueprintLibrary();
        f.context.put(SwccgCardBlueprintLibrary.class, library);
        f.context.put(SwccgoFormatLibrary.class, new SwccgoFormatLibrary(library));
        f.context.put(LeagueService.class, mock(LeagueService.class));
        handler = new HallRequestHandler(f.context, mock(LongPollingSystem.class));
    }

    @AfterEach
    public void readTheConfigurationAgain() {
        Multiplayer.setForTests(null);
    }

    private RecordingResponseWriter post(String uri, String body) throws Exception {
        var writer = new RecordingResponseWriter();
        handler.handleRequest(uri, Requests.post("/gemp-swccg-server/hall" + uri, body, cookie), f.context, writer, null);
        assertEquals(200, writer.status);
        return writer;
    }

    @Test
    public void WhoCanJoinAndWatchReachesTheHall() throws Exception {
        when(f.hall.createNewTable(any(), any(), any(), anyBoolean(), any(), any(TableAccess.class), any(), anyBoolean(), any(), any(), anyBoolean(), any()))
                .thenThrow(new HallException("stop here"));
        //test1: the two choices
        post("", "format=open&deckName=mine&tableDesc=fun&isInviteOnly=true&invited=Leia%2C+Han&isPrivate=true&watch=named&watchers=Luke");
        verify(f.hall).createNewTable(eq("open"), any(), eq("mine"), eq(false), eq("fun"), eq(new TableAccess(true, "Leia, Han", TableAccess.Watch.NAMED, "Luke")),
                isNull(), eq(false), isNull(), isNull(), anyBoolean(), any());
        //test2: a page from before them: the names are the description, and private is for nobody to watch
        post("", "format=open&deckName=mine&tableDesc=Leia&isInviteOnly=true&isPrivate=true");
        verify(f.hall).createNewTable(any(), any(), any(), anyBoolean(), eq(""), eq(new TableAccess(true, "Leia", TableAccess.Watch.NOBODY, null)),
                any(), anyBoolean(), any(), any(), anyBoolean(), any());
        //test3: inviting more
        post("/t1/invite", "invited=Leia");
        verify(f.hall).invitePlayers(eq("t1"), argThat(p -> p.getName().equals("Bill")), eq("Leia"));
    }

    @Test
    public void EachRequestReachesItsHallMethod() throws Exception {
        //test1: joining with and without a seat
        post("/t1", "deckName=mine&sampleDeck=false&seat=3");
        verify(f.hall).joinTableAsPlayer(eq("t1"), argThat(p -> p.getName().equals("Bill")), eq("mine"), eq(false), isNull(), eq(3));
        post("/t2", "deckName=mine&sampleDeck=false");
        verify(f.hall).joinTableAsPlayer(eq("t2"), any(), eq("mine"), eq(false), isNull(), isNull());
        //test2: moving sends no deck; a seat that is not a seat number is no seat
        post("/t3", "deckName=&sampleDeck=false&seat=2");
        verify(f.hall).joinTableAsPlayer(eq("t3"), any(), eq(""), eq(false), isNull(), eq(2));
        post("/t4", "deckName=mine&sampleDeck=false&seat=9");
        verify(f.hall).joinTableAsPlayer(eq("t4"), any(), any(), anyBoolean(), isNull(), isNull());
        //test3: bots, start, and leaving still goes where it went
        post("/t1/seat/4/bot", "aiSkill=RANDO&deckName=mine&sampleDeck=false");
        verify(f.hall).addBotToSeat(eq("t1"), any(), eq(4), eq("RANDO"), eq("mine"), eq(false), isNull());
        post("/t1/seat/4/removeBot", "");
        verify(f.hall).removeBotFromSeat(eq("t1"), any(), eq(4));
        post("/t1/seat/2/removePerson", "");
        verify(f.hall).removePersonFromSeat(eq("t1"), any(), eq(2));
        post("/t1/start", "");
        verify(f.hall).startTable(eq("t1"), any());
        post("/t1/leave", "");
        verify(f.hall).leaveAwaitingTable(any(), eq("t1"));
        //test4: a refusal reaches the page as its message
        when(f.hall.startTable(eq("t5"), any())).thenThrow(new HallException("One seat is still open."));
        assertEquals("One seat is still open.", post("/t5/start", "").xml.getDocumentElement().getAttribute("message"));
    }

    @Test
    public void ANewTableWithSeatsTellsThePageItsId() throws Exception {
        //test1: the page gets the table's id so it can open the seats; a table for two answers as before (nothing)
        AwaitingTable seats = mock(AwaitingTable.class), forTwo = mock(AwaitingTable.class);
        when(seats.getSeats()).thenReturn(new TableSeats(SeatPlan.Mode.TWO_ON_TWO, false, false, null));
        when(seats.getTableId()).thenReturn("t9");
        when(f.hall.createNewTable(any(), any(), any(), anyBoolean(), any(), argThat(access -> access != null && !access.inviteOnly() && access.watch() == TableAccess.Watch.ANYONE), any(), anyBoolean(), any(), any(),
                anyBoolean(), anyMap())).thenReturn(seats, forTwo);
        assertEquals("t9", post("", "format=open&deckName=mine&gameOptions=%7B%22players%22%3A%222v2%22%7D").xml.getDocumentElement().getAttribute("tableId"));
        assertNull(post("", "format=open&deckName=mine").xml);
    }

    @Test
    public void ThePageHearsOfTheChoiceOnlyWhereItIsOn() throws Exception {
        //test1: a format's options name "players" only where multiplayer is on
        SwccgFormat open = ((SwccgoFormatLibrary) f.context.get(SwccgoFormatLibrary.class)).getFormat("open");
        assertFalse(formatElement(open).hasAttribute("opt-players-available"));
        Multiplayer.setForTests(true);
        assertEquals("true", formatElement(open).getAttribute("opt-players-available"));
        assertEquals("1v1", formatElement(open).getAttribute("opt-players-default"));
        assertNotNull(GameOptions.get("players"));
    }

    private static Element formatElement(SwccgFormat format) throws Exception {
        Element element = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument().createElement("format");
        HallRequestHandler.addFormatOptionAttributes(element, format);
        return element;
    }
}
