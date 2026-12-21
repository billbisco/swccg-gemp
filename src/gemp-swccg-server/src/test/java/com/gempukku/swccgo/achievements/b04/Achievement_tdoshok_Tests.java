package com.gempukku.swccgo.achievements.b04;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * T'doshok (tdoshok), Species, 3 points, Dark Side.
 * Catalog wording: "You win a battle in which your Bossk or Trandoshan takes part against an opponent's Wookiee or a character with a bounty on it."
 * <p>
 * Changed by Bill 21 Dec 2026: a character with a bounty on it counts as well as a Wookiee.
 * Two Trandoshans battle a Wookiee, or a Rebel Trooper, at Tatooine: Marketplace. Nobody draws battle destiny, so
 * power alone decides. Bounty (Cloud City, an Effect with the bounty keyword) is put on the Rebel Trooper.
 */
public class Achievement_tdoshok_Tests {
    private static final String ID = "tdoshok";

    private static VirtualTableScenario table() {
        return B04Table.open(
                new HashMap<>() {{
                    put("wookiee", "7_050");     // Wookiee (Special Edition), power 4
                    put("rebel", "1_028");     // Rebel Trooper (Premiere), power 1: not a Wookiee
                }},
                new HashMap<>() {{
                    put("trandoshan1", "6_126");     // Trandoshan (Jabba's Palace), power 3, +1 at same site as a Wookiee
                    put("trandoshan2", "6_126");
                    put("bounty", "5_113");     // Bounty (Cloud City): deploy on an opponent's non-droid character
                }});
    }

    @Test
    public void TdoshokCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("T'doshok", row.name());
        assertEquals("You win a battle in which your Bossk or Trandoshan takes part against an opponent's Wookiee or a character with a bounty on it.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void TrandoshansBeatingAWookieeEarnItForDarkOnly() {
        var scn = table();
        var site = B04Table.marketplace(scn);
        var trandoshan1 = scn.GetDSCard("trandoshan1");
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, trandoshan1, scn.GetDSCard("trandoshan2"), scn.GetLSCard("wookiee"));
        assertEquals(4, scn.GetPower(trandoshan1));

        // 4 + 4 = 8 against the Wookiee's 4: Light owes 4.
        B04Table.darkBattlesAndWins(scn, site, 4);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TrandoshansBeatingARebelTrooperWithABountyOnItEarnItForDarkOnly() {
        var scn = table();
        var site = B04Table.marketplace(scn);
        var rebel = scn.GetLSCard("rebel");
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("trandoshan1"), scn.GetDSCard("trandoshan2"), rebel);
        scn.AttachCardsTo(rebel, scn.GetDSCard("bounty"));
        assertEquals(rebel, scn.GetDSCard("bounty").getAttachedTo());

        // 3 + 3 = 6 against 1: Light owes 5.
        B04Table.darkBattlesAndWins(scn, site, 5);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TrandoshansBeatingARebelTrooperDoNotEarnIt() {
        var scn = table();
        var site = B04Table.marketplace(scn);
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("trandoshan1"), scn.GetDSCard("trandoshan2"), scn.GetLSCard("rebel"));

        // 3 + 3 = 6 against 1 (no Wookiee there, no bounty on the Rebel Trooper): Light owes 5.
        B04Table.darkBattlesAndWins(scn, site, 5);

        awards.AssertNobodyEarned(ID);
    }
}
