package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_2_048_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("agent", "2_48");
                    put("leia", "1_17");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("labria", "1_184");
                    put("sisters", "1_195");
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
    public void DoubleAgentStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("agent").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

        private void TargetLabria(VirtualTableScenario scn, int destiny) {
            scn.MoveCardsToLSHand(scn.GetLSCard("agent"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"), scn.GetDSCard("labria"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.PrepareLSDestiny(destiny);
            scn.LSPlayCard(scn.GetLSCard("agent"));
            scn.LSChooseCard(scn.GetLSCard("leia"));
            scn.LSExpectDecision("Choose opponent's spy, or");
            scn.LSChooseCard(scn.GetDSCard("labria"));
            scn.PassAllResponses();
            assertInZone(Zone.LOST_PILE, scn.GetLSCard("agent"));
        }

    @Test
    public void DoubleAgentLosesOpponentsSpyWhenDestinyIsGreaterThanTwo() {
        var scn = GetScenario();
        var labria = scn.GetDSCard("labria");

        scn.StartGame();
        TargetLabria(scn, 3);
        assertInZone(Zone.TOP_OF_LOST_PILE, labria);
    }

    @Test
    public void DoubleAgentDoesNotLoseOpponentsSpyWhenDestinyIsTwo() {
        var scn = GetScenario();
        var labria = scn.GetDSCard("labria");

        scn.StartGame();
        TargetLabria(scn, 2);
        assertAtLocation(scn.GetDSStartingLocation(), labria);
    }

    @Test
    public void DoubleAgentAddsTwoWhenOpponentsSpyIsUndercover() {
        var scn = GetScenario();
        //test1: destiny 1 + 2 = 3 loses the Undercover spy
        var agent = scn.GetLSCard("agent");
        var leia = scn.GetLSCard("leia");
        var labria = scn.GetDSCard("labria");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(agent);
        scn.MoveCardsToLocation(site, leia, labria);
        scn.MakeCardGoUndercover(labria);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(1);
        scn.LSPlayCard(agent);
        scn.LSChooseCard(leia);
        scn.LSChooseCard(labria);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, labria); //test1
    }

    @Test
    public void DoubleAgentUndercoverBonusStillNeedsATotalAboveTwo() {
        var scn = GetScenario();
        var agent = scn.GetLSCard("agent");
        var leia = scn.GetLSCard("leia");
        var labria = scn.GetDSCard("labria");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(agent);
        scn.MoveCardsToLocation(site, leia, labria);
        scn.MakeCardGoUndercover(labria);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(0);
        scn.LSPlayCard(agent);
        scn.LSChooseCard(leia);
        scn.LSChooseCard(labria);
        scn.PassAllResponses();

        assertTrue(labria.isUndercover());
    }

    @Test
    public void DoubleAgentRequiresASpyOfEachPlayerAtSameSite() {
        var scn = GetScenario();
        //test1: your character there is not a spy
        //test2: your spy is at another site
        var agent = scn.GetLSCard("agent");
        var leia = scn.GetLSCard("leia");
        var luke = scn.GetLSCard("luke");
        var labria = scn.GetDSCard("labria");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(agent);
        scn.MoveCardsToLocation(site, luke, labria);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leia);
        scn.SkipToLSTurn(Phase.CONTROL);

        assertFalse(scn.LSCardPlayAvailable(agent)); //test1 //test2
    }

    @Test
    public void DoubleAgentCrossesOpponentsTonnikaSistersToYourSide() {
        var scn = GetScenario();
        var agent = scn.GetLSCard("agent");
        var sisters = scn.GetDSCard("sisters");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(agent);
        scn.MoveCardsToLocation(site, sisters);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(agent, "Convert Tonnika Sisters");
        scn.LSChooseCard(sisters);
        scn.PassAllResponses();

        assertAtLocation(site, sisters);
        assertEquals(scn.LS, sisters.getOwner());
    }
}
