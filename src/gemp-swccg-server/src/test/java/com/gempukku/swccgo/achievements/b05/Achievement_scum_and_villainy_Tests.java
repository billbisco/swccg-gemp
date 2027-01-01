package com.gempukku.swccgo.achievements.b05;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Scum And Villainy (scum-and-villainy), Species, 5 points, Generic.
 * Catalog wording: "You have aliens of 8 or more different species on table."
 * <p>
 * Changed by Bill 21 Dec 2026: species only, on table, no "2 of each" (was 2 or more characters of each of 5 groups,
 * species or professions). The top of the species progression: Wretched Hive (4), Over Six Million Forms Of
 * Communication (6), this row (8).
 * Reachable with Decipher cards alone: Dark's court here is all Jabba's Palace (Jabba The Hutt, Bib Fortuna, Gamorrean
 * Guard, Nikto, Weequay Guard, Ephant Mon, Ree-Yees) plus a Rodian (A New Hope); Light's is Jabba's Palace too (Ishi
 * Tib, Kitonak, Max Rebo, Snivvian, Chadra-Fan, Ithorian) plus a Jawa (Premiere) and a Bothan Spy (Special Edition).
 * Seven wait on table at Dark's Tatooine: Marketplace and Light's Cloud City: Chasm Walkway; the 8th is deployed to the
 * Marketplace from hand, which is when the board is checked.
 */
public class Achievement_scum_and_villainy_Tests {
    private static final String ID = "scum-and-villainy";

    private static VirtualTableScenario table() {
        return B05Table.open(
                new HashMap<>() {{
                    put("ishi", "6_19"); // Ishi Tib (Ishi Tib)
                    put("kitonak", "6_23"); // Kitonak
                    put("rebo", "6_28"); // Max Rebo (Ortolan)
                    put("snivvian", "6_41"); // Snivvian
                    put("chadra", "6_9"); // Chadra-Fan
                    put("ithorian", "6_20"); // Ithorian
                    put("bothan", "7_5"); // Bothan Spy (Bothan)
                    put("jawa", "1_12"); // Jawa
                }},
                new HashMap<>() {{
                    put("jabba", "6_109"); // Jabba The Hutt (Hutt)
                    put("bib", "6_98"); // Bib Fortuna (Twi'lek)
                    put("guard", "6_105"); // Gamorrean Guard (Gamorrean)
                    put("nikto", "6_115"); // Nikto
                    put("weequay", "6_130"); // Weequay Guard (Weequay)
                    put("ephant", "6_101"); // Ephant Mon (Chevin)
                    put("reeyees", "6_121"); // Ree-Yees (Gran)
                    put("rodian1", "2_104"); // Rodian
                    put("rodian2", "2_104"); // Rodian
                }});
    }

    @Test
    public void ScumAndVillainyCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Scum And Villainy", row.name());
        assertEquals("You have aliens of 8 or more different species on table.", row.description());
        assertEquals(5, row.points());
        assertEquals("Species", row.group());
        assertEquals("Generic", row.side());
    }

    /** Dark's Jabba, Bib Fortuna, Gamorrean Guard and Nikto at the Marketplace; Weequay Guard, Ephant Mon and {@code seventh} at the Chasm Walkway. */
    private static void darkSevenAliensOnTable(VirtualTableScenario scn, String seventh) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jabba"), scn.GetDSCard("bib"), scn.GetDSCard("guard"), scn.GetDSCard("nikto"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("weequay"), scn.GetDSCard("ephant"), scn.GetDSCard(seventh));
    }

    @Test
    public void EighthSpeciesDeployedEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        darkSevenAliensOnTable(scn, "reeyees");
        awards.AssertNobodyEarned(ID);

        // Hutt, Twi'lek, Gamorrean, Nikto, Weequay, Chevin, Gran and now Rodian: 8 species on table.
        B05Table.darkDeploys(scn, scn.GetDSCard("rodian1"), scn.GetDSStartingLocation(), 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
        // 8 species are also 6: Over Six Million Forms Of Communication comes with it, once.
        assertEquals(1, awards.Count(scn.DS, "over-six-million-forms-of-communication"));
    }

    @Test
    public void EighthSpeciesDeployedEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("ishi"), scn.GetLSCard("kitonak"), scn.GetLSCard("rebo"), scn.GetLSCard("snivvian"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("chadra"), scn.GetLSCard("ithorian"), scn.GetLSCard("bothan"));
        awards.AssertNobodyEarned(ID);

        // Ishi Tib, Kitonak, Ortolan, Snivvian, Chadra-Fan, Ithorian, Bothan and now Jawa: 8 species.
        B05Table.lightDeploys(scn, scn.GetLSCard("jawa"), scn.GetDSStartingLocation(), 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ASecondRodianMakesOnlySevenSpecies() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        darkSevenAliensOnTable(scn, "rodian1");

        // A second Rodian: 8 aliens, but only 7 species. 6 or more is enough for the 3-point row.
        B05Table.darkDeploys(scn, scn.GetDSCard("rodian2"), scn.GetDSStartingLocation(), 6);

        awards.AssertNobodyEarned(ID);
        awards.AssertEarned(scn.DS, "over-six-million-forms-of-communication");
    }
}
