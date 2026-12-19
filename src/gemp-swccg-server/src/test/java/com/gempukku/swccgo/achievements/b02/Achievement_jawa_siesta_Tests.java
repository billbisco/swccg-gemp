package com.gempukku.swccgo.achievements.b02;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Jawa Siesta (jawa-siesta), People, 3 points, Generic.
 * Catalog wording: "Your Kalit's Jawa Siesta or your Wittin's Jawa Pack is on table doubled while you have 4 or more
 * Jawas on table."
 * <p>
 * Kalit: "Your Jawa Siesta is not unique, is doubled ..."; Wittin does the same for Jawa Pack. Each test has the
 * Effect on its owner's side of the table and 3 Jawas at Dark's Tatooine: Marketplace; the 4th Jawa (Kalit or Wittin,
 * or Aved Luun for the near miss) is deployed there. GEMP doubles the one Effect (all your Jawas forfeit +2).
 */
public class Achievement_jawa_siesta_Tests {
    private static final String ID = "jawa-siesta";

    private static VirtualTableScenario table() {
        return B02Table.open(
                new HashMap<>() {{
                    put("siesta", "1_051");     // Jawa Siesta
                    put("jawa1", "1_012");
                    put("jawa2", "1_012");
                    put("jawa3", "1_012");
                    put("kalit", "6_022");
                    put("aved", "6_005");       // Aved Luun
                }},
                new HashMap<>() {{
                    put("pack", "1_219");       // Jawa Pack
                    put("jawa1", "1_182");
                    put("jawa2", "1_182");
                    put("jawa3", "1_182");
                    put("wittin", "6_135");
                }});
    }

    @Test
    public void JawaSiestaCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Jawa Siesta", row.name());
        assertEquals("Your Kalit's Jawa Siesta or your Wittin's Jawa Pack is on table doubled while you have 4 or more Jawas on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void KalitDoublingJawaSiestaWithFourJawasEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var jawa1 = scn.GetLSCard("jawa1");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("siesta"));
        scn.MoveCardsToLocation(marketplace, jawa1, scn.GetLSCard("jawa2"), scn.GetLSCard("jawa3"));
        // Jawa Siesta alone: forfeit 1 + 1.
        assertEquals(2, scn.GetForfeit(jawa1), 0.001);

        B02Table.lightDeploys(scn, scn.GetLSCard("kalit"), marketplace, 6);
        // Doubled by Kalit: forfeit 1 + 2.
        assertEquals(3, scn.GetForfeit(jawa1), 0.001);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void WittinDoublingJawaPackWithFourJawasEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var jawa1 = scn.GetDSCard("jawa1");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("pack"));
        scn.MoveCardsToLocation(marketplace, jawa1, scn.GetDSCard("jawa2"), scn.GetDSCard("jawa3"));

        B02Table.darkDeploys(scn, scn.GetDSCard("wittin"), marketplace, 6);
        // Doubled by Wittin: forfeit 1 + 2.
        assertEquals(3, scn.GetForfeit(jawa1), 0.001);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void FourJawasWithJawaSiestaButNoKalitDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var jawa1 = scn.GetLSCard("jawa1");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("siesta"));
        scn.MoveCardsToLocation(marketplace, jawa1, scn.GetLSCard("jawa2"), scn.GetLSCard("jawa3"));

        // Aved Luun is the 4th Jawa, but nothing doubles Jawa Siesta.
        B02Table.lightDeploys(scn, scn.GetLSCard("aved"), marketplace, 6);
        assertEquals(2, scn.GetForfeit(jawa1), 0.001);

        awards.AssertNobodyEarned(ID);
        awards.AssertEarned(scn.LS, "scavengers");
    }

    @Test
    public void KalitDoublingJawaSiestaWithOnlyThreeJawasDoesNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var jawa1 = scn.GetLSCard("jawa1");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("siesta"));
        scn.MoveCardsToLocation(marketplace, jawa1, scn.GetLSCard("jawa2"));

        // Kalit + 2 Jawas = 3 Jawas: Jawa Siesta is doubled, but one Jawa short.
        B02Table.lightDeploys(scn, scn.GetLSCard("kalit"), marketplace, 6);
        assertEquals(3, scn.GetForfeit(jawa1), 0.001);
        assertTrue(scn.GetLSCard("siesta").getZone().isInPlay());

        awards.AssertNobodyEarned(ID);
    }
}
