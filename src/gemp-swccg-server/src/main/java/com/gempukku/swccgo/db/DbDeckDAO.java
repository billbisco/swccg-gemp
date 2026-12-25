package com.gempukku.swccgo.db;

import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.logic.vo.SwccgDeck;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DbDeckDAO implements DeckDAO {
    private DbAccess _dbAccess;
    private SwccgCardBlueprintLibrary _library;
    private volatile boolean _schemaReady;

    public DbDeckDAO(DbAccess dbAccess, SwccgCardBlueprintLibrary library) {
        _dbAccess = dbAccess;
        _library = library;
    }

    public synchronized SwccgDeck getDeckForPlayer(Player player, String name) {
        return getPlayerDeck(player.getId(), name);
    }

    public synchronized void saveDeckForPlayer(Player player, String name, SwccgDeck deck) {
        ensureSchema();
        boolean newDeck = getPlayerDeck(player.getId(), name) == null;
        storeDeckToDB(player.getId(), name, deck, newDeck);
    }

    public synchronized void deleteDeckForPlayer(Player player, String name) {
        try {
            deleteDeckFromDB(player.getId(), name);
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to delete player deck from DB", exp);
        }
    }

    public synchronized SwccgDeck renameDeck(Player player, String oldName, String newName) {
        SwccgDeck deck = getDeckForPlayer(player, oldName);
        if (deck == null)
            return null;
        try {
            renameDeckInDB(player.getId(), oldName, newName);
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to rename player deck in DB", exp);
        }
        return getDeckForPlayer(player, newName);
    }

    public synchronized Set<String> getPlayerDeckNames(Player player) {
        try {
            Connection connection = _dbAccess.getDataSource().getConnection();
            try {
                PreparedStatement statement = connection.prepareStatement("select name from deck where player_id=?");
                try {
                    statement.setInt(1, player.getId());
                    ResultSet rs = statement.executeQuery();
                    try {
                        Set<String> result = new HashSet<String>();

                        while (rs.next())
                            result.add(rs.getString(1));

                        return result;
                    } finally {
                        rs.close();
                    }
                } finally {
                    statement.close();
                }
            } finally {
                connection.close();
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to load player decks from DB", exp);
        }
    }

    public synchronized List<SwccgDeck> getAllDecksForPlayer(Player player) {
        ensureSchema();
        try {
            Connection connection = _dbAccess.getDataSource().getConnection();
            try {
                PreparedStatement statement = connection.prepareStatement(
                        "select name, contents, valid_formats, formats_revision, source_collection, tags, modified from deck where player_id=?");
                try {
                    statement.setInt(1, player.getId());
                    ResultSet rs = statement.executeQuery();
                    try {
                        List<SwccgDeck> result = new ArrayList<SwccgDeck>();
                        while (rs.next()) {
                            result.add(deckFromRow(rs.getString(1), rs.getString(2),
                                    rs.getString(3), rs.getString(4), rs.getString(5), rs.getString(6), rs.getLong(7)));
                        }
                        return result;
                    } finally {
                        rs.close();
                    }
                } finally {
                    statement.close();
                }
            } finally {
                connection.close();
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to load player decks from DB", exp);
        }
    }

    public synchronized void updateDeckIndex(Player player, String name, String formatIndex, String sourceCollection) {
        ensureSchema();
        try {
            Connection connection = _dbAccess.getDataSource().getConnection();
            try {
                PreparedStatement statement = connection.prepareStatement(
                        "update deck set valid_formats=?, formats_revision=null, source_collection=? where player_id=? and name=?");
                try {
                    statement.setString(1, formatIndex);
                    statement.setString(2, sourceCollection);
                    statement.setInt(3, player.getId());
                    statement.setString(4, name);
                    statement.execute();
                } finally {
                    statement.close();
                }
            } finally {
                connection.close();
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to update deck format index", exp);
        }
    }

    public synchronized void setDeckTags(Player player, String name, String tags) {
        ensureSchema();
        try (Connection connection = _dbAccess.getDataSource().getConnection();
             PreparedStatement statement = connection.prepareStatement("update deck set tags=? where player_id=? and name=?")) {
            statement.setString(1, tags);
            statement.setInt(2, player.getId());
            statement.setString(3, name);
            statement.execute();
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to store the tags of a deck", exp);
        }
    }

    private SwccgDeck getPlayerDeck(int playerId, String name) {
        ensureSchema();
        try {
            Connection connection = _dbAccess.getDataSource().getConnection();
            try {
                PreparedStatement statement = connection.prepareStatement(
                        "select contents, valid_formats, formats_revision, source_collection, tags, modified from deck where player_id=? and name=?");
                try {
                    statement.setInt(1, playerId);
                    statement.setString(2, name);
                    ResultSet rs = statement.executeQuery();
                    try {
                        if (rs.next())
                            return deckFromRow(name, rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
                                    rs.getString(5), rs.getLong(6));

                        return null;
                    } finally {
                        rs.close();
                    }
                } finally {
                    statement.close();
                }
            } finally {
                connection.close();
            }

        } catch (SQLException exp) {
            throw new RuntimeException("Unable to load player decks from DB", exp);
        }
    }

    private SwccgDeck deckFromRow(String name, String contents, String formatIndex, String formatsRevision,
            String sourceCollection, String tags, long modified) {
        SwccgDeck deck = buildDeckFromContents(name, contents);
        if (deck == null) {
            return null;
        }
        deck.setFormatIndex(formatIndex);
        deck.setSourceCollection(sourceCollection);
        deck.setTags(tags);
        deck.setModified(modified);
        return deck;
    }

    private void storeDeckToDB(int playerId, String name, SwccgDeck deck, boolean newDeck) {
        String contents = DeckSerialization.buildContentsFromDeck(deck);
        try {
            if (newDeck)
                storeDeckInDB(playerId, name, contents, deck);
            else
                updateDeckInDB(playerId, name, contents, deck);
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to store player deck to DB", exp);
        }
    }

    public synchronized SwccgDeck buildDeckFromContents(String deckName, String contents) {
        return DeckSerialization.buildDeckFromContents(deckName, contents, _library);
    }

    private void deleteDeckFromDB(int playerId, String name) throws SQLException {
        Connection connection = _dbAccess.getDataSource().getConnection();
        try {
            PreparedStatement statement = connection.prepareStatement("delete from deck where player_id=? and name=?");
            try {
                statement.setInt(1, playerId);
                statement.setString(2, name);
                statement.execute();
            } finally {
                statement.close();
            }
        } finally {
            connection.close();
        }
    }

    /** Only the name changes. The table's unique key on player and name refuses a name that another deck has. */
    private void renameDeckInDB(int playerId, String oldName, String newName) throws SQLException {
        Connection connection = _dbAccess.getDataSource().getConnection();
        try {
            PreparedStatement statement = connection.prepareStatement("update deck set name=? where player_id=? and name=?");
            try {
                statement.setString(1, newName);
                statement.setInt(2, playerId);
                statement.setString(3, oldName);
                statement.execute();
            } finally {
                statement.close();
            }
        } finally {
            connection.close();
        }
    }

    private void storeDeckInDB(int playerId, String name, String contents, SwccgDeck deck) throws SQLException {
        Connection connection = _dbAccess.getDataSource().getConnection();
        try {
            PreparedStatement statement = connection.prepareStatement(
                    "insert into deck (player_id, name, contents, valid_formats, formats_revision, source_collection, modified) values (?, ?, ?, ?, ?, ?, ?)");
            try {
                statement.setInt(1, playerId);
                statement.setString(2, name);
                statement.setString(3, contents);
                statement.setString(4, deck.getFormatIndex());
                statement.setString(5, null);
                statement.setString(6, deck.getSourceCollection());
                statement.setLong(7, System.currentTimeMillis());
                statement.execute();
            } finally {
                statement.close();
            }
        } finally {
            connection.close();
        }
    }

    private void updateDeckInDB(int playerId, String name, String contents, SwccgDeck deck) throws SQLException {
        Connection connection = _dbAccess.getDataSource().getConnection();
        try {
            PreparedStatement statement = connection.prepareStatement(
                    "update deck set contents=?, valid_formats=?, formats_revision=?, source_collection=?, modified=? where player_id=? and name=?");
            try {
                statement.setString(1, contents);
                statement.setString(2, deck.getFormatIndex());
                statement.setString(3, null);
                statement.setString(4, deck.getSourceCollection());
                statement.setLong(5, System.currentTimeMillis());
                statement.setInt(6, playerId);
                statement.setString(7, name);
                statement.execute();
            } finally {
                statement.close();
            }
        } finally {
            connection.close();
        }
    }

    private void ensureSchema() {
        if (_schemaReady) {
            return;
        }
        synchronized (this) {
            if (_schemaReady) {
                return;
            }
            try {
                Connection connection = _dbAccess.getDataSource().getConnection();
                try {
                    Statement statement = connection.createStatement();
                    try {
                        statement.execute("ALTER TABLE deck ADD COLUMN IF NOT EXISTS valid_formats TEXT CHARACTER SET utf8 COLLATE utf8_bin NULL");
                        statement.execute("ALTER TABLE deck ADD COLUMN IF NOT EXISTS formats_revision VARCHAR(64) CHARACTER SET utf8 COLLATE utf8_bin NULL");
                        statement.execute("ALTER TABLE deck ADD COLUMN IF NOT EXISTS source_collection VARCHAR(80) CHARACTER SET utf8 COLLATE utf8_bin NULL");
                        statement.execute("ALTER TABLE deck ADD COLUMN IF NOT EXISTS tags VARCHAR(255) CHARACTER SET utf8 COLLATE utf8_bin NULL");
                        statement.execute("ALTER TABLE deck ADD COLUMN IF NOT EXISTS modified BIGINT NULL");
                    } finally {
                        statement.close();
                    }
                } finally {
                    connection.close();
                }
                _schemaReady = true;
            } catch (SQLException exp) {
                throw new RuntimeException("Unable to add deck format index columns", exp);
            }
        }
    }
}
