package com.gempukku.swccgo.logic.odds;

/**
 * The cards that do something in Never Tell Me The Odds, besides the characters. Each does what it prints; the text here
 * is the part of it that matters in this game.
 *
 * <p>Not in the decks at present, and kept for a later version: Concussion Grenade, Sorry About The Mess and Sniper (a
 * rifle fires without them now), Nabrun Leids and Elis Helrot, and Battle Plan and Battle Order. With those two on table
 * from the start a Force drain cost 3 Force, and a player down to 2 Life Force could never drain again: games locked.</p>
 */
public enum OddsCard {
    NEVER_TELL_ME_THE_ODDS("4_27", Kind.INSERT, 0, 0, 0, "Insert it in the other player's Reserve Deck. When it reaches the top, up to the three lowest destiny numbers of each player's characters are totaled, and the lower total loses the difference."),
    THREE_THOUSAND_SEVEN_HUNDRED_TWENTY_TO_ONE("4_114", Kind.INSERT, 0, 0, 0, "Insert it in the other player's Reserve Deck. When it reaches the top, up to the three lowest destiny numbers of each player's characters are totaled, and the lower total loses the difference."),

    BATTLE_PLAN("8_35", Kind.PLAN, 0, 0, 0, "While on table, each Force drain, by either player, first costs 3 Force."),
    BATTLE_ORDER("8_118", Kind.PLAN, 0, 0, 0, "While on table, each Force drain, by either player, first costs 3 Force."),

    TIMER_MINE_LIGHT("1_162", Kind.MINE, 0, 0, 0, "Deploy on their side of a site where you have a mining droid. It explodes at the beginning of your next turn: draw destiny, and that many of their characters there are lost (their choice)."),
    TIMER_MINE_DARK("1_322", Kind.MINE, 0, 0, 0, "Deploy on their side of a site where you have a mining droid. It explodes at the beginning of your next turn: draw destiny, and that many of their characters there are lost (their choice)."),

    A280_SHARPSHOOTER_RIFLE("8_84", Kind.RIFLE, 2, 0, 0, "Deploy on your scout. Once in your control phase it fires for free, at the same or an adjacent site: draw destiny, add 2 if the scout is alone and the target is at an adjacent site. Over the target's ability is a hit, and the target is lost. A droid is always hit."),
    ASSAULT_RIFLE("1_311", Kind.RIFLE, 3, 2, 1, "Deploy on your warrior. Once in your control phase it fires for 2 Force, at the same or an adjacent site: draw destiny and add 1. Over the target's ability is a hit, and the target is lost. A droid is always hit."),
    CONCUSSION_GRENADE("3_73", Kind.GRENADE, 2, 0, 0, "Deploy on your warrior. Throw it at the same or an adjacent site and draw destiny: every character there with that destiny number is lost. On a 0 only your warrior is lost."),

    SORRY_ABOUT_THE_MESS("2_57", Kind.FIRE, 0, 0, 0, "In your control phase, fire one of your weapons. Han adds 1. A character hit is lost at once."),
    SNIPER("2_139", Kind.FIRE, 0, 0, 0, "In your control phase, fire one of your weapons. A character hit is lost at once."),

    LOST_IN_THE_WILDERNESS("8_57", Kind.CANCEL, 0, 0, 0, "Cancel a Force drain against you. Draw destiny: if it is higher than the number of their characters at that site, choose one of them to be missing."),
    ALWAYS_THINKING_WITH_YOUR_STOMACH("8_135", Kind.CANCEL, 0, 0, 0, "Cancel a Force drain against you. Draw destiny: if it is higher than the number of their characters at that site, choose one of them to be missing."),

    NABRUN_LEIDS("1_97", Kind.TRANSPORT, 0, 0, 0, "Relocate your characters at one site to any other site. Draw destiny and use that much Force, or this card is lost and nobody moves."),
    ELIS_HELROT("1_243", Kind.TRANSPORT, 0, 0, 0, "Relocate your characters at one site to any other site. Draw destiny and use that much Force, or this card is lost and nobody moves."),

    PROGRAM_TRAP("2_124", Kind.TRAP, 2, 0, 0, "Deploy on a droid: 2 Force on theirs, 1 on yours. When either player draws a destiny equal to the number of characters at that site, everybody there is lost. Not on C-3PO.");

    /** What kind of card it is here. */
    public enum Kind {
        INSERT, PLAN, MINE, RIFLE, GRENADE, FIRE, CANCEL, TRANSPORT, TRAP
    }

    /** Characters whose printed text matters here. */
    public static final String HAN_SOLO = "1_11";
    public static final String C_3PO = "1_5";
    public static final String CORPORAL_JANSE = "8_6";
    public static final String LIEUTENANT_GREEVE = "8_18";
    /** Deploys -3 to Endor. */
    public static final String LUKE_SKYWALKER_JEDI_KNIGHT = "9_24";
    /** Never deploys or moves to a site the opponent occupies. */
    public static final String EMPEROR_PALPATINE = "9_109";
    /** Two cards of one persona, R2-D2: one of them on table at a time. */
    public static final String ARTOO = "6_3";
    public static final String R2_D2 = "2_14";
    /** The mining droids: LIN-V8K and LIN-V8M. For 1 Force, in its owner's turn, one defuses a mine at its site. */
    public static final String LIN_V8K = "1_18";
    public static final String LIN_V8M = "1_186";
    public static final int DEFUSE_PRICE = 1;

    private final String _blueprintId;
    private final Kind _kind;
    private final int _deploy;
    private final int _fire;
    private final int _bonus;
    private final String _text;

    OddsCard(String blueprintId, Kind kind, int deploy, int fire, int bonus, String text) {
        _blueprintId = blueprintId;
        _kind = kind;
        _deploy = deploy;
        _fire = fire;
        _bonus = bonus;
        _text = text;
    }

    public String getBlueprintId() {
        return _blueprintId;
    }

    public Kind getKind() {
        return _kind;
    }

    /** The Force it takes to deploy the card (Program Trap: on a droid of the other player). */
    public int getDeploy() {
        return _deploy;
    }

    /** The Force it takes to fire a weapon. */
    public int getFire() {
        return _fire;
    }

    /** What a weapon adds to its destiny. */
    public int getBonus() {
        return _bonus;
    }

    /** What it does here, in words for players. */
    public String getText() {
        return _text;
    }

    public boolean isWeapon() {
        return _kind == Kind.RIFLE || _kind == Kind.GRENADE;
    }

    /** What the card with this blueprint id does, or null for a character or a site. */
    public static OddsCard forBlueprint(String blueprintId) {
        for (OddsCard card : values())
            if (card._blueprintId.equals(blueprintId))
                return card;
        return null;
    }
}
