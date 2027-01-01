package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.logic.GameUtils;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Lost In The Blast (lost-in-the-blast), Battle, 1 point, Light Side. The inverse row of Yoto Yoto.
 * Catalog wording: "An opponent's Thermal Detonator makes 1 or more of your cards lost."
 * <p>
 * Played with real cards in {@link ThermalDetonatorTable}: Bossk's Thermal Detonator draws three destiny at the
 * Marketplace; a 3 makes Light's Echo Base Trooper (destiny 3) lost.
 */
public class Achievement_lost_in_the_blast_Tests {
    private static final String ID = "lost-in-the-blast";

    @Test
    public void LostInTheBlastCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Lost In The Blast", row.name());
        assertEquals("An opponent's Thermal Detonator makes 1 or more of your cards lost.", row.description());
        assertEquals(1, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void TheEchoBaseTrooperLostToTheDetonatorEarnsItForLightOnly() {
        var scn = ThermalDetonatorTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ThermalDetonatorTable.ready(scn);

        // Destiny 3, 5 and 6: the Echo Base Trooper's destiny is 3 (so is the Thermal Detonator's).
        ThermalDetonatorTable.detonate(scn, 3, 5, 6);
        scn.DSExpectDecision("Choose card to be lost");
        scn.DSChooseCard(scn.GetLSCard("trooper"));
        scn.PassAllResponses();
        ThermalDetonatorTable.assertDetonatorLost(scn);

        assertEquals(Zone.LOST_PILE, GameUtils.getZoneFromZoneTop(scn.GetLSCard("trooper").getZone()));
        awards.AssertEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ADetonationThatMissesTheEchoBaseTrooperEarnsNothing() {
        var scn = ThermalDetonatorTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ThermalDetonatorTable.ready(scn);

        // Destiny 5, 6 and 7: nothing at the site matches.
        ThermalDetonatorTable.detonate(scn, 5, 6, 7);
        ThermalDetonatorTable.assertDetonatorLost(scn);

        assertTrue(scn.GetLSCard("trooper").getZone().isInPlay());
        awards.AssertNobodyEarned(ID);
    }
}
