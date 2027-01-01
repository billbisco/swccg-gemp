package com.gempukku.swccgo.achievements.b04;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Wretched Hive (wretched-hive), Species, 1 point, Generic.
 * Catalog wording: "You have aliens of 4 or more different species on table."
 * <p>
 * Changed by Bill 21 Dec 2026: anywhere on table (was at Tatooine: Cantina or Mos Eisley), points 3 -&gt; 1. It is the
 * first step of the species progression: Over Six Million Forms Of Communication (6) and Scum And Villainy (8).
 * Each test spreads one player's aliens over Tatooine: Marketplace and Jabba's Palace: Audience Chamber and deploys one
 * more alien to the Marketplace.
 * <p>
 * Advosze and Makurth are each a species of their own (the card title is the species name), so each counts as one
 * species here like any other alien.
 */
public class Achievement_wretched_hive_Tests {
    private static final String ID = "wretched-hive";

    private static VirtualTableScenario table() {
        return B04Table.open(
                new HashMap<>() {{
                    put("chadra", "6_009");     // Chadra-Fan (Jabba's Palace)
                    put("ishi", "6_019");     // Ishi Tib (Jabba's Palace)
                    put("kitonak", "6_023");     // Kitonak (Jabba's Palace)
                    put("snivvian", "6_041");     // Snivvian (Jabba's Palace)
                }},
                new HashMap<>() {{
                    put("rodian1", "2_104");     // Rodian (A New Hope)
                    put("rodian2", "2_104");
                    put("aqualish", "6_094");     // Aqualish (Jabba's Palace)
                    put("chevin", "6_099");     // Chevin (Jabba's Palace)
                    put("abyssin", "6_091");     // Abyssin (Jabba's Palace)
                    put("advosze", "2_082");     // Advosze (A New Hope)
                    put("makurth", "7_189");     // Makurth (Special Edition)
                }});
    }

    @Test
    public void WretchedHiveCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Wretched Hive", row.name());
        assertEquals("You have aliens of 4 or more different species on table.", row.description());
        assertEquals(1, row.points());
        assertEquals("Species", row.group());
        assertEquals("Generic", row.side());
    }

    /** Starts the game (with the Audience Chamber on table). */
    private static VirtualTableScenario started() {
        var scn = table();
        B04Table.start(scn);
        return scn;
    }

    @Test
    public void FourthSpeciesDeployedToTheCantinaEarnsItForDarkOnly() {
        var scn = started();
        var site = B04Table.marketplace(scn);
        var chamber = B04Table.chamber(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("rodian1"), scn.GetDSCard("aqualish"));
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("chevin"));
        awards.AssertNobodyEarned(ID);

        // The Abyssin deploys for 2: Rodian, Aqualish, Chevin and Abyssin on table, at two sites.
        B04Table.darkDeploys(scn, scn.GetDSCard("abyssin"), site, 2);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void FourthSpeciesDeployedToTheCantinaEarnsItForLightOnly() {
        var scn = started();
        var site = B04Table.marketplace(scn);
        var chamber = B04Table.chamber(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("chadra"), scn.GetLSCard("ishi"));
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("kitonak"));

        // The Snivvian deploys for 2: Chadra-Fan, Ishi Tib, Kitonak and Snivvian on table.
        B04Table.lightDeploys(scn, scn.GetLSCard("snivvian"), site, 2);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ASecondRodianMakesOnlyThreeSpecies() {
        var scn = started();
        var site = B04Table.marketplace(scn);
        var chamber = B04Table.chamber(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("rodian1"), scn.GetDSCard("aqualish"));
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("chevin"));

        // A second Rodian deploys for 2: 4 aliens, but only 3 species.
        B04Table.darkDeploys(scn, scn.GetDSCard("rodian2"), site, 2);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void AdvoszeAndMakurthEachCarryTheirOwnSpecies() {
        var scn = table();

        assertEquals(Species.ADVOSZE, scn.GetDSCard("advosze").getBlueprint().getSpecies());
        assertEquals(Species.MAKURTH, scn.GetDSCard("makurth").getBlueprint().getSpecies());
    }

    @Test
    public void AnAdvoszeIsTheFourthSpecies() {
        var scn = started();
        var site = B04Table.marketplace(scn);
        var chamber = B04Table.chamber(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("rodian1"), scn.GetDSCard("aqualish"));
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("chevin"));
        awards.AssertNobodyEarned(ID);

        // The Advosze deploys for 3: Rodian, Aqualish, Chevin and Advosze on table.
        B04Table.darkDeploys(scn, scn.GetDSCard("advosze"), site, 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AMakurthIsTheFourthSpecies() {
        var scn = started();
        var site = B04Table.marketplace(scn);
        var chamber = B04Table.chamber(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("rodian1"), scn.GetDSCard("aqualish"));
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("chevin"));
        awards.AssertNobodyEarned(ID);

        // The Makurth deploys for 2: Rodian, Aqualish, Chevin and Makurth on table.
        B04Table.darkDeploys(scn, scn.GetDSCard("makurth"), site, 2);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void RodianAdvoszeAndMakurthWithASecondRodianMakeOnlyThreeSpecies() {
        var scn = started();
        var site = B04Table.marketplace(scn);
        var chamber = B04Table.chamber(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("rodian1"), scn.GetDSCard("advosze"));
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("makurth"));

        // A second Rodian deploys for 2: 4 aliens, but only 3 species (Rodian, Advosze, Makurth).
        B04Table.darkDeploys(scn, scn.GetDSCard("rodian2"), site, 2);

        awards.AssertNobodyEarned(ID);
    }
}
