package com.gempukku.swccgo.achievements.b31;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Just Like Beggar's Canyon Back Home (just-like-beggars-canyon-back-home), Ships and places, 5 points, Generic.
 * Catalog wording: "Your character adds 5 or more to the power of a starship or vehicle it pilots."
 * <p>
 * Played with real cards in {@link PilotTable}. Dark: Vader in Vader's Custom TIE adds 4; Baniss Keeg on him adds 1: 5.
 * Light: Luke in Red 5 adds 3; Ellorrs Madak on him adds 1, and 2 more while Leslomy Tacema is at the Audience Chamber: 6.
 * Near miss: Ellorrs Madak on Luke without Leslomy (4).
 */
public class Achievement_just_like_beggars_canyon_back_home_Tests {
    private static final String ID = "just-like-beggars-canyon-back-home";

    @Test
    public void JustLikeBeggarsCanyonBackHomeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Just Like Beggar's Canyon Back Home", row.name());
        assertEquals("Your character adds 5 or more to the power of a starship or vehicle it pilots.", row.description());
        assertEquals(5, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void BanissKeegOnVaderInHisCustomTieEarnsItForDarkOnly() {
        var scn = PilotTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        PilotTable.vaderInCustomTie(scn);
        int power = scn.GetPower(scn.GetDSCard("customtie"));

        // Vader adds 4, Baniss Keeg 1 more: 5.
        PilotTable.darkDeploysBanissOnVader(scn);

        assertEquals(power + 1, scn.GetPower(scn.GetDSCard("customtie")));
        awards.AssertEarned(scn.DS, ID);
        assertEquals("Darth Vader +5 to Vader's Custom TIE", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void EllorrsMadakOnLukeWithLeslomyAtTheAudienceChamberEarnsItForLightOnly() {
        var scn = PilotTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        PilotTable.lukeInRed5(scn);
        scn.MoveLocationToTable(scn.GetLSCard("chamber"));
        scn.MoveCardsToLocation(scn.GetLSCard("chamber"), scn.GetLSCard("leslomy"));
        int power = scn.GetPower(scn.GetLSCard("red5"));

        // Luke adds 3, Ellorrs Madak 1 + 2 (Leslomy at the Audience Chamber): 6.
        PilotTable.lightDeploysEllorrsOnLuke(scn);

        assertEquals(power + 3, scn.GetPower(scn.GetLSCard("red5")));
        awards.AssertEarned(scn.LS, ID);
        assertEquals("Luke Skywalker +6 to Red 5", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void EllorrsMadakOnLukeWithoutLeslomyEarnsNothing() {
        var scn = PilotTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        PilotTable.lukeInRed5(scn);

        // Luke adds 3, Ellorrs Madak 1: 4.
        PilotTable.lightDeploysEllorrsOnLuke(scn);

        awards.AssertEarned(scn.LS, "the-best-star-pilot-in-the-galaxy");
        awards.AssertNobodyEarned(ID);
    }
}
