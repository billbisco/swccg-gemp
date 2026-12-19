package com.gempukku.swccgo.achievements.b03;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Favor Of The Court (favor-of-the-court), People, 5 points, Generic.
 * Catalog wording: "You have 3 or more different leaders at the Audience Chamber whose game text there boosts a group
 * (such as Kabe, Momaw Nadon or Ponda Baba), each with 1 or more other characters of its group on table."
 * <p>
 * Light: Kabe with a Chadra-Fan, Momaw Nadon with an Ithorian, and Droopy McCool, whose Kitonak is deployed last.
 * Dark: Myo with an Abyssin, Ephant Mon with a Chevin, and Bossk, whose Trandoshan is deployed last. The leaders stand at
 * Jabba's Palace: Audience Chamber; their group members wait at Tatooine: Marketplace ("on table" means anywhere).
 */
public class Achievement_favor_of_the_court_Tests {
    private static final String ID = "favor-of-the-court";

    private static VirtualTableScenario table() {
        return B03Table.open(
                new HashMap<>() {{
                    put("kabe", "1_014");       // Kabe (Premiere): Chadra-Fans
                    put("chadrafan", "6_009");
                    put("momaw", "1_020");      // Momaw Nadon (Premiere): Ithorians
                    put("ithorian", "6_020");
                    put("droopy", "6_011");     // Droopy McCool (Jabba's Palace): Kitonaks
                    put("kitonak", "6_023");
                    put("rebel", "1_028");      // Rebel Trooper: in no leader's group
                }},
                new HashMap<>() {{
                    put("myo", "1_189");        // Myo (Premiere): Abyssins
                    put("abyssin", "6_091");
                    put("ephant", "6_101");     // Ephant Mon (Jabba's Palace): Chevins
                    put("chevin", "6_099");
                    put("bossk", "4_092");      // Bossk (Dagobah): Trandoshans
                    put("trandoshan", "6_126");
                }});
    }

    @Test
    public void FavorOfTheCourtCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Favor Of The Court", row.name());
        assertEquals("You have 3 or more different leaders at the Audience Chamber whose game text there boosts a group (such as Kabe, Momaw Nadon or Ponda Baba), each with 1 or more other characters of its group on table.", row.description());
        assertEquals(5, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void KitonakDeployedForTheThirdLightLeaderEarnsItForLightOnly() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        var marketplace = B03Table.marketplace(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("kabe"), scn.GetLSCard("momaw"), scn.GetLSCard("droopy"));
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("chadrafan"), scn.GetLSCard("ithorian"));
        awards.AssertNobodyEarned(ID);

        // Kitonak deploys for 2: Kabe, Momaw Nadon and Droopy McCool each have 1 of their group on table.
        B03Table.lightDeploys(scn, scn.GetLSCard("kitonak"), marketplace, 2);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TrandoshanDeployedForTheThirdDarkLeaderEarnsItForDarkOnly() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        var marketplace = B03Table.marketplace(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("myo"), scn.GetDSCard("ephant"), scn.GetDSCard("bossk"));
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("abyssin"), scn.GetDSCard("chevin"));

        // Trandoshan deploys for 3: Myo, Ephant Mon and Bossk each have 1 of their group on table.
        B03Table.darkDeploys(scn, scn.GetDSCard("trandoshan"), marketplace, 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheThirdLeaderAtAnotherSiteDoesNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        var marketplace = B03Table.marketplace(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        // Droopy McCool is at Tatooine: Marketplace, not the Audience Chamber: only 2 leaders there.
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("kabe"), scn.GetLSCard("momaw"));
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("droopy"), scn.GetLSCard("chadrafan"), scn.GetLSCard("ithorian"));

        B03Table.lightDeploys(scn, scn.GetLSCard("kitonak"), marketplace, 2);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ThreeLeadersWithOneOfThemAloneDoNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        var marketplace = B03Table.marketplace(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("kabe"), scn.GetLSCard("momaw"), scn.GetLSCard("droopy"));
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("chadrafan"), scn.GetLSCard("ithorian"));

        // Rebel Trooper deploys for 1: Droopy McCool still has no other Kitonak on table.
        B03Table.lightDeploys(scn, scn.GetLSCard("rebel"), marketplace, 1);

        awards.AssertNobodyEarned(ID);
    }
}
