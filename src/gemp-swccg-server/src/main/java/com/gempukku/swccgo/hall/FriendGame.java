package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.logic.podrace.PodraceTable;
import com.gempukku.swccgo.podrace.PodraceRacers;
import com.gempukku.swccgo.sabacc.SabaccDealers;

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
        private static final String LONG = "-long";

        private PodraceRacers.Racer racer(String table) {
            return table == null ? null : PodraceRacers.get().byId(table.endsWith(LONG) ? table.substring(0, table.length() - LONG.length()) : table);
        }

        @Override
        public boolean isTable(String table) {
            return racer(table) != null;
        }

        @Override
        public Map<String, Object> describe(String table) {
            PodraceRacers.Racer racer = racer(table);
            boolean longRace = table.endsWith(LONG);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("name", longRace ? "Long Podrace" : "Podrace");
            row.put("waits", "waits at the starting line");
            row.put("portrait", racer.pictures().get("pod"));
            row.put("choice", racer.getId());
            row.put("over", longRace ? PodraceTable.LONG_RACE : PodraceTable.BOONTA_EVE);
            return row;
        }

        @Override
        public String guestsTable(String table, String choice) {
            return choice + (table.endsWith(LONG) ? LONG : "");
        }

        @Override
        public String start(HallServer hall, Player host, Player guest, SeatInvites.Seat seat, String choice) throws HallException {
            return hall.createPodraceForTwo(host, racer(seat.table).getId(), guest, choice, seat.table.endsWith(LONG), !seat.open);
        }
    };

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

    public abstract boolean isTable(String table);

    /** What the pages show of a seat: "name", "waits" (after the host's name), "portrait", and what else the game has. */
    public abstract Map<String, Object> describe(String table);

    /** The table this guest would open with what they chose, for another game with the roles turned. */
    public abstract String guestsTable(String table, String choice);

    public abstract String start(HallServer hall, Player host, Player guest, SeatInvites.Seat seat, String choice) throws HallException;
}
