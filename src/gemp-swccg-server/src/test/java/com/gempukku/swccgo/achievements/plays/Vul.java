package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Vul Tazaene: "Twice during battle at same system, may use 2 Force to add 2 to any destiny of 2." Kiffex doubles him
 * when Light occupies it with exactly two starships, so he adds 4 to a destiny of 4. Vul pilots Gold 5 next to Red 3;
 * Dark's TIE is piloted by DS-61-2. With Red 2 there as well (three starships) Kiffex does not double him, and he adds 2
 * to a destiny of 2; Luke then pilots Red 3, because without the doubling Vul's ability alone is too low to draw
 * battle destiny. Light initiates and draws one battle destiny; Dark passes the destiny window and Light uses Vul.
 */
final class Vul {
    private Vul() {
    }

    static VirtualTableScenario scenario() {
        return PlaysTable.open(
                new HashMap<>() {{
                    put("vul", "6_045");
                    put("kiffex", "6_083");
                    put("red2", "2_070");
                    put("luke", "1_019");
                    put("gold5", "1_142");
                    put("red3", "1_145");
                }},
                new HashMap<>() {{
                    put("tie", "1_300");
                    put("ds612", "1_173");
                }});
    }

    /** Kiffex with two starships: Vul doubled, 4 added to a battle destiny of 4. */
    static void doubledAddsFourToFour(VirtualTableScenario scn) {
        battleAndAddWithVul(scn, false, 4, 4);
    }

    /** Kiffex with three starships: Vul not doubled, 2 added to a battle destiny of 2. */
    static void addsTwoToTwo(VirtualTableScenario scn) {
        battleAndAddWithVul(scn, true, 2, 2);
    }

    /** Light battles at Kiffex with destiny {@code destiny} on top and Vul's action waiting. */
    private static void battleAndAddWithVul(VirtualTableScenario scn, boolean withRed2, int destiny, int added) {
        var system = scn.GetLSCard("kiffex");
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scn.GetLSCard("gold5"), scn.GetLSCard("red3"), scn.GetDSCard("tie"));
        if (withRed2) {
            // A third starship, and Luke (ability 4) piloting Red 3 so Light still has the ability to draw destiny.
            scn.MoveCardsToLocation(system, scn.GetLSCard("red2"));
            scn.BoardAsPilot(scn.GetLSCard("red3"), scn.GetLSCard("luke"));
        }
        scn.BoardAsPilot(scn.GetLSCard("gold5"), scn.GetLSCard("vul"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("ds612"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(4);
        scn.PrepareLSDestiny(destiny);
        scn.LSInitiateBattle(system);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponses();
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("vul"), "Add " + added);
        scn.PassAllResponses();
        assertEquals(destiny + added, scn.GetLSTotalDestiny());
    }
}
