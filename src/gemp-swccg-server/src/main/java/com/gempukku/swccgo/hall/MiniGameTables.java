package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.save.GameSaveHeader;
import com.gempukku.swccgo.lightsaber.Duelists;
import com.gempukku.swccgo.lightsaber.LightsaberTableHost;
import com.gempukku.swccgo.asteroid.AsteroidShips;
import com.gempukku.swccgo.logic.asteroid.AsteroidTable;
import com.gempukku.swccgo.logic.asteroid.AsteroidTableListener;
import com.gempukku.swccgo.logic.odds.OddsSide;
import com.gempukku.swccgo.logic.odds.OddsTable;
import com.gempukku.swccgo.odds.OddsDecks;
import com.gempukku.swccgo.logic.lightsaber.LightsaberTable;
import com.gempukku.swccgo.logic.lightsaber.LightsaberTableListener;
import com.gempukku.swccgo.logic.podrace.PodraceRacer;
import com.gempukku.swccgo.logic.podrace.PodraceTable;
import com.gempukku.swccgo.logic.podrace.PodraceTableListener;
import com.gempukku.swccgo.logic.sabacc.SabaccTable;
import com.gempukku.swccgo.logic.sabacc.SabaccTableListener;
import com.gempukku.swccgo.logic.senate.SenateTable;
import com.gempukku.swccgo.logic.senatebattle.Delegation;
import com.gempukku.swccgo.logic.senatebattle.SenateBattleTable;
import com.gempukku.swccgo.logic.stakes.Stakes;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.podrace.PodraceRacers;
import com.gempukku.swccgo.sabacc.LandoSleight;
import com.gempukku.swccgo.sabacc.SabaccDealers;
import com.gempukku.swccgo.sabacc.SabaccHouseLedger;
import com.gempukku.swccgo.sabacc.SabaccPlayersPoints;
import com.gempukku.swccgo.senate.SenateDialogue;
import com.gempukku.swccgo.senate.SenateLeaders;
import com.gempukku.swccgo.senatebattle.SenateBattleDialogue;
import com.gempukku.swccgo.senatebattle.SenateBattleLeaders;
import com.gempukku.swccgo.senatebattle.SenateBattleMotions;

import java.util.Random;

/**
 * The tables of the Hall's mini-games, made the same way for a new game and for a game made again from its header.
 * Made again, a table has no house: nobody is paid, nothing is awarded, and the table's host says nothing.
 */
final class MiniGameTables {
    private MiniGameTables() {
    }

    static SabaccTable sabacc(SabaccDealers.Dealer dealer, boolean fairDecks, SabaccTableListener house,
                              LandoSleight.Listener sleightListener, long sleightSeed, long chanceSeed) {
        SabaccTable table = new SabaccTable(dealer.getSeatId(), dealer.getVariant(), !fairDecks,
                SabaccTable.minimumBetFor(dealer.getHousePays(fairDecks)), house, 0)
                .withDealerCharacter(dealer.getName()).withLair(dealer.getLair())
                .withMaximumBet(SabaccTable.DEFAULT_MAXIMUM_BET)
                .withHousePays(dealer.getHousePays(fairDecks))
                .withChance(new Random(chanceSeed)::nextDouble);
        if (dealer.getCheatRate() > 0)
            table.withHandHook(new LandoSleight(dealer.getCheatRate(), sleightSeed, sleightListener));
        return table;
    }

    /**
     * A sitting of the Sabacc campaign, with the opponent's own limits. The punter can call Lando's cheat there, and he
     * shows his tell on some honest hands too (ticket 1828).
     */
    static SabaccTable sabaccCampaign(SabaccDealers.Dealer dealer, GameSaveHeader.MiniGame record, SabaccTableListener house,
                                      LandoSleight.Listener sleightListener) {
        SabaccTable table = new SabaccTable(dealer.getSeatId(), dealer.getVariant(), true, record.minimumBet, house, 0)
                .withDealerCharacter(dealer.getName()).withLair(dealer.getLair())
                .withMaximumBet(record.maximumBet).withHousePays(record.housePays)
                .withChance(new Random(record.chanceSeed)::nextDouble);
        if (record.sleightSeed != null) {
            LandoSleight sleight = new LandoSleight(dealer.getCheatRate(), record.sleightSeed, sleightListener)
                    .withFalseTells(LandoSleight.CAMPAIGN_FALSE_TELLS);
            table.withHandHook(sleight).withCheatCalls(sleight);
        }
        return table;
    }

    static PodraceTable podrace(PodraceRacers.Racer racer, String seat, PodraceRacers.Racer opponent, int target,
                                PodraceTableListener host, Stakes.Purse purse) {
        PodraceTable table = new PodraceTable(
                new PodraceRacer(seat, racer.getId(), racer.getName(), racer.getPodracer(), false),
                new PodraceRacer(opponent.getSeatId(), opponent.getId(), opponent.getName(), opponent.getPodracer(), true),
                target, host);
        if (purse != null)
            table.setStakes(new Stakes(seat, PodraceRacers.get().pays(target, racer, opponent), purse));
        return table;
    }

    static LightsaberTable lightsaber(Duelists.Entry duelist, String seat, Duelists.Entry opponent, int target, int sites,
                                      LightsaberTableListener host, Stakes.Purse purse) {
        LightsaberTable table = new LightsaberTable(duelist.atTable(seat, false), opponent.atTable(opponent.getSeatId(), true),
                target, sites, host);
        if (purse != null)
            table.setStakes(new Stakes(seat, Duelists.get().pays(target, duelist, opponent), purse));
        return table;
    }

    static SenateTable senate(SenateLeaders.Entry leader, String seat, SenateLeaders.Entry opponent, int target, Stakes.Purse purse) {
        SenateTable table = new SenateTable(leader.atTable(seat, false), opponent.atTable(opponent.getSeatId(), true), target,
                new SenateDialogue());
        if (purse != null)
            table.setStakes(new Stakes(seat, SenateLeaders.get().pays(target, leader, opponent), purse));
        return table;
    }

    static SenateBattleTable senateBattle(SenateBattleLeaders.Entry leader, String seat, SenateBattleLeaders.Entry opponent,
                                          int target, Stakes.Purse purse) {
        Delegation first = leader.atTable(seat, false), second = opponent.atTable(opponent.getSeatId(), true);
        SenateBattleTable table = new SenateBattleTable(first, second, target, SenateBattleMotions.get().all(), new SenateBattleDialogue());
        if (purse != null)
            table.setStakes(new Stakes(seat, SenateBattleLeaders.get().pays(target, leader, opponent), purse));
        return table;
    }

    static AsteroidTable asteroids(AsteroidShips.Entry ship, String seat, AsteroidShips.Entry opponent, AsteroidTableListener host, Stakes.Purse purse) {
        AsteroidTable table = new AsteroidTable(ship.atTable(seat, false), opponent.atTable(opponent.getSeatId(), true), host);
        if (purse != null)
            table.setStakes(new Stakes(seat, AsteroidShips.get().pays(ship, opponent), purse));
        return table;
    }

    static OddsTable odds(OddsDecks.Entry side, String seat, OddsDecks.Entry opponent, Stakes.Purse purse) {
        OddsTable table = new OddsTable(side.atTable(seat, false), opponent.atTable(opponent.getSeatId(), true));
        if (purse != null)
            table.setStakes(new Stakes(seat, OddsDecks.get().pays(), purse));
        return table;
    }

    // ---- between two people (#1989): nothing is bet, and nobody speaks for the computer

    /** @param host who sits in the dealer's seat */
    static SabaccTable sabaccForTwo(SabaccDealers.Dealer seat, String host) {
        return new SabaccTable(host, seat.getVariant(), true, 1, new SabaccPlayersPoints(host), 0)
                .withBetweenPlayers(true).withLair(seat.getLair());
    }

    static PodraceTable podraceForTwo(PodraceRacers.Racer first, String host, PodraceRacers.Racer second, String guest, int target) {
        return new PodraceTable(new PodraceRacer(host, first.getId(), first.getName(), first.getPodracer(), false),
                new PodraceRacer(guest, second.getId(), second.getName(), second.getPodracer(), false), target, null);
    }

    static LightsaberTable lightsaberForTwo(Duelists.Entry first, String host, Duelists.Entry second, String guest, int target, int sites,
                                            LightsaberTableListener listener) {
        return new LightsaberTable(first.atTable(host, false), second.atTable(guest, false), target, sites, listener);
    }

    static SenateBattleTable senateBattleForTwo(SenateBattleLeaders.Entry first, String host, SenateBattleLeaders.Entry second, String guest, int target) {
        return new SenateBattleTable(first.atTable(host, false), second.atTable(guest, false), target,
                SenateBattleMotions.get().all(), new SenateBattleDialogue());
    }

    static AsteroidTable asteroidsForTwo(AsteroidShips.Entry first, String host, AsteroidShips.Entry second, String guest) {
        return new AsteroidTable(first.atTable(host, false), second.atTable(guest, false), null);
    }

    /** The sides go by the people's names: Han Solo and Grand Moff Tarkin are characters on table as well. */
    static OddsTable oddsForTwo(OddsDecks.Entry first, String host, OddsDecks.Entry second, String guest) {
        return new OddsTable(new OddsSide(host, host, first.getSide(), false), new OddsSide(guest, guest, second.getSide(), false));
    }

    /** What a new game of this kind is made again from. */
    static GameSaveHeader.MiniGame record(String kind, String piece, String opponent, int target, Stakes.Purse purse) {
        GameSaveHeader.MiniGame record = new GameSaveHeader.MiniGame();
        record.kind = kind;
        record.piece = piece;
        record.opponent = opponent;
        record.target = target;
        record.balance = purse == null ? null : purse.balance();
        return record;
    }

    /** The same for a game of two people. @param info what the game's page is told, which a game that goes on tells it again */
    static GameSaveHeader.MiniGame recordForTwo(String kind, String piece, String opponent, int target, String info) {
        GameSaveHeader.MiniGame record = record(kind, piece, opponent, target, null);
        record.info = info;
        return record;
    }

    /** Tells the page of a game of two people what it needs. */
    static void tellPage(SwccgGameMediator game, GameSaveHeader.MiniGame record) {
        switch (record.kind) {
            case GameSaveHeader.MiniGame.SABACC_TWO -> game.setSabaccTableInfo(record.info);
            case GameSaveHeader.MiniGame.PODRACE_TWO -> game.setPodraceInfo(record.info);
            case GameSaveHeader.MiniGame.LIGHTSABER_TWO -> game.setLightsaberInfo(record.info);
            case GameSaveHeader.MiniGame.SENATE_BATTLE_TWO -> game.setSenateBattleInfo(record.info);
            case GameSaveHeader.MiniGame.ASTEROIDS_TWO -> game.setAsteroidInfo(record.info);
            case GameSaveHeader.MiniGame.ODDS_TWO -> game.setOddsInfo(record.info);
            default -> throw new IllegalArgumentException("No game of two people: " + record.kind);
        }
    }

    /**
     * Puts the mini-game of a header on a game made again from it, before the game starts.
     * @throws IllegalArgumentException for a table that can't be made again
     */
    static void makeAgain(DefaultSwccgGame game, GameSaveHeader header) {
        GameSaveHeader.MiniGame record = header.table;
        if (record == null)
            return;
        Stakes.Purse purse = record.balance == null ? null : fixedPurse(record.balance);
        switch (record.kind) {
            case GameSaveHeader.MiniGame.SABACC -> {
                SabaccDealers.Dealer dealer = SabaccDealers.get().byId(record.opponent);
                boolean fair = Boolean.TRUE.equals(record.fairDecks);
                game.setSabaccTable(sabacc(dealer, fair,
                        SabaccHouseLedger.replaying(record.told, Boolean.TRUE.equals(record.forFun) ? "points" : "credits"),
                        null, record.sleightSeed == null ? 0 : record.sleightSeed, record.chanceSeed == null ? 0 : record.chanceSeed));
            }
            case GameSaveHeader.MiniGame.PODRACE -> {
                PodraceRacers racers = PodraceRacers.get();
                PodraceRacers.Racer opponent = racers.byId(record.opponent);
                game.setPodraceTable(podrace(racers.byId(record.piece), personsSeat(header, opponent.getSeatId()), opponent,
                        record.target, new PodraceTableListener() {
                        }, purse));
            }
            case GameSaveHeader.MiniGame.LIGHTSABER -> {
                Duelists duelists = Duelists.get();
                Duelists.Entry opponent = duelists.byId(record.opponent);
                game.setLightsaberTable(lightsaber(duelists.byId(record.piece), personsSeat(header, opponent.getSeatId()), opponent,
                        record.target, record.sites == null ? 1 : record.sites, new LightsaberTableListener() {
                        }, purse));
            }
            case GameSaveHeader.MiniGame.SENATE -> {
                SenateLeaders leaders = SenateLeaders.get();
                SenateLeaders.Entry opponent = leaders.byId(record.opponent);
                game.setSenateTable(senate(leaders.byId(record.piece), personsSeat(header, opponent.getSeatId()), opponent,
                        record.target, purse));
            }
            case GameSaveHeader.MiniGame.SENATE_BATTLE -> {
                // until January 2027 the cards had other texts: such a game cannot go on
                if (!Boolean.TRUE.equals(record.printed))
                    throw new IllegalArgumentException("A game of Senate Politics by rules that are gone");
                SenateBattleLeaders leaders = SenateBattleLeaders.get();
                SenateBattleLeaders.Entry opponent = leaders.byId(record.opponent);
                game.setSenateBattleTable(senateBattle(leaders.byId(record.piece), personsSeat(header, opponent.getSeatId()), opponent,
                        record.target, purse));
                game.getSenateBattleTable().setTutorial(Boolean.TRUE.equals(record.tutorial));
            }
            case GameSaveHeader.MiniGame.ASTEROIDS -> {
                AsteroidShips ships = AsteroidShips.get();
                AsteroidShips.Entry opponent = ships.byId(record.opponent);
                game.setAsteroidTable(asteroids(ships.byId(record.piece), personsSeat(header, opponent.getSeatId()), opponent, null, purse));
                game.getAsteroidTable().setTutorial(Boolean.TRUE.equals(record.tutorial));
            }
            case GameSaveHeader.MiniGame.ODDS -> {
                OddsDecks decks = OddsDecks.get();
                OddsDecks.Entry opponent = decks.byId(record.opponent);
                game.setOddsTable(odds(decks.byId(record.piece), personsSeat(header, opponent.getSeatId()), opponent, purse));
                game.getOddsTable().setTutorial(Boolean.TRUE.equals(record.tutorial));
            }
            case GameSaveHeader.MiniGame.SABACC_CAMPAIGN ->
                game.setSabaccTable(sabaccCampaign(SabaccDealers.get().byId(record.opponent), record,
                        SabaccHouseLedger.replaying(record.told, "credits"), null));
            case GameSaveHeader.MiniGame.SABACC_TWO ->
                // the guest is the first to answer, so the host has the second seat
                game.setSabaccTable(sabaccForTwo(SabaccDealers.get().byId(record.opponent), header.seats.get(1).playerId));
            case GameSaveHeader.MiniGame.PODRACE_TWO ->
                game.setPodraceTable(podraceForTwo(PodraceRacers.get().byId(record.piece), header.seats.get(0).playerId,
                        PodraceRacers.get().byId(record.opponent), header.seats.get(1).playerId, record.target));
            case GameSaveHeader.MiniGame.LIGHTSABER_TWO ->
                game.setLightsaberTable(lightsaberForTwo(Duelists.get().byId(record.piece), header.seats.get(0).playerId,
                        Duelists.get().byId(record.opponent), header.seats.get(1).playerId, record.target,
                        record.sites == null ? 1 : record.sites, new LightsaberTableHost()));
            case GameSaveHeader.MiniGame.SENATE_BATTLE_TWO -> {
                if (!Boolean.TRUE.equals(record.printed))
                    throw new IllegalArgumentException("A game of Senate Politics by rules that are gone");
                game.setSenateBattleTable(senateBattleForTwo(SenateBattleLeaders.get().byId(record.piece), header.seats.get(0).playerId,
                        SenateBattleLeaders.get().byId(record.opponent), header.seats.get(1).playerId, record.target));
            }
            case GameSaveHeader.MiniGame.ASTEROIDS_TWO ->
                game.setAsteroidTable(asteroidsForTwo(AsteroidShips.get().byId(record.piece), header.seats.get(0).playerId,
                        AsteroidShips.get().byId(record.opponent), header.seats.get(1).playerId));
            case GameSaveHeader.MiniGame.ODDS_TWO ->
                game.setOddsTable(oddsForTwo(OddsDecks.get().byId(record.piece), header.seats.get(0).playerId,
                        OddsDecks.get().byId(record.opponent), header.seats.get(1).playerId));
            default -> throw new IllegalArgumentException("No table of kind " + record.kind);
        }
    }

    private static String personsSeat(GameSaveHeader header, String computersSeat) {
        for (GameSaveHeader.Seat seat : header.seats)
            if (!seat.playerId.equals(computersSeat))
                return seat.playerId;
        throw new IllegalArgumentException("Nobody plays the computer's " + computersSeat);
    }

    /** Credits that stay as they were: what a bet was chosen from. Nothing is paid out of them. */
    private static Stakes.Purse fixedPurse(int balance) {
        return new Stakes.Purse() {
            @Override
            public int balance() {
                return balance;
            }

            @Override
            public void change(int amount) {
            }
        };
    }
}
