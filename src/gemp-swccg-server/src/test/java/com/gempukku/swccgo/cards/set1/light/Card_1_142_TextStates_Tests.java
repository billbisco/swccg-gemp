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
 * texts without that icon: 1_142o, 1_145o (December 1995) and the white-border 51_142, 51_145 (April 1996), which add a
 * sentence about needing a pilot (docs/legacy-versions.md "Text states").
 */
public class Card_1_142_TextStates_Tests extends TextStateTestBase {
    @Test
    public void Gold5AndRed3PrintedTextsAndBareErrataTextsAreCorrect() {
        String pilot = " Must have pilot aboard to use power, maneuver or hyperspeed.";
        Map<String, String> texts = Map.of("142", "May add 2 pilots or passengers, and 1 astromech.", "145", "May add 1 pilot and 1 astromech.");
        texts.forEach((number, text) -> {
            var scn = space(Map.of("limited", "1_" + number + "o", "unlimited", "51_" + number, "current", "1_" + number), Map.of());
            assertTextState(scn.GetLSCard("limited"), "1_" + number, "Printed", text,
                    LocalDate.of(1995, 12, 1), LocalDate.of(1996, 4, 1));
            assertTextState(scn.GetLSCard("unlimited"), "1_" + number, "Unlimited", text + pilot,
                    LocalDate.of(1996, 4, 1), LocalDate.of(2017, 5, 31));
            assertEquals(text, scn.GetLSCard("current").getBlueprint().getGameText());
            assertTrue(scn.GetLSCard("current").getBlueprint().hasIcon(Icon.NAV_COMPUTER));
            assertFalse(scn.GetLSCard("limited").getBlueprint().hasIcon(Icon.NAV_COMPUTER));
            assertFalse(scn.GetLSCard("unlimited").getBlueprint().hasIcon(Icon.NAV_COMPUTER));
        });
    }

    /** The pilot sentence of 1996 is a rule for every starship: with or without it, power and maneuver need a pilot. */
    @Test
    public void Gold5AndRed3NeedAPilotForPowerAndManeuverInEveryText() {
        for (String id : new String[]{"1_142o", "51_142", "1_142", "1_145o", "51_145", "1_145"}) {
            var scn = space(Map.of("ship", id, "pilot", "1_27", "yavin", "1_135"), Map.of());
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("yavin"));
            scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("ship"));
            assertEquals(id, 0, scn.game().getModifiersQuerying().getPower(scn.gameState(), scn.GetLSCard("ship")), 0.01);
            assertEquals(id, 0, scn.game().getModifiersQuerying().getManeuver(scn.gameState(), scn.GetLSCard("ship")), 0.01);
            scn.BoardAsPilot(scn.GetLSCard("ship"), scn.GetLSCard("pilot"));
            assertTrue(id, scn.game().getModifiersQuerying().getPower(scn.gameState(), scn.GetLSCard("ship")) > 0);
            assertTrue(id, scn.game().getModifiersQuerying().getManeuver(scn.gameState(), scn.GetLSCard("ship")) > 0);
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
        assertFalse(mayMoveThroughHyperspace("51_142"));
        assertFalse(mayMoveThroughHyperspace("51_145"));
    }
}
