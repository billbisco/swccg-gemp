package com.gempukku.swccgo.achievements.b04;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * He Doesn't Like You (he-doesnt-like-you), People, 3 points, Dark Side.
 * Catalog wording: "You have Ponda Baba at the Audience Chamber and 2 or more other Aqualish on table."
 * <p>
 * Ponda Baba and one Aqualish wait on table; the second Aqualish is deployed to Tatooine: Marketplace ("on table" means
 * anywhere). Aqualish are power +2 and forfeit +1 while Ponda Baba is at the Audience Chamber.
 */
public class Achievement_he_doesnt_like_you_Tests {
    private static final String ID = "he-doesnt-like-you";

    private static VirtualTableScenario table() {
        return B04Table.open(
                new HashMap<>() {{

                }},
                new HashMap<>() {{
                    put("ponda", "1_190");     // Ponda Baba (Premiere), an Aqualish
                    put("aqualish1", "6_094");     // Aqualish (Jabba's Palace)
                    put("aqualish2", "6_094");
                }});
    }

    @Test
    public void HeDoesntLikeYouCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("He Doesn't Like You", row.name());
        assertEquals("You have Ponda Baba at the Audience Chamber and 2 or more other Aqualish on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void SecondAqualishDeployedWhilePondaBabaIsAtTheAudienceChamberEarnsItForDarkOnly() {
        var scn = table();
        var chamber = B04Table.chamber(scn);
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("ponda"), scn.GetDSCard("aqualish1"));
        awards.AssertNobodyEarned(ID);

        // Aqualish deploys for 3: Ponda Baba at the Audience Chamber, 2 other Aqualish on table.
        B04Table.darkDeploys(scn, scn.GetDSCard("aqualish2"), B04Table.marketplace(scn), 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void PondaBabaAtAnotherSiteDoesNotEarnIt() {
        var scn = table();
        var chamber = B04Table.chamber(scn);
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        // Ponda Baba is at Tatooine: Marketplace, not the Audience Chamber.
        scn.MoveCardsToLocation(B04Table.marketplace(scn), scn.GetDSCard("ponda"));
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("aqualish1"));

        B04Table.darkDeploys(scn, scn.GetDSCard("aqualish2"), chamber, 3);

        awards.AssertNobodyEarned(ID);
    }
}
