package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.logic.GameUtils;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Yoto Yoto (yoto-yoto), Battle, 3 points, Dark Side.
 * Catalog wording: "Your Thermal Detonator detonates and makes 1 or more of an opponent's cards lost."
 * <p>
 * Played with real cards in {@link ThermalDetonatorTable}: Bossk's Thermal Detonator draws three destiny at the
 * Marketplace. A 3 makes Light's Echo Base Trooper (destiny 3) lost; Bossk (destiny 1) stays.
 */
public class Achievement_yoto_yoto_Tests {
    private static final String ID = "yoto-yoto";

    @Test
    public void YotoYotoCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Yoto Yoto", row.name());
        assertEquals("Your Thermal Detonator detonates and makes 1 or more of an opponent's cards lost.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void ADetonationThatMakesTheEchoBaseTrooperLostEarnsItForDarkOnly() {
        var scn = ThermalDetonatorTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ThermalDetonatorTable.ready(scn);

        // Destiny 3, 5 and 6: the Echo Base Trooper's destiny is 3 (so is the Thermal Detonator's), Bossk's is 1.
        ThermalDetonatorTable.detonate(scn, 3, 5, 6);
        scn.DSExpectDecision("Choose card to be lost");
        scn.DSChooseCard(scn.GetLSCard("trooper"));
        scn.PassAllResponses();
        ThermalDetonatorTable.assertDetonatorLost(scn);

        assertEquals(Zone.LOST_PILE, GameUtils.getZoneFromZoneTop(scn.GetLSCard("trooper").getZone()));
        assertTrue(scn.GetDSCard("bossk").getZone().isInPlay());
        awards.AssertEarned(scn.DS, ID);
        assertEquals("Echo Base Trooper", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ADetonationThatMatchesNoCardOfLightsEarnsNothing() {
        var scn = ThermalDetonatorTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ThermalDetonatorTable.ready(scn);

        // Destiny 5, 6 and 7: no card at the site matches; only the Thermal Detonator is lost.
        ThermalDetonatorTable.detonate(scn, 5, 6, 7);
        ThermalDetonatorTable.assertDetonatorLost(scn);

        assertTrue(scn.GetDSCard("bossk").getZone().isInPlay());
        assertTrue(scn.GetLSCard("trooper").getZone().isInPlay());
        awards.AssertNobodyEarned(ID);
    }
}
