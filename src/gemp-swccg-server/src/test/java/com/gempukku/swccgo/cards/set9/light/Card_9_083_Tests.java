package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_083_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("red7", "9_83");
                    put("red1", "9_81");
                    put("keir", "9_19");
                    put("pilot", "9_15");
                    put("xwing", "1_146");
                    put("kessel", "1_126");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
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
    public void RedSquadron7StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("red7").getBlueprint();

        assertEquals("Red Squadron 7", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.X_WING);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.DEATH_STAR_II);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RED_SQUADRON);
        }});
    }

    /** Deploys the pilot aboard Red Squadron 7, which is on table. Returns the Force used. */
    private int DeployAboard(VirtualTableScenario scn, String character) {
        var red7 = scn.GetLSCard("red7");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), red7);
        scn.MoveCardsToLSHand(scn.GetLSCard(character));
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(character));
        scn.LSChooseCard(red7);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(red7, scn.GetLSCard(character)));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void RedSquadron7LetsKeirSantageDeployForTwoLessAboard() {
        var scn = GetScenario();

        assertEquals(0, DeployAboard(scn, "keir"));
    }

    @Test
    public void RedSquadron7DoesNotReduceDeployCostOfAnotherPilotAboard() {
        var scn = GetScenario();

        assertEquals(2, DeployAboard(scn, "pilot"));
    }

    @Test
    public void RedSquadron7DeploysTogetherWithKeirSantageForTwoLess() {
        var scn = GetScenario();
        //test1: 2 + 2 - 2 Force
        var red7 = scn.GetLSCard("red7");
        var keir = scn.GetLSCard("keir");

        scn.StartGame();
        scn.MoveCardsToLSHand(red7, keir);
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(red7);
        scn.LSChooseCard(keir);
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(red7, keir));
        assertEquals(force - 2, scn.GetLSForcePileCount()); //test1
    }

    @Test
    public void RedSquadron7AddsOneToManeuverOfYourOtherRedSquadronStarfightersAtSameLocation() {
        var scn = GetScenario();
        //test1: another Red Squadron starfighter
        //test2: not itself, not another X-wing, not the opponent's starfighter
        var red7 = scn.GetLSCard("red7");
        var red1 = scn.GetLSCard("red1");
        var keir = scn.GetLSCard("keir");
        var pilot = scn.GetLSCard("pilot");
        var xwing = scn.GetLSCard("xwing");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), red7, red1, xwing, tie);
        scn.BoardAsPilot(red7, keir);
        scn.BoardAsPilot(red1, pilot);
        assertEquals(5, scn.GetManeuver(red1)); //test1
        assertEquals(4, scn.GetManeuver(red7)); //test2
        assertEquals(4, scn.GetManeuver(xwing));
        assertEquals(3, scn.GetManeuver(tie));
    }

    @Test
    public void RedSquadron7DoesNotAddToManeuverOfRedSquadronStarfighterAtAnotherLocation() {
        var scn = GetScenario();
        var red7 = scn.GetLSCard("red7");
        var red1 = scn.GetLSCard("red1");
        var keir = scn.GetLSCard("keir");
        var pilot = scn.GetLSCard("pilot");
        var kessel = scn.GetLSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), red7);
        scn.MoveCardsToLocation(kessel, red1);
        scn.BoardAsPilot(red7, keir);
        scn.BoardAsPilot(red1, pilot);
        assertEquals(4, scn.GetManeuver(red1));
    }
}
