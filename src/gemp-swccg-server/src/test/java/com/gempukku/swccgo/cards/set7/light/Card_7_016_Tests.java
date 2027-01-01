package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_7_016_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rue", "7_16");
                    put("red7", "7_146");
                    put("xwing", "1_144");
                    put("ralltiir", "2_65");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("dsralltiir", "2_148");
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ElyhekRueStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("rue").getBlueprint();

        assertEquals("Elyhek Rue", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.PILOT);
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RED_SQUADRON);
        }});
    }

    @Test
    public void ElyhekRueAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var rue = scn.GetLSCard("rue");
        var xwing = scn.GetLSCard("xwing");
        var tatooine = scn.GetLSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, xwing);
        scn.BoardAsPilot(xwing, rue);
        assertEquals(3 + 2, scn.GetPower(xwing));
    }

    /** Total power of Light Side after the power segment, with a destiny of 3 on top of Reserve Deck. */
    private int TotalPower(VirtualTableScenario scn, String starfighter) {
        var rue = scn.GetLSCard("rue");
        var tatooine = scn.GetLSCard("tatooine");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, scn.GetLSCard(starfighter), tie);
        scn.BoardAsPilot(scn.GetLSCard(starfighter), rue);
        scn.LSStartBattleAndSkipToWeaponsSegment(tatooine);
        scn.PrepareLSDestiny(3);
        scn.SkipToPowerSegment();
        scn.PassDestinyDrawResponses();
        return scn.GetLSTotalPower();
    }

    @Test
    public void ElyhekRueAddsOneDestinyToTotalPowerWhenPilotingRed7DuringBattle() {
        var scn = GetScenario();
        //test1: Red 7: 3 + 2 + 3
        //test2: Red 1: 3 + 2
        assertEquals(8, TotalPower(scn, "red7")); //test1
        assertEquals(5, TotalPower(GetScenario(), "xwing")); //test2
    }

    /** Light Side Force drain at the system. */
    private int DrainTotal(VirtualTableScenario scn, String system) {
        var rue = scn.GetLSCard("rue");
        var xwing = scn.GetLSCard("xwing");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard(system));
        scn.MoveCardsToLocation(scn.GetLSCard(system), xwing);
        scn.BoardAsPilot(xwing, rue);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSCard(system));
        scn.PassAllResponsesUntil("Choose Force to lose");
        return scn.GetForceDrainTotal();
    }

    @Test
    public void ElyhekRueAddsOneToYourForceDrainsAtRalltiirSystemWhileThere() {
        var scn = GetScenario();
        //test1: Ralltiir
        //test2: Tatooine
        assertEquals(1 + 1, DrainTotal(scn, "ralltiir")); //test1
        assertEquals(1, DrainTotal(GetScenario(), "tatooine")); //test2
    }
}
