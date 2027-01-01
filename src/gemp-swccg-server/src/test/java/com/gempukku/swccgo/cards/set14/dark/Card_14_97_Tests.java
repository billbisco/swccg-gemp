package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_97_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("falcon", "109_2");
                    put("corvette", "1_140");
                    put("system", "1_127");
                }},
                new HashMap<>() {{
                    put("fighters", "14_97");
                    put("tie", "1_304");
                    put("hoth", "3_143");
                    put("warrior", "1_194");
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
    public void FightersStraightAheadStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("fighters").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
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

    @Test
    public void FightersStraightAheadDeploysOnTableAndIsImmuneToAlter() {
        var scn = GetScenario();
        var fighters = scn.GetDSCard("fighters");

        scn.StartGame();
        scn.MoveCardsToDSHand(fighters);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(fighters);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, fighters);
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), fighters, Title.Alter));
    }

    private float Generation(VirtualTableScenario scn, PhysicalCardImpl location, String player) {
        return scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), location, player);
    }

    @Test
    public void FightersStraightAheadAddsOneToYourForceGenerationAtSystemsYouControl() {
        var scn = GetScenario();
        //test1: a system you control
        //test2: not a system you merely occupy, a site you control or for the opponent
        var xwing = scn.GetLSCard("xwing");
        var system = scn.GetLSCard("system");
        var fighters = scn.GetDSCard("fighters");
        var tie = scn.GetDSCard("tie");
        var warrior = scn.GetDSCard("warrior");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToDSSideOfTable(fighters);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), warrior);
        float light = Generation(scn, system, scn.LS);
        assertEquals(1, Generation(scn, system, scn.DS), scn.epsilon);
        scn.MoveCardsToLocation(system, tie);
        assertEquals(1 + 1, Generation(scn, system, scn.DS), scn.epsilon); //test1
        assertEquals(light, Generation(scn, system, scn.LS), scn.epsilon); //test2
        assertEquals(1, Generation(scn, scn.GetDSStartingLocation(), scn.DS), scn.epsilon);
        scn.MoveCardsToLocation(system, xwing);
        assertEquals(1, Generation(scn, system, scn.DS), scn.epsilon);
    }

    private void CheckDeployCost(VirtualTableScenario scn, PhysicalCardImpl starship, PhysicalCardImpl to, int cost) {
        var system = scn.GetLSCard("system");
        var fighters = scn.GetDSCard("fighters");
        var tie = scn.GetDSCard("tie");
        var hoth = scn.GetDSCard("hoth");
        scn.MoveLocationToTable(system);
        scn.MoveLocationToTable(hoth);
        scn.MoveCardsToDSSideOfTable(fighters);
        scn.MoveCardsToLocation(hoth, tie);
        scn.MoveCardsToLSHand(starship);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(12);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(starship);
        scn.LSChooseCard(to);
        scn.PassAllResponses();
        assertAtLocation(to, starship);
        assertEquals(force - cost, scn.GetLSForcePileCount());
    }

    @Test
    public void FightersStraightAheadMakesOpponentsNonUniqueStarfighterDeployPlusOne() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var system = scn.GetLSCard("system");

        scn.StartGame();
        CheckDeployCost(scn, xwing, system, 2 + 1);
    }

    @Test
    public void FightersStraightAheadMakesOpponentsNonUniqueStarfighterDeployPlusTwoToSystemYouOccupy() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var hoth = scn.GetDSCard("hoth");

        scn.StartGame();
        CheckDeployCost(scn, xwing, hoth, 2 + 2);
    }

    @Test
    public void FightersStraightAheadDoesNotChangeDeployCostOfOpponentsUniqueStarfighter() {
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        var hoth = scn.GetDSCard("hoth");

        scn.StartGame();
        CheckDeployCost(scn, falcon, hoth, 5);
    }

    @Test
    public void FightersStraightAheadDoesNotChangeDeployCostOfOpponentsCapitalStarship() {
        var scn = GetScenario();
        var corvette = scn.GetLSCard("corvette");
        var hoth = scn.GetDSCard("hoth");

        scn.StartGame();
        CheckDeployCost(scn, corvette, hoth, 4);
    }

    @Test
    public void FightersStraightAheadDoesNotChangeDeployCostOfYourOwnStarfighter() {
        var scn = GetScenario();
        var system = scn.GetLSCard("system");
        var fighters = scn.GetDSCard("fighters");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToDSSideOfTable(fighters);
        scn.MoveCardsToDSHand(tie);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(tie);
        scn.DSChooseCard(system);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }
}
