package com.gempukku.swccgo.achievements.b19;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * It's Not Wise To Upset A Wookiee (its-not-wise-to-upset-a-wookiee), Plays group, 3 points, Light Side.
 * Catalog wording: "You forfeit a card directly from your hand with Mantellian Savrip."
 * <p>
 * Mantellian Savrip (1_55) is on Light's side of the table: "After losing any battle: characters, starships and
 * vehicles may be forfeited directly from your hand (for forfeit value) to reduce your battle damage." Darth Vader
 * (power 6) battles a Rebel Trooper (power 1) at Dark's Tatooine: Marketplace without destiny, so Light owes 5;
 * Light forfeits Luke from hand (forfeit 5). Paying the damage from the Reserve Deck instead does not earn it.
 */
public class Achievement_its_not_wise_to_upset_a_wookiee_Tests {
    private static final String ID = "its-not-wise-to-upset-a-wookiee";

    private static VirtualTableScenario table() {
        return B19Table.open(
                new HashMap<>() {{
                    put("savrip", "1_55");
                    put("rebel", "1_28");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }});
    }

    @Test
    public void ItsNotWiseToUpsetAWookieeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("It's Not Wise To Upset A Wookiee", row.name());
        assertEquals("You forfeit a card directly from your hand with Mantellian Savrip.", row.description());
        assertEquals(3, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void ForfeitingLukeFromHandEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        darkWinsBattle(scn);

        scn.LSUseCardAction(scn.GetLSCard("savrip"), "Place a card from hand in Lost Pile");
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();

        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("luke").getZone());
        awards.AssertEarned(scn.LS, ID);
        assertEquals("Luke Skywalker", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void PayingTheDamageFromTheReserveDeckDoesNotEarnIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        darkWinsBattle(scn);

        // Light pays the 5 from its Reserve Deck one card at a time, declining Mantellian Savrip's action each time
        // it is offered again.
        int reserve = scn.GetLSReserveDeckCount();
        for (int i = 0; i < 5; i++) {
            scn.LSPass();
            scn.LSPayBattleDamageFromReserveDeck();
        }
        scn.PassAllResponses();

        assertEquals(reserve - 5, scn.GetLSReserveDeckCount());

        assertEquals(Zone.HAND, scn.GetLSCard("luke").getZone());
        awards.AssertNobodyEarned(ID);
    }

    /** Vader against a Rebel Trooper, no destiny: 6 - 1 = 5 battle damage for Light; Light holds Luke. */
    private static void darkWinsBattle(VirtualTableScenario scn) {
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("savrip"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("rebel"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSActivateForceCheat(2);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(5, scn.GetUnpaidLSBattleDamage());
    }
}
