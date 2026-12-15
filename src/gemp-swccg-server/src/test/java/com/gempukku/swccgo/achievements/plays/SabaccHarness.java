package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Sabacc inside a Star Wars CCG game. Light plays Jabba's Palace Sabacc (Requirements: a gambler, gangster, smuggler
 * or information broker at a Jabba's Palace site) with Han Solo or Lando Calrissian at the Audience Chamber. Each
 * player's two sabacc cards are stacked on top of the Reserve Deck, and nobody draws a third card.
 * The winner chooses one of the loser's cards to be lost (Light has no stakes on table).
 */
final class SabaccHarness {
    private SabaccHarness() {
    }

    static VirtualTableScenario scenario() {
        return PlaysTable.open(
                new HashMap<>() {{
                    put("wolfman", "1_030"); // Shistavanen Wolfman: an alien, so a clone card here
                    put("sabacc", "6_067");  // Jabba's Palace Sabacc
                    put("han", "1_011");
                    put("lando", "5_005");
                    put("chamber", "6_081"); // Jabba's Palace: Audience Chamber
                }},
                new HashMap<>());
    }

    /** Han and Lando at the Audience Chamber, the sabacc Interrupt in hand; Dark passes its activate phase. */
    static void setUp(VirtualTableScenario scn) {
        var chamber = scn.GetLSCard("chamber");
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("han"), scn.GetLSCard("lando"));
        scn.MoveCardsToHand(scn.GetLSCard("sabacc"));
        scn.DSPass();
        scn.DSChooseYes();
    }

    /** Light starts the hand with {@code player}; both players draw their two cards and draw no more. */
    static void deal(VirtualTableScenario scn, PhysicalCardImpl player, PhysicalCardImpl light1, PhysicalCardImpl light2,
            PhysicalCardImpl dark1, PhysicalCardImpl dark2) {
        scn.MoveCardsToTopOfLSReserveDeck(light1, light2);
        scn.MoveCardsToTopOfDSReserveDeck(dark1, dark2);
        scn.LSPlayCard(scn.GetLSCard("sabacc"));
        scn.LSChooseCard(player);
        scn.PassAllResponsesUntil("Do you want to draw another sabacc card?");
        scn.DSChooseNo();
        scn.LSChooseNo();
    }

    /** Light won: it picks one of Dark's cards to be lost, then puts its own two cards in its Used Pile. */
    static void lightCollects(VirtualTableScenario scn, PhysicalCardImpl darkCardLost, PhysicalCardImpl lightCard) {
        scn.PassAllResponsesUntil("Choose card to be lost");
        scn.LSChooseCard(darkCardLost);
        scn.PassAllResponsesUntil("Choose card to place in Used Pile");
        scn.LSChooseCard(lightCard);
        scn.PassAllResponsesUntil("Choose Activate action or Pass");
        assertEquals(1, scn.GetDSLostPileCount());
    }

    /** Light wins 3 + 4 = 7 against Dark's 1 + 2 = 3 with Han. */
    static void lightWinsSevenToThree(VirtualTableScenario scn) {
        var three = scn.GetLSDestiny(3);
        var one = scn.GetDSDestiny(1);
        deal(scn, scn.GetLSCard("han"), three, scn.GetLSDestiny(4), one, scn.GetDSDestiny(2));
        scn.PassAllResponsesUntil("Choose card to be lost");
        assertEquals(7, scn.GetLSSabaccTotal());
        assertEquals(3, scn.GetDSSabaccTotal());
        lightCollects(scn, one, three);
    }
}
