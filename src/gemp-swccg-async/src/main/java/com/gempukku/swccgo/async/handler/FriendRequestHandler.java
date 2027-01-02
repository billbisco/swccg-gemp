package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.hall.FriendGame;
import com.gempukku.swccgo.hall.HallException;
import com.gempukku.swccgo.hall.HallServer;
import com.gempukku.swccgo.hall.SeatInvites;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpRequest;
import io.netty.handler.codec.http.multipart.HttpPostRequestDecoder;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A minigame with another person (ticket 1989): the games of {@link FriendGame}.
 * <ul>
 *   <li>GET /friend: the open seats that wait, for everybody</li>
 *   <li>POST /friend/open: game, table (what the host chose), open (true: listed for everybody); answers {code}. Needs an account; 404 when the game is closed here.</li>
 *   <li>POST /friend/again: gameId; another game for the same two: answers the {code} of a new seat, the same one to both</li>
 *   <li>GET /friend/{code}: who waits, where, and the game once somebody sat down; also for visitors. The host's page asks
 *   every few seconds, which keeps the seat.</li>
 *   <li>POST /friend/{code}/join: choice (if the guest has one); sits down; answers {gameId} or {error}. Needs an account.</li>
 *   <li>POST /friend/{code}/close: the host takes the seat away</li>
 * </ul>
 */
public class FriendRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private final HallServer _hallServer;
    private final SwccgoServer _swccgoServer;
    private final SeatInvites _invites = new SeatInvites(System::currentTimeMillis);

    public FriendRequestHandler(Map<Type, Object> context) {
        super(context);
        _hallServer = extractObject(context, HallServer.class);
        _swccgoServer = extractObject(context, SwccgoServer.class);
        _hallServer.keptSeats().forEach(_invites::putBack);
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        boolean post = request.method() == HttpMethod.POST;
        if ((uri.isEmpty() || uri.equals("/")) && !post) {
            List<Object> rows = new ArrayList<>();
            for (SeatInvites.Seat seat : _invites.waiting())
                rows.add(row(seat));
            json(responseWriter, Map.of("seats", rows));
        } else if (uri.equals("/open") && post) {
            HttpPostRequestDecoder form = new HttpPostRequestDecoder(request);
            try {
                Player host = getResourceOwnerSafely(request, null);
                FriendGame game = FriendGame.byId(getFormParameterSafely(form, "game"));
                String table = getFormParameterSafely(form, "table");
                if (game == null || !game.isTable(table))
                    throw new HttpProcessingException(400);
                if (!isOpen(game, RootUriRequestHandler.asteroidsEnabled(), RootUriRequestHandler.oddsEnabled()))
                    throw new HttpProcessingException(404);
                json(responseWriter, Map.of("code", _invites.open(host.getName(), game.id(), table, "true".equals(getFormParameterSafely(form, "open"))).code));
            } finally {
                form.destroy();
            }
        } else if (uri.equals("/again") && post) {
            HttpPostRequestDecoder form = new HttpPostRequestDecoder(request);
            try {
                SeatInvites.Seat seat = _invites.again(getFormParameterSafely(form, "gameId"), getResourceOwnerSafely(request, null).getName());
                if (seat == null)
                    throw new HttpProcessingException(404);
                json(responseWriter, Map.of("code", seat.code));
            } finally {
                form.destroy();
            }
        } else if (uri.startsWith("/")) {
            String[] parts = uri.substring(1).split("/");
            Player viewer = visitorOrPlayer(request, null);
            SeatInvites.Seat seat = _invites.find(parts[0], viewer == null ? null : viewer.getName());
            if (seat == null)
                throw new HttpProcessingException(404);
            if (parts.length == 1 && !post)
                json(responseWriter, state(seat, viewer));
            else if (parts.length == 2 && "join".equals(parts[1]) && post)
                join(seat, viewer, request, responseWriter, remoteIp);
            else if (parts.length == 2 && "close".equals(parts[1]) && post && viewer != null && viewer.getName().equals(seat.host)) {
                _invites.close(seat);
                json(responseWriter, Map.of("closed", true));
            } else
                throw new HttpProcessingException(404);
        } else
            throw new HttpProcessingException(404);
    }

    /** A game that is closed on this server has no tables for two either. */
    static boolean isOpen(FriendGame game, boolean asteroids, boolean odds) {
        return game == FriendGame.ASTEROIDS ? asteroids : game != FriendGame.ODDS || odds;
    }

    private void join(SeatInvites.Seat seat, Player guest, HttpRequest request, ResponseWriter responseWriter, String remoteIp) throws Exception {
        if (guest == null)
            throw new HttpProcessingException(401);
        Map<String, Object> body = new LinkedHashMap<>();
        HttpPostRequestDecoder form = new HttpPostRequestDecoder(request);
        try {
            FriendGame game = FriendGame.byId(seat.game);
            String choice = getFormParameterSafely(form, "choice");
            body.put("gameId", _invites.sit(seat, guest.getName(), game.guestsTable(seat.table, choice), s -> minigameStarted(request, guest, remoteIp, seat.game,
                    game.start(_hallServer, _playerDao.getPlayer(s.host), guest, s, choice))));
            _hallServer.keepSeat(seat.gameId(), _invites.keep(seat));
        } catch (HallException e) {
            body.put("error", e.getMessage());
        } finally {
            form.destroy();
        }
        json(responseWriter, body);
    }

    private Map<String, Object> row(SeatInvites.Seat seat) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("code", seat.code);
        row.put("host", seat.host);
        row.put("game", seat.game);
        row.put("table", seat.table);
        row.putAll(FriendGame.byId(seat.game).describe(seat.table));
        return row;
    }

    private Map<String, Object> state(SeatInvites.Seat seat, Player viewer) {
        Map<String, Object> state = row(seat);
        String me = viewer == null ? null : viewer.getName();
        state.put("me", me);
        state.put("mine", seat.host.equals(me));
        state.put("open", seat.open);
        state.put("expects", seat.expects);
        state.put("hostThere", _invites.isHostThere(seat));
        state.put("taken", seat.gameId() != null);
        if (seat.gameId() != null && (seat.host.equals(me) || seat.guest().equals(me))) {
            SwccgGameMediator game = _swccgoServer.getGameById(seat.gameId());
            state.put("gameId", seat.gameId());
            state.put("guest", seat.guest());
            state.put("over", game == null || game.isFinished());
        }
        return state;
    }

    private static void json(ResponseWriter responseWriter, Object body) {
        responseWriter.writeJsonResponse(JSON.toJSONString(body));
    }
}
