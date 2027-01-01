package com.gempukku.swccgo.async;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** work#1723: a day-long login, chat that rejoins, and a quiet hall/chat wait. */
public class StaySignedInTests {
    private static final Path WEB = Paths.get("src", "main", "web");
    private static final Path MODULE = Paths.get("src", "main", "java");

    private static String read(Path path) throws IOException {
        return Files.readString(path, StandardCharsets.UTF_8);
    }

    @Test
    public void LoginLastsADayAndTheDeckBuilderDoesNotPing() throws IOException {
        String holder = read(Paths.get("..", "gemp-swccg-server", "src", "main", "java",
                "com", "gempukku", "swccgo", "service", "LoggedUserHolder.java"));
        assertTrue(holder.contains("1000L * 60 * 60 * 24"));
        String ui = read(WEB.resolve("js/gemp-016/deckBuildingUi.js"));
        assertTrue(!ui.contains("startSessionKeepalive"));
        assertTrue(ui.contains("SwccgDeckSessionRestore"));
    }

    @Test
    public void QuietHallAndChatWaitLongerThanAGamePoll() throws IOException {
        String polls = read(Paths.get("..", "gemp-swccg-common", "src", "main", "java",
                "com", "gempukku", "polling", "LongPollingSystem.java"));
        assertTrue(polls.contains("QUIET_ROOM_WAIT_MS = 25000L"));
        assertTrue(polls.contains("_pollingLength = 2500"));
        String chat = read(MODULE.resolve("com/gempukku/swccgo/async/handler/ChatRequestHandler.java"));
        String hall = read(MODULE.resolve("com/gempukku/swccgo/async/handler/HallRequestHandler.java"));
        String game = read(MODULE.resolve("com/gempukku/swccgo/async/handler/GameRequestHandler.java"));
        assertTrue(chat.contains("QUIET_ROOM_WAIT_MS"));
        assertTrue(hall.contains("QUIET_ROOM_WAIT_MS"));
        assertTrue(!game.contains("QUIET_ROOM_WAIT_MS"));
        String comm = read(WEB.resolve("js/gemp-016/communication.js"));
        int chatPoll = comm.indexOf("url:this.url + \"/chat/\"");
        int chatTimeout = comm.indexOf("timeout: 40000", chatPoll);
        assertTrue(chatPoll > 0 && chatTimeout > chatPoll);
        int hallPoll = comm.indexOf("url:this.url + \"/hall/update\"");
        int hallTimeout = comm.indexOf("timeout: 40000", hallPoll);
        assertTrue(hallPoll > 0 && hallTimeout > hallPoll && hallTimeout < hallPoll + 400);
        assertTrue(comm.contains("timeout: 20000"));
    }

    @Test
    public void ChatSlotsOutlastTheQuietWaitAndASeatStillDropsAtOneMinute() throws IOException {
        String hall = read(Paths.get("..", "gemp-swccg-server", "src", "main", "java",
                "com", "gempukku", "swccgo", "hall", "HallServer.java"));
        assertTrue(hall.contains("createChatRoom(ChatServer.GAME_HALL_ROOM_NAME, true, 90,"));
        assertTrue(hall.contains("_playerInactivityPeriod = 1000 * 60;"));
        String games = read(Paths.get("..", "gemp-swccg-server", "src", "main", "java",
                "com", "gempukku", "swccgo", "game", "SwccgoServer.java"));
        assertTrue(!games.contains(", false, 30, allowedUsers"));
        assertTrue(games.contains(", false, 90, allowedUsers"));
        assertTrue(games.contains("_timeToGameDeath = 1000 * 60 * 5"));
        assertTrue(games.contains("_timeToGameDeathWarning = 1000 * 60 * 4"));
        String mediator = read(Paths.get("..", "gemp-swccg-server", "src", "main", "java",
                "com", "gempukku", "swccgo", "game", "SwccgGameMediator.java"));
        assertTrue(mediator.contains("1000 * 60 * 3"), "an empty table still cancels after 3 minutes");
    }

    @Test
    public void ChatRejoinsAndAClosedTableSaysSoOnce() throws IOException {
        for (String page : new String[] {
                "hall.html", "game.html", "deckBuild.html", "sabacc.html", "podrace.html", "lightsaber.html", "senate.html", "senate-battle.html", "asteroids.html", "odds.html",
                "index.html", "merchant.html", "soloDraft.html"}) {
            String html = read(WEB.resolve(page));
            int choice = html.indexOf("js/gemp-016/chatReconnect.js");
            int chat = html.indexOf("js/gemp-016/chat.js");
            assertTrue(choice > 0 && chat > choice, page);
        }
        String chat = read(WEB.resolve("js/gemp-016/chat.js"));
        assertTrue(chat.contains("SwccgChatReconnect.decide(\"410\", that._tableClosing) === \"rejoin\""));
        assertTrue(chat.contains("that.rejoinChat()"));
        assertTrue(chat.contains("SwccgChatReconnect.sawRemovalWarning(text)"));
        assertTrue(chat.contains("this.appendMessage(SwccgChatReconnect.CLOSED, \"systemMessage\")"));
        int rejoin = chat.indexOf("rejoinChat: function()");
        int disable = chat.indexOf("chatTalkDiv.prop('disabled', true)");
        assertTrue(rejoin > 0 && disable > rejoin, "the pink lock stays on the give-up path, after rejoin");
        String gameUi = read(WEB.resolve("js/gemp-016/gameUi.js"));
        assertTrue(gameUi.contains("that.chatBox.sayTableClosed()"));
    }

    @Test
    public void RejoinRulesPassTheirNodeTests() throws Exception {
        Assumptions.assumeTrue(nodeAvailable(), "node not installed");
        Process p = new ProcessBuilder("node", Paths.get("src", "test", "js", "chatReconnectTests.js").toString(),
                WEB.resolve("js/gemp-016/chatReconnect.js").toAbsolutePath().toString())
                .redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(p.waitFor(60, TimeUnit.SECONDS));
        assertEquals(0, p.exitValue(), out);
        assertTrue(out.contains("chatReconnect ok"), out);
    }

    private static boolean nodeAvailable() {
        try {
            Process p = new ProcessBuilder("node", "--version").redirectErrorStream(true).start();
            return p.waitFor(10, TimeUnit.SECONDS) && p.exitValue() == 0;
        } catch (IOException | InterruptedException e) {
            return false;
        }
    }
}
