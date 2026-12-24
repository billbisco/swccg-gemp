package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_057_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bravo", "14_57");
                    put("naboo", "12_78");
                    put("ellberger", "14_21");
                    put("pilot", "1_27");
                    put("pilot2", "1_27");
                }},
                new HashMap<>() {{
                    put("battleship", "12_184");
                    put("destroyer", "1_302");
                    put("battleship2", "12_184");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void Bravo5StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("bravo").getBlueprint();

        assertEquals("Bravo 5", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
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
            add(Icon.STARSHIP);
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.REPUBLIC);
            add(Icon.NAV_COMPUTER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BRAVO_SQUADRON);
        }});
    }

    private float ImmuneToAttritionLessThan(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    /** Bravo 5 deploys with a Rebel Pilot (deploy 2) to the given system. Returns the Force used. */
    private int DeployTo(VirtualTableScenario scn, PhysicalCardImpl system) {
        var bravo = scn.GetLSCard("bravo");
        scn.MoveCardsToLSHand(bravo, scn.GetLSCard("pilot"));
        scn.EnsureLSForcePile(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(bravo);
        scn.LSChooseCard(scn.GetLSCard("pilot"));
        scn.LSChooseCard(system);
        scn.PassAllResponses();
        assertAtLocation(system, bravo);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void Bravo5DeploysForOneLessToNaboo() {
        var scn = GetScenario();
        var naboo = scn.GetLSCard("naboo");

        scn.StartGame();
        scn.MoveLocationToTable(naboo);
        assertEquals(0 + 2, DeployTo(scn, naboo));
    }

    @Test
    public void Bravo5DeploysAtNormalCostToAnotherSystem() {
        var scn = GetScenario();
        var naboo = scn.GetLSCard("naboo");

        scn.StartGame();
        scn.MoveLocationToTable(naboo);
        assertEquals(1 + 2, DeployTo(scn, scn.GetDSStartingLocation()));
    }

    @Test
    public void Bravo5MayAddOnlyOnePilot() {
        var scn = GetScenario();
        var bravo = scn.GetLSCard("bravo");
        var pilot = scn.GetLSCard("pilot");
        var pilot2 = scn.GetLSCard("pilot2");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bravo);
        scn.BoardAsPilot(bravo, pilot);
        scn.MoveCardsToLSHand(pilot2);
        scn.EnsureLSForcePile(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(pilot2);
        assertFalse(scn.LSHasCardChoiceAvailable(bravo));
    }

    @Test
    public void Bravo5ImmuneToAttritionLessThanThreeWhileEllbergerPiloting() {
        var scn = GetScenario();
        var bravo = scn.GetLSCard("bravo");
        var ellberger = scn.GetLSCard("ellberger");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bravo);
        scn.BoardAsPilot(bravo, ellberger);
        assertEquals(3, ImmuneToAttritionLessThan(scn, bravo), scn.epsilon);
    }

    @Test
    public void Bravo5NotImmuneToAttritionWithAnotherPilot() {
        var scn = GetScenario();
        var bravo = scn.GetLSCard("bravo");
        var pilot = scn.GetLSCard("pilot");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bravo);
        scn.BoardAsPilot(bravo, pilot);
        assertEquals(0, ImmuneToAttritionLessThan(scn, bravo), scn.epsilon);
    }

    @Test
    public void Bravo5SubtractsOneFromPowerOfOpponentsBattleshipsPresentWhileAtNaboo() {
        var scn = GetScenario();
        //test1: each battleship present
        //test2: not a Star Destroyer
        var bravo = scn.GetLSCard("bravo");
        var naboo = scn.GetLSCard("naboo");
        var pilot = scn.GetLSCard("pilot");
        var battleship = scn.GetDSCard("battleship");
        var destroyer = scn.GetDSCard("destroyer");
        var battleship2 = scn.GetDSCard("battleship2");

        scn.StartGame();
        scn.MoveLocationToTable(naboo);
        scn.MoveCardsToLocation(naboo, bravo, battleship, destroyer);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), battleship2);
        int power = battleship.getBlueprint().getPower().intValue();
        scn.BoardAsPilot(bravo, pilot);
        assertEquals(power - 1, scn.GetPower(battleship)); //test1
        assertEquals(destroyer.getBlueprint().getPower().intValue(), scn.GetPower(destroyer)); //test2
        assertEquals(power, scn.GetPower(battleship2));
    }

    @Test
    public void Bravo5DoesNotSubtractFromPowerOfBattleshipsAtAnotherSystem() {
        var scn = GetScenario();
        var bravo = scn.GetLSCard("bravo");
        var pilot = scn.GetLSCard("pilot");
        var battleship = scn.GetDSCard("battleship");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bravo, battleship);
        scn.BoardAsPilot(bravo, pilot);
        assertEquals(battleship.getBlueprint().getPower().intValue(), scn.GetPower(battleship));
    }
}
