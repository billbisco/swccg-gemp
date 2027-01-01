package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_6_030_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ortolan", "6_30");
                    put("ortolan2", "6_30");
                    put("command", "3_57");
                    put("defensive", "3_56");
                }},
                new HashMap<>() {{
                    put("garrison", "104_7");
                    put("dining", "5_168");
                    put("walker", "3_157");
                    put("walker2", "3_157");
                    put("walker3", "3_157");
                    put("walker4", "3_157");
                    put("ridge", "3_149");
                    put("plains", "3_148");
                    put("wampa", "3_150");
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
    public void OrtolanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("ortolan").getBlueprint();

        assertEquals("Ortolan", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.ORTOLAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void OrtolanHasPowerAndForfeitPlusTwoOnHothOrAtDiningRoom() {
        var scn = GetScenario();
        //test1: not elsewhere
        //test2: on Hoth
        //test3: at the Dining Room
        var ortolan = scn.GetLSCard("ortolan");
        var command = scn.GetLSCard("command");
        var dining = scn.GetDSCard("dining");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(command);
        scn.MoveLocationToTable(dining);
        scn.MoveCardsToLocation(dsLocation, ortolan);
        assertEquals(1, scn.GetPower(ortolan)); //test1
        assertEquals(2, scn.GetForfeit(ortolan));
        scn.MoveCardsToLocation(command, ortolan);
        assertEquals(3, scn.GetPower(ortolan)); //test2
        assertEquals(4, scn.GetForfeit(ortolan));
        scn.MoveCardsToLocation(dining, ortolan);
        assertEquals(3, scn.GetPower(ortolan)); //test3
        assertEquals(4, scn.GetForfeit(ortolan));
    }

    /** AT-ATs at the first three of these sites (Defensive Perimeter, North Ridge, Ice Plains, Wampa Cave) and Dark Side holding Walker Garrison. */
    private void SetUpWalkers(VirtualTableScenario scn) {
        var command = scn.GetLSCard("command");
        var defensive = scn.GetLSCard("defensive");
        var garrison = scn.GetDSCard("garrison");
        var walker = scn.GetDSCard("walker");
        var walker2 = scn.GetDSCard("walker2");
        var walker3 = scn.GetDSCard("walker3");
        var ridge = scn.GetDSCard("ridge");
        var plains = scn.GetDSCard("plains");
        var wampa = scn.GetDSCard("wampa");
        scn.MoveCardsToDSHand(garrison);
        scn.MoveLocationToTable(command);
        scn.MoveLocationToTable(defensive);
        scn.MoveLocationToTable(ridge);
        scn.MoveLocationToTable(plains);
        scn.MoveLocationToTable(wampa);
        scn.MoveCardsToLocation(defensive, walker);
        scn.MoveCardsToLocation(ridge, walker2);
        scn.MoveCardsToLocation(plains, walker3);
    }

    @Test
    public void OrtolanWalkerGarrisonNeedsOneMoreHothSiteWhileAtMarkerSite() {
        var scn = GetScenario();
        //test1: three sites are enough while he is elsewhere
        //test2: not while he is at a marker site
        //test3: four sites are
        var ortolan = scn.GetLSCard("ortolan");
        var garrison = scn.GetDSCard("garrison");
        var walker4 = scn.GetDSCard("walker4");
        var ridge = scn.GetDSCard("ridge");
        var wampa = scn.GetDSCard("wampa");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        SetUpWalkers(scn);
        scn.MoveCardsToLocation(dsLocation, ortolan);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(garrison)); //test1
        scn.MoveCardsToLocation(ridge, ortolan);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(garrison)); //test2
        scn.MoveCardsToLocation(wampa, walker4);
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.DSCardPlayAvailable(garrison)); //test3
    }

    @Test
    public void OrtolanIsCumulativeForWalkerGarrison() {
        var scn = GetScenario();
        var ortolan = scn.GetLSCard("ortolan");
        var ortolan2 = scn.GetLSCard("ortolan2");
        var garrison = scn.GetDSCard("garrison");
        var walker4 = scn.GetDSCard("walker4");
        var ridge = scn.GetDSCard("ridge");
        var wampa = scn.GetDSCard("wampa");

        scn.StartGame();
        SetUpWalkers(scn);
        scn.MoveCardsToLocation(wampa, walker4);
        scn.MoveCardsToLocation(ridge, ortolan);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(garrison));
        scn.MoveCardsToLocation(ridge, ortolan2);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(garrison));
    }
}
