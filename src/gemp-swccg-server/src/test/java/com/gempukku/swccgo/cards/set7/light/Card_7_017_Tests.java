package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_017_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("firin", "7_17");
                    put("bay", "12_86");
                    put("xwing", "1_146");
                    put("corvette", "1_140");
                    put("preparation", "2_43");
                    put("planners", "1_60");
                    put("street", "7_127");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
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
    public void FirinMorettStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("firin").getBlueprint();

        assertEquals("Firin Morett", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.SPECIAL_EDITION);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private int ForceUsedToDeployAt(VirtualTableScenario scn, PhysicalCardImpl site, PhysicalCardImpl starship) {
        scn.MoveCardsToLSHand(starship);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(starship);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, starship);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void FirinMorettSubtractsTwoFromDeployCostOfYourStarfightersToSameDockingBay() {
        var scn = GetScenario();
        var firin = scn.GetLSCard("firin");
        var bay = scn.GetLSCard("bay");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, firin);
        assertEquals(0, ForceUsedToDeployAt(scn, bay, xwing));
    }

    @Test
    public void FirinMorettDoesNotSubtractFromDeployCostToDockingBayWhereHeIsNot() {
        var scn = GetScenario();
        var firin = scn.GetLSCard("firin");
        var bay = scn.GetLSCard("bay");
        var xwing = scn.GetLSCard("xwing");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, luke);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), firin);
        assertEquals(2, ForceUsedToDeployAt(scn, bay, xwing));
    }

    @Test
    public void FirinMorettTakesOneCardIntoHandFromReserveDeckOnceDuringEachOfYourControlPhases() {
        var scn = GetScenario();
        //test1: Advance Preparation, Rebel Planners and a docking bay
        //test2: once
        var firin = scn.GetLSCard("firin");
        var bay = scn.GetLSCard("bay");
        var xwing = scn.GetLSCard("xwing");
        var preparation = scn.GetLSCard("preparation");
        var planners = scn.GetLSCard("planners");
        var street = scn.GetLSCard("street");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), firin);
        scn.MoveCardsToBottomOfLSReserveDeck(preparation, planners, bay, street, xwing);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(firin, "Take card into hand");
        assertEquals(3, scn.LSGetSelectableCount()); //test1
        scn.LSChooseCard(planners);
        scn.PassAllResponses();
        assertInHand(planners);
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(firin)); //test2
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(firin));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(firin, "Take card into hand");
        scn.LSChooseCard(bay);
        scn.PassAllResponses();
        assertInHand(bay);
    }
}
