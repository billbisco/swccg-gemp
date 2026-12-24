package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_042_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wokling", "8_42");
                    put("graak", "8_16");
                    put("kazak", "8_17");
                    put("dense", "8_72");
                    put("great", "8_74");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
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
    public void WoklingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("wokling").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    @Test
    public void WoklingDeploysOnEndorSiteWithYourEwokForTwoForce() {
        var scn = GetScenario();
        //test1: not on another Endor site or a site elsewhere
        var wokling = scn.GetLSCard("wokling");
        var graak = scn.GetLSCard("graak");
        var kazak = scn.GetLSCard("kazak");
        var dense = scn.GetLSCard("dense");
        var great = scn.GetLSCard("great");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(dense);
        scn.MoveLocationToTable(great);
        scn.MoveCardsToLocation(dense, graak);
        scn.MoveCardsToLocation(great, luke);
        scn.MoveCardsToLocation(site, kazak);
        scn.MoveCardsToLSHand(wokling);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(wokling);
        assertTrue(scn.LSHasCardChoiceAvailable(dense));
        assertTrue(scn.LSHasCardChoicesNotAvailable(great, site)); //test1
        scn.LSChooseCard(dense);
        scn.PassAllResponses();
        assertAtLocation(dense, wokling);
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    private void WoklingAtDenseForest(VirtualTableScenario scn, PhysicalCardImpl... companions) {
        var wokling = scn.GetLSCard("wokling");
        var dense = scn.GetLSCard("dense");
        var great = scn.GetLSCard("great");
        scn.MoveLocationToTable(dense);
        scn.MoveLocationToTable(great);
        scn.MoveCardsToLocation(dense, companions);
        scn.MoveCardsToLocation(dense, wokling);
    }

    @Test
    public void WoklingAddsOneLightSideForceIconWhileYourEwokIsPresent() {
        var scn = GetScenario();
        //test1: 2 + 1
        //test2: not with other characters
        var graak = scn.GetLSCard("graak");
        var dense = scn.GetLSCard("dense");
        var great = scn.GetLSCard("great");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        var q = scn.game().getModifiersQuerying();
        WoklingAtDenseForest(scn, graak, luke);
        assertEquals(3, q.getIconCount(scn.gameState(), dense, Icon.LIGHT_FORCE)); //test1
        scn.MoveCardsToLocation(great, graak);
        assertEquals(2, q.getIconCount(scn.gameState(), dense, Icon.LIGHT_FORCE)); //test2
    }

    @Test
    public void WoklingMovesLikeACharacter() {
        var scn = GetScenario();
        var wokling = scn.GetLSCard("wokling");
        var graak = scn.GetLSCard("graak");
        var dense = scn.GetLSCard("dense");
        var great = scn.GetLSCard("great");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        WoklingAtDenseForest(scn, graak, luke);
        assertTrue(scn.IsAdjacentTo(dense, great));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.MOVE);
        scn.LSMoveCard(wokling, great);
        scn.PassAllResponses();
        assertAtLocation(great, wokling);
    }

    @Test
    public void WoklingIsLostIfYouInitiateABattleHere() {
        var scn = GetScenario();
        var wokling = scn.GetLSCard("wokling");
        var dense = scn.GetLSCard("dense");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        WoklingAtDenseForest(scn, luke, trooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(dense);
        scn.PassAllResponsesUntil("");
        assertInZone(Zone.LOST_PILE, wokling);
    }

    @Test
    public void WoklingStaysIfOpponentInitiatesABattleHere() {
        var scn = GetScenario();
        var wokling = scn.GetLSCard("wokling");
        var dense = scn.GetLSCard("dense");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        WoklingAtDenseForest(scn, luke, trooper);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dense);
        scn.PassAllResponsesUntil("");
        assertAtLocation(dense, wokling);
    }

    @Test
    public void WoklingIsLostIfOpponentControlsThisLocation() {
        var scn = GetScenario();
        //test1: not while nobody controls it
        var wokling = scn.GetLSCard("wokling");
        var dense = scn.GetLSCard("dense");
        var great = scn.GetLSCard("great");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        WoklingAtDenseForest(scn, trooper, luke);
        scn.SkipToPhase(Phase.CONTROL);
        assertAtLocation(dense, wokling); //test1
        scn.MoveCardsToLocation(great, luke);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, wokling);
    }
}
