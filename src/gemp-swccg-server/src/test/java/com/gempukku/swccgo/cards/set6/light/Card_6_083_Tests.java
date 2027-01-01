package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class Card_6_083_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("kiffex", "6_83");
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                    put("xwing3", "1_146");
                    put("vul", "6_45");
                    put("gold5", "1_142");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("tie2", "1_304");
                    put("tie3", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void KiffexStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("kiffex").getBlueprint();

        assertEquals("Kiffex", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("kiffex")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetLSCard("kiffex")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private VirtualTableScenario BattleAtKiffex(int light, int dark) {
        var scn = GetScenario();
        var kiffex = scn.GetLSCard("kiffex");
        scn.StartGame();
        scn.MoveLocationToTable(kiffex);
        for (var ship : List.of("xwing", "xwing2", "xwing3").subList(0, light)) scn.MoveCardsToLocation(kiffex, scn.GetLSCard(ship));
        for (var ship : List.of("tie", "tie2", "tie3").subList(0, dark)) scn.MoveCardsToLocation(kiffex, scn.GetDSCard(ship));
        scn.LSStartBattleAndSkipToWeaponsSegment(kiffex);
        return scn;
    }

    @Test
    public void KiffexAddsTwoToLightSideTotalPowerWithExactlyTwoStarships() {
        assertEquals(3, BattleAtKiffex(1, 1).GetLSTotalPower());
        assertEquals(8, BattleAtKiffex(2, 1).GetLSTotalPower());
        assertEquals(9, BattleAtKiffex(3, 1).GetLSTotalPower());
    }

    @Test
    public void KiffexAddsTwoToDarkSideTotalPowerWithExactlyTwoStarships() {
        assertEquals(1, BattleAtKiffex(2, 1).GetDSTotalPower());
        assertEquals(4, BattleAtKiffex(1, 2).GetDSTotalPower());
        assertEquals(3, BattleAtKiffex(1, 3).GetDSTotalPower());
    }

    @Test
    public void KiffexDoublesVulTazaeneAnywhereWithExactlyTwoLightSideStarships() {
        var scn = GetScenario();
        var kiffex = scn.GetLSCard("kiffex");
        var xwing = scn.GetLSCard("xwing");
        var xwing2 = scn.GetLSCard("xwing2");
        var xwing3 = scn.GetLSCard("xwing3");
        var vul = scn.GetLSCard("vul");
        var gold5 = scn.GetLSCard("gold5");
        var elsewhere = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(kiffex);
        scn.MoveCardsToLocation(elsewhere, gold5);
        scn.BoardAsPilot(gold5, vul);
        scn.MoveCardsToLocation(kiffex, xwing);
        assertEquals(4, scn.GetPower(gold5));
        scn.MoveCardsToLocation(kiffex, xwing2);
        assertEquals(6, scn.GetPower(gold5));
        scn.MoveCardsToLocation(kiffex, xwing3);
        assertEquals(4, scn.GetPower(gold5));
    }
}
