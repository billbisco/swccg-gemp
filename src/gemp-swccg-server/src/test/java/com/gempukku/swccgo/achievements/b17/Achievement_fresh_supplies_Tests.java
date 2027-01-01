package com.gempukku.swccgo.achievements.b17;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Fresh Supplies (fresh-supplies), Force group, 3 points, Light Side.
 * Catalog wording: "Your Hydroponics Station with a Vaporator lets you draw 2 Force into hand in one activate phase."
 * <p>
 * Hydroponics Station lets the first Force activated be drawn into hand, and the second too while a Vaporator is on
 * table (see ActivationTable). Light activates 3 Force. Changed by Bill 21 Dec 2026: the wording names the Vaporator
 * (the second draw needs one), and the row is earned the moment the second card goes into hand.
 */
public class Achievement_fresh_supplies_Tests {
    private static final String ID = "fresh-supplies";

    @Test
    public void FreshSuppliesCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Fresh Supplies", row.name());
        assertEquals("Your Hydroponics Station with a Vaporator lets you draw 2 Force into hand in one activate phase.", row.description());
        assertEquals(3, row.points());
        assertEquals("Force", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void TwoDrawsWithAVaporatorEarnItForLightOnly() {
        var scn = ActivationTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ActivationTable.hydroponics(scn, true);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        ActivationTable.lightActivatesAndDraws(scn, 2);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("2", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ItIsEarnedTheMomentTheSecondCardGoesIntoHand() {
        var scn = ActivationTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ActivationTable.hydroponics(scn, true);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        int hand = scn.GetLSHandCount();
        scn.LSChooseAction("Activate Force");
        scn.LSDecided(3);
        scn.DSDecided(3);

        // The first activated Force goes into hand: not yet.
        scn.LSExpectDecision("Force just activated");
        scn.LSChooseAction("Draw activated Force into hand");
        assertEquals(hand + 1, scn.GetLSHandCount());
        awards.AssertNobodyEarned(ID);
        scn.PassResponses("PUT_TO_HAND_FROM_OFF_TABLE");
        scn.PassResponses("REMOVE_FROM_CARD_PILE");

        // The second goes into hand: earned at once, before any response or the third activation.
        scn.LSExpectDecision("Force just activated");
        scn.LSChooseAction("Draw activated Force into hand");
        assertEquals(hand + 2, scn.GetLSHandCount());
        awards.AssertEarned(scn.LS, ID);
    }

    @Test
    public void OneDrawWithoutAVaporatorDoesNotEarnIt() {
        var scn = ActivationTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ActivationTable.hydroponics(scn, false);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        // No Vaporator: only the first Force may be drawn.
        ActivationTable.lightActivatesAndDraws(scn, 1);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OneDrawThisTurnAndOneNextTurnDoNotEarnIt() {
        var scn = ActivationTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ActivationTable.hydroponics(scn, true);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        // Light passes the second draw this turn.
        ActivationTable.lightActivatesAndDraws(scn, 1);
        ActivationTable.lightEndsActivation(scn);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        ActivationTable.lightActivatesAndDraws(scn, 1);

        // Two draws, but in two activate phases.
        awards.AssertNobodyEarned(ID);
    }
}
