package com.gempukku.swccgo.achievements.b33;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Blow The Bunker (blow-the-bunker), Battle, 3 points, Light Side.
 * Catalog wording: "Your Explosive Charge makes the cards at its site lost."
 * <p>
 * See {@link BunkerTable}: Dark wins a battle it initiated at Endor: Bunker, and Light's Explosive Charge draws destiny.
 * The near miss draws 4, so only the charge itself is lost.
 */
public class Achievement_blow_the_bunker_Tests {
    private static final String ID = "blow-the-bunker";

    @Test
    public void BlowTheBunkerCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Blow The Bunker", row.name());
        assertEquals("Your Explosive Charge makes the cards at its site lost.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void ExplosiveChargeDestinyFiveEarnsItForLightOnly() {
        var scn = BunkerTable.ready();
        var awards = AchievementRecorder.attach(scn);

        BunkerTable.blowTheBunker(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void ExplosiveChargeDestinyFourDoesNotEarnIt() {
        var scn = BunkerTable.ready();
        var awards = AchievementRecorder.attach(scn);

        BunkerTable.chargeFizzles(scn);

        awards.AssertNobodyEarned(ID);
    }
}
