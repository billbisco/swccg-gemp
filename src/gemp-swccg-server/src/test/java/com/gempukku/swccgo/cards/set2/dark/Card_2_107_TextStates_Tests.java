package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.time.LocalDate;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Text states of U-3PO (Yoo-Threepio) (2_107o; docs/legacy-versions.md "Text states").
 * As printed his game text is canceled once his cover is broken: if he goes Undercover again he adds no power to the Light
 * Side. Otherwise he plays as the current card (Undercover spies deploy only to sites).
 */
public class Card_2_107_TextStates_Tests extends TextStateTestBase {
    @Test
    public void U3POPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of(), Map.of("card", "2_107o"));
        var card = scn.GetDSCard("card");
        assertTextState(card, "2_107", "Printed",
                "Deploy on opponent's side as an Undercover spy (except that if present during a battle at a site, adds its power to Light Side). If spy's 'cover is broken,' the above 'game text' is canceled and Light Side may use as if 'stolen'.",
                LocalDate.of(1996, 7, 1), LocalDate.of(2023, 2, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNIQUE, blueprint.getUniqueness());
        assertEquals(3, blueprint.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(3, blueprint.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(1, blueprint.getPower(), VirtualTableScenario.epsilon);
        assertEquals(3, blueprint.getForfeit(), VirtualTableScenario.epsilon);
    }

    /** U-3PO's cover was broken and Light Side did not steal him; he then goes Undercover again (Undercover) and a battle starts at his site. */
    private static VirtualTableScenario undercoverAgain(String id) {
        var scn = ground(Map.of("qam", "210_24"), Map.of("u3po", id, "undercover", "2_129"));
        var site = scn.GetDSStartingLocation();
        var u3po = scn.GetDSCard("u3po");
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("qam"));
        scn.MoveCardsToDSHand(u3po, scn.GetDSCard("undercover"));
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(u3po);
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertTrue(u3po.isUndercover());
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSPlayCard(scn.GetLSCard("qam"), "Break a spy's cover");
        scn.LSChooseCard(u3po);
        scn.PassAllResponses();
        assertFalse(u3po.isUndercover());
        assertTrue(scn.LSDecisionAvailable("steal"));
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertEquals(scn.DS, u3po.getOwner());
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("undercover"));
        scn.DSChooseCard(u3po);
        scn.PassAllResponses();
        assertTrue(u3po.isUndercover());
        scn.MoveCardsToLocation(site, scn.GetLSFiller(1), scn.GetDSFiller(1));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        return scn;
    }

    @Test
    public void U3POPrintedAddsNoPowerOnceHisCoverWasBroken() {
        var printed = undercoverAgain("2_107o");
        assertEquals(1, printed.GetLSTotalPower());
        var bare = undercoverAgain("2_107");
        assertEquals(2, bare.GetLSTotalPower());
    }

    @Test
    public void U3POPrintedAddsHisPowerToLightSideWhileUndercover() {
        var scn = ground(Map.of(), Map.of("u3po", "2_107o"));
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("u3po"), scn.GetLSFiller(1), scn.GetDSFiller(1));
        scn.MakeCardGoUndercover(scn.GetDSCard("u3po"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        assertEquals(2, scn.GetLSTotalPower());
    }
}
