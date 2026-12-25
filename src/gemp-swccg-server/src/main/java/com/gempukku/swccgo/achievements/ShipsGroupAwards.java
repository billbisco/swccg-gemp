package com.gempukku.swccgo.achievements;

import java.util.ArrayList;
import java.util.List;

/**
 * Attack runs, starships, and races.
 * A null player earns nothing for that seat.
 */
public final class ShipsGroupAwards {
    public static final String STAY_ON_TARGET = "stay-on-target";
    public static final String PULL_UP = "pull-up";
    public static final String FAST_ENOUGH = "fast-enough-for-you";
    public static final String SPICE_MINES = "the-spice-mines";
    public static final String RYCARS_RUN = "rycars-run";
    public static final String THEY_MADE_THE_RUN = "they-made-the-run";
    public static final String THEY_DO_NOT_CONCERN_ME = "they-do-not-concern-me";
    public static final String LOST_IN_THE_FIELD = "lost-in-the-field";
    public static final String ION_CONTROL = "ion-control";
    public static final String DISABLED = "disabled";
    public static final String CRASHED = "crashed";
    public static final String DOWNED = "downed";
    public static final String COLLAPSED = "collapsed";
    public static final String CAVE_IN = "cave-in";
    public static final String BOMBING_RUN = "bombing-run";
    public static final String HERE_THEY_COME = "here-they-come";
    public static final String REVOLUTION = "revolution";
    public static final String TURNED_AROUND = "turned-around";
    public static final String LOCATION_LOCATION_LOCATION = "location-location-location";
    public static final String SYSTEM_AFTER_SYSTEM = "system-after-system";
    public static final String PICKED_UP = "picked-up";
    public static final String NEW_ORDER = "new-order";
    public static final String LASER_CANNON = "laser-cannon";
    public static final String ABOARD = "aboard";
    public static final String TRACTOR_BEAM = "tractor-beam";
    public static final String CAUGHT_IN_THE_BEAM = "caught-in-the-beam";
    public static final String SQUADRON = "squadron";
    public static final String DOCKING_BAY = "docking-bay";
    public static final String FORFEIT_ZERO = "forfeit-zero";
    public static final String I_DID_IT = "i-did-it";
    public static final String YOURE_BANTHA_FODDER = "youre-bantha-fodder";
    public static final String ITS_SKYWALKER = "its-skywalker";

    public static final String KESSEL_RUN = "Kessel Run";
    public static final String RYCARS_RUN_CARD = "Rycar's Run";
    public static final String PROTON_BOMBS = "Proton Bombs";
    public static final String REVOLUTION_CARD = "Revolution";
    public static final String KETWOL = "Ketwol";
    public static final String BRANGUS_GLEE = "Brangus Glee";

    private ShipsGroupAwards() {
    }

    /** The player made an Attack Run. */
    public static List<EarnedAchievement> attackRun(String player) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (player != null)
            awards.add(new EarnedAchievement(player, STAY_ON_TARGET, null));
        return awards;
    }

    /** The owner's starfighter was lost in the trench. */
    public static List<EarnedAchievement> trenchLoss(String owner) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (owner != null)
            awards.add(new EarnedAchievement(owner, PULL_UP, null));
        return awards;
    }

    /** Completing Kessel Run and retrieving Force. */
    public static List<EarnedAchievement> kesselRetrieve(String player, String sourceTitle) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (!KESSEL_RUN.equals(sourceTitle))
            return awards;
        if (player != null)
            awards.add(new EarnedAchievement(player, FAST_ENOUGH, null));
        return awards;
    }

    /** The owner's starship was lost on a Kessel Run. */
    public static List<EarnedAchievement> kesselLost(String owner, String sourceTitle) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (!KESSEL_RUN.equals(sourceTitle))
            return awards;
        if (owner != null)
            awards.add(new EarnedAchievement(owner, SPICE_MINES, null));
        return awards;
    }

    /** Completing Rycar's Run. {@code opponent} is the other seat. */
    public static List<EarnedAchievement> rycar(String player, String opponent, String sourceTitle) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (!RYCARS_RUN_CARD.equals(sourceTitle))
            return awards;
        if (player != null)
            awards.add(new EarnedAchievement(player, RYCARS_RUN, null));
        if (opponent != null && !opponent.equals(player))
            awards.add(new EarnedAchievement(opponent, THEY_MADE_THE_RUN, null));
        return awards;
    }

    /** A starship lost to asteroid destiny. {@code causer} drew it. {@code owner} lost the ship. */
    public static List<EarnedAchievement> asteroid(String causer, String owner) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (causer != null)
            awards.add(new EarnedAchievement(causer, THEY_DO_NOT_CONCERN_ME, null));
        if (owner != null)
            awards.add(new EarnedAchievement(owner, LOST_IN_THE_FIELD, null));
        return awards;
    }

    /** An Ion Cannon hit a starship. */
    public static List<EarnedAchievement> ion(String shooter, String owner) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (shooter != null)
            awards.add(new EarnedAchievement(shooter, ION_CONTROL, null));
        if (owner != null)
            awards.add(new EarnedAchievement(owner, DISABLED, null));
        return awards;
    }

    /** {@code crasher} caused the loss. {@code owner} lost the starship. */
    public static List<EarnedAchievement> crashed(String crasher, String owner) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (crasher != null)
            awards.add(new EarnedAchievement(crasher, CRASHED, null));
        if (owner != null)
            awards.add(new EarnedAchievement(owner, DOWNED, null));
        return awards;
    }

    /**
     * A site was 'collapsed', by any card (Proton Bombs, Collapsing Corridor). {@code collapser} performed the
     * collapse and earns Collapsed; {@code siteOwner} earns Cave-In when it was an opponent who collapsed it.
     */
    public static List<EarnedAchievement> collapsed(String collapser, String siteOwner) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (collapser != null)
            awards.add(new EarnedAchievement(collapser, COLLAPSED, null));
        if (siteOwner != null && !siteOwner.equals(collapser))
            awards.add(new EarnedAchievement(siteOwner, CAVE_IN, null));
        return awards;
    }

    /** The winner won a battle at a Bombing Run. */
    public static List<EarnedAchievement> bombingRun(String winner) {
        return bombingRun(winner, null);
    }

    /** The winner won a battle at a Bombing Run; the loser earns Here They Come!. */
    public static List<EarnedAchievement> bombingRun(String winner, String loser) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (winner != null)
            awards.add(new EarnedAchievement(winner, BOMBING_RUN, null));
        if (loser != null && !loser.equals(winner))
            awards.add(new EarnedAchievement(loser, HERE_THEY_COME, null));
        return awards;
    }

    /** Cause title must be Revolution. {@code locationOwner} owns the site. */
    public static List<EarnedAchievement> revolution(String player, String locationOwner, String causeTitle) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (!REVOLUTION_CARD.equals(causeTitle))
            return awards;
        if (player != null)
            awards.add(new EarnedAchievement(player, REVOLUTION, null));
        if (locationOwner != null)
            awards.add(new EarnedAchievement(locationOwner, TURNED_AROUND, null));
        return awards;
    }

    /**
     * {@code count} is locations that player deployed this turn. Five also earns the step of three.
     * The opponent's side (They Built It) was retired 18 Dec 2026.
     */
    public static List<EarnedAchievement> locationsDeployed(String player, int count) {
        List<EarnedAchievement> awards = new ArrayList<>();
        add(awards, player, count, 3, LOCATION_LOCATION_LOCATION);
        add(awards, player, count, 5, SYSTEM_AFTER_SYSTEM);
        return awards;
    }

    /** A mouse droid picked up an opponent's Utinni Effect. */
    public static List<EarnedAchievement> utinni(String player) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (player != null)
            awards.add(new EarnedAchievement(player, PICKED_UP, null));
        return awards;
    }

    /** The player changed site order. */
    public static List<EarnedAchievement> newOrder(String player) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (player != null)
            awards.add(new EarnedAchievement(player, NEW_ORDER, null));
        return awards;
    }

    /** The player fired a laser cannon. */
    public static List<EarnedAchievement> laserCannon(String player) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (player != null)
            awards.add(new EarnedAchievement(player, LASER_CANNON, null));
        return awards;
    }

    /** The player deployed a droid to a starship or vehicle. */
    public static List<EarnedAchievement> aboard(String player) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (player != null)
            awards.add(new EarnedAchievement(player, ABOARD, null));
        return awards;
    }

    /** {@code capturer} caught {@code owner}'s starship in a tractor beam. */
    public static List<EarnedAchievement> tractor(String capturer, String owner) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (capturer != null)
            awards.add(new EarnedAchievement(capturer, TRACTOR_BEAM, null));
        if (owner != null)
            awards.add(new EarnedAchievement(owner, CAUGHT_IN_THE_BEAM, null));
        return awards;
    }

    public static List<EarnedAchievement> squadron(String player) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (player != null)
            awards.add(new EarnedAchievement(player, SQUADRON, null));
        return awards;
    }

    /** Title contains Ketwol, or equals Brangus Glee. */
    public static List<EarnedAchievement> dockingBay(String player, String characterTitle) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (player != null && characterTitle != null
                && (characterTitle.contains(KETWOL) || BRANGUS_GLEE.equals(characterTitle)))
            awards.add(new EarnedAchievement(player, DOCKING_BAY, null));
        return awards;
    }

    /** Tarn Mison. */
    public static List<EarnedAchievement> forfeitZero(String player) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (player != null)
            awards.add(new EarnedAchievement(player, FORFEIT_ZERO, null));
        return awards;
    }

    /** May this player earn this achievement here? Anywhere but at a Podrace table, yes; there only the person who races,
     *  and only for winning or losing the Podrace. */
    public static boolean atPodraceTable(com.gempukku.swccgo.logic.podrace.PodraceTable table, String playerId, String achievementId) {
        if (table == null)
            return true;
        com.gempukku.swccgo.logic.podrace.PodraceRacer racer = table.getRacer(playerId);
        return racer != null && !racer.isAi() && (I_DID_IT.equals(achievementId) || YOURE_BANTHA_FODDER.equals(achievementId));
    }

    /** Win or loss of Boonta Eve Podrace. One pair, not a copy for each side. */
    public static List<EarnedAchievement> podrace(String winner, String loser) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (winner != null)
            awards.add(new EarnedAchievement(winner, I_DID_IT, null));
        if (loser != null)
            awards.add(new EarnedAchievement(loser, YOURE_BANTHA_FODDER, null));
        return awards;
    }

    /** Race destiny in one draw. Fewer than 3 earns nothing. */
    public static List<EarnedAchievement> raceDestiny(String player, int count) {
        List<EarnedAchievement> awards = new ArrayList<>();
        add(awards, player, count, 3, ITS_SKYWALKER);
        return awards;
    }

    private static void add(List<EarnedAchievement> awards, String player, int amount, int step, String id) {
        if (player != null && amount >= step)
            awards.add(new EarnedAchievement(player, id, Integer.toString(amount)));
    }
}
