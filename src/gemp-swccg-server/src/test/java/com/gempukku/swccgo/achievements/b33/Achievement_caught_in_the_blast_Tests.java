package com.gempukku.swccgo.achievements.b33;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Caught In The Blast (caught-in-the-blast), Battle, 1 point, Dark Side. The inverse row of Blow The Bunker.
 * Catalog wording: "An opponent's Explosive Charge makes your cards lost."
 * <p>
 * See {@link BunkerTable}: Dark wins a battle it initiated at Endor: Bunker, and Light's Explosive Charge draws destiny.
 * Dark's three Stormtroopers are lost with everything else there. The near miss draws 4, so only the charge is lost.
 */
public class Achievement_caught_in_the_blast_Tests {
    private static final String ID = "caught-in-the-blast";

    @Test
    public void CaughtInTheBlastCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Caught In The Blast", row.name());
        assertEquals("An opponent's Explosive Charge makes your cards lost.", row.description());
        assertEquals(1, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void StormtroopersLostToTheExplosiveChargeEarnItForDarkOnly() {
        var scn = BunkerTable.ready();
        var awards = AchievementRecorder.attach(scn);

        BunkerTable.blowTheBunker(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        // Three Stormtroopers lost to one blast: reported once.
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void ExplosiveChargeDestinyFourDoesNotEarnIt() {
        var scn = BunkerTable.ready();
        var awards = AchievementRecorder.attach(scn);

        BunkerTable.chargeFizzles(scn);

        awards.AssertNobodyEarned(ID);
    }
}
