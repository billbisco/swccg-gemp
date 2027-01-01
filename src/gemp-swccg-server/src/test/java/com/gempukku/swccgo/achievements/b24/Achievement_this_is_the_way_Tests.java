package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * This Is The Way (this-is-the-way), Plays, 3 points, Dark Side.
 * Catalog wording: "Your character wears Mandalorian Armor and carries a Jet Pack at once."
 * <p>
 * Played with real cards in {@link LoadoutTable}: Bossk (an alien) wears Mandalorian Armor and gets a Jet Pack. GEMP
 * lets one alien carry both devices (only their use is limited each turn).
 */
public class Achievement_this_is_the_way_Tests {
    private static final String ID = "this-is-the-way";

    @Test
    public void ThisIsTheWayCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("This Is The Way", row.name());
        assertEquals("Your character wears Mandalorian Armor and carries a Jet Pack at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void AJetPackOnBosskInMandalorianArmorEarnsItForDarkOnly() {
        var scn = LoadoutTable.table();
        var awards = AchievementRecorder.attach(scn);
        var bossk = scn.GetDSCard("bossk");
        LoadoutTable.carrying(scn, bossk, scn.GetDSCard("armor"));

        LoadoutTable.darkDeploysOn(scn, scn.GetDSCard("jetPack"), bossk);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("Bossk", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheArmorAndTheJetPackOnTwoCharactersEarnNothing() {
        var scn = LoadoutTable.table();
        var awards = AchievementRecorder.attach(scn);
        var bossk = scn.GetDSCard("bossk");
        LoadoutTable.carrying(scn, scn.GetDSCard("dengar"), scn.GetDSCard("armor"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bossk);

        // Dengar wears the armor; the Jet Pack goes on Bossk.
        LoadoutTable.darkDeploysOn(scn, scn.GetDSCard("jetPack"), bossk);

        awards.AssertNobodyEarned(ID);
    }
}
