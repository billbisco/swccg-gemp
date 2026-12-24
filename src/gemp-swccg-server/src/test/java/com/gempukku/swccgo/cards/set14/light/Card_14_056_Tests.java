package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_056_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bravo", "14_56");
                    put("arven", "14_15");
                    put("rya", "14_17");
                    put("naboo", "12_78");
                    put("corvette", "1_140");
                    put("wedge", "2_23");
                }},
                new HashMap<>() {{
                    put("kessel", "1_288");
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
    public void Bravo4StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("bravo").getBlueprint();

        assertEquals("Bravo 4", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.N_1_STARFIGHTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.STARSHIP);
            add(Icon.REPUBLIC);
            add(Icon.NAV_COMPUTER);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BRAVO_SQUADRON);
        }});
    }

    @Test
    public void Bravo4DeploysForOneLessToNaboo() {
        var scn = GetScenario();
        //Wedge, who deploys aboard with it, costs 2
        var bravo = scn.GetLSCard("bravo");
        var naboo = scn.GetLSCard("naboo");
        var wedge = scn.GetLSCard("wedge");

        scn.StartGame();
        scn.MoveLocationToTable(naboo);
        scn.MoveCardsToLSHand(bravo, wedge);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(6);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(bravo);
        scn.LSChooseCard(wedge);
        scn.LSChooseCard(naboo);
        scn.PassAllResponses();
        assertAtLocation(naboo, bravo);
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void Bravo4CostsOneToDeployElsewhere() {
        var scn = GetScenario();
        //Wedge, who deploys aboard with it, costs 2
        var bravo = scn.GetLSCard("bravo");
        var wedge = scn.GetLSCard("wedge");
        var kessel = scn.GetDSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLSHand(bravo, wedge);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(6);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(bravo);
        scn.LSChooseCard(wedge);
        scn.LSChooseCard(kessel);
        scn.PassAllResponses();
        assertAtLocation(kessel, bravo);
        assertEquals(force - 1 - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void Bravo4IsImmuneToAttritionLessThanFourWhileRyaPiloting() {
        var scn = GetScenario();
        //test1: not with another pilot
        //test2: with Rya
        var bravo = scn.GetLSCard("bravo");
        var arven = scn.GetLSCard("arven");
        var rya = scn.GetLSCard("rya");
        var kessel = scn.GetDSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, bravo);
        scn.BoardAsPilot(bravo, arven);
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), bravo), scn.epsilon); //test1
        scn.MoveCardsToLSHand(arven);
        scn.BoardAsPilot(bravo, rya);
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), bravo), scn.epsilon); //test2
    }

    @Test
    public void Bravo4AddsOneToYourForceDrainsWhileAtNabooSystem() {
        var scn = GetScenario();
        //test1: +1 at Naboo
        //test2: nothing at another system
        var bravo = scn.GetLSCard("bravo");
        var arven = scn.GetLSCard("arven");
        var naboo = scn.GetLSCard("naboo");
        var corvette = scn.GetLSCard("corvette");
        var kessel = scn.GetDSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(naboo);
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(naboo, corvette);
        float nabooDrain = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), naboo, scn.LS);
        scn.MoveCardsToLocation(naboo, bravo);
        scn.BoardAsPilot(bravo, arven);
        assertEquals(nabooDrain + 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), naboo, scn.LS), scn.epsilon); //test1
        scn.MoveCardsToLocation(kessel, corvette);
        float kesselDrain = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), kessel, scn.LS);
        scn.MoveCardsToLocation(kessel, bravo);
        assertEquals(kesselDrain, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), kessel, scn.LS), scn.epsilon); //test2
        assertEquals(nabooDrain, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), naboo, scn.LS), scn.epsilon);
    }
}
