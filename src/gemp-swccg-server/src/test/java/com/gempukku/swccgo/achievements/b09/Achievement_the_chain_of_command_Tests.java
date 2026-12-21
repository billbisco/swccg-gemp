package com.gempukku.swccgo.achievements.b09;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * The Chain Of Command (the-chain-of-command), Professions & Droids, 3 points, Generic.
 * Catalog wording: "You have 3 or more generals on table."
 * <p>
 * Changed by Bill 21 Dec 2026: generals only (Imperial Admiralty already covers admirals).
 * <p>
 * Two generals are already on table; the third is deployed from hand, which is when the board is checked. Dark Side
 * has only two non-Virtual generals (General Tagge and General Veers), so Dark's third general here is the Virtual
 * General Nevar.
 */
public class Achievement_the_chain_of_command_Tests {
    private static final String ID = "the-chain-of-command";

    private static VirtualTableScenario table() {
        return B09Table.open(
                new HashMap<>() {{
                    put("dodonna", "1_10");     // General Dodonna
                    put("rieekan", "3_10");     // General Carlist Rieekan
                    put("madine", "8_14");      // General Crix Madine
                }},
                new HashMap<>() {{
                    put("motti", "1_164");      // Admiral Motti
                    put("tagge", "1_178");      // General Tagge
                    put("ozzel", "3_82");       // Admiral Ozzel
                    put("veers", "3_87");       // General Veers
                    put("nevar", "202_10");     // General Nevar (Virtual)
                    put("commander", "2_91");   // Imperial Commander: a commander, neither admiral nor general
                }});
    }

    @Test
    public void TheChainOfCommandCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Chain Of Command", row.name());
        assertEquals("You have 3 or more generals on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void VeersJoiningTaggeAndNevarEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("tagge"), scn.GetDSCard("nevar"));

        B09Table.darkDeploys(scn, scn.GetDSCard("veers"), site, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void OzzelJoiningMottiAndTaggeDoesNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("motti"), scn.GetDSCard("tagge"));

        // Admirals no longer count: General Tagge is the only general.
        B09Table.darkDeploys(scn, scn.GetDSCard("ozzel"), site, 6);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void MadineJoiningDodonnaAndRieekanEarnsItForLightOnly() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("dodonna"), scn.GetLSCard("rieekan"));

        B09Table.lightDeploys(scn, scn.GetLSCard("madine"), site, 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ACommanderAsTheThirdLeaderDoesNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("tagge"), scn.GetDSCard("veers"));

        // Imperial Commander is a commander, not a general: Tagge and Veers are still only 2 generals.
        B09Table.darkDeploys(scn, scn.GetDSCard("commander"), site, 6);

        awards.AssertNobodyEarned(ID);
    }
}
