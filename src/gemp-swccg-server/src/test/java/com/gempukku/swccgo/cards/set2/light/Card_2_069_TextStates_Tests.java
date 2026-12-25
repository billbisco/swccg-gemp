package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.PowerModifier;
import java.time.LocalDate;
import java.util.Map;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Text states of Gold 2 (2_69o; docs/legacy-versions.md "Text states").
 * As printed Gold 2 only takes the place of the 'hit' starfighter: that starfighter is no longer 'hit', but it is not restored
 * to normal (e.g. ion damage stays), which the errata added.
 */
public class Card_2_069_TextStates_Tests extends TextStateTestBase {
    @Test
    public void Gold2PrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of("card", "2_69o"), Map.of());
        var card = scn.GetLSCard("card");
        assertTextState(card, "2_69", "Printed",
                "May add 2 pilots or passengers. May forfeit in place of any other starfighter hit by a weapon in Death Star: Trench. Must have pilot aboard to use power, maneuver or hyperspeed.",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNIQUE, blueprint.getUniqueness());
        assertEquals(2, blueprint.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(1, blueprint.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(2, blueprint.getPower(), VirtualTableScenario.epsilon);
        assertEquals(3, blueprint.getForfeit(), VirtualTableScenario.epsilon);
        assertEquals(4, blueprint.getManeuver(), VirtualTableScenario.epsilon);
        assertEquals(4, blueprint.getHyperspeed(), VirtualTableScenario.epsilon);
    }

    /** The X-wing (power reduced by 1 for the rest of the turn) is 'hit' in the Trench, and Gold 2 is forfeited in its place. */
    private static VirtualTableScenario forfeitGold2(String id) {
        var scn = space(Map.of("gold2", id, "xwing", "1_146", "trench", "2_62", "pilot", "1_27"),
                Map.of("tie", "1_304", "advanced1", "1_303", "advanced2", "1_303", "advanced3", "1_303", "cannon", "2_158", "deathstar", "2_143"));
        var trench = scn.GetLSCard("trench");
        var xwing = scn.GetLSCard("xwing");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("deathstar"));
        scn.MoveLocationToTable(trench);
        scn.MoveCardsToLocation(trench, scn.GetLSCard("gold2"), xwing, scn.GetDSCard("tie"), scn.GetDSCard("advanced1"), scn.GetDSCard("advanced2"), scn.GetDSCard("advanced3"));
        scn.BoardAsPilot(scn.GetLSCard("gold2"), scn.GetLSCard("pilot"));
        scn.AttachCardsTo(scn.GetDSCard("tie"), scn.GetDSCard("cannon"));
        scn.DSActivateForceCheat(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(trench);
        var weaker = new PowerModifier(scn.GetDSCard("tie"), xwing, -1);
        weaker.setPersistent(true);
        scn.game().getModifiersEnvironment().addUntilEndOfTurnModifier(weaker);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(scn.GetDSCard("cannon"), "Fire");
        scn.DSChooseCard(xwing);
        scn.PassAllResponses();
        assertTrue(xwing.isHit());
        assertEquals(2, scn.GetPower(xwing));
        scn.LSPass();
        scn.SkipToDamageSegment(false);
        scn.LSUseCardAction(scn.GetLSCard("gold2"));
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();
        if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("pilot"))) {
            scn.LSChooseCard(scn.GetLSCard("pilot"));
            scn.PassAllResponses();
        }
        assertTrue(scn.DescribeDecision(scn.LS), lost(scn.GetLSCard("gold2")));
        assertFalse(xwing.isHit());
        assertAtLocation(trench, xwing);
        return scn;
    }

    @Test
    public void Gold2PrintedTakesThePlaceOfTheHitStarfighterWithoutRestoringIt() {
        var printed = forfeitGold2("2_69o");
        assertEquals(2, printed.GetPower(printed.GetLSCard("xwing")));
        var bare = forfeitGold2("2_69");
        assertEquals(3, bare.GetPower(bare.GetLSCard("xwing")));
    }

    @Test
    public void Gold2PrintedTakesThePlaceOfStarfighterHitDuringAttackRun() {
        var scn = space(Map.of("gold2", "2_69o", "xwing", "1_146", "luke", "1_19", "torpedoes", "1_158", "ywing", "1_147", "wingman", "1_27",
                        "pilot", "1_27", "trench", "2_62", "attackRun", "2_42"),
                Map.of("tie", "1_303", "cannon", "2_158", "deathstar", "2_143"));
        var trench = scn.GetLSCard("trench");
        var gold2 = scn.GetLSCard("gold2");
        var xwing = scn.GetLSCard("xwing");
        var ywing = scn.GetLSCard("ywing");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("deathstar"));
        scn.MoveLocationToTable(trench);
        scn.AttachCardsTo(trench, scn.GetLSCard("attackRun"));
        scn.MoveCardsToLocation(scn.GetDSCard("deathstar"), xwing, ywing, gold2);
        scn.BoardAsPilot(xwing, scn.GetLSCard("luke"));
        scn.BoardAsPilot(ywing, scn.GetLSCard("wingman"));
        scn.BoardAsPilot(gold2, scn.GetLSCard("pilot"));
        scn.AttachCardsTo(xwing, scn.GetLSCard("torpedoes"));
        scn.MoveCardsToLocation(trench, scn.GetDSCard("tie"));
        scn.AttachCardsTo(scn.GetDSCard("tie"), scn.GetDSCard("cannon"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.EnsureDSForcePile(3);
        scn.LSUseCardAction(scn.GetLSCard("attackRun"), "Attempt to 'blow away' Death Star");
        passUntilLSIsAsked(scn, "Choose starfighter to move into trench");
        scn.LSChooseCard(ywing);
        passUntilLSIsAsked(scn, "Choose starfighter to move into trench");
        scn.LSChooseCard(gold2);
        passUntilLSIsAsked(scn, "provide cover");
        scn.LSPass();
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(scn.GetDSCard("cannon"), "Fire");
        scn.DSChooseCard(ywing);
        for (int i = 0; i < 40 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(gold2)); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.LSUseCardAction(gold2, "Forfeit in place of");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("pilot"));
        scn.PassAllResponses();
        assertTrue(lost(gold2));
        assertFalse(ywing.isHit());
        assertAtLocation(trench, ywing);
    }

    private static void passUntilLSIsAsked(VirtualTableScenario scn, String text) {
        for (int i = 0; i < 60 && !scn.LSDecisionAvailable(text); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.LSExpectDecision(text);
    }
}
