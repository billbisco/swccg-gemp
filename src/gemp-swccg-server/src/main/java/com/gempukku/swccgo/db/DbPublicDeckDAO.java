package com.gempukku.swccgo.db;

import com.gempukku.swccgo.tournament.Tournament;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** PublicDeckDAO on the tables of the tournaments and the long-running leagues. It only reads. */
public class DbPublicDeckDAO implements PublicDeckDAO {
    private final DbAccess _dbAccess;

    public DbPublicDeckDAO(DbAccess dbAccess) {
        _dbAccess = dbAccess;
    }

    @Override
    public List<PublicDeck> tournamentDecks(int most) {
        try (Connection connection = _dbAccess.getDataSource().getConnection()) {
            Map<String, Integer> wins = new HashMap<>();
            try (PreparedStatement statement = connection.prepareStatement("SELECT m.tournament_id, m.winner, COUNT(*) FROM tournament_match m"
                    + " JOIN tournament t ON t.tournament_id = m.tournament_id WHERE t.stage = ? AND m.winner IS NOT NULL GROUP BY m.tournament_id, m.winner")) {
                statement.setString(1, Tournament.Stage.FINISHED.name());
                try (ResultSet rs = statement.executeQuery()) {
                    while (rs.next())
                        wins.put(rs.getString(1) + "\n" + rs.getString(2), rs.getInt(3));
                }
            }
            List<PublicDeck> decks = new ArrayList<>();
            try (PreparedStatement statement = connection.prepareStatement("SELECT p.id, p.player, p.deck_name, p.deck, t.tournament_id, t.name, t.format, t.start"
                    + " FROM tournament_player p JOIN tournament t ON t.tournament_id = p.tournament_id WHERE t.stage = ? AND p.deck <> '' ORDER BY t.start DESC, p.id LIMIT ?")) {
                statement.setString(1, Tournament.Stage.FINISHED.name());
                statement.setInt(2, most);
                try (ResultSet rs = statement.executeQuery()) {
                    while (rs.next())
                        decks.add(new PublicDeck("t" + rs.getInt(1), false, rs.getString(3), rs.getString(2), rs.getString(5), rs.getString(6), rs.getString(7), rs.getLong(8),
                                rs.getString(4), wins.getOrDefault(rs.getString(5) + "\n" + rs.getString(2), 0)));
                }
            }
            return decks;
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to read the decks of finished tournaments", exp);
        }
    }

    @Override
    public List<PublicDeck> leagueDecks(int most) {
        List<PublicDeck> decks = new ArrayList<>();
        // A row keeps the name that was at the table; the account has the name of today
        try (Connection connection = _dbAccess.getDataSource().getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT g.id, COALESCE(w.name, g.winner), COALESCE(l.name, g.loser), g.winner_deck_name, g.loser_deck_name,"
                     + " g.winner_side, g.dark_deck_string, g.light_deck_string, g.start_date, e.id, e.name, f.format_code FROM lr_pairing p"
                     + " JOIN game_history g ON g.id = CAST(p.game_id AS UNSIGNED) JOIN lr_event e ON e.id = p.event_id LEFT JOIN lr_leg f ON f.id = p.leg_id"
                     + " LEFT JOIN player w ON w.id = g.winner_id LEFT JOIN player l ON l.id = g.loser_id"
                     + " WHERE p.state = 'PLAYED' AND p.game_id REGEXP '^[0-9]+$' AND g.winner_side IN ('Dark', 'Light') ORDER BY g.start_date DESC, g.id LIMIT ?")) {
            statement.setInt(1, most);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next())
                    for (boolean dark : new boolean[]{true, false}) {
                        boolean won = dark == rs.getString(6).equals("Dark");
                        String contents = rs.getString(dark ? 7 : 8);
                        if (contents != null && !contents.isBlank())
                            decks.add(new PublicDeck("g" + rs.getInt(1) + (dark ? "d" : "l"), true, rs.getString(won ? 4 : 5), rs.getString(won ? 2 : 3), "lr" + rs.getInt(10),
                                    rs.getString(11), rs.getString(12), rs.getLong(9), contents, null));
                    }
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to read the decks of league games", exp);
        }
        return decks;
    }
}
