package com.gempukku.swccgo.achievements.b10;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Jawa Trading Party (jawa-trading-party), Battle, 3 points, Generic.
 * Catalog wording: "You win a battle at a Tatooine site with your sandcrawler and 3 or more of your Jawas."
 * <p>
 * Battles at Tatooine: Marketplace without battle destiny. Light's Sandcrawler (1_150, power 3) is driven by Han Solo
 * (1_11); Dark's Sandcrawler (1_309) by an Imperial Pilot (1_180). Jawas (1_12 / 1_182) are power 1. A Sandcrawler is
 * enclosed, so the characters inside add no power, but a Jawa riding inside still counts as one of your Jawas there.
 */
public class Achievement_jawa_trading_party_Tests {
    private static final String ID = "jawa-trading-party";

    private static VirtualTableScenario table() {
        return B10Table.open(
                new HashMap<>() {{
                    put("crawler", "1_150");
                    put("han", "1_11");
                    put("jawa1", "1_12");
                    put("jawa2", "1_12");
                    put("jawa3", "1_12");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("crawler", "1_309");
                    put("pilot", "1_180");
                    put("jawa1", "1_182");
                    put("jawa2", "1_182");
                    put("jawa3", "1_182");
                    put("trooper", "1_194");
                }});
    }

    @Test
    public void JawaTradingPartyCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Jawa Trading Party", row.name());
        assertEquals("You win a battle at a Tatooine site with your sandcrawler and 3 or more of your Jawas.", row.description());
        assertEquals(3, row.points());
        assertEquals("Vehicles", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void SandcrawlerAndThreeJawasWinningEarnItForLightOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("crawler"), scn.GetLSCard("jawa1"), scn.GetLSCard("jawa2"),
                scn.GetLSCard("jawa3"), scn.GetDSCard("trooper"));
        scn.BoardAsPilot(scn.GetLSCard("crawler"), scn.GetLSCard("han"));

        // Sandcrawler 3 + 1 + 1 + 1 = 6 against 1: Dark owes 5.
        B10Table.lightBattlesAndWins(scn, site, 5);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void SandcrawlerWithAJawaAboardAndTwoBesideItWinningEarnItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("crawler"), scn.GetDSCard("jawa1"), scn.GetDSCard("jawa2"),
                scn.GetLSCard("rebel"));
        scn.BoardAsPilot(scn.GetDSCard("crawler"), scn.GetDSCard("pilot"));
        scn.BoardAsPassenger(scn.GetDSCard("crawler"), scn.GetDSCard("jawa3"));

        // Sandcrawler 3 + 1 + 1 = 5 against 1 (the Jawa inside adds no power): Light owes 4.
        B10Table.darkBattlesAndWins(scn, site, 4);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void SandcrawlerAndTwoJawasWinningDoNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("crawler"), scn.GetLSCard("jawa1"), scn.GetLSCard("jawa2"),
                scn.GetDSCard("trooper"));
        scn.BoardAsPilot(scn.GetLSCard("crawler"), scn.GetLSCard("han"));

        // Sandcrawler 3 + 1 + 1 = 5 against 1: Dark owes 4, with only 2 Jawas.
        B10Table.lightBattlesAndWins(scn, site, 4);

        awards.AssertNobodyEarned(ID);
    }
}
