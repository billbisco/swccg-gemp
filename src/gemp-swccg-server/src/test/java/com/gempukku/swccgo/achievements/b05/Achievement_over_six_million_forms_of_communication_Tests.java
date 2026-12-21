package com.gempukku.swccgo.achievements.b05;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Over Six Million Forms Of Communication (over-six-million-forms-of-communication), Species, 3 points, Generic.
 * Catalog wording: "You have aliens of 6 or more different species on table."
 * <p>
 * Changed by Bill 21 Dec 2026: species only, on table, no "2 of each" (was 2 or more characters of each of 3 groups,
 * species or professions). The species progression: Wretched Hive (4), this row (6), Scum And Villainy (8).
 * The first aliens wait at Dark's Tatooine: Marketplace and Light's Cloud City: Chasm Walkway; the last one is deployed
 * to the Marketplace from hand, which is when the board is checked. Species come from the printed species line;
 * Makurth is a species of its own. Rebel Trooper is an Alderaanian but a Rebel, not an alien; Stormtrooper has no
 * species.
 */
public class Achievement_over_six_million_forms_of_communication_Tests {
    private static final String ID = "over-six-million-forms-of-communication";

    private static VirtualTableScenario table() {
        return B05Table.open(
                new HashMap<>() {{
                    put("jawa", "1_12"); // Jawa
                    put("ithorian", "6_20"); // Ithorian
                    put("kitonak", "6_23"); // Kitonak
                    put("bothan", "7_5"); // Bothan Spy (Bothan)
                    put("snivvian", "6_41"); // Snivvian
                    put("chadra", "6_9"); // Chadra-Fan
                    put("rebel", "1_28"); // Rebel Trooper (Alderaanian, a Rebel, not an alien)
                }},
                new HashMap<>() {{
                    put("jawa", "1_182"); // Jawa
                    put("tusken", "1_196"); // Tusken Raider
                    put("makurth", "7_189"); // Makurth
                    put("guard", "6_105"); // Gamorrean Guard
                    put("whiphid", "6_134"); // Whiphid
                    put("rodian1", "2_104"); // Rodian
                    put("rodian2", "2_104"); // Rodian
                    put("trooper", "1_194"); // Stormtrooper (no species)
                }});
    }

    @Test
    public void OverSixMillionFormsOfCommunicationCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Over Six Million Forms Of Communication", row.name());
        assertEquals("You have aliens of 6 or more different species on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Generic", row.side());
    }

    /** Dark's Jawa, Tusken Raider and Makurth at the Marketplace; Gamorrean Guard and {@code fifth} at the Chasm Walkway. */
    private static void darkFiveAliensOnTable(VirtualTableScenario scn, String fifth) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jawa"), scn.GetDSCard("tusken"), scn.GetDSCard("makurth"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("guard"), scn.GetDSCard(fifth));
    }

    @Test
    public void SixthSpeciesDeployedEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        darkFiveAliensOnTable(scn, "whiphid");
        awards.AssertNobodyEarned(ID);

        // Jawa, Tusken Raider, Makurth, Gamorrean, Whiphid and now Rodian: 6 species on table, at two sites.
        B05Table.darkDeploys(scn, scn.GetDSCard("rodian1"), scn.GetDSStartingLocation(), 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
        awards.AssertNobodyEarned("scum-and-villainy");
    }

    @Test
    public void SixthSpeciesDeployedEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("jawa"), scn.GetLSCard("ithorian"), scn.GetLSCard("kitonak"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("bothan"), scn.GetLSCard("snivvian"));
        awards.AssertNobodyEarned(ID);

        // Jawa, Ithorian, Kitonak, Bothan, Snivvian and now Chadra-Fan: 6 species.
        B05Table.lightDeploys(scn, scn.GetLSCard("chadra"), scn.GetDSStartingLocation(), 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ASecondRodianMakesOnlyFiveSpecies() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        darkFiveAliensOnTable(scn, "rodian1");

        // A second Rodian: 6 aliens, but only 5 species (Jawa, Tusken Raider, Makurth, Gamorrean, Rodian).
        B05Table.darkDeploys(scn, scn.GetDSCard("rodian2"), scn.GetDSStartingLocation(), 6);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void AStormtrooperIsNotASixthSpecies() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        darkFiveAliensOnTable(scn, "whiphid");

        // A Stormtrooper (no species): still 5 species.
        B05Table.darkDeploys(scn, scn.GetDSCard("trooper"), scn.GetDSStartingLocation(), 6);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ARebelTrooperIsNotAnAlien() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("jawa"), scn.GetLSCard("ithorian"), scn.GetLSCard("kitonak"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("bothan"), scn.GetLSCard("snivvian"));

        // The Rebel Trooper's species line says Alderaanian, but it is a Rebel, not an alien: still 5 alien species.
        B05Table.lightDeploys(scn, scn.GetLSCard("rebel"), scn.GetDSStartingLocation(), 6);

        awards.AssertNobodyEarned(ID);
    }
}
