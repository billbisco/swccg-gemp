package com.gempukku.swccgo.achievements;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Iconic rows. Every format earns every row (Bill, 14 Dec 2026). */
public class IconicAwardsTests {
    @Test
    public void openFormatAwardsADantooineFlipButNobodyGetsItWithoutAPlayer() {
        assertTrue(ids(IconicAwards.objectiveFlipped("Open", "Luke", "Dantooine Base Operations"), "Luke").contains(IconicAwards.MORE_DANGEROUS));
        assertTrue(IconicAwards.objectiveFlipped(FormatLadder.ENHANCED_JABBAS_PALACE, null, "Dantooine Base Operations").isEmpty());
    }

    @Test
    public void rescueThePrincessCountsInEveryFormat() {
        assertTrue(ids(IconicAwards.objectiveFlipped(FormatLadder.CLOUD_CITY, "Luke", "Rescue The Princess"), "Luke")
                .contains(IconicAwards.SOMETIMES_I_AMAZE));
        List<EarnedAchievement> awards = IconicAwards.objectiveFlipped(FormatLadder.ENHANCED_JABBAS_PALACE, "Luke", "Rescue The Princess");

        assertTrue(ids(awards, "Luke").contains(IconicAwards.SOMETIMES_I_AMAZE));
        assertTrue(ids(IconicAwards.objectiveFlipped(FormatLadder.REFLECTIONS_GOLD, "Luke", "Rescue The Princess"), "Luke")
                .contains(IconicAwards.SOMETIMES_I_AMAZE));
    }

    @Test
    public void blowingAwayTheHothSystemWithCommencePrimaryIgnition() {
        List<EarnedAchievement> awards = IconicAwards.blownAwayIconic(
                FormatLadder.CLOUD_CITY, "Vader", "Luke", "Hoth", "Commence Primary Ignition");

        assertTrue(ids(awards, "Vader").contains(IconicAwards.THE_REBELS_ARE_THERE));
        assertTrue(ids(awards, "Luke").contains(IconicAwards.NO_ESCAPE_THIS_TIME));
        assertFalse(ids(awards, "Vader").contains(IconicAwards.SHIELD_WILL_BE_DOWN));
        assertFalse(ids(awards, "Luke").contains(IconicAwards.SHIELD_WILL_BE_DOWN));
        assertFalse(ids(awards, "Vader").contains(IconicAwards.IMPERIAL_TROOPS));
        assertFalse(ids(awards, "Luke").contains(IconicAwards.IMPERIAL_TROOPS));
    }

    @Test
    public void mainPowerGeneratorsAreNotTheHothSystem() {
        List<EarnedAchievement> awards = IconicAwards.blownAwayIconic(
                FormatLadder.CLOUD_CITY, "Vader", "Luke", "Hoth: Main Power Generators", "Commence Primary Ignition");

        assertTrue(ids(awards, "Vader").contains(IconicAwards.SHIELD_WILL_BE_DOWN));
        assertTrue(ids(awards, "Luke").contains(IconicAwards.IMPERIAL_TROOPS));
        assertFalse(ids(awards, "Vader").contains(IconicAwards.THE_REBELS_ARE_THERE));
        assertFalse(ids(awards, "Luke").contains(IconicAwards.NO_ESCAPE_THIS_TIME));
        assertFalse(ids(awards, "Vader").contains(IconicAwards.YOU_MAY_FIRE));
    }

    @Test
    public void aDuelAgainstVaderNamesBothSeats() {
        List<EarnedAchievement> awards = IconicAwards.duel("Luke", "Vader", "Darth Vader");

        assertTrue(ids(awards, "Luke").contains(IconicAwards.FULL_OF_SURPRISES));
        assertTrue(ids(awards, "Vader").contains(IconicAwards.OBI_WAN_HAS_TAUGHT_YOU_WELL));
        assertFalse(ids(awards, "Luke").contains(IconicAwards.NOW_I_AM_THE_MASTER));
        assertTrue(ids(IconicAwards.duel("Vader", "Obi", "Obi-Wan"), "Vader").contains(IconicAwards.NOW_I_AM_THE_MASTER));
        // The duel rows are not repeated by the Epic Duel rows.
        assertTrue(IconicAwards.epicDuel("Open", "Luke", "Vader", "Luke", "Vader", false).isEmpty());
    }

    @Test
    public void jediTestFiveNamesTheCompleterAndTheOpponent() {
        List<EarnedAchievement> awards = IconicAwards.jediTestFive(FormatLadder.CLOUD_CITY, "Luke", "Vader");

        assertTrue(ids(awards, "Luke").contains(IconicAwards.SIZE_MATTERS_NOT));
        assertTrue(ids(awards, "Vader").contains(IconicAwards.MUST_NOT_BECOME_A_JEDI));
        assertTrue(IconicAwards.jediTestFive(FormatLadder.CLOUD_CITY, null, "Vader").stream()
                .noneMatch(a -> IconicAwards.SIZE_MATTERS_NOT.equals(a.achievementId())));
    }

    @Test
    public void wellHandleThisCountsInEveryFormat() {
        assertTrue(ids(IconicAwards.objectiveFlipped(FormatLadder.DEATH_STAR_II, "Luke", "We'll Handle This"), "Luke")
                .contains(IconicAwards.DUEL_OF_THE_FATES));
        List<EarnedAchievement> awards = IconicAwards.objectiveFlipped(FormatLadder.REFLECTIONS_GOLD, "Luke", "We'll Handle This");

        assertTrue(ids(awards, "Luke").contains(IconicAwards.DUEL_OF_THE_FATES));
        assertTrue(IconicAwards.objectiveFlipped(FormatLadder.REFLECTIONS_GOLD, "Luke", "Not An Objective").isEmpty());
    }

    @Test
    public void aHothBlowAwayWithoutIgnitionDoesNotAwardTheRebelsAreThere() {
        List<EarnedAchievement> awards = IconicAwards.blownAwayIconic(FormatLadder.CLOUD_CITY, "Vader", "Luke", "Hoth", "Attack Run");

        assertTrue(ids(awards, "Luke").contains(IconicAwards.NO_ESCAPE_THIS_TIME));
        assertFalse(ids(awards, "Vader").contains(IconicAwards.THE_REBELS_ARE_THERE));
        assertTrue(ids(IconicAwards.blownAwayIconic("Open", "Luke", "Vader", "Death Star", null), "Luke").contains(IconicAwards.GREAT_SHOT));
        assertTrue(IconicAwards.blownAwayIconic(FormatLadder.CLOUD_CITY, "Luke", "Vader", "Death Star II", "That Thing's Operational").isEmpty());
    }

    @Test
    public void darkDealOnCloudCityAndACancelNameEachSeat() {
        List<EarnedAchievement> deployed = IconicAwards.darkDeal(
                FormatLadder.CLOUD_CITY, "Vader", "Luke", "Vader", true, false, false);

        assertTrue(ids(deployed, "Luke").contains(IconicAwards.THIS_DEAL));
        assertTrue(ids(deployed, "Vader").contains(IconicAwards.PRAY_I_DONT));
        assertFalse(ids(deployed, "Luke").contains(IconicAwards.THIS_DEAL_DS));

        List<EarnedAchievement> canceled = IconicAwards.darkDeal(
                FormatLadder.CLOUD_CITY, "Vader", "Luke", "Vader", true, true, true);

        assertTrue(ids(canceled, "Luke").contains(IconicAwards.HERE_GOES_NOTHING));
        assertTrue(ids(canceled, "Vader").contains(IconicAwards.BRING_MY_SHUTTLE));
        assertFalse(ids(canceled, "Vader").contains(IconicAwards.PRAY_I_DONT));
    }

    @Test
    public void aRancorEatAndALossUseTheCreatureTitle() {
        List<EarnedAchievement> eaten = IconicAwards.rancorOrSarlacc(
                FormatLadder.ENHANCED_JABBAS_PALACE, "Vader", "Luke", "Rancor", false);

        assertTrue(ids(eaten, "Vader").contains(IconicAwards.BOSCKA));
        assertTrue(ids(eaten, "Luke").contains(IconicAwards.THERE_WILL_BE_NO_BARGAIN));
        assertTrue(ids(IconicAwards.rancorOrSarlacc(FormatLadder.CLOUD_CITY, "Vader", "Luke", "Rancor", false), "Vader").contains(IconicAwards.BOSCKA));

        List<EarnedAchievement> lost = IconicAwards.rancorOrSarlacc(
                FormatLadder.ENHANCED_JABBAS_PALACE, "Vader", "Luke", "Rancor", true);

        assertTrue(ids(lost, "Vader").contains(IconicAwards.MALAKILI_WEEPS));
        assertTrue(ids(lost, "Luke").contains(IconicAwards.OONA_AH));
        assertFalse(ids(lost, "Vader").contains(IconicAwards.BOSCKA));
    }

    @Test
    public void strangleIsTheExactSourceAndTheBunkerOwnerDiffers() {
        List<EarnedAchievement> strangle = IconicAwards.strangleEscort(
                FormatLadder.ENHANCED_JABBAS_PALACE, "Luke", "Vader", "Strangle");

        assertTrue(ids(strangle, "Luke").contains(IconicAwards.STRANGLE));
        assertTrue(ids(strangle, "Vader").contains(IconicAwards.AACCCCK));
        assertTrue(IconicAwards.strangleEscort(FormatLadder.ENHANCED_JABBAS_PALACE, "Luke", "Vader", "Wookiee Strangle").isEmpty());

        List<EarnedAchievement> bunker = IconicAwards.blownAwayIconic(
                FormatLadder.ENHANCED_JABBAS_PALACE, "Luke", "Vader", "Endor: Bunker", "Deactivate The Shield Generator");

        assertTrue(ids(bunker, "Luke").contains(IconicAwards.MOVE_MOVE_MOVE));
        assertTrue(ids(bunker, "Vader").contains(IconicAwards.SHIELD_IS_DOWN));
        assertFalse(ids(IconicAwards.blownAwayIconic(
                FormatLadder.ENHANCED_JABBAS_PALACE, "Luke", "Luke", "Endor: Bunker", "Deactivate The Shield Generator"), "Luke")
                .contains(IconicAwards.SHIELD_IS_DOWN));
    }

    @Test
    public void vaderCrossingCountsInEveryFormat() {
        assertTrue(ids(IconicAwards.vaderCrossesToLight(FormatLadder.CLOUD_CITY, "Luke", "Vader"), "Luke").contains(IconicAwards.YOU_WERE_RIGHT));
        List<EarnedAchievement> awards = IconicAwards.vaderCrossesToLight(FormatLadder.DEATH_STAR_II, "Luke", "Vader");

        assertTrue(ids(awards, "Luke").contains(IconicAwards.YOU_WERE_RIGHT));
        assertTrue(ids(awards, "Vader").contains(IconicAwards.TELL_YOUR_SISTER));
        assertTrue(ids(IconicAwards.frozen(null, "Vader", "Luke"), "Luke").contains(IconicAwards.I_KNOW));
        assertTrue(ids(IconicAwards.frozen(FormatLadder.CLOUD_CITY, "Vader", "Luke"), "Luke").contains(IconicAwards.I_KNOW));
        assertTrue(ids(IconicAwards.frozen(FormatLadder.CLOUD_CITY, "Vader", "Luke"), "Vader").contains(IconicAwards.HES_NO_GOOD_TO_ME_DEAD));
    }

    @Test
    public void completingYouMustConfrontVaderNamesBothSides() {
        List<EarnedAchievement> awards = IconicAwards.confrontVader(FormatLadder.DEATH_STAR_II, "Luke", "Vader");

        assertTrue(ids(awards, "Luke").contains(IconicAwards.I_AM_A_JEDI));
        assertTrue(ids(awards, "Vader").contains(IconicAwards.YOUNG_FOOL));
        assertTrue(ids(IconicAwards.confrontVader(FormatLadder.CLOUD_CITY, "Luke", "Vader"), "Luke").contains(IconicAwards.I_AM_A_JEDI));
    }

    private static List<String> ids(List<EarnedAchievement> awards, String player) {
        return awards.stream().filter(a -> player.equals(a.playerId())).map(EarnedAchievement::achievementId).toList();
    }
}
