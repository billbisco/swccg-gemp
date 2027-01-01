package com.gempukku.swccgo.hall;

import com.gempukku.polling.LongPollableResource;
import com.gempukku.polling.WaitingRequest;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgGameParticipant;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.mutable.MutableObject;

import java.util.*;

public class HallCommunicationChannel implements LongPollableResource {
    private int _channelNumber;
    private long _lastConsumed;
    private String _lastMotd;
    private String _lastPause;
    private Map<String, Map<String, String>> _tournamentQueuePropsOnClient = new LinkedHashMap<String, Map<String, String>>();
    private Map<String, Map<String, String>> _tournamentPropsOnClient = new LinkedHashMap<String, Map<String, String>>();
    private Map<String, Map<String, String>> _tablePropsOnClient = new LinkedHashMap<String, Map<String, String>>();
    private Set<String> _playedGames = new HashSet<String>();
    private volatile boolean _changed;
    private volatile WaitingRequest _waitingRequest;

    public HallCommunicationChannel(int channelNumber) {
        _channelNumber = channelNumber;
    }

    @Override
    public synchronized void unregisterRequest(WaitingRequest waitingRequest) {
        _waitingRequest = null;
    }

    @Override
    public synchronized boolean registerRequest(WaitingRequest waitingRequest) {
        if (_changed)
            return true;

        _waitingRequest = waitingRequest;
        return false;
    }

    public synchronized void hallChanged() {
        _changed = true;
        if (_waitingRequest != null) {
            _waitingRequest.processRequest();
            _waitingRequest = null;
        }
    }

    public int getChannelNumber() {
        return _channelNumber;
    }

    private void updateLastAccess() {
        _lastConsumed = System.currentTimeMillis();
    }

    public long getLastAccessed() {
        return _lastConsumed;
    }

    public void processCommunicationChannel(HallServer hallServer, final Player player, final HallChannelVisitor hallChannelVisitor) {
        updateLastAccess();

        hallChannelVisitor.channelNumber(_channelNumber);
        final MutableObject newMotd = new MutableObject();
        final MutableObject newPause = new MutableObject();
        newPause.setValue("");

        final Map<String, Map<String, String>> tournamentQueuesOnServer = new LinkedHashMap<String, Map<String, String>>();
        final Map<String, Map<String, String>> tablesOnServer = new LinkedHashMap<String, Map<String, String>>();
        final Map<String, Map<String, String>> tournamentsOnServer = new LinkedHashMap<String, Map<String, String>>();
        final Set<String> playedGamesOnServer = new HashSet<String>();

        hallServer.processHall(player,
                new HallInfoVisitor() {
                    @Override
                    public void serverTime(String time) {
                        hallChannelVisitor.serverTime(time);
                    }

                    @Override
                    public void serverTimeMs(long serverTimeMs) {
                        hallChannelVisitor.serverTimeMs(serverTimeMs);
                    }

                    @Override
                    public void motd(String motd) {
                        newMotd.setValue(motd);
                    }

                    @Override
                    public void pauseNotice(String notice) {
                        newPause.setValue(notice == null ? "" : notice);
                    }

                    @Override
                    public void visitTable(String tableId, String gameId, boolean watchable, TableStatus status, String statusDescription, String formatName, String formatCode, String collectionCode, String tournamentName, String tableDesc, List<SwccgGameParticipant> players, Map<String, String> deckArchetypeMap, boolean playing, String winner, boolean hidePlayerId, SwccgCardBlueprintLibrary library, boolean hideDesc, boolean hideDecks, boolean hideWinner, long ageAt, String setupChips, boolean isInviteOnly, boolean invitedYou) {

                        List<String> playerInfo = new LinkedList<String>();
                        // #264 AC6: the player menu's ids, one per entry of "players" ("" for guests, bots, hidden)
                        List<String> playerIds = new LinkedList<String>();

                        for (SwccgGameParticipant player : players) {
                            String sideInfo = player.getDeck().getSide(library).toString();
                            if (deckArchetypeMap != null && !hideDecks) {
                                String deckType = deckArchetypeMap.get(player.getPlayerId());
                                if (deckType != null) {
                                    sideInfo = sideInfo + ": " + deckType;
                                }
                            }

                            if (hidePlayerId) {
                                playerInfo.add("(" + sideInfo + ")");
                                playerIds.add("");
                            }
                            else {
                                playerInfo.add(player.getPlayerId() + " (" + sideInfo + ")");
                                Integer id = hallServer.playerIdForMenu(player.getPlayerId());
                                playerIds.add(id == null ? "" : String.valueOf(id));
                            }
                        }

                        Map<String, String> props = new HashMap<String, String>();
                        props.put("gameId", gameId);
                        props.put("watchable", String.valueOf(watchable));
                        props.put("status", String.valueOf(status));
                        props.put("statusDescription", statusDescription);
                        props.put("format", formatName);
                        if (formatCode != null && !formatCode.isEmpty())
                            props.put("formatCode", formatCode);
                        // #116: the options that differ from the format's defaults ("100 cards · Blitz")
                        props.put("options", setupChips == null ? "" : setupChips);
                        if (collectionCode != null && !collectionCode.isEmpty())
                            props.put("collectionCode", collectionCode);
                        props.put("tournament", tournamentName + ((!hideDesc && tableDesc != null && !tableDesc.isEmpty()) ? (" - " + tableDesc) : ""));
                        props.put("players", StringUtils.join(playerInfo, ","));
                        props.put("playerIds", StringUtils.join(playerIds, ","));
                        props.put("playing", String.valueOf(playing));
                        if (winner != null)
                            props.put("winner", hideWinner?"":winner);
                        if (ageAt > 0)
                            props.put("ageAt", String.valueOf(ageAt));
                        // Invite-only tables (LOTR hall user-menu port): the invitee gets invitedYou so the hall
                        // can highlight the row and show Join; everyone else still sees the table without Join.
                        props.put("isInviteOnly", String.valueOf(isInviteOnly));
                        if (invitedYou)
                            props.put("invitedYou", "true");

                        tablesOnServer.put(tableId, props);
                    }

                    @Override
                    public void visitTableAccess(String tableId, List<String> invited, TableAccess.Watch watch, boolean host) {
                        Map<String, String> props = tablesOnServer.get(tableId);
                        if (!invited.isEmpty())
                            props.put("invited", String.join(", ", invited));
                        if (watch != TableAccess.Watch.ANYONE)
                            props.put("watch", watch.name().toLowerCase(java.util.Locale.ROOT));
                        if (host)
                            props.put("youAreHost", "true");
                    }

                    @Override
                    public void visitOfferedDeck(String tableId, String deckName) {
                        tablesOnServer.get(tableId).put("offeredDeck", deckName);
                    }

                    @Override
                    public void visitTableSeats(String tableId, String seatsJson) {
                        tablesOnServer.get(tableId).put("seats", seatsJson);
                    }

                    @Override
                    public void visitPlayersAway(String tableId, Map<String, Long> away) {
                        // since when, not how long: the row changes only when somebody goes or comes back
                        List<String> list = new ArrayList<String>();
                        away.forEach((name, since) -> list.add(since + " " + name));
                        tablesOnServer.get(tableId).put("away", String.join(",", list));
                    }

                    @Override
                    public void visitCampaignTable(String tableId, String campaignPage) {
                        tablesOnServer.get(tableId).put("campaignPage", campaignPage);
                    }

                    @Override
                    public void visitLeavable(String tableId, String costs) {
                        tablesOnServer.get(tableId).put("leavingCosts", costs);
                    }

                    @Override
                    public void visitTournamentQueue(String tournamentQueueKey, int cost, String collectionName, String formatName, String tournamentQueueName,
                                                     String tournamentPrizes, String pairingDescription, String startCondition, int playerCount, boolean playerSignedUp, boolean joinable,
                                                     String formatCode, boolean playerMade, boolean isHost, boolean startable, boolean canCancel,
                                                     String playersCsv, int maxPlayers, boolean readyCheck, boolean privateEvent, long createdAt,
                                                     int readyCheckSecsRemaining, boolean confirmedReadyCheck,
                                                     String eventType, String draftMode, String productCode, String collectionCode, boolean requiresDeck, String setupChips) {
                        Map<String, String> props = new HashMap<String, String>();
                        props.put("cost", String.valueOf(cost));
                        props.put("collection", collectionName);
                        props.put("format", formatName);
                        props.put("options", setupChips == null ? "" : setupChips);
                        props.put("queue", tournamentQueueName);
                        props.put("playerCount", String.valueOf(playerCount));
                        props.put("prizes", tournamentPrizes);
                        props.put("system", pairingDescription);
                        props.put("start", startCondition);
                        props.put("signedUp", String.valueOf(playerSignedUp));
                        props.put("joinable", String.valueOf(joinable));
                        if (formatCode != null)
                            props.put("formatCode", formatCode);
                        if (playerMade) {
                            props.put("playerMade", "true");
                            props.put("isHost", String.valueOf(isHost));
                            props.put("startable", String.valueOf(startable));
                            props.put("canCancel", String.valueOf(canCancel));
                            props.put("players", playersCsv != null ? playersCsv : "");
                            props.put("maxPlayers", String.valueOf(maxPlayers));
                            props.put("readyCheck", String.valueOf(readyCheck));
                            props.put("readyCheckSecsRemaining", String.valueOf(readyCheckSecsRemaining));
                            props.put("confirmedReadyCheck", String.valueOf(confirmedReadyCheck));
                            props.put("privateEvent", String.valueOf(privateEvent));
                            if (createdAt > 0)
                                props.put("ageAt", String.valueOf(createdAt));
                            if (eventType != null)
                                props.put("eventType", eventType);
                            if (draftMode != null)
                                props.put("draftMode", draftMode);
                            if (productCode != null)
                                props.put("productCode", productCode);
                            if (collectionCode != null)
                                props.put("collectionCode", collectionCode);
                            props.put("requiresDeck", String.valueOf(requiresDeck));
                        }

                        tournamentQueuesOnServer.put(tournamentQueueKey, props);
                    }

                    @Override
                    public void visitTournament(String tournamentKey, String collectionName, String formatName, String tournamentName, String pairingDescription,
                                                String tournamentStage, int round, int playerCount, boolean playerInCompetition,
                                                String collectionCode, boolean decksLocked, long deckBuildEndsAt, String cubeSoloType, String formatCode, String setupChips, boolean privateEvent) {
                        Map<String, String> props = new HashMap<String, String>();
                        props.put("collection", collectionName);
                        props.put("format", formatName);
                        props.put("options", setupChips == null ? "" : setupChips);
                        props.put("name", tournamentName);
                        props.put("system", pairingDescription);
                        props.put("stage", tournamentStage);
                        props.put("round", String.valueOf(round));
                        props.put("playerCount", String.valueOf(playerCount));
                        props.put("signedUp", String.valueOf(playerInCompetition));
                        if (collectionCode != null)
                            props.put("collectionCode", collectionCode);
                        props.put("decksLocked", String.valueOf(decksLocked));
                        if (deckBuildEndsAt > 0)
                            props.put("deckBuildEndsAt", String.valueOf(deckBuildEndsAt));
                        if (cubeSoloType != null)
                            props.put("cubeSoloType", cubeSoloType);
                        if (formatCode != null)
                            props.put("formatCode", formatCode);
                        // One without a page of its own (event.html)
                        if (privateEvent)
                            props.put("private", "true");

                        tournamentsOnServer.put(tournamentKey, props);
                    }

                    @Override
                    public void runningPlayerGame(String gameId) {
                        playedGamesOnServer.add(gameId);
                    }
                });

        notifyAboutTournamentQueues(hallChannelVisitor, tournamentQueuesOnServer);
        _tournamentQueuePropsOnClient = tournamentQueuesOnServer;

        notifyAboutTournaments(hallChannelVisitor, tournamentsOnServer);
        _tournamentPropsOnClient = tournamentsOnServer;

        notifyAboutTables(hallChannelVisitor, tablesOnServer);
        _tablePropsOnClient = tablesOnServer;

        if (newMotd.getValue() != null && !newMotd.getValue().equals(_lastMotd)) {
            String newMotdStr = (String) newMotd.getValue();
            hallChannelVisitor.motdChanged(newMotdStr);
            _lastMotd = newMotdStr;
        }

        String pause = newPause.getValue() == null ? "" : (String) newPause.getValue();
        if (!pause.equals(_lastPause == null ? "" : _lastPause)) {
            hallChannelVisitor.pauseChanged(pause);
            _lastPause = pause;
        }

        for (String gameId : playedGamesOnServer) {
            if (!_playedGames.contains(gameId))
                hallChannelVisitor.newPlayerGame(gameId);
        }
        _playedGames = playedGamesOnServer;

        _changed = false;
    }

    private void notifyAboutTables(HallChannelVisitor hallChannelVisitor, Map<String, Map<String, String>> tablesOnServer) {
        for (Map.Entry<String, Map<String, String>> tableOnClient : _tablePropsOnClient.entrySet()) {
            String tableId = tableOnClient.getKey();
            Map<String, String> tableProps = tableOnClient.getValue();
            Map<String, String> tableLatestProps = tablesOnServer.get(tableId);
            if (tableLatestProps != null) {
                if (!tableProps.equals(tableLatestProps))
                    hallChannelVisitor.updateTable(tableId, tableLatestProps);
            } else {
                hallChannelVisitor.removeTable(tableId);
            }
        }

        for (Map.Entry<String, Map<String, String>> tableOnServer : tablesOnServer.entrySet())
            if (!_tablePropsOnClient.containsKey(tableOnServer.getKey()))
                hallChannelVisitor.addTable(tableOnServer.getKey(), tableOnServer.getValue());
    }

    private void notifyAboutTournamentQueues(HallChannelVisitor hallChannelVisitor, Map<String, Map<String, String>> tournamentQueuesOnServer) {
        for (Map.Entry<String, Map<String, String>> tournamentQueueOnClient : _tournamentQueuePropsOnClient.entrySet()) {
            String tournamentQueueId = tournamentQueueOnClient.getKey();
            Map<String, String> tournamentProps = tournamentQueueOnClient.getValue();
            Map<String, String> tournamentLatestProps = tournamentQueuesOnServer.get(tournamentQueueId);
            if (tournamentLatestProps != null) {
                if (!queuePropsEqual(tournamentProps, tournamentLatestProps))
                    hallChannelVisitor.updateTournamentQueue(tournamentQueueId, tournamentLatestProps);
            } else {
                hallChannelVisitor.removeTournamentQueue(tournamentQueueId);
            }
        }

        for (Map.Entry<String, Map<String, String>> tournamentQueueOnServer : tournamentQueuesOnServer.entrySet())
            if (!_tournamentQueuePropsOnClient.containsKey(tournamentQueueOnServer.getKey()))
                hallChannelVisitor.addTournamentQueue(tournamentQueueOnServer.getKey(), tournamentQueueOnServer.getValue());
    }

    private boolean queuePropsEqual(Map<String, String> left, Map<String, String> right) {
        if (left == right)
            return true;
        if (left == null || right == null)
            return false;
        Map<String, String> a = new HashMap<String, String>(left);
        Map<String, String> b = new HashMap<String, String>(right);
        a.remove("readyCheckSecsRemaining");
        b.remove("readyCheckSecsRemaining");
        return a.equals(b);
    }

    private void notifyAboutTournaments(HallChannelVisitor hallChannelVisitor, Map<String, Map<String, String>> tournamentsOnServer) {
        for (Map.Entry<String, Map<String, String>> tournamentOnClient : _tournamentPropsOnClient.entrySet()) {
            String tournamentId = tournamentOnClient.getKey();
            Map<String, String> tournamentProps = tournamentOnClient.getValue();
            Map<String, String> tournamentLatestProps = tournamentsOnServer.get(tournamentId);
            if (tournamentLatestProps != null) {
                if (!tournamentProps.equals(tournamentLatestProps))
                    hallChannelVisitor.updateTournament(tournamentId, tournamentLatestProps);
            } else {
                hallChannelVisitor.removeTournament(tournamentId);
            }
        }

        for (Map.Entry<String, Map<String, String>> tournamentQueueOnServer : tournamentsOnServer.entrySet())
            if (!_tournamentPropsOnClient.containsKey(tournamentQueueOnServer.getKey()))
                hallChannelVisitor.addTournament(tournamentQueueOnServer.getKey(), tournamentQueueOnServer.getValue());
    }
}
