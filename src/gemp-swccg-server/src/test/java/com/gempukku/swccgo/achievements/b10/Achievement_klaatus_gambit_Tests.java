package com.gempukku.swccgo.achievements.b10;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Klaatu's Gambit (klaatus-gambit), Battle, 3 points, Dark Side.
 * Catalog wording: "Your Klaatu forfeits a transport vehicle present to satisfy all remaining battle damage and
 * attrition against you."
 * <p>
 * Light battles at Tatooine: Marketplace without battle destiny: Chewbacca (2_3, power 6, +1 with Han), Han Solo
 * (1_11, power 3), Luke Skywalker (1_19, power 3) and three Rebel Troopers (power 1) against Dark's Skiff (6_173, power 3)
 * driven by a Weequay Skiff Master (6_133, power 2, +2 when defending, adds 3 to the power of any Skiff he drives; the
 * Skiff is open, so his power counts) and Klaatu (6_112, power 2). Klaatu's text: "During a battle at same
 * site, may forfeit a transport vehicle present to satisfy all remaining battle damage and attrition against you."
 */
public class Achievement_klaatus_gambit_Tests {
    private static final String ID = "klaatus-gambit";

    private static VirtualTableScenario table() {
        return B10Table.open(
                new HashMap<>() {{
                    put("chewie", "2_3");
                    put("han", "1_11");
                    put("luke", "1_19");
                    for (int i = 1; i <= 3; i++)
                        put("rebel" + i, "1_28");   // Rebel Trooper, power 1
                }},
                new HashMap<>() {{
                    put("klaatu", "6_112");
                    put("skiff", "6_173");
                    put("weequay", "6_133");
                }});
    }

    @Test
    public void KlaatusGambitCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Klaatu's Gambit", row.name());
        assertEquals("Your Klaatu forfeits a transport vehicle present to satisfy all remaining battle damage and attrition against you.", row.description());
        assertEquals(3, row.points());
        assertEquals("Vehicles", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void KlaatuForfeitingTheSkiffEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        var skiff = scn.GetDSCard("skiff");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, skiff, scn.GetDSCard("klaatu"), scn.GetLSCard("chewie"), scn.GetLSCard("han"),
                scn.GetLSCard("luke"), scn.GetLSCard("rebel1"), scn.GetLSCard("rebel2"), scn.GetLSCard("rebel3"));
        scn.BoardAsPilot(skiff, scn.GetDSCard("weequay"));

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        // 7 + 3 + 3 + 3 = 16 against (3 + 3) + (2 + 2) + 2 = 12: Dark owes 4.
        assertEquals(4, scn.GetUnpaidDSBattleDamage());
        int reserveBefore = scn.GetDSReserveDeckCount();
        scn.DSUseCardAction(scn.GetDSCard("klaatu"));
        scn.DSChooseCard(skiff);
        scn.PassAllResponses();
        // The Weequay Skiff Master aboard is lost with it: Dark picks the order the two go to the Lost Pile.
        scn.DSChooseCard(skiff);
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(skiff));
        // Nothing else is paid: no card left the Reserve Deck and the battle is over.
        assertEquals(reserveBefore, scn.GetDSReserveDeckCount());
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void PayingTheDamageWithKlaatuElsewhereDoesNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        var skiff = scn.GetDSCard("skiff");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, skiff, scn.GetLSCard("chewie"), scn.GetLSCard("han"), scn.GetLSCard("luke"),
                scn.GetLSCard("rebel1"), scn.GetLSCard("rebel2"), scn.GetLSCard("rebel3"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("klaatu"));
        scn.BoardAsPilot(skiff, scn.GetDSCard("weequay"));

        // 16 against the driven Skiff's 6 + Weequay 4 = 10: Dark owes 6 and pays it from the Reserve Deck.
        B10Table.lightBattlesAndWins(scn, site, 6);

        awards.AssertNobodyEarned(ID);
    }
}
