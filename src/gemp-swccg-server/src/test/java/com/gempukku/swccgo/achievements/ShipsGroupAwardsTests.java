package com.gempukku.swccgo.achievements;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Attack runs, starships, and races. */
public class ShipsGroupAwardsTests {
    @Test
    public void fiveLocationsEarnBothStepsAndTheyBuiltIt() {
        List<EarnedAchievement> awards = ShipsGroupAwards.locationsDeployed("Vader", "Luke", 5);

        assertTrue(ids(awards, "Vader").contains(ShipsGroupAwards.LOCATION_LOCATION_LOCATION));
        assertTrue(ids(awards, "Vader").contains(ShipsGroupAwards.SYSTEM_AFTER_SYSTEM));
        assertTrue(ids(awards, "Luke").contains(ShipsGroupAwards.THEY_BUILT_IT));
    }

    @Test
    public void threeLocationsEarnTheLowerStepOnly() {
        List<EarnedAchievement> awards = ShipsGroupAwards.locationsDeployed("Vader", "Luke", 3);

        assertTrue(ids(awards, "Vader").contains(ShipsGroupAwards.LOCATION_LOCATION_LOCATION));
        assertFalse(ids(awards, "Vader").contains(ShipsGroupAwards.SYSTEM_AFTER_SYSTEM));
        assertTrue(ids(awards, "Luke").contains(ShipsGroupAwards.THEY_BUILT_IT));
    }

    @Test
    public void twoLocationsEarnNothing() {
        assertTrue(ShipsGroupAwards.locationsDeployed("Vader", "Luke", 2).isEmpty());
    }

    @Test
    public void kesselTitleMatchesAndADifferentTitleDoesNot() {
        assertTrue(ids(ShipsGroupAwards.kesselRetrieve("Han", ShipsGroupAwards.KESSEL_RUN), "Han")
                .contains(ShipsGroupAwards.FAST_ENOUGH));
        assertTrue(ids(ShipsGroupAwards.kesselLost("Lando", ShipsGroupAwards.KESSEL_RUN), "Lando")
                .contains(ShipsGroupAwards.SPICE_MINES));
        assertTrue(ShipsGroupAwards.kesselRetrieve("Han", "Beggar's Canyon").isEmpty());
        assertTrue(ShipsGroupAwards.kesselLost("Lando", ShipsGroupAwards.RYCARS_RUN_CARD).isEmpty());
    }

    @Test
    public void podraceNamesTheWinnerAndTheLoser() {
        List<EarnedAchievement> awards = ShipsGroupAwards.podrace("Anakin", "Sebulba");

        assertTrue(ids(awards, "Anakin").contains(ShipsGroupAwards.I_DID_IT));
        assertTrue(ids(awards, "Sebulba").contains(ShipsGroupAwards.YOURE_BANTHA_FODDER));
    }

    @Test
    public void threeRaceDestinyEarnsSkywalkerAndTwoDoesNot() {
        assertTrue(ids(ShipsGroupAwards.raceDestiny("Anakin", 3), "Anakin").contains(ShipsGroupAwards.ITS_SKYWALKER));
        assertTrue(ids(ShipsGroupAwards.raceDestiny("Anakin", 4), "Anakin").contains(ShipsGroupAwards.ITS_SKYWALKER));
        assertTrue(ShipsGroupAwards.raceDestiny("Anakin", 2).isEmpty());
    }

    @Test
    public void aNullPlayerDoesNotEarnTheActiveRow() {
        assertTrue(ShipsGroupAwards.attackRun(null).isEmpty());
        List<EarnedAchievement> run = ShipsGroupAwards.rycar(null, "Luke", ShipsGroupAwards.RYCARS_RUN_CARD);

        assertTrue(run.stream().noneMatch(a -> ShipsGroupAwards.RYCARS_RUN.equals(a.achievementId())));
        assertTrue(ids(run, "Luke").contains(ShipsGroupAwards.THEY_MADE_THE_RUN));
    }

    @Test
    public void runsLossesAndHitsNameBothSeats() {
        assertTrue(ids(ShipsGroupAwards.attackRun("Luke"), "Luke").contains(ShipsGroupAwards.STAY_ON_TARGET));
        assertTrue(ids(ShipsGroupAwards.trenchLoss("Wedge"), "Wedge").contains(ShipsGroupAwards.PULL_UP));

        List<EarnedAchievement> rycar = ShipsGroupAwards.rycar("Han", "Vader", ShipsGroupAwards.RYCARS_RUN_CARD);
        assertTrue(ids(rycar, "Han").contains(ShipsGroupAwards.RYCARS_RUN));
        assertTrue(ids(rycar, "Vader").contains(ShipsGroupAwards.THEY_MADE_THE_RUN));
        assertTrue(ShipsGroupAwards.rycar("Han", "Vader", "Kessel Run").isEmpty());

        List<EarnedAchievement> rocks = ShipsGroupAwards.asteroid("Vader", "Han");
        assertTrue(ids(rocks, "Vader").contains(ShipsGroupAwards.THEY_DO_NOT_CONCERN_ME));
        assertTrue(ids(rocks, "Han").contains(ShipsGroupAwards.LOST_IN_THE_FIELD));

        List<EarnedAchievement> ion = ShipsGroupAwards.ion("Vader", "Luke");
        assertTrue(ids(ion, "Vader").contains(ShipsGroupAwards.ION_CONTROL));
        assertTrue(ids(ion, "Luke").contains(ShipsGroupAwards.DISABLED));

        List<EarnedAchievement> crashed = ShipsGroupAwards.crashed("Vader", "Luke");
        assertTrue(ids(crashed, "Vader").contains(ShipsGroupAwards.CRASHED));
        assertTrue(ids(crashed, "Luke").contains(ShipsGroupAwards.DOWNED));

        List<EarnedAchievement> beam = ShipsGroupAwards.tractor("Vader", "Han");
        assertTrue(ids(beam, "Vader").contains(ShipsGroupAwards.TRACTOR_BEAM));
        assertTrue(ids(beam, "Han").contains(ShipsGroupAwards.CAUGHT_IN_THE_BEAM));
    }

    @Test
    public void bombsRevolutionAndDockingBayUseTheTitle() {
        List<EarnedAchievement> caveIn = ShipsGroupAwards.collapsed("Vader", "Luke");
        assertTrue(ids(caveIn, "Vader").contains(ShipsGroupAwards.COLLAPSED));
        assertTrue(ids(caveIn, "Luke").contains(ShipsGroupAwards.CAVE_IN));
        List<EarnedAchievement> own = ShipsGroupAwards.collapsed("Vader", "Vader");
        assertTrue(ids(own, "Vader").contains(ShipsGroupAwards.COLLAPSED));
        assertTrue(!ids(own, "Vader").contains(ShipsGroupAwards.CAVE_IN));

        List<EarnedAchievement> turned = ShipsGroupAwards.revolution("Luke", "Vader", ShipsGroupAwards.REVOLUTION_CARD);
        assertTrue(ids(turned, "Luke").contains(ShipsGroupAwards.REVOLUTION));
        assertTrue(ids(turned, "Vader").contains(ShipsGroupAwards.TURNED_AROUND));
        assertTrue(ShipsGroupAwards.revolution("Luke", "Vader", "Uprising").isEmpty());

        assertTrue(ids(ShipsGroupAwards.dockingBay("Jabba", "Ketwol"), "Jabba").contains(ShipsGroupAwards.DOCKING_BAY));
        assertTrue(ids(ShipsGroupAwards.dockingBay("Jabba", "Ketwol (V)"), "Jabba").contains(ShipsGroupAwards.DOCKING_BAY));
        assertTrue(ids(ShipsGroupAwards.dockingBay("Jabba", ShipsGroupAwards.BRANGUS_GLEE), "Jabba")
                .contains(ShipsGroupAwards.DOCKING_BAY));
        assertTrue(ShipsGroupAwards.dockingBay("Jabba", "Brangus Glee (V)").isEmpty());
        assertTrue(ShipsGroupAwards.dockingBay("Jabba", "Ree-Yees").isEmpty());
        assertTrue(ShipsGroupAwards.dockingBay("Jabba", null).isEmpty());
    }

    @Test
    public void theRemainingRowsNameThePlayer() {
        assertTrue(ids(ShipsGroupAwards.bombingRun("Vader"), "Vader").contains(ShipsGroupAwards.BOMBING_RUN));
        assertTrue(ids(ShipsGroupAwards.utinni("Vader"), "Vader").contains(ShipsGroupAwards.PICKED_UP));
        assertTrue(ids(ShipsGroupAwards.newOrder("Vader"), "Vader").contains(ShipsGroupAwards.NEW_ORDER));
        assertTrue(ids(ShipsGroupAwards.laserCannon("Luke"), "Luke").contains(ShipsGroupAwards.LASER_CANNON));
        assertTrue(ids(ShipsGroupAwards.aboard("Luke"), "Luke").contains(ShipsGroupAwards.ABOARD));
        assertTrue(ids(ShipsGroupAwards.squadron("Luke"), "Luke").contains(ShipsGroupAwards.SQUADRON));
        assertTrue(ids(ShipsGroupAwards.forfeitZero("Tarn"), "Tarn").contains(ShipsGroupAwards.FORFEIT_ZERO));
        assertTrue(ShipsGroupAwards.forfeitZero(null).isEmpty());
    }

    private static List<String> ids(List<EarnedAchievement> awards, String player) {
        return awards.stream().filter(a -> player.equals(a.playerId())).map(EarnedAchievement::achievementId).toList();
    }
}
