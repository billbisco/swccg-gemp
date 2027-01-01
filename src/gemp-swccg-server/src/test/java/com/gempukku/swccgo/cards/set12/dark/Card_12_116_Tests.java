package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_12_116_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("falcon", "1_143");
                    put("speeder", "3_69");
                    put("leia", "1_17");
                    put("ryyder", "12_8");
                    put("luke", "1_19");
                    put("yarua", "12_34");
                }},
                new HashMap<>() {{
                    put("argente", "12_116");
                    put("senate", "12_167");
                    put("dod", "12_110");
                    put("moe", "12_97");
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
    public void PasselArgenteStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("argente").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getPolitics(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.REPUBLIC);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SENATOR);
        }});
    }

    @Test
    public void PasselArgenteHasAgendasAmbitionAndTaxation() {
        var scn = GetScenario();
        var argente = scn.GetDSCard("argente");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), argente);
        var query = scn.game().getModifiersQuerying();
        for (var agenda : Agenda.values()) {
            assertEquals(agenda == Agenda.AMBITION || agenda == Agenda.TAXATION, query.hasAgenda(scn.gameState(), argente, agenda));
        }
    }

    /** Three Dark Side senators at the Galactic Senate. */
    private void TakeSenateMajority(VirtualTableScenario scn) {
        var argente = scn.GetDSCard("argente");
        var dod = scn.GetDSCard("dod");
        var moe = scn.GetDSCard("moe");
        var senate = scn.GetDSCard("senate");
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, argente, dod, moe);
    }

    @Test
    public void PasselArgenteMakesOpponentsNonUniqueStarshipsAndVehiclesCostTwoMoreAndLoseOnePowerInSenateMajority() {
        var scn = GetScenario();
        //test1: non-unique starship and vehicle
        //test2: the unique starship and your own starship are unchanged
        var xwing = scn.GetLSCard("xwing");
        var speeder = scn.GetLSCard("speeder");
        var falcon = scn.GetLSCard("falcon");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveCardsToLSHand(xwing, speeder, falcon);
        scn.MoveCardsToDSHand(tie);
        int falconCost = scn.GetDeployCost(falcon);
        int tieCost = scn.GetDeployCost(tie);
        assertEquals(2, scn.GetDeployCost(xwing));
        TakeSenateMajority(scn);
        assertEquals(2 + 2, scn.GetDeployCost(xwing)); //test1
        assertEquals(2 + 2, scn.GetDeployCost(speeder));
        assertEquals(falconCost, scn.GetDeployCost(falcon)); //test2
        assertEquals(tieCost, scn.GetDeployCost(tie));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), xwing, speeder);
        assertEquals(3 - 1, scn.GetPower(speeder)); //test1
    }

    @Test
    public void PasselArgenteDoesNothingToStarshipsWithoutASenateMajority() {
        var scn = GetScenario();
        //test1: Argente alone at another site
        var xwing = scn.GetLSCard("xwing");
        var speeder = scn.GetLSCard("speeder");
        var argente = scn.GetDSCard("argente");
        var senate = scn.GetDSCard("senate");

        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLSHand(xwing);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), argente, speeder);
        assertEquals(2, scn.GetDeployCost(xwing)); //test1
        assertEquals(3, scn.GetPower(speeder));
    }

    @Test
    public void PasselArgenteIsPoliticsPlusOneForEachOpponentsSenatorAtSameSite() {
        var scn = GetScenario();
        //test1: two senators of the opponent
        //test2: a non-senator, your own senator and a senator elsewhere do not count
        var leia = scn.GetLSCard("leia");
        var ryyder = scn.GetLSCard("ryyder");
        var luke = scn.GetLSCard("luke");
        var yarua = scn.GetLSCard("yarua");
        var argente = scn.GetDSCard("argente");
        var dod = scn.GetDSCard("dod");
        var senate = scn.GetDSCard("senate");

        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, argente, dod, luke);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), yarua);
        var query = scn.game().getModifiersQuerying();
        assertEquals(2, query.getPolitics(scn.gameState(), argente), scn.epsilon); //test2
        scn.MoveCardsToLocation(senate, leia, ryyder);
        assertEquals(2 + 2, query.getPolitics(scn.gameState(), argente), scn.epsilon); //test1
    }
}
