package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_81_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("atst", "8_81");
                    put("chewie", "2_3");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("forest", "8_74");
                    put("rogue4", "7_154");
                }},
                new HashMap<>() {{
                    put("scout1", "8_171");
                    put("scout2", "8_174");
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
    public void ChewiesATSTStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("atst").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getLandspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.SCOMP_LINK);
            add(Icon.VEHICLE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.AT_ST);
        }});
    }

    private void StartToDeploy(VirtualTableScenario scn) {
        var atst = scn.GetLSCard("atst");
        scn.MoveCardsToLSHand(atst);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(4);
        scn.LSDeployCard(atst);
    }

    @Test
    public void ChewiesATSTDeploysToEndorOrSiteWithChewie() {
        var scn = GetScenario();
        var atst = scn.GetLSCard("atst");
        var chewie = scn.GetLSCard("chewie");
        var luke = scn.GetLSCard("luke");
        var forest = scn.GetLSCard("forest");

        scn.StartGame();
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), chewie);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        StartToDeploy(scn);
        assertTrue(scn.LSHasCardChoicesAvailable(forest, scn.GetDSStartingLocation()));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), atst);
    }

    @Test
    public void ChewiesATSTDeploysToSiteWithOpponentsATST() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var forest = scn.GetLSCard("forest");
        var scout1 = scn.GetDSCard("scout1");

        scn.StartGame();
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scout1);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        StartToDeploy(scn);
        assertTrue(scn.LSHasCardChoicesAvailable(forest, scn.GetDSStartingLocation()));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
    }

    @Test
    public void ChewiesATSTCarriesTwoPilotsOrPassengers() {
        var scn = GetScenario();
        var atst = scn.GetLSCard("atst");
        var chewie = scn.GetLSCard("chewie");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), atst);
        scn.BoardAsPilot(atst, chewie);
        scn.BoardAsPassenger(atst, luke);
        scn.MoveCardsToLSHand(trooper);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(trooper);
        assertFalse(scn.LSHasCardChoiceAvailable(atst));
    }

    @Test
    public void ChewiesATSTHasRoomForASecondPassenger() {
        var scn = GetScenario();
        var atst = scn.GetLSCard("atst");
        var chewie = scn.GetLSCard("chewie");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), atst);
        scn.BoardAsPilot(atst, chewie);
        scn.MoveCardsToLSHand(trooper);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(trooper);
        assertTrue(scn.LSHasCardChoiceAvailable(atst));
    }

    @Test
    public void ChewiesATSTSubtractsOneFromPowerOfOtherATSTsAtSameSite() {
        var scn = GetScenario();
        var atst = scn.GetLSCard("atst");
        var luke = scn.GetLSCard("luke");
        var rogue4 = scn.GetLSCard("rogue4");
        var scout1 = scn.GetDSCard("scout1");
        var scout2 = scn.GetDSCard("scout2");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scout1, rogue4);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scout2);
        int same = scn.GetPower(scout1);
        int away = scn.GetPower(scout2);
        int other = scn.GetPower(rogue4);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), atst);
        scn.BoardAsPilot(atst, luke);
        int own = scn.GetPower(atst);
        assertEquals(same - 1, scn.GetPower(scout1));
        assertEquals(away, scn.GetPower(scout2));
        assertEquals(other, scn.GetPower(rogue4));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scout1);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scout1);
        assertEquals(own, scn.GetPower(atst));
    }

    @Test
    public void ChewiesATSTImmuneToAttritionLessThanFourOnlyWhenChewiePiloting() {
        var scn = GetScenario();
        var atst = scn.GetLSCard("atst");
        var chewie = scn.GetLSCard("chewie");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), atst);
        scn.BoardAsPilot(atst, luke);
        scn.BoardAsPassenger(atst, chewie);
        var query = scn.game().getModifiersQuerying();
        assertEquals(0, query.getImmunityToAttritionLessThan(scn.gameState(), atst), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, chewie);
        scn.BoardAsPilot(atst, chewie);
        assertEquals(4, query.getImmunityToAttritionLessThan(scn.gameState(), atst), scn.epsilon);
    }
}
