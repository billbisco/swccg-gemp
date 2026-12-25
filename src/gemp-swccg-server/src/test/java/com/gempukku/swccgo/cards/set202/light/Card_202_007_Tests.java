package com.gempukku.swccgo.cards.set202.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_202_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("angel", "202_7");
                    put("anakin", "200_2");
                    put("r2d2", "2_14");
                    put("biggs", "1_3");
                    put("yavin", "1_135");
                }},
                new HashMap<>() {{
                    put("fighter", "1_303");
                    put("back", "1_272");
                    put("vader", "1_168");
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
    public void AzureAngelStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("angel").getBlueprint();

        assertEquals("Azure Angel", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_2);
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.REPUBLIC);
            add(Icon.CLONE_ARMY);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.MODIFIED_DELTA_7_INTERCEPTOR);
        }});
    }

    private VirtualTableScenario DarkSidePlaysInterruptInBattle(String pilot) {
        var scn = GetScenario();
        var yavin = scn.GetLSCard("yavin");
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, scn.GetLSCard("angel"), scn.GetDSCard("fighter"));
        scn.BoardAsPilot(scn.GetLSCard("angel"), scn.GetLSCard(pilot));
        scn.MoveCardsToDSHand(scn.GetDSCard("back"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("vader"));
        scn.DSActivateForceCheat(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(yavin);
        scn.DSPlayCard(scn.GetDSCard("back"), "Retrieve");
        scn.PassResponses("Use 2 Force");
        return scn;
    }

    @Test
    public void AzureAngelLosesOneForceToCancelInterruptDuringBattleIfAnakinAboard() {
        //test1: Interrupt canceled; test2: costs 1 Force
        var scn = DarkSidePlaysInterruptInBattle("anakin");
        var angel = scn.GetLSCard("angel");
        var back = scn.GetDSCard("back");
        var vader = scn.GetDSCard("vader");
        int lost = scn.GetLSLostPileCount();
        for (int i = 0; i < 40 && !(scn.LSAnyDecisionsAvailable() && scn.LSAnyActionsAvailable()); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.LSUseCardAction(angel);
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, vader, back); //test1
        assertTrue(scn.AwaitingLSWeaponsSegmentActions()); //test1
        assertEquals(lost + 1, scn.GetLSLostPileCount()); //test2
    }

    @Test
    public void AzureAngelDoesNotCancelInterruptWithAnotherPilot() {
        var scn = DarkSidePlaysInterruptInBattle("biggs");
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose card to retrieve");
    }

    @Test
    public void AzureAngelImmuneToAttritionWithAnakinOrR2D2Aboard() {
        var scn = GetScenario();
        var angel = scn.GetLSCard("angel");
        var anakin = scn.GetLSCard("anakin");
        var r2d2 = scn.GetLSCard("r2d2");
        var yavin = scn.GetLSCard("yavin");

        //test1: neither; test2: one; test3: both
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, angel);
        var modifiers = scn.game().getModifiersQuerying();
        assertEquals(0, modifiers.getImmunityToAttritionLessThan(scn.gameState(), angel), scn.epsilon); //test1
        scn.BoardAsPilot(angel, anakin);
        assertEquals(5, modifiers.getImmunityToAttritionLessThan(scn.gameState(), angel), scn.epsilon); //test2
        scn.MoveCardsToLSHand(r2d2);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(r2d2);
        scn.LSChooseCard(angel);
        scn.PassAllResponses();
        assertEquals(6, modifiers.getImmunityToAttritionLessThan(scn.gameState(), angel), scn.epsilon); //test3
    }
}
