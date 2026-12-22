package com.gempukku.swccgo.achievements;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Iconic rows from each format heading. A later pool counts every earlier row.
 * A null player earns nothing. Yee-haaa! and Fully Armed stay in {@link DeathStarAwards}.
 */
public final class IconicAwards {
    public static final String GREAT_SHOT = "great-shot-kid";
    public static final String BASE_ONE_IS_GONE = "base-one-is-gone";
    public static final String NO_ESCAPE_THIS_TIME = "no-escape-this-time";
    public static final String IMPERIAL_TROOPS = "imperial-troops-have-entered-the-base";
    public static final String MORE_POWERFUL = "more-powerful-than-you-can-imagine";
    public static final String FULL_OF_SURPRISES = "full-of-surprises";
    public static final String NOOOOOOOOOOOO = "noooooooooooo";
    public static final String I_KNOW = "i-know";
    public static final String SIZE_MATTERS_NOT = "size-matters-not";
    public static final String THIS_DEAL = "this-deal-is-getting-worse-all-the-time";
    public static final String HERE_GOES_NOTHING = "here-goes-nothing";
    public static final String OUR_MOMENT = "our-moment-of-triumph";
    public static final String YOU_MAY_FIRE = "you-may-fire-when-ready";
    public static final String THE_REBELS_ARE_THERE = "the-rebels-are-there";
    public static final String SHIELD_WILL_BE_DOWN = "the-shield-will-be-down-in-moments";
    public static final String NOW_I_AM_THE_MASTER = "now-i-am-the-master";
    public static final String OBI_WAN_HAS_TAUGHT_YOU_WELL = "obi-wan-has-taught-you-well";
    public static final String IT_IS_YOUR_DESTINY = "it-is-your-destiny";
    public static final String HES_NO_GOOD_TO_ME_DEAD = "hes-no-good-to-me-dead";
    public static final String MUST_NOT_BECOME_A_JEDI = "must-not-become-a-jedi";
    public static final String PRAY_I_DONT = "pray-i-dont-alter-it-any-further";
    public static final String BRING_MY_SHUTTLE = "bring-my-shuttle";

    public static final String MORE_DANGEROUS = "more-dangerous-than-you-realize";
    public static final String SYSTEMS_WILL_SLIP = "systems-will-slip-through-your-fingers";
    public static final String LIBERATION = "liberation";
    public static final String SAVE_YOU_IT_CAN = "save-you-it-can";
    public static final String SOMETIMES_I_AMAZE = "sometimes-i-amaze-even-myself";
    public static final String GARRISON_DESTROYED = "garrison-destroyed";
    public static final String INDEPENDENT_OPERATION = "independent-operation";
    public static final String OR_BE_DESTROYED = "or-be-destroyed";
    public static final String THERE_WILL_BE_NO_BARGAIN = "there-will-be-no-bargain";
    public static final String OONA_AH = "oona-ah";
    public static final String THOUSAND_YEAR_LUNCH = "thousand-year-lunch";
    public static final String STRANGLE = "strangle";
    public static final String FIRST_CHANCE = "first-chance-to-escape";
    public static final String MOVE_MOVE_MOVE = "move-move-move";

    public static final String CARBON_CHAMBER = "carbon-chamber-testing";
    public static final String HUNT_DOWN = "hunt-down-and-destroy-the-jedi";
    public static final String IMPERIAL_OCCUPATION = "imperial-occupation";
    public static final String ISB_OPERATIONS = "isb-operations";
    public static final String RALLTIIR_OPERATIONS = "ralltiir-operations";
    public static final String ENDOR_OPERATIONS = "endor-operations";
    public static final String THIS_DEAL_DS = "this-deal-is-getting-worse-all-the-time-ds";
    public static final String COURT = "court-of-the-vile-gangster";
    public static final String BOSCKA = "boscka";
    public static final String MALAKILI_WEEPS = "malakili-weeps";
    public static final String ALL_POWERFUL_SARLACC = "all-powerful-sarlacc";
    public static final String AACCCCK = "aacccck";
    public static final String OFF_THE_CHAIN = "off-the-chain";
    public static final String SHIELD_IS_DOWN = "the-shield-is-down";

    public static final String I_AM_A_JEDI = "i-am-a-jedi";
    public static final String YOUNG_FOOL = "young-fool";
    public static final String YOU_WERE_RIGHT = "you-were-right";
    public static final String I_CAN_SAVE_HIM = "i-can-save-him";
    public static final String ONE_IN_A_MILLION = "one-in-a-million";
    public static final String TELL_YOUR_SISTER = "tell-your-sister";
    public static final String TAKE_YOUR_FATHERS_PLACE = "take-your-fathers-place";
    public static final String ULTIMATE_POWER = "the-ultimate-power-in-the-universe";

    public static final String NO_LOVE = "no-love-for-the-empire";
    public static final String FEARLESS = "fearless-and-inventive";

    public static final String THIS_PLACE = "this-place-can-be-a-little-rough";
    public static final String VENGEANCE = "vengeance-of-the-dark-prince";

    public static final String NOW_THIS_IS_PODRACING = "now-this-is-podracing";
    public static final String THEY_ALL_BROKE_ED = "they-all-broke-ed";
    public static final String SANITY = "sanity-and-compassion";
    public static final String WELL_NEED_A_NEW_ONE = "well-need-a-new-one";
    public static final String DUEL_OF_THE_FATES = "duel-of-the-fates";
    public static final String THEY_WILL_BE_LOST = "they-will-be-lost-and-confused";
    public static final String I_WILL_MAKE_IT_LEGAL = "i-will-make-it-legal";
    public static final String YOURE_A_SLAVE = "youre-a-slave";
    public static final String AT_LAST = "at-last-we-will-have-revenge";
    public static final String IN_COMPLETE_CONTROL = "in-complete-control";

    private static final String DEATH_STAR = "Death Star";
    private static final String YAVIN_4 = "Yavin 4";
    private static final String HOTH = "Hoth";
    private static final String GENERATORS = "Main Power Generators";
    private static final String BUNKER = "Bunker";
    private static final String BLOCKADE_FLAGSHIP = "Blockade Flagship";
    private static final String BRAVO_FIGHTER = "Bravo Fighter";
    private static final String COMMENCE_PRIMARY_IGNITION = "Commence Primary Ignition";
    private static final String DEACTIVATE_THE_SHIELD_GENERATOR = "Deactivate The Shield Generator";
    static final String STRANGLE_CARD = "Strangle";
    private static final String RANCOR = "Rancor";
    private static final String SARLACC = "Sarlacc";
    private static final String OBI_WAN = "Obi-Wan";
    private static final String VADER = "Vader";
    private static final String LUKE = "Luke";

    private static final Map<String, Flip> FLIPS = flipRows();

    private IconicAwards() {
    }

    /** The owner of a flipped objective. {@code frontTitle} is the side that flips. An unknown title earns nothing. */
    public static List<EarnedAchievement> objectiveFlipped(String format, String owner, String frontTitle) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (owner == null || frontTitle == null)
            return awards;
        Flip flip = FLIPS.get(frontTitle);
        if (flip == null)
            return awards;
        earn(awards, format, flip.from, owner, flip.id);
        return awards;
    }

    /**
     * Death Star, Yavin 4, the Hoth system ({@code Hoth}, not a Hoth site), Main Power Generators,
     * the Bunker, or Blockade Flagship. Death Star II is not the Death Star.
     * Commence Primary Ignition is the source for the two Dark blow-away rows.
     * Blowing away the Hoth system does not award the generators rows.
     * Deactivate The Shield Generator awards Move! Move! Move! to the performer and
     * The Shield Is Down to the bunker owner when that owner is someone else.
     */
    /** Fear Will Keep the Local Systems in Line: any planet system blown away, by any card. */
    public static final String FEAR_WILL_KEEP = "fear-will-keep-the-local-systems-in-line";
    /** We Have No Weapons: the performer's opponent, when a planet system is blown away. */
    public static final String NO_WEAPONS = "we-have-no-weapons";

    /** The player whose action blew away a planet system. Death Star systems are not planets. */
    public static List<EarnedAchievement> planetBlownAway(String format, String performer) {
        return planetBlownAway(format, performer, null);
    }

    /** {@code opponent} is the performer's opponent: they earn We Have No Weapons. */
    public static List<EarnedAchievement> planetBlownAway(String format, String performer, String opponent) {
        List<EarnedAchievement> awards = new ArrayList<>();
        earn(awards, format, FormatLadder.CLOUD_CITY, performer, FEAR_WILL_KEEP);
        if (opponent != null && !opponent.equals(performer))
            earn(awards, format, FormatLadder.CLOUD_CITY, opponent, NO_WEAPONS);
        return awards;
    }

    public static List<EarnedAchievement> blownAwayIconic(String format, String performer, String cardOwner, String cardTitle, String sourceTitle) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (cardTitle == null)
            return awards;
        if (DEATH_STAR.equals(cardTitle)) {
            earn(awards, format, FormatLadder.CLOUD_CITY, performer, GREAT_SHOT);
            earn(awards, format, FormatLadder.CLOUD_CITY, cardOwner, OUR_MOMENT);
        } else if (YAVIN_4.equals(cardTitle)) {
            earn(awards, format, FormatLadder.CLOUD_CITY, cardOwner, BASE_ONE_IS_GONE);
            if (COMMENCE_PRIMARY_IGNITION.equals(sourceTitle))
                earn(awards, format, FormatLadder.CLOUD_CITY, performer, YOU_MAY_FIRE);
        } else if (HOTH.equals(cardTitle)) {
            earn(awards, format, FormatLadder.CLOUD_CITY, cardOwner, NO_ESCAPE_THIS_TIME);
            if (COMMENCE_PRIMARY_IGNITION.equals(sourceTitle))
                earn(awards, format, FormatLadder.CLOUD_CITY, performer, THE_REBELS_ARE_THERE);
        } else if (cardTitle.contains(GENERATORS)) {
            earn(awards, format, FormatLadder.CLOUD_CITY, cardOwner, IMPERIAL_TROOPS);
            earn(awards, format, FormatLadder.CLOUD_CITY, performer, SHIELD_WILL_BE_DOWN);
        } else if (cardTitle.contains(BUNKER)) {
            if (DEACTIVATE_THE_SHIELD_GENERATOR.equals(sourceTitle)) {
                earn(awards, format, FormatLadder.ENHANCED_JABBAS_PALACE, performer, MOVE_MOVE_MOVE);
                if (cardOwner != null && !cardOwner.equals(performer))
                    earn(awards, format, FormatLadder.ENHANCED_JABBAS_PALACE, cardOwner, SHIELD_IS_DOWN);
            }
        } else if (BLOCKADE_FLAGSHIP.equals(cardTitle)) {
            if (BRAVO_FIGHTER.equals(sourceTitle))
                earn(awards, format, FormatLadder.REFLECTIONS_GOLD, performer, NOW_THIS_IS_PODRACING);
            if (cardOwner != null && !cardOwner.equals(performer))
                earn(awards, format, FormatLadder.REFLECTIONS_GOLD, cardOwner, THEY_ALL_BROKE_ED);
        }
        return awards;
    }

    /**
     * Any duel, an Epic Duel included (Bill, 21 Dec 2026). Persona strings contain Obi-Wan or Vader.
     * The winner of a duel against Vader earns Full of Surprises and Vader's owner Obi-Wan Has Taught You Well;
     * the winner of a duel against Obi-Wan earns Now I Am the Master.
     */
    public static List<EarnedAchievement> duel(String winner, String loser, String loserPersona) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (persona(loserPersona, VADER)) {
            add(awards, winner, FULL_OF_SURPRISES);
            add(awards, loser, OBI_WAN_HAS_TAUGHT_YOU_WELL);
        }
        if (persona(loserPersona, OBI_WAN))
            add(awards, winner, NOW_I_AM_THE_MASTER);
        return awards;
    }

    /**
     * Epic Duel only rows. Persona strings contain Obi-Wan. Luke crossing (NOOOOOOOOOOOO! and It Is Your Destiny) is
     * {@link #lukeCrossedToDark}, any way Luke crosses; {@code lukeCrossedToDark} is no longer used here.
     */
    public static List<EarnedAchievement> epicDuel(String format, String winner, String loser, String winnerPersona, String loserPersona, boolean lukeCrossedToDark) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (!allows(format, FormatLadder.CLOUD_CITY))
            return awards;
        if (persona(loserPersona, OBI_WAN))
            add(awards, loser, MORE_POWERFUL);
        return awards;
    }

    /**
     * Luke is crossed to the Dark Side, by any card: an Epic Duel, or Take Your Father's Place's Luke/Vader duel.
     * {@code lukeOwner} is the player Luke belonged to before crossing (NOOOOOOOOOOOO!); {@code darkPlayer} earns It Is
     * Your Destiny.
     */
    public static List<EarnedAchievement> lukeCrossedToDark(String lukeOwner, String darkPlayer) {
        List<EarnedAchievement> awards = new ArrayList<>();
        add(awards, lukeOwner, NOOOOOOOOOOOO);
        if (darkPlayer != null && !darkPlayer.equals(lukeOwner))
            add(awards, darkPlayer, IT_IS_YOUR_DESTINY);
        return awards;
    }

    /** One character is frozen in carbonite. */
    public static List<EarnedAchievement> frozen(String format, String freezer, String frozenOwner) {
        List<EarnedAchievement> awards = new ArrayList<>();
        earn(awards, format, FormatLadder.CLOUD_CITY, freezer, HES_NO_GOOD_TO_ME_DEAD);
        earn(awards, format, FormatLadder.CLOUD_CITY, frozenOwner, I_KNOW);
        return awards;
    }

    /** You Must Confront Vader is completed. The completer is the Light player who finished it. */
    public static List<EarnedAchievement> confrontVader(String format, String completer, String opponent) {
        List<EarnedAchievement> awards = new ArrayList<>();
        earn(awards, format, FormatLadder.DEATH_STAR_II, completer, I_AM_A_JEDI);
        earn(awards, format, FormatLadder.DEATH_STAR_II, opponent, YOUNG_FOOL);
        return awards;
    }

    /** Jedi Test #5 is completed. */
    public static List<EarnedAchievement> jediTestFive(String format, String completer, String opponent) {
        List<EarnedAchievement> awards = new ArrayList<>();
        earn(awards, format, FormatLadder.CLOUD_CITY, completer, SIZE_MATTERS_NOT);
        earn(awards, format, FormatLadder.CLOUD_CITY, opponent, MUST_NOT_BECOME_A_JEDI);
        return awards;
    }

    /**
     * Deploy on Bespin: Cloud City, or a cancel.
     * {@code canceled} is the cancel moment; otherwise this is the deploy.
     * Here Goes Nothing needs the cancel and four Bespin locations occupied by the Light player.
     */
    public static List<EarnedAchievement> darkDeal(String format, String deployer, String lightPlayer, String darkOwner, boolean onCloudCity, boolean canceled, boolean lightOccupiesFourBespin) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (canceled) {
            earn(awards, format, FormatLadder.CLOUD_CITY, darkOwner, BRING_MY_SHUTTLE);
            if (lightOccupiesFourBespin)
                earn(awards, format, FormatLadder.CLOUD_CITY, lightPlayer, HERE_GOES_NOTHING);
        } else if (onCloudCity) {
            earn(awards, format, FormatLadder.CLOUD_CITY, lightPlayer, THIS_DEAL);
            earn(awards, format, FormatLadder.CLOUD_CITY, deployer, PRAY_I_DONT);
        }
        return awards;
    }

    /** {@code creatureTitle} contains Rancor or Sarlacc. {@code creatureLost} is the loss, not an eat. */
    public static List<EarnedAchievement> rancorOrSarlacc(String format, String eaterOwner, String victimOwner, String creatureTitle, boolean creatureLost) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (creatureTitle == null)
            return awards;
        boolean rancor = creatureTitle.contains(RANCOR);
        boolean sarlacc = creatureTitle.contains(SARLACC);
        if (creatureLost) {
            if (rancor) {
                earn(awards, format, FormatLadder.ENHANCED_JABBAS_PALACE, eaterOwner, MALAKILI_WEEPS);
                if (victimOwner != null && !victimOwner.equals(eaterOwner))
                    earn(awards, format, FormatLadder.ENHANCED_JABBAS_PALACE, victimOwner, OONA_AH);
            }
            return awards;
        }
        if (rancor && other(eaterOwner, victimOwner)) {
            earn(awards, format, FormatLadder.ENHANCED_JABBAS_PALACE, eaterOwner, BOSCKA);
            earn(awards, format, FormatLadder.ENHANCED_JABBAS_PALACE, victimOwner, THERE_WILL_BE_NO_BARGAIN);
        }
        if (sarlacc && other(eaterOwner, victimOwner)) {
            earn(awards, format, FormatLadder.ENHANCED_JABBAS_PALACE, eaterOwner, ALL_POWERFUL_SARLACC);
            earn(awards, format, FormatLadder.ENHANCED_JABBAS_PALACE, victimOwner, THOUSAND_YEAR_LUNCH);
        }
        return awards;
    }

    /** {@code sourceTitle} equals Strangle. Wookiee Strangle is a different row. */
    public static List<EarnedAchievement> strangleEscort(String format, String strangleOwner, String escortOwner, String sourceTitle) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (!STRANGLE_CARD.equals(sourceTitle) || !other(strangleOwner, escortOwner))
            return awards;
        earn(awards, format, FormatLadder.ENHANCED_JABBAS_PALACE, strangleOwner, STRANGLE);
        earn(awards, format, FormatLadder.ENHANCED_JABBAS_PALACE, escortOwner, AACCCCK);
        return awards;
    }

    /**
     * A captive is released: its owner earns First Chance to Escape (any captive, Bill 21 Dec 2026); when it is a Leia
     * (any card with the Leia persona) her captor earns Off the Chain.
     */
    public static List<EarnedAchievement> captiveReleased(String format, String captiveOwner, String captor, boolean leia) {
        List<EarnedAchievement> awards = new ArrayList<>();
        earn(awards, format, FormatLadder.ENHANCED_JABBAS_PALACE, captiveOwner, FIRST_CHANCE);
        if (leia)
            earn(awards, format, FormatLadder.ENHANCED_JABBAS_PALACE, captor, OFF_THE_CHAIN);
        return awards;
    }

    /** Vader crosses to the Light Side. */
    public static List<EarnedAchievement> vaderCrossesToLight(String format, String lightPlayer, String vaderOwner) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (lightPlayer != null && !lightPlayer.equals(vaderOwner))
            earn(awards, format, FormatLadder.DEATH_STAR_II, lightPlayer, YOU_WERE_RIGHT);
        earn(awards, format, FormatLadder.DEATH_STAR_II, vaderOwner, TELL_YOUR_SISTER);
        return awards;
    }

    private static Map<String, Flip> flipRows() {
        Map<String, Flip> rows = new HashMap<>();
        put(rows, "Dantooine Base Operations", MORE_DANGEROUS, FormatLadder.ENHANCED_JABBAS_PALACE);
        put(rows, "Hidden Base", SYSTEMS_WILL_SLIP, FormatLadder.ENHANCED_JABBAS_PALACE);
        put(rows, "Local Uprising", LIBERATION, FormatLadder.ENHANCED_JABBAS_PALACE);
        put(rows, "Mind What You Have Learned", SAVE_YOU_IT_CAN, FormatLadder.ENHANCED_JABBAS_PALACE);
        put(rows, "Rescue The Princess", SOMETIMES_I_AMAZE, FormatLadder.ENHANCED_JABBAS_PALACE);
        put(rows, "Rebel Strike Team", GARRISON_DESTROYED, FormatLadder.ENHANCED_JABBAS_PALACE);
        put(rows, "Quiet Mining Colony", INDEPENDENT_OPERATION, FormatLadder.ENHANCED_JABBAS_PALACE);
        put(rows, "You Can Either Profit By This", OR_BE_DESTROYED, FormatLadder.ENHANCED_JABBAS_PALACE);
        put(rows, "You Can Either Profit By This...", OR_BE_DESTROYED, FormatLadder.ENHANCED_JABBAS_PALACE);
        put(rows, "Carbon Chamber Testing", CARBON_CHAMBER, FormatLadder.ENHANCED_JABBAS_PALACE);
        put(rows, "Hunt Down And Destroy The Jedi", HUNT_DOWN, FormatLadder.ENHANCED_JABBAS_PALACE);
        put(rows, "Imperial Occupation", IMPERIAL_OCCUPATION, FormatLadder.ENHANCED_JABBAS_PALACE);
        put(rows, "ISB Operations", ISB_OPERATIONS, FormatLadder.ENHANCED_JABBAS_PALACE);
        put(rows, "Ralltiir Operations", RALLTIIR_OPERATIONS, FormatLadder.ENHANCED_JABBAS_PALACE);
        put(rows, "Endor Operations", ENDOR_OPERATIONS, FormatLadder.ENHANCED_JABBAS_PALACE);
        put(rows, "This Deal Is Getting Worse All The Time", THIS_DEAL_DS, FormatLadder.ENHANCED_JABBAS_PALACE);
        put(rows, "Court Of The Vile Gangster", COURT, FormatLadder.ENHANCED_JABBAS_PALACE);
        put(rows, "There Is Good In Him", I_CAN_SAVE_HIM, FormatLadder.DEATH_STAR_II);
        put(rows, "Massassi Base Operations", ONE_IN_A_MILLION, FormatLadder.DEATH_STAR_II);
        put(rows, "Bring Him Before Me", TAKE_YOUR_FATHERS_PLACE, FormatLadder.DEATH_STAR_II);
        put(rows, "Set Your Course For Alderaan", ULTIMATE_POWER, FormatLadder.DEATH_STAR_II);
        put(rows, "Agents In The Court", NO_LOVE, FormatLadder.JPSD);
        put(rows, "My Kind Of Scum", FEARLESS, FormatLadder.JPSD);
        put(rows, "Watch Your Step", THIS_PLACE, FormatLadder.CLASSIC_NO_VIRTUAL);
        put(rows, "Agents Of Black Sun", VENGEANCE, FormatLadder.CLASSIC_NO_VIRTUAL);
        put(rows, "Plead My Case To The Senate", SANITY, FormatLadder.REFLECTIONS_GOLD);
        put(rows, "The Hyperdrive Generator's Gone", WELL_NEED_A_NEW_ONE, FormatLadder.REFLECTIONS_GOLD);
        put(rows, "We'll Handle This", DUEL_OF_THE_FATES, FormatLadder.REFLECTIONS_GOLD);
        put(rows, "We Have A Plan", THEY_WILL_BE_LOST, FormatLadder.REFLECTIONS_GOLD);
        put(rows, "My Lord, Is That Legal?", I_WILL_MAKE_IT_LEGAL, FormatLadder.REFLECTIONS_GOLD);
        put(rows, "No Money, No Parts, No Deal!", YOURE_A_SLAVE, FormatLadder.REFLECTIONS_GOLD);
        put(rows, "Let Them Make The First Move", AT_LAST, FormatLadder.REFLECTIONS_GOLD);
        put(rows, "Invasion", IN_COMPLETE_CONTROL, FormatLadder.REFLECTIONS_GOLD);
        return Map.copyOf(rows);
    }

    private static void put(Map<String, Flip> rows, String front, String id, String from) {
        rows.put(front, new Flip(id, from));
    }

    private static void earn(List<EarnedAchievement> awards, String format, String from, String player, String id) {
        if (player != null && allows(format, from))
            awards.add(new EarnedAchievement(player, id, null));
    }

    /** Every format earns, a game with no format code included. */
    private static boolean allows(String format, String from) {
        return FormatLadder.allows(format, from);
    }

    private static void add(List<EarnedAchievement> awards, String player, String id) {
        if (player != null)
            awards.add(new EarnedAchievement(player, id, null));
    }

    private static boolean persona(String persona, String name) {
        return persona != null && persona.contains(name);
    }

    private static boolean other(String player, String opponent) {
        return player != null && opponent != null && !player.equals(opponent);
    }

    private record Flip(String id, String from) {
    }
}
