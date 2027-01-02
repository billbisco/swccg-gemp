package com.gempukku.swccgo.game.save;

import com.gempukku.swccgo.logic.vo.SwccgDeck;
import com.google.gson.Gson;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

/**
 * Everything needed to rebuild a game from scratch: format, decks, seed and who plays. Stored as JSON.
 */
public final class GameSaveHeader {
    public static final int VERSION = 1;

    /** One seat. {@code bot} is the bot name for a bot seat, null for a person. */
    public static final class Seat {
        public String playerId;
        public String displayName;
        public String bot;
        public String deckName;
        public List<String> cards = new ArrayList<>();
        public List<String> cardsOutsideDeck = new ArrayList<>();
        public String deckHash;
        /** Deck side ("DARK", "LIGHT") in a game for more than two players, else null. */
        public String side;

        public SwccgDeck toDeck() {
            SwccgDeck deck = new SwccgDeck(deckName);
            cards.forEach(deck::addCard);
            cardsOutsideDeck.forEach(deck::addCardOutsideDeck);
            return deck;
        }
    }

    public int version = VERSION;
    public String gameId;
    public String formatCode;
    public long seed;
    /** Zero for older saves, which predate credit selection. */
    public int startingCredits;
    /** Saved option values; null on older saves means the format's defaults. */
    public String gameSetup;
    public List<Seat> seats = new ArrayList<>();
    /** The bonus abilities of 1 April are on; null when they are not. */
    public Boolean bonusAbilities;
    /** Build that started the game. */
    public String buildCommit;
    public long createdAt;
    public long updatedAt;
    /** Turns played so far (both players), as of the last save. Shown next to Resume. */
    public int turn;
    /** Fingerprint of the Kryo class list the snapshot was written with; a snapshot is only read with the same list. */
    public String kryoClassList;

    /** The passes in advance of each person, as AskingSettings.toText; null when nobody in a game for two has set any. */
    public java.util.Map<String, String> passing;

    // ---- only in a game for more than two players (docs/multiplayer.md); null, and so not written, in a game for two ----

    /** The {@link com.gempukku.swccgo.game.seats.SeatPlan.Mode} id. The seats are in turn order and it says their teams. */
    public String mode;
    public String tableId;
    public String tableDesc;
    public String tournamentName;
    public Boolean isPrivate;
    /** Who may watch a private game; null when nobody may. */
    public java.util.List<String> watchers;
    /** The {@link com.gempukku.swccgo.hall.HallGameTimer} code. */
    public String timer;
    /** Seconds each player has used. */
    public java.util.Map<String, Integer> clocks;
    public Integer extendedMinutes;
    public Boolean actionTimerOff;
    /** Players who are out. */
    public List<String> out;

    /** League pairing this two-player game belongs to; null for a casual or tournament game. */
    public Integer leaguePairingId;
    /** False when this save no longer plays the same way on this build. */
    public Boolean replayable;

    /** The mini-game this game is played as (a sabacc table, a Podrace ...); null, and so not written, for a card game. */
    public MiniGame table;

    /**
     * What a mini-game was set up with besides the decks and the seed, so it can be made again. The pieces are the ids
     * the hall chose them by (racer, duelist, leader, dealer).
     */
    public static final class MiniGame {
        public static final String SABACC = "sabacc";
        public static final String PODRACE = "podrace";
        public static final String LIGHTSABER = "lightsaber";
        public static final String SENATE = "senate";
        public static final String SENATE_BATTLE = "senatebattle";
        public static final String ASTEROIDS = "asteroids";
        public static final String ODDS = "odds";
        /** The same between two people: the host's piece is {@link #piece}, the guest's {@link #opponent}. */
        public static final String SABACC_TWO = "sabacc-two";
        public static final String PODRACE_TWO = "podrace-two";
        public static final String LIGHTSABER_TWO = "lightsaber-two";
        public static final String SENATE_BATTLE_TWO = "senatebattle-two";
        public static final String ASTEROIDS_TWO = "asteroids-two";
        public static final String ODDS_TWO = "odds-two";
        /** A sitting of the Sabacc campaign. */
        public static final String SABACC_CAMPAIGN = "sabacc-campaign";
        /** A table for up to eight, which is no game of the card engine: FullTable makes it again. */
        public static final String SABACC_FULL = "sabacc-full";
        /** A Podrace for up to eight, which is none either: RaceTable makes it again. */
        public static final String PODRACE_EIGHT = "podrace-eight";

        private static final java.util.Set<String> MADE_AGAIN = java.util.Set.of(SABACC, PODRACE, LIGHTSABER, SENATE, SENATE_BATTLE, ASTEROIDS, ODDS,
                SABACC_TWO, PODRACE_TWO, LIGHTSABER_TWO, SENATE_BATTLE_TWO, ASTEROIDS_TWO, ODDS_TWO);

        /** One of the kinds above, or the kind of a table that can't be made again from this ("sabacc-campaign" ...). */
        public String kind;
        /** The person's racer, duelist or leader; null at a sabacc table. */
        public String piece;
        /** The computer's racer, duelist, leader or sabacc dealer. */
        public String opponent;
        /** Race total, rounds or motions to win; 0 at a sabacc table. */
        public int target;
        /** Credits the person had to bet with when the game began; null when nothing is bet. */
        public Integer balance;
        /** How many sites a lightsaber match moves through. */
        public Integer sites;
        /** A first game of Senate Politics, Asteroid Dogfight or Never Tell Me The Odds, with a prepared hand; null in any other. */
        public Boolean tutorial;
        /** A game of Senate Politics in which the cards do what is printed on them, as in all since January 2027; null in any other. */
        public Boolean printed;
        /** A sabacc table without wild or clone cards. */
        public Boolean fairDecks;
        /** A sabacc table played for points instead of credits. */
        public Boolean forFun;
        /** At a campaign table, where the opponent sets them; null at any other. */
        public Integer minimumBet, maximumBet;
        public Double housePays;
        /** Seed of Lando's sleight of hand; null for a dealer who does not cheat. */
        public Long sleightSeed;
        /** Seed of the chance that rounds a sabacc payout. */
        public Long chanceSeed;
        /**
         * What the sabacc table asked the house as it went (balances, bet caps, reasons to close), in order; a null
         * entry is a null answer. Grows with the game, so the header is written again with each answer.
         */
        public List<String> told;
        /** Between two people: what the game's page is told of it (the course, the sites ...), as JSON; null in any other. */
        public String info;
        /** Between two people: the seat of the link they met by (SeatInvites.Seat), so that it works after a restart; else null. */
        public java.util.Map<String, String> seat;

        /** Whether two people play it, and not the computer. */
        public boolean isForTwo() {
            return kind.endsWith("-two");
        }

        public boolean canBeMadeAgain() {
            return MADE_AGAIN.contains(kind) || SABACC_CAMPAIGN.equals(kind) && housePays != null;
        }
    }

    /** How a story campaign's game is set up (StoryScenario as JSON), and its campaign; null, and so not written, in any other game. */
    public String story;
    public String storyCampaign;

    /** Who sits where, or null in a game for two. */
    public com.gempukku.swccgo.game.seats.SeatPlan toSeatPlan() {
        com.gempukku.swccgo.game.seats.SeatPlan.Mode seatMode = com.gempukku.swccgo.game.seats.SeatPlan.Mode.of(mode);
        if (seatMode == null)
            return null;
        List<String> players = new ArrayList<>();
        List<com.gempukku.swccgo.common.Side> sides = new ArrayList<>();
        for (Seat s : seats) {
            players.add(s.playerId);
            sides.add(com.gempukku.swccgo.common.Side.valueOf(s.side));
        }
        return com.gempukku.swccgo.game.seats.SeatPlan.of(seatMode, players, sides);
    }

    /** Whether a person is still playing. */
    public boolean hasPersonIn() {
        for (Seat s : seats)
            if (s.bot == null && (out == null || !out.contains(s.playerId)))
                return true;
        return false;
    }

    private static final Gson GSON = new Gson();

    public static Seat seat(String playerId, String displayName, String bot, SwccgDeck deck) {
        Seat s = new Seat();
        s.playerId = playerId;
        s.displayName = displayName;
        s.bot = bot;
        s.deckName = deck.getDeckName();
        s.cards.addAll(deck.getCards());
        s.cardsOutsideDeck.addAll(deck.getCardsOutsideDeck());
        s.deckHash = deckHash(deck);
        return s;
    }

    /** SHA-256 (first 16 hex) of the deck's cards and outside-deck cards, in order. */
    public static String deckHash(SwccgDeck deck) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(String.join(",", deck.getCards()).getBytes(StandardCharsets.UTF_8));
            md.update((byte) '|');
            md.update(String.join(",", deck.getCardsOutsideDeck()).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(md.digest(), 0, 8);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public Seat seat(String playerId) {
        for (Seat s : seats) {
            if (s.playerId.equals(playerId)) {
                return s;
            }
        }
        return null;
    }

    public String toJson() {
        return GSON.toJson(this);
    }

    public static GameSaveHeader fromJson(String json) {
        GameSaveHeader h = GSON.fromJson(json, GameSaveHeader.class);
        if (h.version != VERSION) {
            throw new IllegalArgumentException("Unknown save header version " + h.version);
        }
        for (Seat s : h.seats) {
            if (!deckHash(s.toDeck()).equals(s.deckHash)) {
                throw new IllegalArgumentException("Deck hash mismatch for " + s.playerId);
            }
        }
        return h;
    }
}
