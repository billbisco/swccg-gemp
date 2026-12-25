package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_2_148_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tantive", "2_73");
                    put("corvette", "1_140");
                }},
                new HashMap<>() {{
                    put("card", "2_148");
                    put("devastator", "1_301");
                    put("tyrant", "3_153");
                }},
                15, 15,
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
    public void RalltiirDarkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(1, scn.GetIconCount(scn.GetDSCard("card"), Icon.DARK_FORCE));
        assertEquals(0, scn.GetIconCount(scn.GetDSCard("card"), Icon.LIGHT_FORCE));
        assertEquals(3, card.getParsec());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.DARK_FORCE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void RalltiirDarkAddsOneToPowerOfDevastatorAndTantiveIVHere() {
        var scn = GetScenario();
        //test1: Devastator 9 + 1, Tantive IV 5 + 1, others unchanged
        //test2: not at another system
        var ralltiir = scn.GetDSCard("card");
        var devastator = scn.GetDSCard("devastator");
        var tantive = scn.GetLSCard("tantive");
        var tyrant = scn.GetDSCard("tyrant");
        var corvette = scn.GetLSCard("corvette");
        scn.StartGame();
        scn.MoveLocationToTable(ralltiir);
        scn.MoveCardsToLocation(ralltiir, devastator, tantive, tyrant, corvette);
        assertEquals(10, scn.GetPower(devastator)); //test1
        assertEquals(6, scn.GetPower(tantive));
        assertEquals(8, scn.GetPower(tyrant));
        assertEquals(5, scn.GetPower(corvette));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), devastator, tantive);
        assertEquals(9, scn.GetPower(devastator)); //test2
        assertEquals(5, scn.GetPower(tantive));
    }

    private int ForceSpentToMove(VirtualTableScenario scn, PhysicalCardImpl starship, PhysicalCardImpl to) {
        int before = scn.GetDSForcePileCount();
        scn.DSMoveCard(starship, to);
        scn.PassAllResponses();
        assertAtLocation(to, starship);
        scn.LSPass();
        return before - scn.GetDSForcePileCount();
    }

    @Test
    public void RalltiirDarkLetsDevastatorMoveToAndFromHereForFree() {
        var scn = GetScenario();
        //test1: from here and to here
        //test2: another Star Destroyer uses 1 Force
        var ralltiir = scn.GetDSCard("card");
        var other = scn.GetLSStartingLocation();
        var devastator = scn.GetDSCard("devastator");
        var tyrant = scn.GetDSCard("tyrant");
        scn.StartGame();
        scn.MoveLocationToTable(ralltiir);
        scn.MoveCardsToLocation(ralltiir, devastator, tyrant);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.MOVE);
        assertEquals(0, ForceSpentToMove(scn, devastator, other)); //test1
        assertEquals(1, ForceSpentToMove(scn, tyrant, other)); //test2
        scn.SkipToDSTurn(Phase.MOVE);
        assertEquals(0, ForceSpentToMove(scn, devastator, ralltiir)); //test1
    }
}
