package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.chat.ChatServer;
import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.db.BotStatsDAO;
import com.gempukku.swccgo.db.DeckDAO;
import com.gempukku.swccgo.db.GempSettingDAO;
import com.gempukku.swccgo.db.InGameStatisticsDAO;
import com.gempukku.swccgo.db.IpBanDAO;
import com.gempukku.swccgo.db.PlayerDAO;
import com.gempukku.swccgo.draft2.SoloDraftDefinitions;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgFormat;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgGameParticipant;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.league.LeagueScheduleService;
import com.gempukku.swccgo.league.LeagueService;
import com.gempukku.swccgo.packagedProduct.PackagedProductStorage;
import com.gempukku.swccgo.service.AdminService;
import com.gempukku.swccgo.tournament.PairingMechanismRegistry;
import com.gempukku.swccgo.tournament.TournamentPrizeSchemeRegistry;
import com.gempukku.swccgo.tournament.TournamentService;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** A real HallServer and SwccgoServer on the test card library, with every database mocked. */
public class PlayNowTestServer {
    public final PlayerDAO playerDAO = mock(PlayerDAO.class);
    public final BotStatsDAO botStatsDAO = mock(BotStatsDAO.class);
    public final GameRecorder gameRecorder = mock(GameRecorder.class);
    public final InGameStatisticsDAO inGameStatisticsDAO = mock(InGameStatisticsDAO.class);
    public final LeagueService leagueService = mock(LeagueService.class);
    public final ChatServer chatServer = new ChatServer();
    public final SwccgoServer swccgoServer;
    public final HallServer hallServer;
    public final CollectionsManager collections = mock(CollectionsManager.class);

    public PlayNowTestServer() {
        this(null);
    }

    /** @param engine a stand-in for {@link HallServer#createMultiSeatMediator}, or null to leave it as it is */
    public PlayNowTestServer(MultiSeatEngine engine) {
        this(engine, null);
    }

    /** @param created runs on each new game for more than two players before it starts (to set its random seed), or null */
    public PlayNowTestServer(MultiSeatEngine engine, java.util.function.Consumer<SwccgGameMediator> created) {
        swccgoServer = new SwccgoServer(mock(DeckDAO.class), VirtualTableScenario._cardLibrary, chatServer,
                gameRecorder, inGameStatisticsDAO);
        hallServer = engine == null && created == null ? new HallServer(swccgoServer, chatServer, leagueService,
                mock(TournamentService.class), VirtualTableScenario._cardLibrary, VirtualTableScenario._formatLibrary,
                collections, playerDAO, mock(IpBanDAO.class), mock(GempSettingDAO.class),
                botStatsDAO, mock(AdminService.class), new TournamentPrizeSchemeRegistry(),
                new PairingMechanismRegistry(), mock(PackagedProductStorage.class), mock(SoloDraftDefinitions.class),
                mock(LeagueScheduleService.class))
                : new HallServer(swccgoServer, chatServer, leagueService,
                mock(TournamentService.class), VirtualTableScenario._cardLibrary, VirtualTableScenario._formatLibrary,
                collections, playerDAO, mock(IpBanDAO.class), mock(GempSettingDAO.class),
                botStatsDAO, mock(AdminService.class), new TournamentPrizeSchemeRegistry(),
                new PairingMechanismRegistry(), mock(PackagedProductStorage.class), mock(SoloDraftDefinitions.class),
                mock(LeagueScheduleService.class)) {
            @Override
            SwccgGameMediator createMultiSeatMediator(SeatPlan plan, SwccgGameParticipant[] participants, SwccgFormat format,
                    String tournamentName, boolean isPrivate, HallGameTimer timer) throws HallException {
                if (engine != null)
                    return engine.create(plan, participants, format, timer);
                SwccgGameMediator mediator = super.createMultiSeatMediator(plan, participants, format, tournamentName, isPrivate, timer);
                created.accept(mediator);
                return mediator;
            }
        };
    }

    public interface MultiSeatEngine {
        SwccgGameMediator create(SeatPlan plan, SwccgGameParticipant[] participants, SwccgFormat format, HallGameTimer timer);
    }

    /** A registered player, known to the mocked player DAO. */
    public Player member(int id, String name) {
        Player p = new Player(id, name, "x", "", null, null, null, null);
        when(playerDAO.getPlayer(name)).thenReturn(p);
        return p;
    }

    /** A guest as the game handlers see them: no account, just their seat. */
    public static Player seat(String seatId) {
        return new Player(-1, seatId, null, "", null, null, null, null);
    }
}
