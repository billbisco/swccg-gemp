package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_040_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("computer", "5_40");
                    put("lobot", "5_6");
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("han", "1_11");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("limited", "1_255");
                    put("sense", "1_267");
                    put("vader", "1_168");
                    put("dslobot", "7_187");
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
    public void ComputerInterfaceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("computer").getBlueprint();

        assertEquals("Computer Interface", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void PrepareTopCards(VirtualTableScenario scn) {
        var computer = scn.GetLSCard("computer");
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        scn.StartGame();
        scn.MoveCardsToLSHand(computer);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.MoveCardsToTopOfLSReserveDeck(luke);
        scn.MoveCardsToTopOfLSUsedPile(han);
        scn.DrainLSForcePileTo(5);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    @Test
    public void ComputerInterfaceUsedCancelsLimitedResources() {
        var scn = GetScenario();
        var computer = scn.GetLSCard("computer");
        var limited = scn.GetDSCard("limited");

        scn.StartGame();
        scn.MoveCardsToLSHand(computer);
        scn.MoveCardsToDSHand(limited);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(limited);
        scn.LSPlayUsedInterrupt(computer);
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(limited));
        assertTrue(scn.GetLSUsedPile().contains(computer));
    }

    @Test
    public void ComputerInterfaceLostReturnsOneOfTheThreeTopCardsToEachPileForTwoForce() {
        var scn = GetScenario();
        //test1: the top cards of Force Pile, Used Pile and Reserve Deck
        //test2: the top cards of Reserve Deck and Force Pile change places
        var computer = scn.GetLSCard("computer");
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");

        PrepareTopCards(scn);
        scn.LSPlayLostInterrupt(computer);
        scn.PassForceUseResponses();
        assertEquals(3, scn.GetLSForcePileCount());
        scn.MoveCardsToTopOfLSForcePile(leia);
        scn.PassAllResponses();
        assertEquals(3, scn.LSGetBPChoices().size()); //test1
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        scn.LSChooseCard(leia);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_FORCE_PILE, luke); //test2
        assertInZone(Zone.TOP_OF_RESERVE_DECK, leia);
    }

    @Test
    public void ComputerInterfaceLostUsesForceEvenWhenCanceled() {
        var scn = GetScenario();
        var computer = scn.GetLSCard("computer");
        var sense = scn.GetDSCard("sense");
        var vader = scn.GetDSCard("vader");

        PrepareTopCards(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToDSHand(sense);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSPlayLostInterrupt(computer);
        scn.PassForceUseResponses();
        scn.DSPlayCard(sense);
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertEquals(3, scn.GetLSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, computer);
        assertTrue(scn.AwaitingDSBattlePhaseActions());
    }

    @Test
    public void ComputerInterfaceLostIsFreeWithLobotOnTable() {
        var scn = GetScenario();
        var computer = scn.GetLSCard("computer");
        var dslobot = scn.GetDSCard("dslobot");

        PrepareTopCards(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), dslobot);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSPlayLostInterrupt(computer);
        scn.PassAllResponses();
        assertEquals(5, scn.GetLSForcePileCount());
    }

    @Test
    public void ComputerInterfaceLostNeedsTwoForceWithoutLobot() {
        var scn = GetScenario();
        var computer = scn.GetLSCard("computer");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        scn.MoveCardsToLSHand(computer);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSUsedPile(han);
        scn.DrainLSForcePileTo(1);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(computer));
    }
}
