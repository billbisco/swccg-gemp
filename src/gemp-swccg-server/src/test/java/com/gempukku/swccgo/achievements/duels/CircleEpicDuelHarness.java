package com.gempukku.swccgo.achievements.duels;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Cloud City Epic Duel (5_129) started by The Circle Is Now Complete, with Premiere Obi-Wan and Vader present.
 * Neither character is armed, so each destiny counts as printed. Ability is added: both are 6.
 */
final class CircleEpicDuelHarness {
    private CircleEpicDuelHarness() {
    }

    /** {@code vaderLoses} only chooses which destinies are on top. */
    static VirtualTableScenario ready(boolean vaderLoses) {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of("obi", "1_021")),
                new HashMap<>(Map.of(
                        "epic", "5_129",
                        "circle", "1_271",
                        "vader", "1_168")),
                40,
                40,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("epic"));
        scn.MoveCardsToDSHand(scn.GetDSCard("circle"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("obi"));
        scn.EnsureLSForcePile(10);
        scn.EnsureDSForcePile(10);
        scn.SkipToDSTurn(Phase.MOVE);
        if (vaderLoses) {
            // Last card placed is drawn first. Dark draws 0 then 1 (total 1 + ability 6 = 7).
            // Light draws 7 then 6 (total 13 + ability 6 = 19).
            scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSDestiny(1), scn.GetDSDestiny(0));
            scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSDestiny(6), scn.GetLSDestiny(7));
        } else {
            // Dark draws 7 then 6 (total 13 + ability 6 = 19). Light draws 0 then 1 (total 1 + ability 6 = 7).
            scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSDestiny(6), scn.GetDSDestiny(7));
            scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSDestiny(1), scn.GetLSDestiny(0));
        }
        return scn;
    }

    /** Obi-Wan loses and is placed out of play. Light loses 9 Force. */
    static void obiLoses(VirtualTableScenario scn) {
        var obi = scn.GetLSCard("obi");
        var vader = scn.GetDSCard("vader");
        scn.DSUseCardAction(scn.GetDSCard("circle"), "Initiate epic duel");
        scn.DSExpectDecision("Choose Dark Side character");
        scn.DSChooseCard(vader);
        scn.DSExpectDecision("Choose Light Side character");
        scn.DSChooseCard(obi);
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(Zone.OUT_OF_PLAY, obi.getZone());
        assertEquals(Zone.AT_LOCATION, vader.getZone());
        int lostBefore = scn.GetLSLostPileCount();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(9, scn.GetLSLostPileCount() - lostBefore);
    }

    /** Vader loses and is placed out of play. Dark loses 6 Force (the opponent is Obi-Wan, not Luke). */
    static void vaderLoses(VirtualTableScenario scn) {
        var obi = scn.GetLSCard("obi");
        var vader = scn.GetDSCard("vader");
        scn.DSUseCardAction(scn.GetDSCard("circle"), "Initiate epic duel");
        scn.DSExpectDecision("Choose Dark Side character");
        scn.DSChooseCard(vader);
        scn.DSExpectDecision("Choose Light Side character");
        scn.DSChooseCard(obi);
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(Zone.OUT_OF_PLAY, vader.getZone());
        assertEquals(Zone.AT_LOCATION, obi.getZone());
        int lostBefore = scn.GetDSLostPileCount();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        // 6 Force, plus The Circle Is Now Complete (a Used Interrupt) lost when the action finishes.
        assertEquals(7, scn.GetDSLostPileCount() - lostBefore);
    }
}
