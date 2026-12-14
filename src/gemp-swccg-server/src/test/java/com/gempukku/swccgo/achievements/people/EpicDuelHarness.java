package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Cloud City Epic Duel (5_129) started by Vader's Obsession, with Luke and Vader present.
 * Dark destinies 7 and 6 plus Vader's ability 6 is 19.
 * Light destinies 0 and 1 plus Luke's ability 4 is 5. Luke loses.
 */
final class EpicDuelHarness {
    private EpicDuelHarness() {
    }

    static VirtualTableScenario ready() {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of("luke", "1_019")),
                new HashMap<>(Map.of(
                        "epic", "5_129",
                        "obsession", "101_6",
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
        scn.MoveCardsToDSHand(scn.GetDSCard("obsession"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.EnsureLSForcePile(10);
        scn.EnsureDSForcePile(10);
        scn.SkipToDSTurn(Phase.MOVE);
        // Last card placed is drawn first. Dark draws 7 then 6. Light draws 0 then 1.
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSDestiny(6), scn.GetDSDestiny(7));
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSDestiny(1), scn.GetLSDestiny(0));
        return scn;
    }

    /** Luke loses. {@code cross} is Light's choice to cross him instead of losing him. */
    static void lukeLoses(VirtualTableScenario scn, boolean cross) {
        var luke = scn.GetLSCard("luke");
        scn.DSUseCardAction(scn.GetDSCard("obsession"), "Initiate epic duel");
        scn.DSExpectDecision("Choose Dark Side character");
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.DSExpectDecision("Choose Light Side character");
        scn.DSChooseCard(luke);
        // Each duel destiny has a run of optional responses. Pass them until the result choice.
        for (int i = 0; i < 80; i++) {
            var step = scn.GetCurrentDecision();
            if (step == null || !step.getText().toLowerCase().contains("optional"))
                break;
            if (scn.DSGetDecision() != null)
                scn.DSPass();
            else
                scn.LSPass();
        }
        scn.LSExpectDecision("Choose result");
        scn.LSChooseOption(cross ? "Cross Luke" : "Lose Luke");
        scn.PassAllResponses();
        while (scn.AwaitingLSForceLossPayment() || scn.AwaitingDSForceLossPayment()) {
            if (scn.AwaitingLSForceLossPayment())
                scn.LSPayForceLossFromReserveDeck();
            else
                scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        assertEquals(cross, luke.isCrossedOver());
    }
}
