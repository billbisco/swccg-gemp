package com.gempukku.swccgo.game.setup;

import com.gempukku.swccgo.game.DeckSize;
import com.gempukku.swccgo.game.StartingCredits;
import com.gempukku.swccgo.game.SwccgFormat;
import com.gempukku.swccgo.game.seats.Multiplayer;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.setup.GameOption.Kind;
import com.gempukku.swccgo.game.setup.GameOption.Scope;
import com.gempukku.swccgo.game.setup.GameOption.Type;
import com.gempukku.swccgo.hall.HallGameTimer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The registry of game options (ticket 114/116). Adding an option here is all the setup form, validation,
 * chips and the stored setup need; its effect on the game is wired where the rule lives.
 */
public final class GameOptions {
    /** How many seats a table has and how they are teamed: a {@link SeatPlan.Mode} id (docs/multiplayer.md). */
    public static final String PLAYERS = "players";
    /** With teams: teammates may not share a unique card or an Objective. */
    public static final String TEAM_NO_DUPLICATES = "teamNoDuplicates";
    /** With teams: whether each partner may Force drain the same player from the same location in a round. */
    public static final String TEAM_FORCE_DRAINS = "teamForceDrains";
    /** Who of a side pays first for a battle: see {@link com.gempukku.swccgo.game.seats.SidePayments.Order}. */
    public static final String BATTLE_PAYMENTS = "battlePayments";
    /** Whether a card out of play is out for its owner only or for everyone. */
    public static final String TRUE_OUT_OF_PLAY = "trueOutOfPlay";
    /** How many 'insert' cards of one name a Reserve Deck may hold: "one" or "eachPlayer". */
    public static final String INSERT_CARDS = "insertCards";
    /** How many of the same unique card may be on table: "perPlayer", "perTeam" (with teams only), "oneForAll" or "unlimited". */
    public static final String UNIQUE_CARDS = "uniqueCards";
    /** Whom a card on one player's side of the table works against: "onePlayer" or "eachOpponent". */
    public static final String SIDE_CARDS = "sideCards";
    /** Visage Of The Emperor and Mournful Roar: "usual" or "everyTurn". */
    public static final String EVERY_TURN_LOSSES = "everyTurnLosses";
    /** Force activated in an opponent's turn: "oncePerRound" or "eachTurn". */
    public static final String OPPONENTS_TURN_FORCE = "opponentsTurnForce";
    /** "perGame", "perPlayer" or "unlimited". */
    public static final String PODRACES = "podraces";
    /** Who loses a Podrace: "one" or "everybody" who is not on the winner's team. */
    public static final String PODRACE_LOSERS = "podraceLosers";
    /** Whether Jedi Presence and Dark Jedi Presence also double allies in the same battle. */
    public static final String PRESENCE_ALLIES = "presenceAllies";
    /** With teams: whether teammates of an attacker are asked to join. */
    public static final String PARTNERS_JOIN_ATTACK = "partnersJoinAttack";
    public static final String DECK_SIZE = "deckSize";
    public static final String STARTING_CREDITS = "startingCredits";
    public static final String TIMER = "timer";
    public static final String OBJECTIVE_OPTIONAL = "objectiveOptional";
    public static final String NO_SHIELDS = "noShields";
    public static final String SHIELDS_NO_PLAY_LIMIT = "shieldsNoPlayLimit";
    public static final String STARTING_CARDS = "startingCards";
    public static final String STARTING_INTERRUPTS = "startingInterrupts";
    public static final String STARTING_EFFECTS = "startingEffects";
    public static final String DECIPHER_LOCATION_RULES = "decipherLocationRules";
    public static final String OBJECTIVES_FROM_HAND = "objectivesFromHand";
    public static final String SAME_SIDE = "sameSide";
    public static final String FOUR_TWENTY = "fourTwenty";
    public static final String OPERATIVE_RULE = "operativeRule";
    public static final String PROJECTIVE_TELEPATHY = "projectiveTelepathy";
    /** Decipher's persona rule: one of each person on table, not one for each player. */
    public static final String ORIGINAL_PERSONA_RULE = "originalPersonaRule";
    /** How many times each player may take the game back; no value is no limit. */
    public static final String REVERT_LIMIT = "revertLimit";
    public static final int REVERT_LIMIT_MAX = 20;
    /** Most starting locations and Objectives a player may choose (#142 R2a). */
    public static final int STARTING_CARDS_MAX = 10;

    private static final Map<String, GameOption> OPTIONS = new LinkedHashMap<>();

    static {
        // #175: labels and chips read "Area: setting" (Bill 2026-11-04), and the form lists options by area in the
        // order registered here: Players, Deck, Shields, Starting, Objectives, Timer.
        GameOption.Builder players = GameOption.builder(PLAYERS, Kind.MODE, Type.CHOICE, "Players: how many")
                .help("How many people and bots play, and who plays together. Each player brings a deck.")
                .scopes(Scope.CASUAL, Scope.BOT)
                .availableWhen(f -> Multiplayer.enabled())
                .defaultValue(f -> SeatPlan.Mode.ONE_ON_ONE.getId());
        for (SeatPlan.Mode mode : SeatPlan.Mode.values())
            players.choice(mode.getId(), mode.getLabel(), "Players: " + mode.getLabel().replace(" players", ""));
        register(players.build());
        register(GameOption.builder(TEAM_NO_DUPLICATES, Kind.MODE, Type.BOOLEAN, "Players: no duplicates in a team")
                .help("With teams: teammates' decks may not share a unique card or an Objective.")
                .scopes(Scope.CASUAL, Scope.BOT)
                .availableWhen(f -> Multiplayer.enabled())
                .defaultValue(f -> "false")
                .shortLabel(v -> "true".equals(v) ? "Players: no duplicates in a team" : "Players: duplicates allowed in a team")
                .build());
        register(GameOption.builder(TEAM_FORCE_DRAINS, Kind.MODE, Type.CHOICE, "Players: Force drains by a team")
                .help("With teams: how often a team may Force drain the same player from one location in a round, the turns of everybody at the table.")
                .scopes(Scope.CASUAL, Scope.BOT)
                .availableWhen(f -> Multiplayer.enabled())
                .defaultValue(f -> "once")
                .choice("once", "One player once per location and round", "Players: a team drains a player once per location and round")
                .choice("noLimit", "No limit: each partner may", "Players: every partner may Force drain")
                .build());
        register(GameOption.builder(BATTLE_PAYMENTS, Kind.MODE, Type.CHOICE, "Players: who pays for a battle first")
                .help("With several players on a side: who chooses first when attrition and battle damage are paid. That player may pass to a teammate; the last one has to pay.")
                .scopes(Scope.CASUAL, Scope.BOT)
                .availableWhen(f -> Multiplayer.enabled())
                .defaultValue(f -> "mostPaid")
                .choice("mostPaid", "Whoever paid most so far", "Players: who paid most for a battle chooses first")
                .choice("lastPayer", "Whoever paid last", "Players: who paid last for a battle chooses first")
                .choice("fixed", "Always the same order", "Players: battles paid in a fixed order")
                .build());
        register(GameOption.builder(TRUE_OUT_OF_PLAY, Kind.MODE, Type.CHOICE, "Players: cards out of play")
                .help("When a unique card is out of play, its owner cannot deploy it again. With \"for everyone\" (true out of play) nobody can; copies already on the table stay.")
                .scopes(Scope.CASUAL, Scope.BOT)
                .availableWhen(f -> Multiplayer.enabled())
                .defaultValue(f -> "owner")
                .choice("owner", "Out for their owner only", "Players: out of play for the owner only")
                .choice("everyone", "Out for everyone", "Players: true out of play")
                .build());
        register(GameOption.builder(UNIQUE_CARDS, Kind.MODE, Type.CHOICE, "Players: unique cards")
                .help("How many of the same unique card may be on the table, for example Darth Vader.")
                .scopes(Scope.CASUAL, Scope.BOT)
                .availableWhen(f -> Multiplayer.enabled())
                .defaultValue(f -> "perPlayer")
                .choice("perPlayer", "One for each player", "Players: each player their own unique cards")
                .choice("perTeam", "One for each team", "Players: a unique card once in a team")
                .choice("oneForAll", "One for the whole table", "Players: a unique card once at the table")
                .choice("unlimited", "No limit", "Players: unique cards without limit")
                .build());
        register(GameOption.builder(SIDE_CARDS, Kind.MODE, Type.CHOICE, "Players: cards on one opponent's side")
                .help("Whether a card on one opponent's side of the table, such as Goo Nee Tay or Bad Feeling Have I, works against that player only or against each opponent.")
                .scopes(Scope.CASUAL, Scope.BOT)
                .availableWhen(f -> Multiplayer.enabled())
                .defaultValue(f -> "onePlayer")
                .choice("onePlayer", "Against that opponent only", "Players: cards on one opponent's side against that player only")
                .choice("eachOpponent", "Against each opponent", "Players: cards on one opponent's side against each opponent")
                .build());
        register(GameOption.builder(EVERY_TURN_LOSSES, Kind.MODE, Type.CHOICE, "Players: Visage Of The Emperor, Mournful Roar")
                .help("At the end of whose turns these two cards cost Force. Usually as often as in a game for two; or at the end of every player's turn, as printed.")
                .scopes(Scope.CASUAL, Scope.BOT)
                .availableWhen(f -> Multiplayer.enabled())
                .defaultValue(f -> "usual")
                .choice("usual", "As often as in a game for two", "Players: Visage and Mournful Roar as in a game for two")
                .choice("everyTurn", "At the end of every player's turn", "Players: Visage and Mournful Roar every turn")
                .build());
        register(GameOption.builder(OPPONENTS_TURN_FORCE, Kind.MODE, Type.CHOICE, "Players: Force in opponents' turns")
                .help("How often Another Pathetic Lifeform, Wipe Them Out, All Of Them and similar cards activate Force during opponent's turn.")
                .scopes(Scope.CASUAL, Scope.BOT)
                .availableWhen(f -> Multiplayer.enabled())
                .defaultValue(f -> "oncePerRound")
                .choice("oncePerRound", "Once between two turns of yours", "Players: Force in an opponent's turn once a round")
                .choice("eachTurn", "Once in each opponent's turn", "Players: Force in each opponent's turn")
                .build());
        register(GameOption.builder(INSERT_CARDS, Kind.MODE, Type.CHOICE, "Players: insert cards")
                .help("How many 'insert' cards of the same name opponents may put in one Reserve Deck.")
                .scopes(Scope.CASUAL, Scope.BOT)
                .availableWhen(f -> Multiplayer.enabled())
                .defaultValue(f -> "one")
                .choice("one", "One of a name in a deck", "Players: one insert card of a name in a deck")
                .choice("eachPlayer", "One of a name from each player", "Players: insert cards from each player")
                .build());
        register(GameOption.builder(PODRACES, Kind.MODE, Type.CHOICE, "Players: Podraces")
                .help("How often Boonta Eve Podrace may start a Podrace. There is always only one at a time.")
                .scopes(Scope.CASUAL, Scope.BOT)
                .availableWhen(f -> Multiplayer.enabled())
                .defaultValue(f -> "perGame")
                .choice("perGame", "One in the whole game", "Players: one Podrace a game")
                .choice("perPlayer", "One for each player with the card", "Players: one Podrace per player")
                .choice("unlimited", "No limit", "Players: unlimited Podracing")
                .build());
        register(GameOption.builder(PODRACE_LOSERS, Kind.MODE, Type.CHOICE, "Players: Podrace losers")
                .help("Who loses when somebody wins a Podrace.")
                .scopes(Scope.CASUAL, Scope.BOT)
                .availableWhen(f -> Multiplayer.enabled())
                .defaultValue(f -> "one")
                .choice("one", "The player with the lowest total", "Players: one Podrace loser")
                .choice("everybody", "Everybody not on the winner's team", "Players: multiple Podrace losers")
                .build());
        // #1908
        register(GameOption.builder(PRESENCE_ALLIES, Kind.MODE, Type.BOOLEAN, "Players: Jedi Presence counts allies")
                .help("Jedi Presence and Dark Jedi Presence also double the power of Rebels or Imperials that allies have in the same battle.")
                .scopes(Scope.CASUAL, Scope.BOT)
                .availableWhen(f -> Multiplayer.enabled())
                .defaultValue(f -> "false")
                .shortLabel(v -> "true".equals(v) ? "Players: Jedi Presence counts allies" : "Players: Jedi Presence counts your own cards only")
                .build());
        register(GameOption.builder(PARTNERS_JOIN_ATTACK, Kind.MODE, Type.BOOLEAN, "Players: teammates may join an attack")
                .help("With teams: when you start a battle, teammates with cards there are asked whether to join you.")
                .scopes(Scope.CASUAL, Scope.BOT)
                .availableWhen(f -> Multiplayer.enabled())
                .defaultValue(f -> "false")
                .shortLabel(v -> "true".equals(v) ? "Players: teammates may join an attack" : "Players: teammates stay out of an attack")
                .build());
        register(GameOption.builder(DECK_SIZE, Kind.DECK_RULES, Type.INTEGER, "Deck: size")
                .help("Every deck in this game must have exactly this many cards. Empty uses the format's own size.")
                .defaultValue(f -> f.getMinimumDeckSize() == f.getMaximumDeckSize() ? String.valueOf(f.getRequiredDeckSize()) : null)
                .defaultLabel(f -> f.getMinimumDeckSize() == f.getMaximumDeckSize()
                        ? String.valueOf(f.getRequiredDeckSize())
                        : f.getMinimumDeckSize() + "–" + f.getMaximumDeckSize())
                .range(DeckSize::minFor, DeckSize::maxFor)
                .shortLabel(v -> "Deck: " + v + " cards")
                .build());
        // #176 (Bill 2026-11-05): offered everywhere, on by default in Anything Goes
        register(GameOption.builder(SAME_SIDE, Kind.DECK_RULES, Type.BOOLEAN, "Deck: same side allowed")
                .help("Both decks may be the same side of the Force. A coin toss decides who takes the Light Side seat; each location's Force icons face the player who deployed it, whatever their color.")
                .defaultValue(f -> String.valueOf(f.allowsMultipleObjectives()))
                .shortLabel(v -> "true".equals(v) ? "Deck: same side allowed" : "Deck: opposite sides")
                .build());
        // #224: Clayton Moore's (cmoore89) 420 deck restriction, with any base format; off by default
        register(GameOption.builder(FOUR_TWENTY, Kind.DECK_RULES, Type.BOOLEAN, "Deck: 420")
                .help("420 (by Clayton Moore): every card must have printed destiny 0, 2 or 4, and Objectives are not allowed. "
                        + "Locations count as destiny 0. In-game modifiers and conditional destiny bonuses do not count. "
                        + "The format's own rules still apply.")
                .defaultValue(f -> "false")
                .shortLabel(v -> "true".equals(v) ? "Deck: 420" : "Deck: any destiny")
                .build());
        // #144: a deck rule, as Open (no shields): the table refuses decks holding Defensive Shields
        register(GameOption.builder(NO_SHIELDS, Kind.DECK_RULES, Type.BOOLEAN, "Shields: none")
                .help("Decks may not hold Defensive Shields, as in Open (no shields). Starting Effects are still allowed.")
                .availableWhen(f -> !f.getBannedIcons().contains("DEFENSIVE_SHIELD"))
                .defaultValue(f -> "false")
                .shortLabel(v -> "true".equals(v) ? "Shields: none" : "Shields: allowed")
                .build());
        // #145: lifts the Starting Effects' times-per-game shield plays and their 10 / 15 caps (deck and stacking)
        register(GameOption.builder(SHIELDS_NO_PLAY_LIMIT, Kind.PLAY_RULES, Type.BOOLEAN, "Shields: no play limit")
                .help("Starting Effects may play any number of Defensive Shields, and hold any number. Their timing rules still apply.")
                .availableWhen(f -> !f.getBannedIcons().contains("DEFENSIVE_SHIELD"))
                .defaultValue(f -> "false")
                .shortLabel(v -> "true".equals(v) ? "Shields: no play limit" : "Shields: play limit")
                .build());
        register(GameOption.builder(STARTING_CREDITS, Kind.PLAY_RULES, Type.INTEGER, "Starting: credits")
                .help("Per player; 0 uses random opening hands.")
                .availableWhen(SwccgFormat::supportsStartingCredits)
                .defaultValue(f -> String.valueOf(f.getDefaultStartingCredits()))
                .range(f -> 0, f -> StartingCredits.MAX_BUDGET)
                .shortLabel(v -> "Starting: " + v + " credits")
                .build());
        // #142: on by default where a deck may hold several Objectives (Anything Goes), off elsewhere
        register(GameOption.builder(OBJECTIVE_OPTIONAL, Kind.PLAY_RULES, Type.BOOLEAN, "Starting: Objective optional")
                .help("At game start, choose your Objective or one of your starting locations; Objectives not played stay in the deck (destiny 0).")
                .defaultValue(f -> String.valueOf(f.allowsMultipleObjectives()))
                .shortLabel(v -> "true".equals(v) ? "Starting: Objective optional" : "Starting: Objective required")
                .build());
        // #142 R2a: needs "Starting: Objective optional" on (Bill 2026-11-04)
        register(GameOption.builder(STARTING_CARDS, Kind.PLAY_RULES, Type.INTEGER, "Starting: locations/Objectives")
                .help("How many starting locations and Objectives each player may choose at game start (with Starting: Objective optional on).")
                .defaultValue(f -> "1")
                .range(f -> 1, f -> STARTING_CARDS_MAX)
                .shortLabel(v -> "Starting: " + v + " locations/Objectives")
                .build());
        // #142 R2b/R2c
        register(GameOption.builder(STARTING_INTERRUPTS, Kind.PLAY_RULES, Type.INTEGER, "Starting: Interrupts")
                .help("How many Starting Interrupts each player may play at game start. A unique one is played once.")
                .defaultValue(f -> "1")
                .range(f -> 1, f -> 5)
                .shortLabel(v -> "Starting: " + v + " Interrupts")
                .build());
        register(GameOption.builder(STARTING_EFFECTS, Kind.DECK_RULES, Type.INTEGER, "Starting: Effects")
                .help("How many Starting Effects a deck may hold; each is deployed at game start.")
                .defaultValue(f -> "1")
                .range(f -> 1, f -> 5)
                .shortLabel(v -> "Starting: " + v + " Effects")
                .build());
        // #143
        register(GameOption.builder(DECIPHER_LOCATION_RULES, Kind.PLAY_RULES, Type.BOOLEAN, "Starting: Decipher location rules")
                .help("Both players choosing the same unique starting location set it aside and choose again, with no conversion offered, as in Decipher's rules.")
                .defaultValue(f -> "false")
                .shortLabel(v -> "true".equals(v) ? "Starting: Decipher location rules" : "Starting: PC location rules")
                .build());
        // #142 R3 (Bill 2026-11-05, design A1): on by default where a deck may hold several Objectives (Anything Goes)
        register(GameOption.builder(OBJECTIVES_FROM_HAND, Kind.PLAY_RULES, Type.BOOLEAN, "Objectives: deploy from hand")
                .help("During your deploy phase, deploy an Objective from hand for free when the cards its setup deploys are in your hand or already on the table; the setup takes them from hand.")
                .defaultValue(f -> String.valueOf(f.allowsMultipleObjectives()))
                .shortLabel(v -> "true".equals(v) ? "Objectives: from hand" : "Objectives: at start only")
                .build());
        register(GameOption.builder(OPERATIVE_RULE, Kind.PLAY_RULES, Type.BOOLEAN, "Rules: operative rule")
                .help("Matching operatives are restricted in deployment, movement, control and battle destiny. Off removes those special restrictions; printed card text still applies.")
                .defaultValue(f -> "true")
                .defaultLabel(f -> "On")
                .shortLabel(v -> "true".equals(v) ? "Rules: operative rule" : "Rules: no operative rule")
                .build());
        register(GameOption.builder(PROJECTIVE_TELEPATHY, Kind.PLAY_RULES, Type.CHOICE, "Rules: Projective Telepathy")
                .help("Choose the Cloud City card's printed or current errata text for both players, including imported text states. Format default keeps the format's normal choice.")
                .defaultValue(f -> "format")
                .choice("format", "Format default", "Rules: format-default Telepathy")
                .choice("printed", "Printed text", "Rules: printed Telepathy")
                .choice("current", "Current errata", "Rules: current Telepathy")
                .build());
        register(GameOption.builder(ORIGINAL_PERSONA_RULE, Kind.PLAY_RULES, Type.BOOLEAN, "Rules: original persona rule")
                .help("Decipher's rule: only one card of the same person, starship or weapon may be on the table, whoever owns it. For example, one Lando. Otherwise each player may have their own.")
                .defaultValue(f -> "false")
                .shortLabel(v -> "true".equals(v) ? "Rules: original persona rule" : "Rules: a persona for each player")
                .build());
        register(GameOption.builder(REVERT_LIMIT, Kind.TABLE, Type.INTEGER, "Reverts: limit")
                .help("How many times each player may take the game back, with the other player's consent. A refused request does not count. 0 turns reverts off; empty is no limit.")
                .defaultValue(f -> null)
                .defaultLabel(f -> "No limit")
                .range(f -> 0, f -> REVERT_LIMIT_MAX)
                .shortLabel(v -> "0".equals(v) ? "Reverts: none" : "Reverts: at most " + v + " a player")
                .build());
        GameOption.Builder timer = GameOption.builder(TIMER, Kind.TABLE, Type.CHOICE, "Timer: game")
                .help("Each player's time bank and the time per decision.")
                .scopes(Scope.CASUAL)
                .defaultValue(f -> HallGameTimer.DEFAULT.getCode());
        for (HallGameTimer t : HallGameTimer.values())
            timer.choice(t.getCode(), t.getLabel(), "Timer: " + t.getShortLabel());
        register(timer.build());
    }

    private static final List<String> ONLY_FOR_TEAMS = List.of(TEAM_NO_DUPLICATES, TEAM_FORCE_DRAINS, PARTNERS_JOIN_ATTACK);
    private static final List<String> ONLY_FOR_BIG_TABLES = List.of(BATTLE_PAYMENTS, TRUE_OUT_OF_PLAY, UNIQUE_CARDS, SIDE_CARDS,
            EVERY_TURN_LOSSES, OPPONENTS_TURN_FORCE, INSERT_CARDS, PODRACES, PODRACE_LOSERS, PRESENCE_ALLIES);

    private GameOptions() {
    }

    /** Why an option other than the default makes no sense with these seats, or null if it does. */
    static String whyNotWith(SeatPlan.Mode seats, String id) {
        if (ONLY_FOR_TEAMS.contains(id) && !seats.isTeams())
            return "is only for games with teams";
        if (ONLY_FOR_BIG_TABLES.contains(id) && seats.getSeats() <= 2)
            return "is only for more than two players";
        if (ORIGINAL_PERSONA_RULE.equals(id) && seats.getSeats() > 2)
            return "is only for two players; use \"Players: unique cards\"";
        return null;
    }

    /** The same for one of its choices. */
    static String whyNotWith(SeatPlan.Mode seats, String id, String value) {
        if (UNIQUE_CARDS.equals(id) && "perTeam".equals(value) && !seats.isTeams())
            return "with one for each team is only for games with teams";
        return whyNotWith(seats, id);
    }

    /** The options for more than two players that count with these seats, with their values: "podraces:perGame,...". */
    public static String getTableRules(GameSetup setup, SwccgFormat format) {
        List<String> rules = new ArrayList<>();
        for (GameOption option : all())
            if ((ONLY_FOR_TEAMS.contains(option.getId()) || ONLY_FOR_BIG_TABLES.contains(option.getId()))
                    && setup.getSeatMode().getSeats() > 2 && whyNotWith(setup.getSeatMode(), option.getId()) == null)
                rules.add(option.getId() + ":" + setup.get(option.getId(), format));
        return String.join(",", rules);
    }

    /** Adds an option to the registry. Package and tests only; production options are registered above. */
    public static synchronized void register(GameOption option) {
        OPTIONS.put(option.getId(), option);
    }

    /** Removes an option (tests only). */
    public static synchronized void unregister(String id) {
        OPTIONS.remove(id);
    }

    public static synchronized GameOption get(String id) {
        return OPTIONS.get(id);
    }

    /** Every option, in display order: the order registered, grouped by area (#175). */
    public static synchronized List<GameOption> all() {
        return Collections.unmodifiableList(new ArrayList<>(OPTIONS.values()));
    }
}
