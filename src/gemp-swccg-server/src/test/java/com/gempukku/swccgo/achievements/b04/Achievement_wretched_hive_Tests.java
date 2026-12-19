package com.gempukku.swccgo.achievements.b04;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Wretched Hive (wretched-hive), People, 3 points, Generic.
 * Catalog wording: "You have aliens of 4 or more different species at Tatooine: Cantina or Tatooine: Mos Eisley."
 * <p>
 * Dark's Tatooine: Cantina is put on table next to the other sites. Each test fills it with aliens of one player and
 * deploys one more alien there.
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
                    put("cantina", "1_290");     // Tatooine: Cantina (Dark, Premiere)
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
        assertEquals("You have aliens of 4 or more different species at Tatooine: Cantina or Tatooine: Mos Eisley.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Generic", row.side());
    }

    /** Starts the game with the Cantina on table. */
    private static VirtualTableScenario cantinaTable() {
        var scn = table();
        B04Table.start(scn);
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        return scn;
    }

    @Test
    public void FourthSpeciesDeployedToTheCantinaEarnsItForDarkOnly() {
        var scn = cantinaTable();
        var cantina = scn.GetDSCard("cantina");
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(cantina, scn.GetDSCard("rodian1"), scn.GetDSCard("aqualish"), scn.GetDSCard("chevin"));
        awards.AssertNobodyEarned(ID);

        // The Abyssin deploys for 2: Rodian, Aqualish, Chevin and Abyssin at the Cantina.
        B04Table.darkDeploys(scn, scn.GetDSCard("abyssin"), cantina, 2);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void FourthSpeciesDeployedToTheCantinaEarnsItForLightOnly() {
        var scn = cantinaTable();
        var cantina = scn.GetDSCard("cantina");
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("chadra"), scn.GetLSCard("ishi"), scn.GetLSCard("kitonak"));

        // The Snivvian deploys for 2: Chadra-Fan, Ishi Tib, Kitonak and Snivvian at the Cantina.
        B04Table.lightDeploys(scn, scn.GetLSCard("snivvian"), cantina, 2);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ASecondRodianMakesOnlyThreeSpecies() {
        var scn = cantinaTable();
        var cantina = scn.GetDSCard("cantina");
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(cantina, scn.GetDSCard("rodian1"), scn.GetDSCard("aqualish"), scn.GetDSCard("chevin"));

        // A second Rodian deploys for 2: 4 aliens, but only 3 species.
        B04Table.darkDeploys(scn, scn.GetDSCard("rodian2"), cantina, 2);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void FourSpeciesAtAnotherSiteDoNotEarnIt() {
        var scn = cantinaTable();
        var site = B04Table.marketplace(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("rodian1"), scn.GetDSCard("aqualish"), scn.GetDSCard("chevin"));

        // The Abyssin deploys for 2 to Tatooine: Marketplace, which is not the Cantina or Mos Eisley.
        B04Table.darkDeploys(scn, scn.GetDSCard("abyssin"), site, 2);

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
        var scn = cantinaTable();
        var cantina = scn.GetDSCard("cantina");
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(cantina, scn.GetDSCard("rodian1"), scn.GetDSCard("aqualish"), scn.GetDSCard("chevin"));
        awards.AssertNobodyEarned(ID);

        // The Advosze deploys for 3: Rodian, Aqualish, Chevin and Advosze at the Cantina.
        B04Table.darkDeploys(scn, scn.GetDSCard("advosze"), cantina, 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AMakurthIsTheFourthSpecies() {
        var scn = cantinaTable();
        var cantina = scn.GetDSCard("cantina");
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(cantina, scn.GetDSCard("rodian1"), scn.GetDSCard("aqualish"), scn.GetDSCard("chevin"));
        awards.AssertNobodyEarned(ID);

        // The Makurth deploys for 2: Rodian, Aqualish, Chevin and Makurth at the Cantina.
        B04Table.darkDeploys(scn, scn.GetDSCard("makurth"), cantina, 2);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void RodianAdvoszeAndMakurthWithASecondRodianMakeOnlyThreeSpecies() {
        var scn = cantinaTable();
        var cantina = scn.GetDSCard("cantina");
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(cantina, scn.GetDSCard("rodian1"), scn.GetDSCard("advosze"), scn.GetDSCard("makurth"));

        // A second Rodian deploys for 2: 4 aliens, but only 3 species (Rodian, Advosze, Makurth).
        B04Table.darkDeploys(scn, scn.GetDSCard("rodian2"), cantina, 2);

        awards.AssertNobodyEarned(ID);
    }
}
