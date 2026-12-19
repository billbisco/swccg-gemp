package com.gempukku.swccgo.achievements.b09;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Trooper Charge (trooper-charge), Battle, 3 points, Dark Side.
 * Catalog wording: "Your trooper makes a charge with Trooper Charge, and you win that battle."
 * <p>
 * A Stormtrooper (power 1) battles at Tatooine: Marketplace without battle destiny. Trooper Charge makes it power +2
 * for the battle, and it must be forfeited when the battle ends.
 */
public class Achievement_trooper_charge_Tests {
    private static final String ID = "trooper-charge";

    private static VirtualTableScenario table() {
        return B09Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");       // Rebel Trooper, power 1
                    put("luke", "1_19");        // Luke Skywalker, power 3
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");    // Stormtrooper, power 1
                    put("charge", "1_274");     // Trooper Charge
                }});
    }

    @Test
    public void TrooperChargeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Trooper Charge", row.name());
        assertEquals("Your trooper makes a charge with Trooper Charge, and you win that battle.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void AChargingStormtrooperWinningEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetLSCard("rebel"));

        charge(scn, site);
        // 1 + 2 = 3 against the Rebel Trooper's 1: Light owes 2.
        assertEquals(2, scn.GetUnpaidLSBattleDamage());
        // Trooper Charge: the charging trooper must be forfeited, even by the winner.
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AChargingStormtrooperLosingDoesNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetLSCard("rebel"), scn.GetLSCard("luke"));

        charge(scn, site);
        // 1 + 2 = 3 against Luke and the Rebel Trooper's 4: Dark owes 1.
        assertEquals(1, scn.GetUnpaidDSBattleDamage());
        // The charging Stormtrooper must be forfeited; its forfeit covers the 1 battle damage.
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("trooper").getZone());
        assertFalse(scn.IsActiveBattle());
        assertFalse(scn.IsActiveBattle());

        awards.AssertNobodyEarned(ID);
    }

    /** Dark battles at {@code site}, its Stormtrooper charges, and the battle goes to damage without battle destiny. */
    private static void charge(VirtualTableScenario scn, com.gempukku.swccgo.game.PhysicalCardImpl site) {
        var trooper = scn.GetDSCard("trooper");
        scn.MoveCardsToDSHand(scn.GetDSCard("charge"));
        scn.DSActivateForceCheat(1);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.DSPlayCard(scn.GetDSCard("charge"));
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertEquals(3, scn.GetPower(trooper));
        scn.SkipToDamageSegment(false);
    }
}
