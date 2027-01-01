package com.gempukku.swccgo.achievements.b02;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Bantha Rider (bantha-rider), People, 3 points, Dark Side.
 * Catalog wording: "Your URoRRuR'R'R or RR'uruurrr adds a battle destiny while riding a bantha."
 * <p>
 * RR'uruurrr: "When 'riding' a bantha, adds one battle destiny." URoRRuR'R'R's Bantha: "When ridden by URoRRuR'R'R,
 * adds one battle destiny." Dark battles a Rebel Trooper at Tatooine: Marketplace; the riders' ability is under 4,
 * so the added draw is Dark's only battle destiny.
 */
public class Achievement_bantha_rider_Tests {
    private static final String ID = "bantha-rider";

    private static VirtualTableScenario table() {
        return B02Table.open(
                new HashMap<>() {{
                    put("rebel", "1_028");
                }},
                new HashMap<>() {{
                    put("rr", "7_199");         // RR'uruurrr
                    put("uro", "2_108");        // URoRRuR'R'R
                    put("bantha", "1_307");     // Bantha
                    put("urobantha", "7_317");  // URoRRuR'R'R's Bantha
                }});
    }

    @Test
    public void BanthaRiderCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Bantha Rider", row.name());
        assertEquals("Your URoRRuR'R'R or RR'uruurrr adds a battle destiny while riding a bantha.", row.description());
        assertEquals(3, row.points());
        assertEquals("Vehicles", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void RRuruurrrRidingABanthaAddsTheDestinyAndEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var bantha = scn.GetDSCard("bantha");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, bantha, scn.GetLSCard("rebel"));
        scn.BoardAsPassenger(bantha, scn.GetDSCard("rr"));
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        // Riding the Bantha: RR'uruurrr's added draw is Dark's 1 battle destiny.
        assertEquals(1, scn.GetDSBattleDestinyCount());
        scn.PrepareDSDestiny(2);
        scn.SkipToDamageSegment(true);
        assertEquals(2, scn.GetDSTotalDestiny());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void URoRRuRRRRidingHisBanthaAddsTheDestinyAndEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var bantha = scn.GetDSCard("urobantha");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, bantha, scn.GetLSCard("rebel"));
        scn.BoardAsPassenger(bantha, scn.GetDSCard("uro"));
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        // Ridden by URoRRuR'R'R, his Bantha adds Dark's 1 battle destiny.
        assertEquals(1, scn.GetDSBattleDestinyCount());
        scn.PrepareDSDestiny(2);
        scn.SkipToDamageSegment(true);
        assertEquals(2, scn.GetDSTotalDestiny());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void RRuruurrrBesideTheBanthaButNotRidingItEarnsNothing() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // RR'uruurrr stands at the site next to the Bantha instead of riding it.
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("bantha"), scn.GetDSCard("rr"), scn.GetLSCard("rebel"));
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        assertEquals(0, scn.GetDSBattleDestinyCount());
        scn.SkipToDamageSegment(true);
        assertEquals(0, scn.GetDSTotalDestiny());

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TheAddedDestinyNotDrawnEarnsNothing() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var bantha = scn.GetDSCard("bantha");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, bantha, scn.GetLSCard("rebel"));
        scn.BoardAsPassenger(bantha, scn.GetDSCard("rr"));
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        assertEquals(1, scn.GetDSBattleDestinyCount());
        // Dark passes on drawing the added battle destiny.
        scn.SkipToDamageSegment(false);
        assertEquals(0, scn.GetDSTotalDestiny());

        awards.AssertNobodyEarned(ID);
    }
}
