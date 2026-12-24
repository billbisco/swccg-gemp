package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("baragwin", "6_6");
                    put("rifle", "1_152");
                    put("comlink", "7_54");
                    put("speeder", "1_149");
                    put("luke", "1_19");
                    put("xwing", "1_146");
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
    public void BaragwinStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("baragwin").getBlueprint();

        assertEquals("Baragwin", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.BARAGWIN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCAVENGER);
        }});
    }

    private void Start(VirtualTableScenario scn, PhysicalCardImpl topOfLostPile) {
        var baragwin = scn.GetLSCard("baragwin");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), baragwin);
        scn.MoveCardsToTopOfLSLostPile(luke);
        scn.MoveCardsToTopOfLSLostPile(topOfLostPile);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
    }

    private void RetrieveAndAssert(VirtualTableScenario scn, PhysicalCardImpl card) {
        var baragwin = scn.GetLSCard("baragwin");
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(baragwin, "Retrieve");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertTrue(scn.GetLSUsedPile().contains(card));
    }

    @Test
    public void BaragwinRetrievesWeaponOnTopOfLostPileForOneForceOncePerTurn() {
        var scn = GetScenario();
        //test1: retrieved for 1 Force
        //test2: not a second time this turn
        var baragwin = scn.GetLSCard("baragwin");
        var rifle = scn.GetLSCard("rifle");
        var comlink = scn.GetLSCard("comlink");

        Start(scn, rifle);
        RetrieveAndAssert(scn, rifle); //test1
        scn.MoveCardsToTopOfLSLostPile(comlink);
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(baragwin, "Retrieve")); //test2
    }

    @Test
    public void BaragwinRetrievesDeviceOnTopOfLostPile() {
        var scn = GetScenario();
        var comlink = scn.GetLSCard("comlink");

        Start(scn, comlink);
        RetrieveAndAssert(scn, comlink);
    }

    @Test
    public void BaragwinRetrievesTransportVehicleOnTopOfLostPile() {
        var scn = GetScenario();
        var speeder = scn.GetLSCard("speeder");

        Start(scn, speeder);
        RetrieveAndAssert(scn, speeder);
    }

    @Test
    public void BaragwinCannotRetrieveOtherCardOnTopOfLostPile() {
        var scn = GetScenario();
        //test1: a starship on top of a weapon
        var baragwin = scn.GetLSCard("baragwin");
        var rifle = scn.GetLSCard("rifle");
        var xwing = scn.GetLSCard("xwing");

        Start(scn, rifle);
        scn.MoveCardsToTopOfLSLostPile(xwing);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.AwaitingLSMovePhaseActions());
        assertFalse(scn.LSCardActionAvailable(baragwin, "Retrieve")); //test1
    }

    @Test
    public void BaragwinCannotRetrieveWithoutForce() {
        var scn = GetScenario();
        var baragwin = scn.GetLSCard("baragwin");
        var rifle = scn.GetLSCard("rifle");

        Start(scn, rifle);
        scn.DrainLSForcePileTo(0);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.AwaitingLSMovePhaseActions());
        assertFalse(scn.LSCardActionAvailable(baragwin, "Retrieve"));
    }

    @Test
    public void BaragwinRetrievesDuringOpponentsTurnToo() {
        var scn = GetScenario();
        var baragwin = scn.GetLSCard("baragwin");
        var rifle = scn.GetLSCard("rifle");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), baragwin);
        scn.MoveCardsToTopOfLSLostPile(rifle);
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPass();
        RetrieveAndAssert(scn, rifle);
    }

    @Test
    public void BaragwinExchangesCardInHandForWeaponOrDeviceInLostPileDuringYourControlPhase() {
        var scn = GetScenario();
        //test1: weapons and devices only, anywhere in the Lost Pile
        //test2: the two cards change places
        //test3: not during your other phases
        var baragwin = scn.GetLSCard("baragwin");
        var rifle = scn.GetLSCard("rifle");
        var comlink = scn.GetLSCard("comlink");
        var speeder = scn.GetLSCard("speeder");
        var luke = scn.GetLSCard("luke");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), baragwin);
        scn.MoveCardsToTopOfLSLostPile(rifle, comlink, speeder, luke);
        scn.MoveCardsToLSHand(xwing);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(baragwin, "Exchange");
        assertEquals(2, scn.LSGetSelectableCount()); //test1
        scn.LSChooseCard(comlink);

        scn.PassAllResponses();
        assertInHand(comlink); //test2
        assertTrue(scn.GetLSLostPile().contains(xwing));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(baragwin, "Exchange")); //test3
    }
}
