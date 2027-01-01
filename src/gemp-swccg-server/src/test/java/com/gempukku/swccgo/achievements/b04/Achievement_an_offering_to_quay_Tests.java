package com.gempukku.swccgo.achievements.b04;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.GameUtils;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * An Offering To Quay (an-offering-to-quay), People, 3 points, Dark Side.
 * Catalog wording: "Your Weequay Hunter sacrifices one of your banthas."
 * <p>
 * Weequay Hunter (Jabba's Palace): when present at the start of a battle, may sacrifice (lose) one of your Banthas
 * present: each Weequay there is power +2 for the rest of the turn. Battles at Tatooine: Marketplace; nobody draws battle
 * destiny.
 */
public class Achievement_an_offering_to_quay_Tests {
    private static final String ID = "an-offering-to-quay";

    private static VirtualTableScenario table() {
        return B04Table.open(
                new HashMap<>() {{
                    put("rebel", "1_028");     // Rebel Trooper (Premiere), power 1
                    put("chewie", "2_003");     // Chewbacca (A New Hope), power 6
                }},
                new HashMap<>() {{
                    put("hunter", "6_131");     // Weequay Hunter (Jabba's Palace), power 3
                    put("bantha", "1_307");     // Bantha (Premiere), a creature vehicle
                }});
    }

    @Test
    public void AnOfferingToQuayCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("An Offering To Quay", row.name());
        assertEquals("Your Weequay Hunter sacrifices one of your banthas.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void WeequayHunterSacrificingABanthaEarnsItForDarkOnly() {
        var scn = table();
        var site = B04Table.marketplace(scn);
        var hunter = scn.GetDSCard("hunter");
        var bantha = scn.GetDSCard("bantha");
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, hunter, bantha, scn.GetLSCard("rebel"));
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);

        // Battle just initiated: the Weequay Hunter sacrifices the Bantha (the only Bantha present, so it is chosen).
        scn.DSUseCardAction(hunter, "Sacrifice a bantha");
        scn.PassAllResponses();
        assertEquals(Zone.LOST_PILE, GameUtils.getZoneFromZoneTop(bantha.getZone()));
        // Weequay Hunter 3 + 2 = 5 against 1: Light owes 4.
        scn.SkipToDamageSegment(false);
        assertEquals(4, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ABanthaForfeitedInABattleDoesNotEarnIt() {
        var scn = table();
        var site = B04Table.marketplace(scn);
        var bantha = scn.GetDSCard("bantha");
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("hunter"), bantha, scn.GetLSCard("chewie"));

        // Chewbacca attacks; Dark passes the Weequay Hunter's sacrifice. Chewbacca 6 against Weequay Hunter 3 + the
        // Bantha's 1 = 4: Dark owes 2. The Bantha is forfeited (lost) to pay it, not sacrificed.
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        assertEquals(2, scn.GetUnpaidDSBattleDamage());
        scn.DSPayBattleDamageFromCardInPlay(bantha);
        assertEquals(Zone.LOST_PILE, GameUtils.getZoneFromZoneTop(bantha.getZone()));

        awards.AssertNobodyEarned(ID);
    }
}
