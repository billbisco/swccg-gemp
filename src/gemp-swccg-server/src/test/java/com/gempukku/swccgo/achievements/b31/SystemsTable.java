package com.gempukku.swccgo.achievements.b31;

import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Systems whose own game text gets their player a card, used by Local Suppliers, Supply Lines and Tibrin Trade.
 * Dark: Nal Hutta ("During your control phase, may search Reserve Deck, take one Bounty or Hutt Bounty into hand"),
 * Carida ("If you occupy, once during each of your control phases, you may lose 1 Force to retrieve one trooper into
 * hand") and Rendili ("If you control, once during each of your control phases, may use 3 Force to retrieve a
 * Victory-class Star Destroyer"). Light: Kirdo III ("If you occupy, once per turn, may search Reserve Deck and take any
 * desert, Kitonak, or Sandwhirl into hand") and Tibrin ("If you occupy, during your control phase, may exchange three
 * cards in hand for any one card in your Lost Pile"). Starships with permanent pilots occupy the systems.
 */
final class SystemsTable {
    private SystemsTable() {
    }

    static VirtualTableScenario table() {
        return B31Table.open(
                new HashMap<>() {{
                    put("kirdo", "6_84");        // Kirdo III
                    put("tibrin", "6_87");       // Tibrin
                    put("xwing1", "1_146");      // X-wing (permanent pilot)
                    put("xwing2", "1_146");
                    put("kitonak", "6_23");      // Kitonak
                    put("lost", "1_28");         // Rebel Trooper, waiting in the Lost Pile
                    put("hand1", "1_28");
                    put("hand2", "1_28");
                    put("hand3", "1_28");
                }},
                new HashMap<>() {{
                    put("nalhutta", "6_168");    // Nal Hutta
                    put("carida", "8_156");      // Carida
                    put("rendili", "7_287");     // Rendili
                    put("tie1", "1_304");        // TIE Fighter (permanent pilot)
                    put("tie2", "1_304");
                    put("bounty", "5_113");      // Bounty
                    put("bounty2", "5_113");
                    put("trooper", "1_181");     // Imperial Trooper Guard, waiting in the Lost Pile
                    put("vsd", "2_155");         // Victory-Class Star Destroyer, waiting in the Lost Pile
                }});
    }

    /** Puts {@code system} on the table with {@code starship} (a permanent pilot) occupying it. */
    static void occupy(VirtualTableScenario scn, PhysicalCardImpl system, PhysicalCardImpl starship) {
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, starship);
    }

    /** In Dark's control phase: Nal Hutta takes the Bounty (moved to the Reserve Deck first) into hand. */
    static void nalHuttaTakesABounty(VirtualTableScenario scn) {
        var bounty = scn.GetDSCard("bounty");
        scn.MoveCardsToTopOfDSReserveDeck(bounty);
        scn.DSUseCardAction(scn.GetDSCard("nalhutta"), "Take card into hand");
        scn.DSExpectDecision("Choose card to take into hand");
        scn.DSChooseCard(bounty);
        scn.PassAllResponses();
        assertEquals(Zone.HAND, bounty.getZone());
    }

    /**
     * In Dark's control phase: Carida's player loses 1 Force (the top card of the Reserve Deck, a Stormtrooper) to retrieve
     * the Imperial Trooper Guard from the Lost Pile into hand.
     */
    static void caridaRetrievesTheTrooperGuard(VirtualTableScenario scn) {
        var trooper = scn.GetDSCard("trooper");
        scn.MoveCardsToTopOfDSLostPile(trooper);
        scn.DSUseCardAction(scn.GetDSCard("carida"), "Retrieve a trooper into hand");
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose card to retrieve");
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertEquals(Zone.HAND, trooper.getZone());
    }

    /** In Dark's control phase: Rendili uses 3 Force to retrieve the Victory-Class Star Destroyer (to the Used Pile). */
    static void rendiliRetrievesTheStarDestroyer(VirtualTableScenario scn) {
        var vsd = scn.GetDSCard("vsd");
        scn.MoveCardsToTopOfDSLostPile(vsd);
        scn.DSUseCardAction(scn.GetDSCard("rendili"), "Retrieve a Victory-class Star Destroyer");
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose card to retrieve");
        scn.DSChooseCard(vsd);
        scn.PassAllResponses();
        assertEquals(Zone.USED_PILE, GameUtils.getZoneFromZoneTop(vsd.getZone()));
    }

    /** In Light's turn: Kirdo III takes the Kitonak (moved to the Reserve Deck first) into hand. */
    static void kirdoTakesTheKitonak(VirtualTableScenario scn) {
        var kitonak = scn.GetLSCard("kitonak");
        scn.MoveCardsToTopOfLSReserveDeck(kitonak);
        scn.LSUseCardAction(scn.GetLSCard("kirdo"), "Take card into hand");
        scn.LSExpectDecision("Choose card to take into hand");
        scn.LSChooseCard(kitonak);
        scn.PassAllResponses();
        assertEquals(Zone.HAND, kitonak.getZone());
    }

    /**
     * Before Light's turn: the Rebel Trooper waits in Light's Lost Pile and Light holds exactly three cards (Tibrin's text
     * needs three cards in hand when Light's control phase actions are offered).
     */
    static void readyTibrin(VirtualTableScenario scn) {
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("lost"));
        scn.MoveCardsToLSHand(scn.GetLSCard("hand1"), scn.GetLSCard("hand2"), scn.GetLSCard("hand3"));
    }

    /**
     * In Light's control phase, after {@link #readyTibrin}: Tibrin exchanges the three cards in hand for the Rebel Trooper
     * in the Lost Pile. Light picks two of the three; the third is the only card left and goes without a choice.
     */
    static void tibrinExchanges(VirtualTableScenario scn) {
        var lost = scn.GetLSCard("lost");
        assertEquals(3, scn.GetLSHandCount());
        scn.LSUseCardAction(scn.GetLSCard("tibrin"), "Exchange");
        scn.LSExpectDecision("Choose card from Lost Pile");
        scn.LSChooseCard(lost);
        scn.LSExpectDecision("Choose card from hand");
        scn.LSChooseCard(scn.GetLSCard("hand1"));
        scn.LSExpectDecision("Choose card from hand");
        scn.LSChooseCard(scn.GetLSCard("hand2"));
        scn.PassAllResponses();
        assertEquals(Zone.HAND, lost.getZone());
        assertEquals(Zone.LOST_PILE, GameUtils.getZoneFromZoneTop(scn.GetLSCard("hand3").getZone()));
    }
}
