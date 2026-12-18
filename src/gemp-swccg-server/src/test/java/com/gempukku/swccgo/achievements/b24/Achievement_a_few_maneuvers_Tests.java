package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * A Few Maneuvers (a-few-maneuvers), Ships and places, 3 points, Generic.
 * Catalog wording: "Your starship has maneuver 8 or more."
 * <p>
 * Played with real cards in {@link StarshipTable}: Light's A-wing (maneuver 5) with Special Modifications (+2) and
 * Targeting Computer (+1); Dark's Dengar In Punishing One (maneuver 5) with Fusion Generator Supply Tanks (+1) and
 * Dark Maneuvers (+2 for the turn).
 */
public class Achievement_a_few_maneuvers_Tests {
    private static final String ID = "a-few-maneuvers";

    @Test
    public void AFewManeuversCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("A Few Maneuvers", row.name());
        assertEquals("Your starship has maneuver 8 or more.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    /** The A-wing at Tatooine; Light deploys Special Modifications on it (for maneuver) in its first deploy phase. */
    private static void aWingWithSpecialModifications(VirtualTableScenario scn) {
        var awing = scn.GetLSCard("awing");
        var specialMods = scn.GetLSCard("specialMods");
        StarshipTable.atTatooine(scn, awing);
        scn.MoveCardsToLSHand(specialMods, scn.GetLSCard("targeting"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(4);
        scn.LSDeployCard(specialMods);
        scn.LSChooseCard(awing);
        scn.PassAllResponses();
        assertEquals(awing, scn.GetLSCard("specialMods").getAttachedTo());
    }

    @Test
    public void TheAWingReachingManeuver8EarnsItForLightOnly() {
        var scn = StarshipTable.table();
        var awards = AchievementRecorder.attach(scn);
        var awing = scn.GetLSCard("awing");
        aWingWithSpecialModifications(scn);
        assertEquals(7, scn.GetManeuver(awing), scn.epsilon);

        // 5 + 2 + 1 = 8.
        scn.DSPass();
        scn.LSDeployCard(scn.GetLSCard("targeting"));
        scn.LSChooseCard(awing);
        scn.PassAllResponses();

        assertEquals(8, scn.GetManeuver(awing), scn.epsilon);
        awards.AssertEarned(scn.LS, ID);
        assertEquals("8", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TheAWingAtManeuver7EarnsNothing() {
        var scn = StarshipTable.table();
        var awards = AchievementRecorder.attach(scn);

        // 5 + 2 = 7.
        aWingWithSpecialModifications(scn);

        assertEquals(7, scn.GetManeuver(scn.GetLSCard("awing")), scn.epsilon);
        awards.AssertNobodyEarned(ID);
    }

    /** Dengar In Punishing One at Tatooine (with {@code tanks}: Fusion Generator Supply Tanks on it); Dark plays Dark Maneuvers. */
    private static void darkManeuvers(VirtualTableScenario scn, boolean tanks) {
        var punishingOne = scn.GetDSCard("punishingOne");
        if (tanks)
            StarshipTable.atTatooine(scn, punishingOne, scn.GetDSCard("tanks"));
        else
            StarshipTable.atTatooine(scn, punishingOne);
        scn.MoveCardsToDSHand(scn.GetDSCard("darkManeuvers"));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("darkManeuvers"));
        scn.DSExpectDecision("Choose starfighter");
        scn.DSChooseCard(punishingOne);
        scn.PassAllResponses();
    }

    @Test
    public void DarkManeuversOnPunishingOneWithFusionGeneratorSupplyTanksEarnsItForDarkOnly() {
        var scn = StarshipTable.table();
        var awards = AchievementRecorder.attach(scn);

        // 5 + 1 + 2 = 8.
        darkManeuvers(scn, true);

        assertEquals(8, scn.GetManeuver(scn.GetDSCard("punishingOne")), scn.epsilon);
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DarkManeuversAloneOnPunishingOneEarnsNothing() {
        var scn = StarshipTable.table();
        var awards = AchievementRecorder.attach(scn);

        // 5 + 2 = 7.
        darkManeuvers(scn, false);

        assertEquals(7, scn.GetManeuver(scn.GetDSCard("punishingOne")), scn.epsilon);
        awards.AssertNobodyEarned(ID);
    }
}
