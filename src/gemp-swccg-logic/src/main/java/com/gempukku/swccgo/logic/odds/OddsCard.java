package com.gempukku.swccgo.logic.odds;

/**
 * The cards that do something in Never Tell Me The Odds, besides the characters. Each does what it prints; the text here
 * is the part of it that matters in this game.
 */
public enum OddsCard {
    NEVER_TELL_ME_THE_ODDS("4_27", Kind.INSERT, 0, 0, 0, "Insert it in the other player's Reserve Deck. When it reaches the top, up to the three lowest destiny numbers of each player's characters are totaled, and the lower total loses the difference."),
    THREE_THOUSAND_SEVEN_HUNDRED_TWENTY_TO_ONE("4_114", Kind.INSERT, 0, 0, 0, "Insert it in the other player's Reserve Deck. When it reaches the top, up to the three lowest destiny numbers of each player's characters are totaled, and the lower total loses the difference."),

    BATTLE_PLAN("8_35", Kind.PLAN, 0, 0, 0, "Deploy on table. From then on each Force drain, by either player, first costs 3 Force."),
    BATTLE_ORDER("8_118", Kind.PLAN, 0, 0, 0, "Deploy on table. From then on each Force drain, by either player, first costs 3 Force."),

    A280_SHARPSHOOTER_RIFLE("8_84", Kind.RIFLE, 2, 0, 0, "Deploy on your scout. Free to fire, at the same or an adjacent site. Add 2 if the scout is alone and the target is at an adjacent site. Hit if the total is over the target's ability."),
    ASSAULT_RIFLE("1_311", Kind.RIFLE, 3, 2, 1, "Deploy on your warrior. 2 Force to fire, at the same or an adjacent site. Add 1. Hit if the total is over the target's ability."),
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
        INSERT, PLAN, RIFLE, GRENADE, FIRE, CANCEL, TRANSPORT, TRAP
    }

    /** Characters whose printed text matters here. */
    public static final String HAN_SOLO = "1_11";
    public static final String C_3PO = "1_5";
    public static final String CORPORAL_JANSE = "8_6";
    public static final String LIEUTENANT_GREEVE = "8_18";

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
