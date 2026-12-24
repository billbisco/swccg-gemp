package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.time.LocalDate;
import java.util.Map;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Text states of Fall Back! (3_42o; docs/legacy-versions.md "Text states").
 * As printed all your characters there move, also those aboard a vehicle or starship at the site (the current text:
 * "present in battle").
 */
public class Card_3_042_TextStates_Tests extends TextStateTestBase {
    @Test
    public void FallBackPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of("card", "3_42o"), Map.of());
        var card = scn.GetLSCard("card");
        assertTextState(card, "3_42", "Printed",
                "If opponent just initiated a battle at an exterior site with more than double your total power, use 1 Force to cancel the battle and move all your characters there to an adjacent site where the opponent has no presence.",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNRESTRICTED, blueprint.getUniqueness());
        assertEquals(5, blueprint.getDestiny(), VirtualTableScenario.epsilon);
    }

    /** A Rebel Trooper at Ice Plains and one aboard an enclosed Snowspeeder there are battled by seven times their power. */
    private static VirtualTableScenario fallBack(String id) {
        var scn = ground(Map.of("fallback", id, "speeder", "3_69"), Map.of("plains", "3_148", "ridge", "3_149", "kitik", "1_183", "vader", "1_168"));
        var plains = scn.GetDSCard("plains");
        scn.StartGame();
        scn.MoveLocationToTable(plains);
        scn.MoveLocationToTable(scn.GetDSCard("ridge"));
        scn.MoveCardsToLocation(plains, scn.GetLSFiller(1), scn.GetLSCard("speeder"), scn.GetDSCard("kitik"), scn.GetDSCard("vader"), scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.BoardAsPassenger(scn.GetLSCard("speeder"), scn.GetLSFiller(2));
        scn.MoveCardsToLSHand(scn.GetLSCard("fallback"));
        scn.LSActivateForceCheat(2);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSUseCardAction(plains, "Initiate battle");
        scn.PassForceUseResponses();
        assertTrue(passResponsesUntil(scn, () -> lightMay(scn, scn.GetLSCard("fallback"), "Fall back")));
        scn.LSPlayCard(scn.GetLSCard("fallback"), "Fall back");
        scn.LSChooseCard(scn.GetDSCard("ridge"));
        for (int i = 0; i < 30 && scn.IsActiveBattle(); ++i) {
            if (scn.LSHasCardChoiceAvailable(scn.GetLSFiller(1))) {
                scn.LSChooseCard(scn.GetLSFiller(1));
            }
            else if (scn.LSHasCardChoiceAvailable(scn.GetLSFiller(2))) {
                scn.LSChooseCard(scn.GetLSFiller(2));
            }
            else if (scn.LSHasCardChoiceAvailable(scn.GetDSCard("ridge"))) {
                scn.LSChooseCard(scn.GetDSCard("ridge"));
            }
            else {
                scn.PlayerPass(scn.GetDecidingPlayer());
            }
        }
        assertFalse(scn.IsActiveBattle());
        assertAtLocation(scn.GetDSCard("ridge"), scn.GetLSFiller(1));
        return scn;
    }

    @Test
    public void FallBackPrintedMovesCharactersAboardVehiclesToo() {
        var printed = fallBack("3_42o");
        assertAtLocation(printed.GetDSCard("ridge"), printed.GetLSFiller(2));
        assertAtLocation(printed.GetDSCard("plains"), printed.GetLSCard("speeder"));

        var bare = fallBack("3_42");
        assertTrue(bare.IsAboard(bare.GetLSCard("speeder"), bare.GetLSFiller(2)));
    }
}
