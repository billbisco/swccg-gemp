package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_14_036_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("steady", "14_36");
                    put("plains", "12_79");
                    put("entrance", "14_50");
                    put("chambers", "14_49");
                    put("swamp", "12_80");
                    put("warrior1", "12_7");
                    put("warrior2", "12_7");
                    put("jarjar", "14_10");
                    put("fambaa", "14_59");
                    put("kaadu", "14_61");
                    put("han", "1_11");
                    put("traffic", "1_66");
                }},
                new HashMap<>() {{
                    put("alter", "1_234");
                    put("vader", "1_168");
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
    public void SteadySteadyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("steady").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Puts the cards at Battle Plains and Force drains there. */
    private int LSDrainAmountAtBattlePlainsWith(VirtualTableScenario scn, PhysicalCardImpl... cards) {
        var steady = scn.GetLSCard("steady");
        var plains = scn.GetLSCard("plains");
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLSSideOfTable(steady);
        scn.MoveCardsToLocation(plains, cards);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(plains);
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void SteadySteadyAddsTwoToYourForceDrainsAtBattlePlainsWithTwoGungansOfDifferentTitles() {
        var scn = GetScenario();
        var warrior1 = scn.GetLSCard("warrior1");
        var jarjar = scn.GetLSCard("jarjar");

        scn.StartGame();
        assertEquals(2 + 2, LSDrainAmountAtBattlePlainsWith(scn, warrior1, jarjar));
    }

    @Test
    public void SteadySteadyAddsNothingToForceDrainsWithTwoGungansOfTheSameTitle() {
        var scn = GetScenario();
        var warrior1 = scn.GetLSCard("warrior1");
        var warrior2 = scn.GetLSCard("warrior2");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        assertEquals(2, LSDrainAmountAtBattlePlainsWith(scn, warrior1, warrior2, han));
    }

    @Test
    public void SteadySteadyAddsNothingToForceDrainsAtOtherSites() {
        var scn = GetScenario();
        var steady = scn.GetLSCard("steady");
        var swamp = scn.GetLSCard("swamp");
        var warrior1 = scn.GetLSCard("warrior1");
        var jarjar = scn.GetLSCard("jarjar");

        scn.StartGame();
        scn.MoveLocationToTable(swamp);
        scn.MoveCardsToLSSideOfTable(steady);
        scn.MoveCardsToLocation(swamp, warrior1, jarjar);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(swamp);
        scn.PassForceDrainStartResponses();
        assertEquals(1, scn.GetForceDrainTotal());
    }

    private float Immunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void SteadySteadyGivesImmunityToGungansAndCreatureVehiclesWhereYourFambaaIsPresentWhileTwoUnderwaterSitesOnTable() {
        var scn = GetScenario();
        //test1: nothing with one underwater site on table
        //test2: Gungan, kaadu and the fambaa itself with two
        //test3: not Han, nor a Gungan at another site
        var steady = scn.GetLSCard("steady");
        var swamp = scn.GetLSCard("swamp");
        var entrance = scn.GetLSCard("entrance");
        var chambers = scn.GetLSCard("chambers");
        var fambaa = scn.GetLSCard("fambaa");
        var kaadu = scn.GetLSCard("kaadu");
        var warrior2 = scn.GetLSCard("warrior2");
        var han = scn.GetLSCard("han");
        var warrior1 = scn.GetLSCard("warrior1");

        scn.StartGame();
        scn.MoveLocationToTable(swamp);
        scn.MoveLocationToTable(entrance);
        scn.MoveCardsToLSSideOfTable(steady);
        scn.MoveCardsToLocation(swamp, fambaa, kaadu, warrior2, han);
        scn.MoveCardsToLocation(entrance, warrior1);
        assertEquals(0, Immunity(scn, warrior2), scn.epsilon); //test1
        scn.MoveLocationToTable(chambers);
        assertEquals(4, Immunity(scn, warrior2), scn.epsilon); //test2
        assertEquals(4, Immunity(scn, kaadu), scn.epsilon);
        assertEquals(4, Immunity(scn, fambaa), scn.epsilon);
        assertEquals(0, Immunity(scn, han), scn.epsilon); //test3
        assertEquals(0, Immunity(scn, warrior1), scn.epsilon);
    }

    @Test
    public void SteadySteadyIsImmuneToAlter() {
        var scn = GetScenario();
        var steady = scn.GetLSCard("steady");
        var traffic = scn.GetLSCard("traffic");
        var alter = scn.GetDSCard("alter");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(steady, traffic);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToDSHand(alter);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(alter);
        assertTrue(scn.DSHasCardChoiceAvailable(traffic));
        assertFalse(scn.DSHasCardChoiceAvailable(steady));
    }
}
