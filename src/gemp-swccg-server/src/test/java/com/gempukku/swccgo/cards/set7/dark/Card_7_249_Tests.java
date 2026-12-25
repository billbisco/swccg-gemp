package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_249_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("surprise", "1_113");
                    put("luke", "1_19");
                    put("speeder", "1_151");
                    put("bay", "1_124");
                    put("cantina", "1_128");
                }},
                new HashMap<>() {{
                    put("csa", "7_249");
                    put("davin", "2_106");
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
    public void CounterSurpriseAssaultStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("csa").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void CounterSurpriseAssaultCancelsSurpriseAssault() {
        var scn = GetScenario();
        //test1: the Force drain Surprise Assault would have canceled goes on
        //test2: no destiny is drawn, so nobody loses Force to it
        var surprise = scn.GetLSCard("surprise");
        var csa = scn.GetDSCard("csa");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, vader);
        scn.MoveCardsToLSHand(surprise);
        scn.MoveCardsToDSHand(csa);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(1);
        int reserve = scn.GetLSReserveDeckCount();
        scn.DSForceDrainAt(site);
        scn.LSPlayCard(surprise);
        scn.PassForceUseResponses();
        scn.DSPlayCard(csa, "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, surprise, csa);
        assertTrue(scn.IsActiveForceDrain()); //test1
        assertEquals(reserve, scn.GetLSReserveDeckCount()); //test2
    }

    /** Luke and an empty landspeeder control Docking Bay 327 and Light Side drains there; Dark Side has the given amount of Force to use. */
    private void LSDrainsMobileSite(VirtualTableScenario scn, int darkSideForce) {
        var luke = scn.GetLSCard("luke");
        var speeder = scn.GetLSCard("speeder");
        var bay = scn.GetLSCard("bay");
        var csa = scn.GetDSCard("csa");
        var davin = scn.GetDSCard("davin");
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, luke, speeder);
        scn.MoveCardsToDSHand(csa);
        scn.MoveCardsToTopOfDSReserveDeck(davin);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(darkSideForce);
        scn.DrainDSForcePileTo(darkSideForce);
        scn.LSForceDrainAt(bay);
    }

    @Test
    public void CounterSurpriseAssaultCancelsDrainAtMobileSiteDeploysNonUniqueTroopersForFreeAndOpponentEscapes() {
        var scn = GetScenario();
        //test1: uses 4 Force and nothing for the troopers
        //test2: a unique trooper may not be chosen
        //test3: any number may be chosen
        //test4: Light Side decides to 'escape'; the character and the vehicle go to Used Pile
        //test5: the Force drain is canceled
        var luke = scn.GetLSCard("luke");
        var speeder = scn.GetLSCard("speeder");
        var bay = scn.GetLSCard("bay");
        var csa = scn.GetDSCard("csa");

        scn.StartGame();
        LSDrainsMobileSite(scn, 4);
        var trooper1 = scn.GetDSFiller(1);
        var trooper2 = scn.GetDSFiller(2);
        scn.MoveCardsToTopOfDSReserveDeck(trooper1, trooper2);
        int force = scn.GetDSForcePileCount();
        int lost = scn.GetDSLostPileCount();
        int inReserve = (int) scn.GetDSReserveDeck().stream().filter(x -> x.getBlueprint().getTitle().equals("Stormtrooper")).count();
        scn.DSPlayCard(csa, "Cancel Force drain");
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose non-unique troopers");
        assertEquals(0, scn.DSGetChoiceMin()); //test3
        assertEquals(inReserve, scn.DSGetSelectableCount()); //test2
        scn.DSChooseCard(trooper1);
        scn.PassAllResponses();
        scn.DSChooseCard(trooper2);
        scn.PassAllResponses();
        scn.DSDecline();
        scn.PassAllResponses();
        assertAtLocation(bay, trooper1, trooper2, luke, speeder);
        assertEquals(force - 4, scn.GetDSForcePileCount()); //test1
        scn.LSExpectDecision("'escape'"); //test4
        assertEquals(2, scn.LSGetCardChoiceCount());
        scn.LSChooseCards(luke, speeder);
        scn.PassAllResponses();
        scn.LSChooseCard(speeder);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, luke, speeder); //test4
        assertAtLocation(bay, trooper1, trooper2);
        assertFalse(scn.IsActiveForceDrain()); //test5
        assertEquals(lost + 1, scn.GetDSLostPileCount()); //test5
        assertInZone(Zone.LOST_PILE, csa);
    }

    @Test
    public void CounterSurpriseAssaultOpponentMayLetOneCardEscapeAndTheOtherStay() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var speeder = scn.GetLSCard("speeder");
        var csa = scn.GetDSCard("csa");

        scn.StartGame();
        LSDrainsMobileSite(scn, 4);
        scn.DSPlayCard(csa, "Cancel Force drain");
        scn.PassAllResponses();
        scn.DSDecline();
        scn.PassAllResponses();
        scn.LSChooseCard(speeder);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, speeder);
        assertAtLocation(scn.GetLSCard("bay"), luke);
    }

    @Test
    public void CounterSurpriseAssaultOpponentMayStayInsteadOfEscaping() {
        var scn = GetScenario();
        //test1: Dark Side may also deploy no troopers at all
        var luke = scn.GetLSCard("luke");
        var speeder = scn.GetLSCard("speeder");
        var bay = scn.GetLSCard("bay");
        var csa = scn.GetDSCard("csa");

        scn.StartGame();
        LSDrainsMobileSite(scn, 4);
        scn.DSPlayCard(csa, "Cancel Force drain");
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose non-unique troopers");
        scn.DSDecline(); //test1
        scn.PassAllResponses();
        scn.LSDecline();
        scn.PassAllResponses();
        assertAtLocation(bay, luke, speeder);
        assertFalse(scn.IsActiveForceDrain());
    }

    @Test
    public void CounterSurpriseAssaultCannotCancelDrainWithOnlyThreeForce() {
        var scn = GetScenario();
        var csa = scn.GetDSCard("csa");

        scn.StartGame();
        LSDrainsMobileSite(scn, 3);
        scn.DSExpectDecision("FORCE_DRAIN_INITIATED");
        assertFalse(scn.DSCardPlayAvailable(csa));
    }

    @Test
    public void CounterSurpriseAssaultCannotCancelDrainAtSiteThatIsNotMobile() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var cantina = scn.GetLSCard("cantina");
        var csa = scn.GetDSCard("csa");

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, luke);
        scn.MoveCardsToDSHand(csa);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.LSForceDrainAt(cantina);
        scn.DSExpectDecision("FORCE_DRAIN_INITIATED");
        assertFalse(scn.DSCardPlayAvailable(csa));
    }

    @Test
    public void CounterSurpriseAssaultCannotCancelYourOwnForceDrain() {
        var scn = GetScenario();
        var bay = scn.GetLSCard("bay");
        var csa = scn.GetDSCard("csa");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, vader);
        scn.MoveCardsToDSHand(csa);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(bay);
        scn.LSPass();
        scn.DSExpectDecision("FORCE_DRAIN_INITIATED");
        assertFalse(scn.DSCardPlayAvailable(csa));
    }
}
