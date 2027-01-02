package com.gempukku.swccgo.builder;

import com.gempukku.swccgo.achievements.AchievementAwardDAO;
import com.gempukku.swccgo.game.save.GameSaveCodec;
import com.gempukku.swccgo.game.save.GameSaveDAO;
import com.gempukku.swccgo.game.save.SaveBuild;
import com.gempukku.swccgo.game.save.SavedGameManager;
import com.gempukku.swccgo.guest.GuestSettings;
import org.apache.logging.log4j.LogManager;
import java.time.Clock;
import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import com.gempukku.swccgo.guest.PlayNowGames;
import com.gempukku.swccgo.chat.ChatServer;
import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.collection.TransferDAO;
import com.gempukku.swccgo.db.*;
import com.gempukku.swccgo.cache.CacheManager;
import com.gempukku.swccgo.draft2.SoloDraftDefinitions;
import com.gempukku.swccgo.events.CalendarService;
import com.gempukku.swccgo.events.EventHistoryService;
import com.gempukku.swccgo.game.GameHistoryService;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.hall.Announcements;
import com.gempukku.swccgo.hall.HallServer;
import com.gempukku.swccgo.league.LeagueFactory;
import com.gempukku.swccgo.league.LeagueScheduleService;
import com.gempukku.swccgo.league.LeagueService;
import com.gempukku.swccgo.metrics.GameMetrics;
import com.gempukku.swccgo.metrics.MetricsDAO;
import com.gempukku.swccgo.metrics.MetricsRecorder;
import com.gempukku.swccgo.metrics.MetricsService;
import com.gempukku.swccgo.merchant.MerchantService;
import com.gempukku.swccgo.packagedProduct.DraftPackStorage;
import com.gempukku.swccgo.packagedProduct.PackagedProductStorage;
import com.gempukku.swccgo.service.AdminService;
import com.gempukku.swccgo.service.AuthService;
import com.gempukku.swccgo.bugreport.BugReports;
import com.gempukku.swccgo.bugreport.PlayerNotices;
import com.gempukku.swccgo.game.capture.GameCaptures;
import com.gempukku.swccgo.service.LoginThrottle;
import com.gempukku.swccgo.security.LegacyHashMigration;
import com.gempukku.swccgo.security.PasswordHasher;
import com.gempukku.swccgo.security.PasswordSettings;
import com.gempukku.swccgo.service.LoggedUserHolder;
import com.gempukku.swccgo.tournament.*;

import java.lang.reflect.Type;
import java.util.Map;

public class ServerBuilder {

    public static void CreatePrerequisites(Map<Type, Object> objectMap) {
        LoggedUserHolder loggedUserHolder = new LoggedUserHolder();
        loggedUserHolder.start();
        objectMap.put(LoggedUserHolder.class, loggedUserHolder);
    }
    public static void CreateServices(Map<Type, Object> objectMap) {
        objectMap.put(SwccgoFormatLibrary.class,
                new SwccgoFormatLibrary(
                        extract(objectMap, SwccgCardBlueprintLibrary.class)));

        objectMap.put(GameHistoryService.class,
                new GameHistoryService(
                        extract(objectMap, GameHistoryDAO.class)));
        extract(objectMap, GameHistoryService.class).setBigGameDAO(extract(objectMap, BigGameDAO.class));

        objectMap.put(CollectionsManager.class,
                new CollectionsManager(
                        extract(objectMap, PlayerDAO.class),
                        extract(objectMap, CollectionDAO.class),
                        extract(objectMap, TransferDAO.class),
                        extract(objectMap, SwccgCardBlueprintLibrary.class)));

        objectMap.put(SoloDraftDefinitions.class,
                new SoloDraftDefinitions(
                        extract(objectMap, CollectionsManager.class),
                        extract(objectMap, SwccgCardBlueprintLibrary.class),
                        extract(objectMap, SwccgoFormatLibrary.class)));

        GameRecorder gameRecorder = new GameRecorder(
                extract(objectMap, GameHistoryService.class), extract(objectMap, SoloDraftDefinitions.class),
                extract(objectMap, PlayerDAO.class), null);
        gameRecorder.setAchievementAwardDAO(extract(objectMap, AchievementAwardDAO.class));
        com.gempukku.swccgo.lrevent.LongRunningEventService leagueEvents =
                new com.gempukku.swccgo.lrevent.LongRunningEventService(
                        extract(objectMap, com.gempukku.swccgo.lrevent.LongRunningEventRepository.class));
        objectMap.put(com.gempukku.swccgo.lrevent.LongRunningEventService.class, leagueEvents);
        gameRecorder.setLeagueEvents(leagueEvents);
        BugReports bugReports = new BugReports(extract(objectMap, BugReportDAO.class), extract(objectMap, PlayerDAO.class),
                extract(objectMap, SwccgCardBlueprintLibrary.class));
        objectMap.put(BugReports.class, bugReports);
        objectMap.put(PlayerNotices.class, new PlayerNotices(extract(objectMap, NoticeDAO.class)));
        gameRecorder.setBugReports(bugReports);
        objectMap.put(GameRecorder.class, gameRecorder);

        objectMap.put(LeagueService.class,
                new LeagueService(
                        extract(objectMap, SwccgCardBlueprintLibrary.class),
                        extract(objectMap, LeagueDAO.class),
                        extract(objectMap, LeagueMatchDAO.class),
                        extract(objectMap, LeagueParticipationDAO.class),
                        extract(objectMap, CollectionsManager.class),
                        extract(objectMap, SoloDraftDefinitions.class)));

        // League creation (the League Admin form and the league schedules both go through the factory) and the
        // schedules that create leagues on their own
        objectMap.put(LeagueFactory.class,
                new LeagueFactory(
                        extract(objectMap, SwccgCardBlueprintLibrary.class),
                        extract(objectMap, SwccgoFormatLibrary.class),
                        extract(objectMap, SoloDraftDefinitions.class),
                        extract(objectMap, LeagueDAO.class),
                        extract(objectMap, LeagueService.class)));

        objectMap.put(LeagueScheduleService.class,
                new LeagueScheduleService(
                        extract(objectMap, LeagueScheduleDAO.class),
                        extract(objectMap, LeagueFactory.class),
                        extract(objectMap, LeagueService.class),
                        extract(objectMap, LeagueDAO.class),
                        extract(objectMap, SwccgCardBlueprintLibrary.class)));

        PasswordHasher passwordHasher = new PasswordHasher(PasswordSettings.iterations());
        objectMap.put(AuthService.class,
                new AuthService(
                        extract(objectMap, PlayerDAO.class),
                        passwordHasher,
                        new LoginThrottle()));
        // Wrap any unsalted SHA-256 hashes left in the DB (idempotent, background).
        LegacyHashMigration.runInBackground(extract(objectMap, PlayerDAO.class), passwordHasher);

        objectMap.put(AdminService.class,
                new AdminService(
                        extract(objectMap, PlayerDAO.class),
                        extract(objectMap, IpBanDAO.class),
                        extract(objectMap, LoggedUserHolder.class),
                        extract(objectMap, AuthService.class)
                ));

        TournamentPrizeSchemeRegistry tournamentPrizeSchemeRegistry = new TournamentPrizeSchemeRegistry();
        PairingMechanismRegistry pairingMechanismRegistry = new PairingMechanismRegistry();

        objectMap.put(TournamentService.class,
                new TournamentService(
                        extract(objectMap, CollectionsManager.class),
                        extract(objectMap, PackagedProductStorage.class),
                        new DraftPackStorage(),
                        pairingMechanismRegistry,
                        tournamentPrizeSchemeRegistry,
                        extract(objectMap, TournamentDAO.class),
                        extract(objectMap, TournamentPlayerDAO.class),
                        extract(objectMap, TournamentMatchDAO.class)));
        gameRecorder.setTournaments(extract(objectMap, TournamentService.class));

        // The Events tab: the calendar and the completed-event browser (read-only views over the league and
        // tournament tables; the browser caches a month at a time and is emptied with the other caches)
        objectMap.put(CalendarService.class,
                new CalendarService(
                        extract(objectMap, LeagueDAO.class),
                        extract(objectMap, LeagueService.class),
                        extract(objectMap, TournamentDAO.class),
                        extract(objectMap, SwccgCardBlueprintLibrary.class),
                        extract(objectMap, SwccgoFormatLibrary.class),
                        extract(objectMap, SoloDraftDefinitions.class),
                        extract(objectMap, LeagueScheduleService.class)));

        EventHistoryService eventHistoryService = new EventHistoryService(
                extract(objectMap, LeagueDAO.class),
                extract(objectMap, TournamentDAO.class),
                extract(objectMap, SwccgCardBlueprintLibrary.class),
                extract(objectMap, SwccgoFormatLibrary.class),
                extract(objectMap, SoloDraftDefinitions.class));
        extract(objectMap, CacheManager.class).addCache(eventHistoryService);
        eventHistoryService.setPlayerTournamentDAO(extract(objectMap, PlayerTournamentDAO.class), extract(objectMap, PlayerDAO.class));
        objectMap.put(EventHistoryService.class, eventHistoryService);

        com.gempukku.swccgo.events.EventPageService eventPages = new com.gempukku.swccgo.events.EventPageService(
                extract(objectMap, TournamentDAO.class),
                extract(objectMap, TournamentService.class),
                extract(objectMap, LeagueService.class),
                extract(objectMap, LeagueMatchDAO.class),
                extract(objectMap, SoloDraftDefinitions.class),
                extract(objectMap, SwccgoFormatLibrary.class),
                extract(objectMap, com.gempukku.swccgo.events.EventPageDAO.class),
                extract(objectMap, PlayerTournamentDAO.class),
                extract(objectMap, PlayerDAO.class));
        extract(objectMap, CacheManager.class).addCache(eventPages);
        objectMap.put(com.gempukku.swccgo.events.EventPageService.class, eventPages);

        objectMap.put(MerchantService.class,
                new MerchantService(
                        extract(objectMap, SwccgCardBlueprintLibrary.class),
                        extract(objectMap, CollectionsManager.class),
                        extract(objectMap, MerchantDAO.class)));

        objectMap.put(MetricsService.class,
                new MetricsService(extract(objectMap, MetricsDAO.class)));
        objectMap.put(MetricsRecorder.class, new MetricsRecorder(extract(objectMap, MetricsService.class)));
        objectMap.put(GameMetrics.class, new GameMetrics(extract(objectMap, MetricsRecorder.class)));

        final SwccgoFormatLibrary formats = extract(objectMap, SwccgoFormatLibrary.class);
        final SwccgCardBlueprintLibrary cards = extract(objectMap, SwccgCardBlueprintLibrary.class);
        extract(objectMap, GameRecorder.class).setGamesAgain(header -> com.gempukku.swccgo.hall.GameFromHeader.make(header, formats, cards, null));

        objectMap.put(ChatServer.class, new ChatServer());

        objectMap.put(SwccgoServer.class,
                new SwccgoServer(
                        extract(objectMap, DeckDAO.class),
                        extract(objectMap, SwccgCardBlueprintLibrary.class),
                        extract(objectMap, ChatServer.class),
                        extract(objectMap, GameRecorder.class),
                        extract(objectMap, InGameStatisticsDAO.class)));
        com.gempukku.swccgo.credits.CreditRewards credits = new com.gempukku.swccgo.credits.CreditRewards(
                com.gempukku.swccgo.credits.CreditTable.get(),
                extract(objectMap, com.gempukku.swccgo.credits.CreditRewardDAO.class),
                extract(objectMap, CollectionsManager.class), extract(objectMap, PlayerDAO.class));
        objectMap.put(com.gempukku.swccgo.credits.CreditRewards.class, credits);
        extract(objectMap, SwccgoServer.class).setCreditRewards(credits);
        com.gempukku.swccgo.looks.Looks looks = new com.gempukku.swccgo.looks.Looks(
                com.gempukku.swccgo.looks.LookCatalog.get(),
                extract(objectMap, com.gempukku.swccgo.looks.LookDAO.class),
                extract(objectMap, CollectionsManager.class), extract(objectMap, AchievementAwardDAO.class), extract(objectMap, PlayerDAO.class));
        objectMap.put(com.gempukku.swccgo.looks.Looks.class, looks);
        extract(objectMap, SwccgoServer.class).setLooks(looks);
        // Beside the replays: that folder outlives a deploy
        GameCaptures captures = new GameCaptures(java.nio.file.Path.of(com.gempukku.swccgo.common.ApplicationConfiguration.getProperty("application.root"), "replays", "captures"));
        objectMap.put(GameCaptures.class, captures);
        extract(objectMap, SwccgoServer.class).setCaptures(captures);
        final int closeIdleBotGames = com.gempukku.swccgo.game.IdleBotGames.closeAfterMinutes();
        extract(objectMap, SwccgoServer.class).setCloseIdleBotGamesAfter(closeIdleBotGames);
        extract(objectMap, SwccgoServer.class).setCloseIdleMiniGamesAfter(com.gempukku.swccgo.game.IdleBotGames.closeMiniGamesAfterMinutes());

        objectMap.put(HallServer.class,
                new HallServer(
                        extract(objectMap, SwccgoServer.class),
                        extract(objectMap, ChatServer.class),
                        extract(objectMap, LeagueService.class),
                        extract(objectMap, TournamentService.class),
                        extract(objectMap, SwccgCardBlueprintLibrary.class),
                        extract(objectMap, SwccgoFormatLibrary.class),
                        extract(objectMap, CollectionsManager.class),
                        extract(objectMap, PlayerDAO.class),
                        extract(objectMap, IpBanDAO.class),
                        extract(objectMap, GempSettingDAO.class),
                        extract(objectMap, BotStatsDAO.class),
                        extract(objectMap, AdminService.class),
                        tournamentPrizeSchemeRegistry,
                        pairingMechanismRegistry,
                        extract(objectMap, PackagedProductStorage.class),
                        extract(objectMap, SoloDraftDefinitions.class),
                        extract(objectMap, LeagueScheduleService.class)
                ));

        extract(objectMap, HallServer.class).setGameMetrics(extract(objectMap, GameMetrics.class));
        GuestSettings guestSettings = GuestSettings.fromConfiguration();
        objectMap.put(GuestSettings.class, guestSettings);
        com.gempukku.swccgo.game.asking.KeptAsking keptAsking = new com.gempukku.swccgo.game.asking.KeptAsking(
                extract(objectMap, PlayerGameSettingsDAO.class), extract(objectMap, PlayerDAO.class));
        objectMap.put(com.gempukku.swccgo.game.asking.KeptAsking.class, keptAsking);
        extract(objectMap, HallServer.class).setKeptAsking(keptAsking);
        objectMap.put(Announcements.class, new Announcements(extract(objectMap, PlayerGameSettingsDAO.class)));
        extract(objectMap, HallServer.class).setLeagueEvents(leagueEvents);
        extract(objectMap, HallServer.class).setPlayerTournamentDAO(extract(objectMap, PlayerTournamentDAO.class));
        // The Sabacc campaign (ticket 1802): its tables are opened by the Hall
        {
            Object campaignDao = objectMap.get(com.gempukku.swccgo.sabacc.campaign.SabaccCampaignDAO.class);
            com.gempukku.swccgo.sabacc.campaign.SabaccCampaign campaign = new com.gempukku.swccgo.sabacc.campaign.SabaccCampaign(
                    campaignDao != null ? (com.gempukku.swccgo.sabacc.campaign.SabaccCampaignDAO) campaignDao
                            : new com.gempukku.swccgo.sabacc.campaign.SabaccCampaignDAO.InMemory());
            campaign.setRewards(new com.gempukku.swccgo.credits.CampaignRewards(credits, extract(objectMap, PlayerDAO.class),
                    extract(objectMap, AchievementAwardDAO.class)));
            final HallServer hall = extract(objectMap, HallServer.class);
            final PlayerDAO players = extract(objectMap, PlayerDAO.class);
            final SwccgoServer games = extract(objectMap, SwccgoServer.class);
            campaign.setTableOpener((player, dealer, playersDeck, minBet, maxBet, money, info) ->
                    hall.createSabaccCampaignTable(campaignPlayer(players, player), dealer, playersDeck, minBet, maxBet, money, info));
            campaign.setPrologueOpener((player, dealer, house, table) ->
                    hall.createSabaccPrologueTable(campaignPlayer(players, player), dealer, house, table));
            // A finished game stays on the server for a while: a table that ended by conceding or by the idle clock
            // must not keep the player from the next one
            campaign.setTableCloser(hall::closeSabaccCampaignTable);
            campaign.setGameRunning(gameId -> {
                com.gempukku.swccgo.game.SwccgGameMediator game = games.getGameById(gameId);
                return game != null && !game.isFinished();
            });
            objectMap.put(com.gempukku.swccgo.sabacc.campaign.SabaccCampaign.class, campaign);
            objectMap.put(com.gempukku.swccgo.guest.GuestMinigames.class, new com.gempukku.swccgo.guest.GuestMinigames(guestSettings, gameId -> {
                com.gempukku.swccgo.game.SwccgGameMediator game = games.getGameById(gameId);
                return game != null && !game.isFinished();
            }, System::currentTimeMillis));
        }
        // The story campaigns: their games are opened by the Hall, which tells them how each one ended
        objectMap.put(com.gempukku.swccgo.story.StoryCampaigns.class, com.gempukku.swccgo.hall.StoryCampaignTable.connect(
                extract(objectMap, HallServer.class), extract(objectMap, SwccgCardBlueprintLibrary.class), extract(objectMap, SwccgoFormatLibrary.class),
                (com.gempukku.swccgo.story.StoryCampaignDAO) objectMap.get(com.gempukku.swccgo.story.StoryCampaignDAO.class)));
        com.gempukku.swccgo.achievements.AchievementAwardDAO awards = extract(objectMap, com.gempukku.swccgo.achievements.AchievementAwardDAO.class);
        com.gempukku.swccgo.db.PlayerDAO accounts = extract(objectMap, com.gempukku.swccgo.db.PlayerDAO.class);
        ((com.gempukku.swccgo.story.StoryCampaigns) objectMap.get(com.gempukku.swccgo.story.StoryCampaigns.class)).setAchievements((player, achievement) -> {
            int account = accounts.getPlayer(player).getId();
            if (!awards.ownedAchievementIds(account).contains(achievement))
                awards.insertIgnore(java.util.List.of(new com.gempukku.swccgo.achievements.AchievementAward(account, achievement, 0, null,
                        com.gempukku.swccgo.achievements.AchievementGrants.SILVER, null, System.currentTimeMillis())));
        });
        extract(objectMap, HallServer.class).setMaxPlayNowGames(guestSettings.maxConcurrentGames());
        objectMap.put(PlayNowGames.class, extract(objectMap, HallServer.class).getPlayNowGames());
        extract(objectMap, HallServer.class).enablePairSaves(
                extract(objectMap, GameSaveDAO.class),
                new GameSaveCodec(extract(objectMap, SwccgCardBlueprintLibrary.class),
                        extract(objectMap, SwccgoFormatLibrary.class), SaveBuild.current()),
                Clock.systemUTC(), Duration.ofDays(guestSettings.saveRetentionDays()));
        if (com.gempukku.swccgo.game.seats.Multiplayer.enabled()) {
            // games for more than two players go on after a restart
            extract(objectMap, HallServer.class).enableSeatSaves(
                    extract(objectMap, GameSaveDAO.class),
                    new GameSaveCodec(extract(objectMap, SwccgCardBlueprintLibrary.class),
                            extract(objectMap, SwccgoFormatLibrary.class), SaveBuild.current()),
                    Clock.systemUTC(), Duration.ofDays(guestSettings.saveRetentionDays()));
        }
        if (guestSettings.enabled()) {
            // Play now games are saved every turn and can be resumed (only while Play now is on)
            extract(objectMap, HallServer.class).enablePlayNowSaves(
                    extract(objectMap, GameSaveDAO.class),
                    new GameSaveCodec(extract(objectMap, SwccgCardBlueprintLibrary.class),
                            extract(objectMap, SwccgoFormatLibrary.class), SaveBuild.current()),
                    Clock.systemUTC(),
                    new SavedGameManager.Settings(guestSettings.maxConcurrentGames(),
                            Duration.ofMinutes(closeIdleBotGames == 0 ? guestSettings.unloadIdleMinutes()
                                    : Math.min(closeIdleBotGames, guestSettings.unloadIdleMinutes())),
                            Duration.ofMinutes(guestSettings.capEvictIdleMinutes()),
                            Duration.ofDays(guestSettings.saveRetentionDays())));
        }
    }

    private static <T> T extract(Map<Type, Object> objectMap, Class<T> clazz) {
        T result = (T) objectMap.get(clazz);
        if (result == null)
            throw new RuntimeException("Unable to find class " + clazz.getName());
        return result;
    }

    public static void StartServers(Map<Type, Object> objectMap) {
        final HallServer hallServer = extract(objectMap, HallServer.class);
        if (hallServer.getPlayNowSaveManager() != null) {
            ScheduledExecutorService saves = Executors.newSingleThreadScheduledExecutor(runnable -> {
                Thread thread = new Thread(runnable, "play-now-saves");
                thread.setDaemon(true);
                return thread;
            });
            saves.scheduleWithFixedDelay(() -> {
                try {
                    hallServer.tickPlayNowSaves();
                } catch (RuntimeException exp) {
                    LogManager.getLogger(ServerBuilder.class).error("Play now save tick failed", exp);
                }
            }, 1, 1, TimeUnit.MINUTES);
            Runtime.getRuntime().addShutdownHook(new Thread(hallServer::savePlayNowGames, "play-now-save-on-shutdown"));
        }
        {
            // before the pages can ask for them
            try {
                hallServer.resumeMiniGames();
            } catch (RuntimeException exp) {
                LogManager.getLogger(ServerBuilder.class).error("Resuming the minigames between two people failed", exp);
            }
            ScheduledExecutorService pairSaves = Executors.newSingleThreadScheduledExecutor(runnable -> {
                Thread thread = new Thread(runnable, "pair-game-saves");
                thread.setDaemon(true);
                return thread;
            });
            pairSaves.scheduleWithFixedDelay(() -> {
                try {
                    hallServer.tickPairSaves();
                } catch (RuntimeException exp) {
                    LogManager.getLogger(ServerBuilder.class).error("Two-player save tick failed", exp);
                }
            }, 1, 1, TimeUnit.MINUTES);
        }
        if (com.gempukku.swccgo.game.seats.Multiplayer.enabled()) {
            ScheduledExecutorService seatGames = Executors.newSingleThreadScheduledExecutor(runnable -> {
                Thread thread = new Thread(runnable, "seat-game-saves");
                thread.setDaemon(true);
                return thread;
            });
            seatGames.scheduleWithFixedDelay(() -> {
                try {
                    hallServer.resumeSeatGames();
                } catch (RuntimeException exp) {
                    LogManager.getLogger(ServerBuilder.class).error("Resuming the games for more than two players failed", exp);
                }
            }, 2, 60, TimeUnit.SECONDS);
            Runtime.getRuntime().addShutdownHook(new Thread(hallServer::saveSeatGames, "seat-game-save-on-shutdown"));
        }
        MetricsService metricsService = extract(objectMap, MetricsService.class);
        ScheduledExecutorService metricsJobs = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "metrics-maintenance");
            thread.setDaemon(true);
            return thread;
        });
        metricsJobs.scheduleWithFixedDelay(() -> {
            try {
                metricsService.processDueJobsIfTime();
            } catch (RuntimeException exp) {
                LogManager.getLogger(ServerBuilder.class).error("Metrics maintenance failed", exp);
            }
        }, 1, 1, TimeUnit.HOURS);
        extract(objectMap, MetricsRecorder.class).start();
        extract(objectMap, GameMetrics.class).startLooking();
        extract(objectMap, HallServer.class).startServer();
        extract(objectMap, SwccgoServer.class).startServer();
        extract(objectMap, ChatServer.class).startServer();
    }

    public static void StopServers(Map<Type, Object> objectMap) {
        extract(objectMap, HallServer.class).savePlayNowGames();
        extract(objectMap, HallServer.class).saveSeatGames();
        extract(objectMap, HallServer.class).savePairGames();
        extract(objectMap, HallServer.class).stopServer();
        extract(objectMap, SwccgoServer.class).stopServer();
        extract(objectMap, ChatServer.class).stopServer();
        extract(objectMap, GameMetrics.class).stop();
        extract(objectMap, MetricsRecorder.class).stop();
    }

    /** The campaign's player: an account, or a visitor without one (ticket 1988). */
    private static com.gempukku.swccgo.game.Player campaignPlayer(PlayerDAO players, String name) {
        return com.gempukku.swccgo.guest.GuestIdentity.isGuestId(name) ? new com.gempukku.swccgo.guest.GuestSeatPlayer(name) : players.getPlayer(name);
    }
}
