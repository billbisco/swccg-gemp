package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_12_035_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("yoda", "12_35");
                    put("chamber", "12_76");
                    put("quiGon", "11_10");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("cave", "4_158");
                    put("trooper", "1_194");
                }},
                20,
                20,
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
    public void YodaSeniorCouncilMemberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("yoda").getBlueprint();

        assertEquals("Yoda, Senior Council Member", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JEDI_MASTER);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JEDI_COUNCIL_MEMBER);
        }});
    }

    @Test
    public void YodaSeniorCouncilMemberDeploysOnlyToJediCouncilChamber() {
        var scn = GetScenario();
        var yoda = scn.GetLSCard("yoda");
        var chamber = scn.GetLSCard("chamber");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLSHand(yoda);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(yoda);
        assertFalse(scn.LSHasCardChoiceAvailable(lsSite));
        scn.LSChooseCard(chamber);
        scn.PassAllResponses();
        assertAtLocation(chamber, yoda);
        assertTrue(scn.IsImmuneToAttrition(yoda));
    }

    @Test
    public void YodaSeniorCouncilMemberRelocatesYourOtherJediToSiteYouOccupyForFourForce() {
        var scn = GetScenario();
        var yoda = scn.GetLSCard("yoda");
        var chamber = scn.GetLSCard("chamber");
        var quiGon = scn.GetLSCard("quiGon");
        var rebel = scn.GetLSCard("rebel");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: only sites you occupy; test2: once per move phase
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, yoda, quiGon);
        scn.MoveCardsToLocation(lsSite, rebel);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(yoda, "Relocate");
        assertFalse(scn.LSHasCardChoiceAvailable(yoda));
        scn.LSChooseCard(quiGon);
        assertFalse(scn.LSHasCardChoiceAvailable(dsSite)); //test1
        scn.LSChooseCard(lsSite);
        scn.PassAllResponses();
        assertAtLocation(lsSite, quiGon);
        assertEquals(force - 4, scn.GetLSForcePileCount());
    }

    @Test
    public void YodaSeniorCouncilMemberMayNotRelocateWithThreeForce() {
        var scn = GetScenario();
        var yoda = scn.GetLSCard("yoda");
        var chamber = scn.GetLSCard("chamber");
        var quiGon = scn.GetLSCard("quiGon");
        var rebel = scn.GetLSCard("rebel");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, yoda, quiGon);
        scn.MoveCardsToLocation(lsSite, rebel);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.DrainLSForcePileTo(3);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(yoda, "Relocate"));
    }

    @Test
    public void YodaSeniorCouncilMemberPreventsForceLossFromDagobahCaveOnlyWhileAtJediCouncilChamber() {
        var scn = GetScenario();
        var yoda = scn.GetLSCard("yoda");
        var chamber = scn.GetLSCard("chamber");
        var cave = scn.GetDSCard("cave");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        //test1: at Jedi Council Chamber; test2: elsewhere
        scn.MoveLocationToTable(chamber);
        scn.MoveLocationToTable(cave);
        scn.MoveCardsToLocation(chamber, yoda);
        scn.SkipToLSTurn(Phase.CONTROL);
        int life = scn.GetLSLifeForceRemaining();
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(life, scn.GetLSLifeForceRemaining()); //test1
        scn.MoveCardsToLocation(lsSite, yoda);
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        scn.DSPass();
        scn.PassAllResponsesUntil("Choose Force to lose"); //test2
    }
}
