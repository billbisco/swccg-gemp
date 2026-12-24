package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_062_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mindful", "12_62");
                    put("cantina", "1_128");
                    put("docking", "12_86");
                    put("desert", "7_119");
                    put("goonee", "7_62");
                    put("encampment", "4_22");
                    put("insurrection", "8_40");
                }},
                new HashMap<>() {{
                    put("darkdocking", "12_177");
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
    public void MindfulOfTheFutureStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("mindful").getBlueprint();

        assertEquals("Mindful Of The Future", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void StartInHand(VirtualTableScenario scn) {
        var mindful = scn.GetLSCard("mindful");
        var cantina = scn.GetLSCard("cantina");
        var docking = scn.GetLSCard("docking");
        var desert = scn.GetLSCard("desert");
        scn.StartGame();
        scn.LSExpectDecision("starting interrupt");
        scn.LSPass();
        scn.MoveCardsToLSHand(mindful);
        scn.MoveCardsToBottomOfLSReserveDeck(cantina, docking, desert);
    }

    @Test
    public void MindfulOfTheFutureUsedDeploysUniqueBattlegroundNotOnTableForTwoForce() {
        var scn = GetScenario();
        //test1: neither the generic site nor the site of which a copy is on table
        //test2: 2 Force
        var mindful = scn.GetLSCard("mindful");
        var cantina = scn.GetLSCard("cantina");
        var darkdocking = scn.GetDSCard("darkdocking");

        StartInHand(scn);
        scn.MoveLocationToTable(darkdocking);
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayUsedInterrupt(mindful);
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount()); //test1
        assertEquals(force - 2, scn.GetLSForcePileCount()); //test2
        scn.LSChooseCard(cantina);
        scn.LSChooseCard(scn.GetDSStartingLocation());


        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, cantina);
        assertTrue(scn.GetLSUsedPile().contains(mindful));
    }

    @Test
    public void MindfulOfTheFutureUsedNeedsTwoForce() {
        var scn = GetScenario();
        var mindful = scn.GetLSCard("mindful");

        StartInHand(scn);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.DrainLSForcePileTo(1);
        scn.LSPass();
        scn.DSPass();
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.AwaitingLSMovePhaseActions());
        assertFalse(scn.LSCardPlayAvailable(mindful));
    }

    @Test
    public void MindfulOfTheFutureStartingDeploysFreeEffectWhichDeploysOnTable() {
        var scn = GetScenario();
        //test1: only the Effect that deploys on table
        //test2: on table, and the Interrupt is lost
        var mindful = scn.GetLSCard("mindful");
        var goonee = scn.GetLSCard("goonee");
        var encampment = scn.GetLSCard("encampment");
        var insurrection = scn.GetLSCard("insurrection");

        scn.StartGame();
        scn.MoveCardsToBottomOfLSReserveDeck(goonee, encampment, insurrection);
        scn.LSChooseCard(mindful);
        scn.PassAllResponses();

        assertInZone(Zone.SIDE_OF_TABLE, insurrection); //test2
        assertTrue(scn.GetLSLostPile().contains(mindful));
    }
}
