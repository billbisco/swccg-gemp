package com.gempukku.swccgo.achievements.b33;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Explosive Charge (8_90, Light: "Deploy on an interior planet site you occupy ... If you just lost a battle opponent
 * initiated here, may draw destiny. All cards (except Effects) here are lost if destiny > 4.") on Endor: Bunker (8_70,
 * an interior site) beside Light's Rebel Trooper (1_28, power 1). Dark's three Stormtroopers (1_194, power 1 each)
 * initiate the battle there: 3 power against 1, no battle destiny, so Light loses and owes 2 battle damage.
 */
final class BunkerTable {
    private BunkerTable() {
    }

    static VirtualTableScenario ready() {
        var scn = B33Table.open(
                Map.of("bunker", "8_70", "rebel", "1_28", "charge", "8_90"),
                Map.of("st1", "1_194", "st2", "1_194", "st3", "1_194"));
        scn.StartGame();
        var bunker = scn.GetLSCard("bunker");
        scn.MoveLocationToTable(bunker);
        scn.MoveCardsToLocation(bunker, scn.GetLSCard("rebel"), scn.GetDSCard("st1"), scn.GetDSCard("st2"), scn.GetDSCard("st3"));
        scn.AttachCardsTo(bunker, scn.GetLSCard("charge"));
        return scn;
    }

    /** Dark battles at the Bunker and wins; Light uses the Explosive Charge and draws {@code destiny}. */
    private static void darkWinsAndLightDrawsForTheCharge(VirtualTableScenario scn, int destiny) {
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(2);
        scn.DSInitiateBattle(scn.GetLSCard("bunker"));
        scn.SkipToDamageSegment(false);
        assertTrue(scn.DSWonBattle());
        scn.LSExpectDecision("Battle winner and loser determined");
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("charge"), "Draw destiny");
        scn.PassAllResponses();
    }

    /** Destiny 5 > 4: every card at the Bunker is lost, one at a time in the order Dark picks; the battle then ends. */
    static void blowTheBunker(VirtualTableScenario scn) {
        darkWinsAndLightDrawsForTheCharge(scn, 5);
        for (String name : List.of("st1", "st2", "st3")) {
            scn.DSExpectDecision("Choose card to be lost");
            scn.DSChooseCard(scn.GetDSCard(name));
            scn.PassAllResponses();
        }
        scn.DSExpectDecision("Choose card to be lost");
        scn.DSChooseCard(scn.GetLSCard("rebel"));
        scn.PassAllResponses();
        // The Explosive Charge (a weapon at the site) is the last card lost.
        assertEquals(Zone.LOST_PILE, scn.GetDSCard("st1").getZone());
        assertEquals(Zone.LOST_PILE, scn.GetDSCard("st2").getZone());
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("st3").getZone());
        assertEquals(Zone.LOST_PILE, scn.GetLSCard("rebel").getZone());
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("charge").getZone());
        assertFalse(scn.IsActiveBattle());
    }

    /** Destiny 4 is not more than 4: only the Explosive Charge is lost, and Light pays its 2 battle damage. */
    static void chargeFizzles(VirtualTableScenario scn) {
        darkWinsAndLightDrawsForTheCharge(scn, 4);
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("charge").getZone());
        assertEquals(Zone.AT_LOCATION, scn.GetDSCard("st1").getZone());
        assertEquals(2, scn.GetUnpaidLSBattleDamage());
        scn.LSExpectDecision("Choose Force to lose or a card from battle to forfeit");
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }
}
