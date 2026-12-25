package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.time.LocalDate;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Gold 5 and Red 3 (1_142, 1_145; Players Committee errata of 2017: "This card has the Nav Computer icon") and their printed
 * texts 1_142o, 1_145o without that icon (docs/legacy-versions.md "Text states").
 */
public class Card_1_142_TextStates_Tests extends TextStateTestBase {
    @Test
    public void Gold5AndRed3PrintedTextsAndBareErrataTextsAreCorrect() {
        var scn = space(Map.of("gold5o", "1_142o", "gold5", "1_142", "red3o", "1_145o", "red3", "1_145"), Map.of());
        assertTextState(scn.GetLSCard("gold5o"), "1_142", "Printed",
                "May add 2 pilots or passengers, and 1 astromech. Must have pilot aboard to use power, maneuver or hyperspeed.",
                LocalDate.of(1995, 12, 1), LocalDate.of(2017, 5, 31));
        assertTextState(scn.GetLSCard("red3o"), "1_145", "Printed",
                "May add 1 pilot and 1 astromech. Must have pilot aboard to use power, maneuver or hyperspeed.",
                LocalDate.of(1995, 12, 1), LocalDate.of(2017, 5, 31));
        assertEquals("May add 2 pilots or passengers, and 1 astromech.", scn.GetLSCard("gold5").getBlueprint().getGameText());
        assertEquals("May add 1 pilot and 1 astromech.", scn.GetLSCard("red3").getBlueprint().getGameText());
        for (String name : new String[]{"gold5", "red3"}) {
            assertTrue(scn.GetLSCard(name).getBlueprint().hasIcon(Icon.NAV_COMPUTER));
            assertFalse(scn.GetLSCard(name + "o").getBlueprint().hasIcon(Icon.NAV_COMPUTER));
        }
    }

    /** A piloted starship without an astromech may move from Yavin 4 (parsec 4) to Kessel (parsec 6). */
    private static boolean mayMoveThroughHyperspace(String id) {
        var scn = space(Map.of("ship", id, "pilot", "1_27", "yavin", "1_135", "kessel", "1_126"), Map.of());
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("ship"));
        scn.BoardAsPilot(scn.GetLSCard("ship"), scn.GetLSCard("pilot"));
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.MOVE);
        return lightMay(scn, scn.GetLSCard("ship"), "hyperspeed");
    }

    @Test
    public void Gold5AndRed3NeedAnAstromechToUseHyperspeedOnlyAsPrinted() {
        assertTrue(mayMoveThroughHyperspace("1_142"));
        assertTrue(mayMoveThroughHyperspace("1_145"));
        assertFalse(mayMoveThroughHyperspace("1_142o"));
        assertFalse(mayMoveThroughHyperspace("1_145o"));
    }
}
