package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardSubtype;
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_2_073_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tantive", "2_073"); // Tantive IV: may be deployed even without presence or Force icons
                    put("falcon", "1_143");
                    put("pilot1", "1_29");
                    put("pilot2", "1_8");
                    put("pilot3", "1_11");
                    put("pilot4", "3_11");
                }},
                new HashMap<>() {{
                    put("deathStar", "2_143"); // Death Star system (no Light Force icons)
                }},
                20,
                20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void TantiveIVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("tantive").getBlueprint();
        
        assertEquals("Tantive IV", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.STARSHIP);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    @Test
    public void TantiveIVMayDeployAloneToSystemWithoutPresenceOrForceIcons() {
        var scn = GetScenario();
        var tantive = scn.GetLSCard("tantive");
        var deathStar = scn.GetDSCard("deathStar");

        scn.StartGame();
        scn.MoveLocationToTable(deathStar);
        scn.MoveCardsToLSHand(tantive);
        scn.LSActivateForceCheat(12);
        scn.SkipToLSTurn(Phase.DEPLOY);

        assertTrue(scn.LSDeployAvailable(tantive));
        scn.LSDeployCard(tantive);
        assertTrue(scn.LSHasCardChoiceAvailable(deathStar));
        scn.LSChooseCard(deathStar);
        scn.PassAllResponses();

        assertTrue(scn.CardsAtLocation(deathStar, tantive));
    }

    @Test
    public void TantiveIVPermanentPilotProvidesAbilityOfTwoAndPowersTheShip() {
        var scn = GetScenario();
        var tantive = scn.GetLSCard("tantive");
        var system = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(system, tantive);

        assertEquals(2, scn.GetLSAbilityAtLocation(system));
        assertEquals(5, scn.GetPower(tantive));
    }

    @Test
    public void TantiveIVHoldsThreePilotsAndFourPassengers() {
        var scn = GetScenario();
        //test1: after three pilots, a fourth pilot character may only be a passenger
        //test2: after four passengers, nobody else may board

        var tantive = scn.GetLSCard("tantive");
        var pilot4 = scn.GetLSCard("pilot4");
        var last = scn.GetLSFiller(4);
        var system = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(pilot4, last);
        scn.MoveCardsToLocation(system, tantive);
        scn.BoardAsPilot(tantive, scn.GetLSCard("pilot1"), scn.GetLSCard("pilot2"), scn.GetLSCard("pilot3"));
        scn.BoardAsPassenger(tantive, scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(pilot4);
        scn.LSChooseCard(tantive);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPassenger(tantive, pilot4)); //test1

        scn.DSPass();
        assertFalse(scn.LSDeployAvailable(last)); //test2
    }

    @Test
    public void TantiveIVMayShipDockWithAnotherStarship() {
        var scn = GetScenario();

        var tantive = scn.GetLSCard("tantive");
        var falcon = scn.GetLSCard("falcon");
        var pilot1 = scn.GetLSCard("pilot1");
        var system = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(system, tantive, falcon);
        scn.BoardAsPilot(tantive, pilot1);
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.LSActionAvailable("Ship-dock"));
        scn.LSChooseAction("Ship-dock");
        scn.PassAllResponses();
        scn.LSChooseCard(falcon);
        scn.PassAllResponses();
        scn.LSExpectDecision("Perform a ship-docked action or Pass");
        scn.LSUseCardAction(pilot1, "Transfer to other starship");
        scn.PassAllResponses();
        scn.LSChoose("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(falcon, pilot1));
    }
}
