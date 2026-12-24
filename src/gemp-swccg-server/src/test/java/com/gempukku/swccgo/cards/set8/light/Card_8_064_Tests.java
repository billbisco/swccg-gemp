package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_064_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("looking", "8_64");
                    put("threepio", "1_5");
                    put("k3po", "3_12");
                    put("r3po", "3_14");
                    put("cz3", "1_6");
                    put("artoo", "2_14");
                    put("ewok1", "8_11");
                    put("ewok2", "8_11");
                    put("ewok3", "8_13");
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
    public void WereYouLookingForMeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("looking").getBlueprint();

        assertEquals("Were You Looking For Me?", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private void PlayToSearchReserveDeck(VirtualTableScenario scn) {
        var looking = scn.GetLSCard("looking");
        scn.StartGame();
        scn.MoveCardsToLSHand(looking);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayUsedInterrupt(looking);
        scn.PassAllResponses();
    }

    @Test
    public void WereYouLookingForMeTakesProtocolAndCommunicationsDroidIntoHandFromReserveDeck() {
        var scn = GetScenario();
        //test1: protocol and communications droids may be chosen, an astromech may not
        //test2: they are taken one at a time, at most two
        //test3: Used Interrupt
        var looking = scn.GetLSCard("looking");
        var k3po = scn.GetLSCard("k3po");
        var r3po = scn.GetLSCard("r3po");
        var cz3 = scn.GetLSCard("cz3");
        var artoo = scn.GetLSCard("artoo");

        PlayToSearchReserveDeck(scn);
        assertEquals(4, scn.LSGetSelectableCount()); //test1
        scn.LSChooseCard(k3po);
        System.out.println("DBG TakesProtocolAndComm DS: " + scn.DescribeDecision(scn.DS) + " | LS: " + scn.DescribeDecision(scn.LS) + " phase " + scn.GetCurrentPhase() + " ACTIONS " + (scn.DSAnyDecisionsAvailable() && scn.DSGetADParam("actionText") != null ? java.util.Arrays.toString(scn.DSGetADParam("actionText")) : "") + (scn.LSAnyDecisionsAvailable() && scn.LSGetADParam("actionText") != null ? java.util.Arrays.toString(scn.LSGetADParam("actionText")) : ""));
        scn.PassAllResponses();
        System.out.println("DBG TakesProtocolAndComm DS: " + scn.DescribeDecision(scn.DS) + " | LS: " + scn.DescribeDecision(scn.LS) + " phase " + scn.GetCurrentPhase() + " ACTIONS " + (scn.DSAnyDecisionsAvailable() && scn.DSGetADParam("actionText") != null ? java.util.Arrays.toString(scn.DSGetADParam("actionText")) : "") + (scn.LSAnyDecisionsAvailable() && scn.LSGetADParam("actionText") != null ? java.util.Arrays.toString(scn.LSGetADParam("actionText")) : ""));
        scn.LSChooseCard(cz3);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSControlPhaseActions()); //test2
        assertInHand(k3po, cz3);
        assertInZone(Zone.RESERVE_DECK, r3po, artoo);
        assertInZone(Zone.TOP_OF_USED_PILE, looking); //test3
    }

    @Test
    public void WereYouLookingForMeTakesTwoProtocolDroidsIntoHandFromReserveDeck() {
        var scn = GetScenario();
        var k3po = scn.GetLSCard("k3po");
        var r3po = scn.GetLSCard("r3po");

        PlayToSearchReserveDeck(scn);
        scn.LSChooseCard(k3po);
        System.out.println("DBG TakesTwoProtocolDroi DS: " + scn.DescribeDecision(scn.DS) + " | LS: " + scn.DescribeDecision(scn.LS) + " phase " + scn.GetCurrentPhase() + " ACTIONS " + (scn.DSAnyDecisionsAvailable() && scn.DSGetADParam("actionText") != null ? java.util.Arrays.toString(scn.DSGetADParam("actionText")) : "") + (scn.LSAnyDecisionsAvailable() && scn.LSGetADParam("actionText") != null ? java.util.Arrays.toString(scn.LSGetADParam("actionText")) : ""));
        scn.PassAllResponses();
        System.out.println("DBG TakesTwoProtocolDroi DS: " + scn.DescribeDecision(scn.DS) + " | LS: " + scn.DescribeDecision(scn.LS) + " phase " + scn.GetCurrentPhase() + " ACTIONS " + (scn.DSAnyDecisionsAvailable() && scn.DSGetADParam("actionText") != null ? java.util.Arrays.toString(scn.DSGetADParam("actionText")) : "") + (scn.LSAnyDecisionsAvailable() && scn.LSGetADParam("actionText") != null ? java.util.Arrays.toString(scn.LSGetADParam("actionText")) : ""));
        scn.LSChooseCard(r3po);
        scn.PassAllResponses();
        assertInHand(k3po, r3po);
    }

    @Test
    public void WereYouLookingForMeMayTakeOnlyOneDroidIntoHand() {
        var scn = GetScenario();
        var k3po = scn.GetLSCard("k3po");
        var r3po = scn.GetLSCard("r3po");
        var cz3 = scn.GetLSCard("cz3");

        PlayToSearchReserveDeck(scn);
        scn.LSChooseCard(k3po);
        scn.LSPass();
        scn.PassAllResponses();
        assertInHand(k3po);
        assertInZone(Zone.RESERVE_DECK, r3po, cz3);
    }

    @Test
    public void WereYouLookingForMeRetrievesThreepio() {
        var scn = GetScenario();
        //test1: only C-3PO, not another protocol droid
        //test2: Lost Interrupt
        var looking = scn.GetLSCard("looking");
        var threepio = scn.GetLSCard("threepio");
        var k3po = scn.GetLSCard("k3po");

        scn.StartGame();
        scn.MoveCardsToLSHand(looking);
        scn.MoveCardsToTopOfLSLostPile(threepio, k3po);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(looking, "Retrieve C-3PO");
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoiceAvailable(threepio)); //test1
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(threepio);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, threepio);
        assertInZone(Zone.TOP_OF_LOST_PILE, looking); //test2
    }

    /** Light Side starts a battle against Vader with C-3PO, unless left out, and the given number of Ewoks. */
    private void InitiateBattle(VirtualTableScenario scn, String hero, int ewoks) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard(hero), scn.GetDSCard("vader"));
        for (int i = 1; i <= ewoks; i++) {
            scn.MoveCardsToLocation(site, scn.GetLSCard("ewok" + i));
        }
        scn.MoveCardsToLSHand(scn.GetLSCard("looking"));
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
    }

    @Test
    public void WereYouLookingForMeAddsOneBattleDestinyWhenThreepioInBattleAtSite() {
        var scn = GetScenario();
        //test1: with two Ewoks still one
        var looking = scn.GetLSCard("looking");

        InitiateBattle(scn, "threepio", 2);
        assertFalse(scn.LSCardPlayAvailable(looking, "Add two battle destiny"));
        scn.LSPlayCard(looking, "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSBattleDestinyCount()); //test1
        assertInZone(Zone.TOP_OF_LOST_PILE, looking);
    }

    @Test
    public void WereYouLookingForMeAddsTwoBattleDestinyWhenThreepioInBattleWithThreeEwoks() {
        var scn = GetScenario();
        var looking = scn.GetLSCard("looking");

        InitiateBattle(scn, "threepio", 3);
        scn.LSPlayCard(looking, "Add two battle destiny");
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void WereYouLookingForMeDoesNotAddBattleDestinyWithoutThreepio() {
        var scn = GetScenario();
        var looking = scn.GetLSCard("looking");

        InitiateBattle(scn, "luke", 3);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(looking, "battle destiny"));
    }
}
