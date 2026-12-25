package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Ellorrs Madak, Pilot Instructor */
public class Card_203_004_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "203_4"); // Ellorrs Madak, Pilot Instructor
                    put("falcon", "1_143"); // Millennium Falcon
                    put("xwing", "2_71"); // Red 5
                }},
                new HashMap<>() {{
                    put("garindan", "1_177"); // Garindan
                    put("damage", "1_222"); // Lateral Damage
                    put("tatooine", "1_289"); // Tatooine
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void EllorrsMadakPilotInstructorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Ellorrs Madak, Pilot Instructor", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_3, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.VIRTUAL_SET_3);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
            add(Keyword.SMUGGLER);
        }});
        assertEquals(Species.DUROS, card.getSpecies());
    }

    @Test
    public void EllorrsMadakPilotInstructorAddsThreeToPowerAndTwoToHyperspeedOfFreighterHePilots() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var falcon = scn.GetLSCard("falcon");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, falcon);
        scn.BoardAsPilot(falcon, card);
        assertEquals(3 + 3, scn.GetPower(falcon));
        assertEquals(falcon.getBlueprint().getHyperspeed() + 2, scn.GetHyperspeed(falcon), scn.epsilon);
    }

    @Test
    public void EllorrsMadakPilotInstructorAddsNoHyperspeedToStarfighterThatIsNotFreighter() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var xwing = scn.GetLSCard("xwing");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, xwing);
        scn.BoardAsPilot(xwing, card);
        assertEquals(3 + 3, scn.GetPower(xwing));
        assertEquals(xwing.getBlueprint().getHyperspeed(), scn.GetHyperspeed(xwing), scn.epsilon);
    }

    @Test
    public void EllorrsMadakPilotInstructorBreaksCoverOfUndercoverSpyAtSameSiteForOneForceDuringMovePhase() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var garindan = scn.GetDSCard("garindan");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card, garindan);
        scn.MakeCardGoUndercover(garindan);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(card));
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(card, "Break cover");
        scn.LSChooseCard(garindan);
        scn.PassAllResponses();
        assertFalse(garindan.isUndercover());
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void EllorrsMadakPilotInstructorCancelsLateralDamageTargetingYourStarshipAtSameSystem() {
        var scn = GetScenario();


        assertInZone(Zone.TOP_OF_LOST_PILE, DeployLateralDamage(scn, true));
    }

    @Test
    public void EllorrsMadakPilotInstructorDoesNotCancelLateralDamageWhenElsewhere() {
        var scn = GetScenario();


        assertTrue(DeployLateralDamage(scn, false).getZone().isInPlay());
    }

    private PhysicalCardImpl DeployLateralDamage(VirtualTableScenario scn, boolean ellorrsHere) {
        var falcon = scn.GetLSCard("falcon");
        var damage = scn.GetDSCard("damage");
        var lsSite = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(lsSite, falcon);
        if (ellorrsHere)
            scn.BoardAsPilot(falcon, scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(damage);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(damage);
        scn.DSChooseCard(scn.GetDSCard("tatooine"));
        scn.DSChooseCard(falcon);
        scn.PassAllResponses();
        return damage;
    }
}
