package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.asteroid.AsteroidShips;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.lightsaber.Duelists;
import com.gempukku.swccgo.logic.asteroid.AsteroidTable;
import com.gempukku.swccgo.logic.lightsaber.LightsaberTable;
import com.gempukku.swccgo.logic.odds.OddsTable;
import com.gempukku.swccgo.logic.podrace.PodraceTable;
import com.gempukku.swccgo.logic.senatebattle.SenateBattleTable;
import com.gempukku.swccgo.odds.OddsDecks;
import com.gempukku.swccgo.podrace.PodraceRacers;
import com.gempukku.swccgo.sabacc.SabaccDealers;
import com.gempukku.swccgo.senatebattle.SenateBattleLeaders;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The minigames that two people can play against each other (swccg-guild/work#1989). The host's choice is the seat's
 * "table", one word; the guest may choose something of their own.
 */
public enum FriendGame {
    /** Table: the dealer whose table it is. The guest has nothing to choose. */
    SABACC("sabacc") {
        @Override
        public boolean isTable(String table) {
            return table != null && SabaccDealers.get().byId(table) != null;
        }

        @Override
        public Map<String, Object> describe(String table) {
            SabaccDealers.Dealer dealer = SabaccDealers.get().byId(table);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("name", dealer.getVariant().getName() + " Sabacc");
            row.put("waits", "waits at a " + dealer.getVariant().getName() + " Sabacc table");
            row.put("portrait", "images/sabacc/" + dealer.getArt());
            return row;
        }

        @Override
        public String guestsTable(String table, String choice) {
            return table;
        }

        @Override
        public String start(HallServer hall, Player host, Player guest, SeatInvites.Seat seat, String choice) throws HallException {
            return hall.createSabaccTableForTwo(host, guest, seat.table, !seat.open);
        }
    },

    /** Table: the host's racer, with "-long" for the long race. The guest chooses another racer. */
    PODRACE("podrace") {
        @Override
        public boolean isTable(String table) {
            return PodraceRacers.get().byId(piece(table)) != null;
        }

        @Override
        public Map<String, Object> describe(String table) {
            return describe(isLong(table) ? "Long Podrace" : "Podrace", "waits at the starting line", PodraceRacers.get().byId(piece(table)).pictures().get("pod"),
                    table, isLong(table) ? PodraceTable.LONG_RACE : PodraceTable.BOONTA_EVE);
        }

        @Override
        public String start(HallServer hall, Player host, Player guest, SeatInvites.Seat seat, String choice) throws HallException {
            return hall.createPodraceForTwo(host, piece(seat.table), guest, choice, isLong(seat.table), !seat.open);
        }
    },

    /** Table: the host's duelist, with "-long" for the full match. The guest chooses one from the other side. */
    LIGHTSABER("lightsaber") {
        @Override
        public boolean isTable(String table) {
            return Duelists.get().byId(piece(table)) != null;
        }

        @Override
        public Map<String, Object> describe(String table) {
            return describe("Lightsaber duel", "waits with a lightsaber in hand", "images/lightsaber/duelist-" + piece(table) + ".webp",
                    table, isLong(table) ? LightsaberTable.FULL_MATCH : LightsaberTable.QUICK_MATCH);
        }

        @Override
        public String start(HallServer hall, Player host, Player guest, SeatInvites.Seat seat, String choice) throws HallException {
            return hall.createLightsaberCombatForTwo(host, piece(seat.table), guest, choice, !isLong(seat.table), !seat.open);
        }
    },

    /** Table: the host's leader, with "-long" for the full game. The guest chooses one from the other side. */
    SENATE("senate") {
        @Override
        public boolean isTable(String table) {
            return SenateBattleLeaders.get().byId(piece(table)) != null;
        }

        @Override
        public Map<String, Object> describe(String table) {
            return describe("Senate Politics", "has the floor in the Senate", SenateBattleLeaders.get().byId(piece(table)).getPortrait(),
                    table, isLong(table) ? SenateBattleTable.FULL_GAME : SenateBattleTable.QUICK_GAME);
        }

        @Override
        public String start(HallServer hall, Player host, Player guest, SeatInvites.Seat seat, String choice) throws HallException {
            return hall.createSenateBattleForTwo(host, piece(seat.table), guest, choice, !isLong(seat.table), !seat.open);
        }
    },

    /** Table: the host's ship. There is one length of game. The guest chooses one from the other side. */
    ASTEROIDS("asteroids") {
        @Override
        public boolean isTable(String table) {
            return AsteroidShips.get().byId(table) != null;
        }

        @Override
        public Map<String, Object> describe(String table) {
            return describe("Asteroid Dogfight", "waits among the asteroids", "images/asteroids/pilot-" + AsteroidShips.get().byId(table).getId() + ".webp",
                    table, AsteroidTable.HULL);
        }

        @Override
        public String start(HallServer hall, Player host, Player guest, SeatInvites.Seat seat, String choice) throws HallException {
            return hall.createAsteroidDogfightForTwo(host, seat.table, guest, choice, !seat.open);
        }
    },

    /** Table: the host's side, "light" or "dark". The guest has the other one and nothing to choose. */
    ODDS("odds") {
        @Override
        public boolean isTable(String table) {
            return OddsDecks.get().byId(table) != null;
        }

        @Override
        public Map<String, Object> describe(String table) {
            OddsDecks.Entry side = OddsDecks.get().byId(table);
            return describe("Never Tell Me The Odds", "has an insert for your deck", side.getSide() == Side.LIGHT ? "images/asteroids/pilot-han.webp" : "images/senate/tarkin.webp",
                    side.getId(), OddsTable.MOST_TURNS / 2);
        }

        @Override
        public String guestsTable(String table, String choice) {
            return OddsDecks.get().opponentOf(OddsDecks.get().byId(table)).getId();
        }

        @Override
        public String start(HallServer hall, Player host, Player guest, SeatInvites.Seat seat, String choice) throws HallException {
            return hall.createOddsGameForTwo(host, seat.table, guest, !seat.open);
        }
    };

    private static final String LONG = "-long";

    private final String _id;

    FriendGame(String id) {
        _id = id;
    }

    public String id() {
        return _id;
    }

    /** The game with this id (none given: sabacc, the first there was), or null. */
    public static FriendGame byId(String id) {
        if (id == null || id.isEmpty())
            return SABACC;
        for (FriendGame game : values())
            if (game._id.equals(id))
                return game;
        return null;
    }

    static boolean isLong(String table) {
        return table != null && table.endsWith(LONG);
    }

    /** Whom the host plays: the table without what follows. */
    static String piece(String table) {
        return isLong(table) ? table.substring(0, table.length() - LONG.length()) : table;
    }

    /** {@code choice}: whom the host plays; {@code over}: how far it goes. */
    static Map<String, Object> describe(String name, String waits, Object portrait, String table, int over) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("name", name);
        row.put("waits", waits);
        row.put("portrait", portrait);
        row.put("choice", piece(table));
        row.put("over", over);
        return row;
    }

    public abstract boolean isTable(String table);

    /** What the pages show of a seat: "name", "waits" (after the host's name), "portrait", and what else the game has. */
    public abstract Map<String, Object> describe(String table);

    /** The table this guest would open with what they chose, for another game with the roles turned. */
    public String guestsTable(String table, String choice) {
        return choice + (isLong(table) ? LONG : "");
    }

    public abstract String start(HallServer hall, Player host, Player guest, SeatInvites.Seat seat, String choice) throws HallException;
}
