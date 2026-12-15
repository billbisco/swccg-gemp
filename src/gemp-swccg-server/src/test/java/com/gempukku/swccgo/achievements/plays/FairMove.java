package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Shared games for He Made A Fair Move and Hhhhrrrrr-ghh!: Dark's card makes Light lose cards from hand.
 * Light's hand is Rebel Troopers (filler cards), so Monnok sees duplicates and M'iiyoom Onith sees no unique aliens.
 */
final class FairMove {
    private FairMove() {
    }

    static VirtualTableScenario scenario() {
        return PlaysTable.open(
                new HashMap<>() {{
                    put("figrin", "1_009"); // Figrin D'an: unique male alien
                }},
                new HashMap<>() {{
                    put("monnok", "2_135");
                    put("fear", "4_141");
                    put("miiyoom", "1_187");
                }});
    }

    /** Dark plays Monnok (LOST: use 4 Force) against two Rebel Troopers in Light's hand: both are lost at once. */
    static void monnokTwoDuplicates(VirtualTableScenario scn) {
        scn.MoveCardsToLSHand(scn.GetLSFiller(1), scn.GetLSFiller(2));
        playMonnok(scn);
        // Light puts the two lost cards on its Lost Pile in an order of its choosing.
        scn.LSDecided("temp0");
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSLostPileCount());
        assertEquals(0, scn.GetLSHandCount());
    }

    /** Monnok against a Rebel Trooper and Figrin D'an: no title twice, nothing lost. */
    static void monnokNoDuplicates(VirtualTableScenario scn) {
        scn.MoveCardsToLSHand(scn.GetLSFiller(1), scn.GetLSCard("figrin"));
        playMonnok(scn);
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSLostPileCount());
        assertEquals(2, scn.GetLSHandCount());
    }

    private static void playMonnok(VirtualTableScenario scn) {
        scn.MoveCardsToHand(scn.GetDSCard("monnok"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(0, scn.GetLSLostPileCount());
        scn.DSPlayCard(scn.GetDSCard("monnok"));
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
    }

    /** Dark plays Fear; Light, holding two Rebel Troopers, takes "Lose 2 Force from hand" and loses both. */
    static void fearHandOptionTwoCards(VirtualTableScenario scn) {
        var first = scn.GetLSFiller(1);
        var second = scn.GetLSFiller(2);
        scn.MoveCardsToLSHand(first, second);
        playFearAndChoose(scn, "Lose 2 Force from hand");
        scn.LSChooseCard(first);
        scn.PassAllResponses();
        scn.LSChooseCard(second);
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSLostPileCount());
        assertEquals(0, scn.GetLSHandCount());
    }

    /** Fear's hand option with one card in hand: that card, then the second Force from the Reserve Deck. */
    static void fearHandOptionOneCard(VirtualTableScenario scn) {
        var only = scn.GetLSFiller(1);
        scn.MoveCardsToLSHand(only);
        playFearAndChoose(scn, "Lose 2 Force from hand");
        scn.LSChooseCard(only);
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSLostPileCount());
        assertEquals(0, scn.GetLSHandCount());
    }

    private static void playFearAndChoose(VirtualTableScenario scn, String option) {
        scn.MoveCardsToHand(scn.GetDSCard("fear"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(0, scn.GetLSLostPileCount());
        scn.DSPlayCard(scn.GetDSCard("fear"));
        scn.PassAllResponses();
        scn.LSChoose(option);
        scn.PassAllResponses();
    }

    /** Dark plays Fear; Light takes the "Lose 1 Force from Reserve Deck" option while holding 2 cards. */
    static void fearFromReserveDeck(VirtualTableScenario scn) {
        scn.MoveCardsToLSHand(scn.GetLSFiller(1), scn.GetLSFiller(2));
        playFearAndChoose(scn, "Lose 1 Force from Reserve Deck");
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();

        assertEquals(1, scn.GetLSLostPileCount());
        assertEquals(2, scn.GetLSHandCount());
    }

    /** M'iiyoom Onith (control phase, use X Force where X = cards in Light's hand) against Figrin D'an and a Rebel Trooper. */
    static void miiyoomLosesOne(VirtualTableScenario scn) {
        var miiyoom = scn.GetDSCard("miiyoom");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), miiyoom);
        scn.MoveCardsToLSHand(scn.GetLSCard("figrin"), scn.GetLSFiller(1));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(0, scn.GetLSLostPileCount());

        scn.DSUseCardAction(miiyoom);
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();

        // Only Figrin D'an is a unique male alien; the Rebel Trooper stays.
        assertEquals(1, scn.GetLSLostPileCount());
        assertEquals(1, scn.GetLSHandCount());
    }
}
