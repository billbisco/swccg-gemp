package com.gempukku.swccgo.achievements.b10;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

/**
 * Jabba's Sail Barge (jabbas-sail-barge), Ships and places, 3 points, Dark Side.
 * Catalog wording: "You have 5 or more characters aboard your Jabba's Sail Barge (its Passenger Deck counts)."
 * <p>
 * Jabba's Sail Barge (6_172, "may add 1 driver and 7 passengers") is at Tatooine: Marketplace. Gamorrean Guards
 * (6_105, non-unique aliens) ride aboard as passengers; Dark deploys the fifth from hand, aboard (your aliens deploy -1 aboard) or to the
 * Marketplace beside the barge for the near miss. Jabba's Sail Barge: Passenger Deck (6_167) is the barge's site.
 */
public class Achievement_jabbas_sail_barge_Tests {
    private static final String ID = "jabbas-sail-barge";

    private static VirtualTableScenario table() {
        return B10Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("barge", "6_172");
                    put("deck", "6_167");
                    for (int i = 1; i <= 5; i++)
                        put("guard" + i, "6_105");
                }});
    }

    @Test
    public void JabbasSailBargeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Jabba's Sail Barge", row.name());
        assertEquals("You have 5 or more characters aboard your Jabba's Sail Barge (its Passenger Deck counts).", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void AFifthCharacterDeployedAboardEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        var barge = scn.GetDSCard("barge");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, barge);
        scn.BoardAsPassenger(barge, scn.GetDSCard("guard1"), scn.GetDSCard("guard2"), scn.GetDSCard("guard3"),
                scn.GetDSCard("guard4"));

        B10Table.darkDeploysAsPassenger(scn, scn.GetDSCard("guard5"), barge, 4);
        assertSame(barge, scn.GetDSCard("guard5").getAttachedTo());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void CharactersOnThePassengerDeckCountTowardIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        var barge = scn.GetDSCard("barge");
        var deck = scn.GetDSCard("deck");
        scn.StartGame();
        scn.MoveCardsToLocation(site, barge);
        scn.MoveLocationToTable(deck);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(deck, scn.GetDSCard("guard1"), scn.GetDSCard("guard2"));
        scn.BoardAsPassenger(barge, scn.GetDSCard("guard3"), scn.GetDSCard("guard4"));

        // 2 on the Passenger Deck + 2 aboard + the one deployed aboard = 5.
        B10Table.darkDeploysAsPassenger(scn, scn.GetDSCard("guard5"), barge, 4);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AFifthCharacterDeployedBesideTheBargeDoesNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        var barge = scn.GetDSCard("barge");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, barge);
        scn.BoardAsPassenger(barge, scn.GetDSCard("guard1"), scn.GetDSCard("guard2"), scn.GetDSCard("guard3"),
                scn.GetDSCard("guard4"));

        // 4 aboard; the fifth stands at the Marketplace.
        B10Table.darkDeploys(scn, scn.GetDSCard("guard5"), site, 4);

        awards.AssertNobodyEarned(ID);
    }
}
