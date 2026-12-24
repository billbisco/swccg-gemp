package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_130_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("goonee", "7_62");
                    put("rushing", "14_8");
                }},
                new HashMap<>() {{
                    put("landing", "12_130");
                    put("dofine", "12_103");
                    put("guard", "12_100");
                    put("vader", "1_168");
                    put("bay", "12_177");
                    put("canyon", "1_293");
                    put("iao", "8_126");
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
    public void BeginLandingYourTroopsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("landing").getBlueprint();

        assertEquals("Begin Landing Your Troops", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void DeployAndAssertForceUsed(VirtualTableScenario scn, PhysicalCardImpl character, int expected) {
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(character);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), character);
        assertEquals(force - expected, scn.GetDSForcePileCount());
    }

    @Test
    public void BeginLandingYourTroopsDeploysOnTableAndIsImmuneToAlter() {
        var scn = GetScenario();
        var landing = scn.GetDSCard("landing");

        scn.StartGame();
        scn.MoveCardsToDSHand(landing);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(landing);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, landing);
        assertTrue(landing.getBlueprint().isImmuneToCardTitle(Title.Alter));
    }

    @Test
    public void BeginLandingYourTroopsYourUniqueRepublicCharactersAreForfeitPlusTwo() {
        var scn = GetScenario();
        //test1: yours, unique, Republic
        //test2: not unique, not Republic, or opponent's
        var rushing = scn.GetLSCard("rushing");
        var landing = scn.GetDSCard("landing");
        var dofine = scn.GetDSCard("dofine");
        var guard = scn.GetDSCard("guard");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(landing);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), dofine, guard, vader, rushing);
        assertEquals(6, scn.GetForfeit(dofine)); //test1
        assertEquals(4, scn.GetForfeit(guard)); //test2
        assertEquals(8, scn.GetForfeit(vader));
        assertEquals(5, scn.GetForfeit(rushing));
    }

    @Test
    public void BeginLandingYourTroopsYourUniqueRepublicCharacterIsImmuneToGooNeeTay() {
        var scn = GetScenario();
        var goonee = scn.GetLSCard("goonee");
        var landing = scn.GetDSCard("landing");
        var dofine = scn.GetDSCard("dofine");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(goonee, landing);
        scn.MoveCardsToDSHand(dofine);
        scn.DSActivateForceCheat(10);
        DeployAndAssertForceUsed(scn, dofine, 2);
    }

    @Test
    public void BeginLandingYourTroopsOtherCharacterIsNotImmuneToGooNeeTay() {
        var scn = GetScenario();
        var goonee = scn.GetLSCard("goonee");
        var landing = scn.GetDSCard("landing");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(goonee, landing);
        scn.MoveCardsToDSHand(vader);
        scn.DSActivateForceCheat(10);
        DeployAndAssertForceUsed(scn, vader, 8);
    }

    @Test
    public void BeginLandingYourTroopsDeploysDockingBayFromReserveDeckOnceDuringYourDeployPhase() {
        var scn = GetScenario();
        //test1: only a docking bay
        //test2: on table
        //test3: once
        var landing = scn.GetDSCard("landing");
        var bay = scn.GetDSCard("bay");
        var canyon = scn.GetDSCard("canyon");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(landing);
        scn.MoveCardsToBottomOfDSReserveDeck(bay, canyon);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(landing));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(landing, "Deploy docking bay");
        assertEquals(1, scn.DSGetSelectableCount()); //test1
        scn.DSChooseCard(bay);
        scn.DSChooseOption("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, bay); //test2
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(landing)); //test3
    }

    @Test
    public void BeginLandingYourTroopsCannotDeployDockingBayWhileImperialArrestOrderOnTable() {
        var scn = GetScenario();
        var landing = scn.GetDSCard("landing");
        var bay = scn.GetDSCard("bay");
        var iao = scn.GetDSCard("iao");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(landing, iao);
        scn.MoveCardsToBottomOfDSReserveDeck(bay);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(landing));
    }
}
