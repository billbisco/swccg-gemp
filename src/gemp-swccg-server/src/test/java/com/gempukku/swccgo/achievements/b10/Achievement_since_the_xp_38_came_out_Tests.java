package com.gempukku.swccgo.achievements.b10;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Since The XP-38 Came Out (since-the-xp-38-came-out), Plays, 1 point, Light Side.
 * Catalog wording: "You complete a 'sale': your Spaceport Speeders sells your vehicle or droid, or your Treva Horme
 * sells an Interrupt."
 * <p>
 * Spaceport Speeders (1_112): "Sell one of your vehicles or droids at Mos Eisley ... Draw two destiny (three destiny if
 * vehicle is Luke's X-34 Landspeeder). The total is the 'offer,' which you must accept. Activate that much Force; then
 * vehicle or droid is lost." Treva Horme (5_9): "During your control phase, may 'sell' one Interrupt card from hand."
 * The near miss loses Light's Ronto at Mos Eisley to I Thought They Smelled Bad On The Outside (3_43) instead.
 */
public class Achievement_since_the_xp_38_came_out_Tests {
    private static final String ID = "since-the-xp-38-came-out";

    private static VirtualTableScenario table() {
        return B10Table.open(
                new HashMap<>() {{
                    put("mosEisley", "1_133");
                    put("speeders", "1_112");
                    put("x34", "1_149");
                    put("treva", "5_9");
                    put("smelled", "3_43");
                    put("ronto", "7_155");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }});
    }

    @Test
    public void SinceTheXp38CameOutCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Since The XP-38 Came Out", row.name());
        assertEquals("You complete a 'sale': your Spaceport Speeders sells your vehicle or droid, or your Treva Horme sells an Interrupt.", row.description());
        assertEquals(1, row.points());
        assertEquals("Vehicles", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void SellingLukesLandspeederWithSpaceportSpeedersEarnsItForLightOnly() {
        var scn = table();
        var mosEisley = scn.GetLSCard("mosEisley");
        var x34 = scn.GetLSCard("x34");
        var speeders = scn.GetLSCard("speeders");
        scn.StartGame();
        scn.MoveLocationToTable(mosEisley);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(mosEisley, x34);
        scn.MoveCardsToLSHand(speeders);

        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(speeders);
        scn.LSChooseCard(x34);
        scn.PassAllResponses();
        assertEquals(Zone.TOP_OF_LOST_PILE, x34.getZone());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TrevaHormeSellingAnInterruptEarnsIt() {
        var scn = table();
        var smelled = scn.GetLSCard("smelled");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("treva"));
        scn.MoveCardsToLSHand(smelled);

        scn.SkipToLSTurn(Phase.CONTROL);
        // The only Interrupt in hand is chosen at once. Its destiny 7 is more than Dark's Force Pile (3), so Dark's
        // only choice for X is its whole Force Pile.
        scn.LSUseCardAction(scn.GetLSCard("treva"));
        assertEquals(3, scn.GetDSForcePileCount());
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSForcePileCount());
        // The sold Interrupt goes to the opponent's Used Pile.
        assertEquals(Zone.TOP_OF_USED_PILE, smelled.getZone());
        assertEquals(scn.DS, smelled.getZoneOwner());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LosingAVehicleAtMosEisleyWithoutASaleDoesNotEarnIt() {
        var scn = table();
        var mosEisley = scn.GetLSCard("mosEisley");
        var ronto = scn.GetLSCard("ronto");
        var smelled = scn.GetLSCard("smelled");
        scn.StartGame();
        scn.MoveLocationToTable(mosEisley);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(mosEisley, ronto, scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(smelled);

        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(smelled, "Sacrifice");
        scn.LSChooseCard(ronto);
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertEquals(Zone.TOP_OF_LOST_PILE, ronto.getZone());

        awards.AssertNobodyEarned(ID);
    }
}
