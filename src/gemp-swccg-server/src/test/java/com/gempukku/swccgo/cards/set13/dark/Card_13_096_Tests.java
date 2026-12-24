package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_13_096_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("beggar", "1_44");
                    put("frozen", "5_23");
                    put("sabacc", "5_39");
                    put("sabacc2", "5_39");
                    put("lando", "5_5");
                    put("dune", "1_130");
                }},
                new HashMap<>() {{
                    put("dsLando", "5_99");
                    put("dsSabacc", "5_134");
                    put("stormtrooper", "1_194");
                    put("fate", "13_96");
                }},
                30, 30,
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
    public void WellLetFateADecideHuhStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var bp = scn.GetDSCard("fate").getBlueprint();

        assertEquals("We'll Let Fate-a Decide, Huh?", bp.getTitle());
        assertEquals(Side.DARK, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(0, bp.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<>());
    }

    @Test
    public void WellLetFateADecideHuhCancelsBeggarAndFrozenAssets() {
        var scn = GetScenario();
        var beggar = scn.GetLSCard("beggar");
        var frozen = scn.GetLSCard("frozen");
        var dune = scn.GetLSCard("dune");
        var fate = scn.GetDSCard("fate");

        scn.StartGame();
        //test1: Beggar already on table; test2: Frozen Assets
        scn.MoveLocationToTable(dune);
        scn.MoveCardsToDSSideOfTable(fate);
        scn.MoveCardsToLSHand(beggar, frozen);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(5);
        scn.LSDeployCard(beggar);
        scn.LSChooseCard(dune);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, beggar); //test1
        scn.DSPass();
        scn.LSPlayCard(frozen);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, frozen); //test2
    }

    @Test
    public void WellLetFateADecideHuhCancelsOpponentsSabaccCardForOneForceFromHand() {
        var scn = GetScenario();
        var sabacc = scn.GetLSCard("sabacc");
        var sabacc2 = scn.GetLSCard("sabacc2");
        var lando = scn.GetLSCard("lando");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var fate = scn.GetDSCard("fate");

        scn.StartGame();
        //test1: 1 fate lost from hand; test2: sabacc canceled; test3: opponent may not play a second sabacc fate this turn
        scn.MoveCardsToDSSideOfTable(fate);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), lando);
        scn.MoveCardsToDSHand(stormtrooper);
        scn.MoveCardsToLSHand(sabacc, sabacc2);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(sabacc);
        scn.LSChooseCard(lando);
        scn.DSUseCardAction(fate);
        scn.PassAllResponses();
        scn.DSChooseCard(stormtrooper);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, stormtrooper); //test1
        assertInZone(Zone.LOST_PILE, sabacc); //test2
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(sabacc2)); //test3
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(sabacc2));
    }
}
