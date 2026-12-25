package com.gempukku.swccgo.db;

import com.gempukku.swccgo.game.Player;

import java.util.List;

/** What is kept beside a saved deck: its versions before each save, its Maybe pile and its notes. A game never sees them. */
public interface DeckExtrasDAO {
    /** The versions kept for each deck. */
    int VERSIONS = 30;

    /** @param maybe ids of cards, separated by commas; @param notes the owner's words. Never {@code null}. */
    record Extras(String maybe, String notes) {
        public static final Extras NONE = new Extras("", "");
    }

    /** @param saved when it was saved, {@code null} when unknown; @param contents as {@link DeckSerialization} writes them */
    record Version(int id, Long saved, long replaced, String contents) {
    }

    boolean isAvailable();

    Extras get(Player player, String deckName);

    /** Stores the parts that are not {@code null}. False when there is no such deck or no place to store them. */
    boolean store(Player player, String deckName, String maybe, String notes);

    /** Called before a deck is saved: keeps what is stored now, if the deck exists and has other cards than the new contents. */
    void keepVersion(Player player, String deckName, String newContents);

    /** The latest first. */
    List<Version> versions(Player player, String deckName);

    /** Called before a deck is deleted. */
    void forget(Player player, String deckName);
}
