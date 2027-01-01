package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Free Ride & Endor Celebration */
public class Card_12_058_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "12_58"); // Free Ride & Endor Celebration
                    put("firstSystem", "1_127"); // Tatooine
                    put("secondSystem", "5_76"); // Bespin
                    put("thirdSystem", "1_135"); // Yavin 4
                    put("eisley", "1_133"); // Tatooine: Mos Eisley
                    put("away", "1_124"); // Death Star: Docking Bay 327
                }},
                new HashMap<>() {{
                    put("first", "7_244"); // Tatooine Occupation
                    put("second", "7_223"); // Cloud City Occupation
                    put("third", "7_237"); // Rebel Base Occupation
                    put("strong", "1_168"); // Darth Vader
                    put("other", "1_194"); // Stormtrooper
                    put("sense", "1_267"); // Sense
                    put("bike", "8_169"); // Speeder Bike
                    put("atst", "8_171"); // Tempest Scout
                    put("skiff", "6_173"); // Skiff
                    put("walker", "8_170"); // Tempest 1
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void FreeRideEndorCelebrationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Free Ride & Endor Celebration", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CORUSCANT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Your opponent's three Effects are on their systems, and you hold the Interrupt in your activate phase. */
    private VirtualTableScenario GetEffectsOnTable(boolean opponentHoldsSense) {
        var scn = GetScenario();
        scn.StartGame();
        for (String name : new String[] {"first", "second", "third"}) {
            scn.MoveLocationToTable(scn.GetLSCard(name + "System"));
            scn.AttachCardsTo(scn.GetLSCard(name + "System"), scn.GetDSCard(name));
        }
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        if (opponentHoldsSense) {
            scn.MoveCardsToDSHand(scn.GetDSCard("sense"));
            scn.MoveLocationToTable(scn.GetLSCard("away"));
            scn.MoveCardsToLocation(scn.GetLSCard("away"), scn.GetDSCard("strong"));
        }
        scn.SkipToLSTurn();
        return scn;
    }

    private void CancelEffect(String name) {
        var scn = GetEffectsOnTable(false);
        scn.LSPlayCard(scn.GetLSCard("card"), scn.GetDSCard(name).getTitle());
        scn.LSChooseCard(scn.GetDSCard(name));
        scn.PassAllResponses();
        for (String other : new String[] {"first", "second", "third"}) {
            if (other.equals(name))
                assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard(other));
            else
                assertTrue(scn.IsAttachedTo(scn.GetLSCard(other + "System"), scn.GetDSCard(other)));
        }
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void FreeRideAndEndorCelebrationCancelsTatooineOccupation() {
        CancelEffect("first");
    }

    @Test
    public void FreeRideAndEndorCelebrationCancelsCloudCityOccupation() {
        CancelEffect("second");
    }

    @Test
    public void FreeRideAndEndorCelebrationCancelsRebelBaseOccupation() {
        CancelEffect("third");
    }

    @Test
    public void FreeRideAndEndorCelebrationCancelsTatooineOccupationBeingDeployed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("firstSystem"));
        scn.MoveLocationToTable(scn.GetLSCard("eisley"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("strong"));
        scn.MoveCardsToLocation(scn.GetLSCard("eisley"), scn.GetDSCard("other"));
        scn.MoveCardsToDSHand(scn.GetDSCard("first"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("first"));
        scn.DSChooseCard(scn.GetLSCard("firstSystem"));
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("first"));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card"));
    }

    /** You play the Interrupt while your opponent holds Sense and has a character of high ability on table. */
    private boolean SenseMayBePlayed(String action) {
        var scn = GetEffectsOnTable(true);
        scn.LSPlayCard(scn.GetLSCard("card"), action);
        if (action.contains("Tatooine Occupation"))
            scn.LSChooseCard(scn.GetDSCard("first"));
        scn.DSExpectDecision("Optional responses");
        return scn.DSCardPlayAvailable(scn.GetDSCard("sense"));
    }

    @Test
    public void FreeRideAndEndorCelebrationIsImmuneToSenseOnlyWhenCancelingAnEffect() {
        assertFalse(SenseMayBePlayed("Tatooine Occupation"));
        assertTrue(SenseMayBePlayed("random card"));
    }

    /** Your opponent's hand holds only the given card, and you peek at a random card there. */
    private VirtualTableScenario GetPeeked(String cardInHand) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard(cardInHand));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.LSPlayCard(scn.GetLSCard("card"), "random card");
        scn.PassAllResponses();
        scn.LSExpectDecision("Random card from opponent's hand");
        assertEquals(scn.GetDSCard(cardInHand).getBlueprintId(true), scn.LSGetADParamAsList("blueprintId").get(0));
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card"));
        return scn;
    }

    private void AssertStolenIntoHand(String cardInHand) {
        var scn = GetPeeked(cardInHand);
        assertInZone(Zone.HAND, scn.GetDSCard(cardInHand));
        assertEquals(0, scn.GetDSHandCount());
        assertTrue(scn.GetLSHand().contains(scn.GetDSCard(cardInHand)));
    }

    @Test
    public void FreeRideAndEndorCelebrationStealsPeekedSpeederBikeAtStOrSkiffIntoHand() {
        AssertStolenIntoHand("bike");
        AssertStolenIntoHand("atst");
        AssertStolenIntoHand("skiff");
    }

    @Test
    public void FreeRideAndEndorCelebrationLeavesOtherPeekedCardInOpponentsHand() {
        var scn = GetPeeked("walker");
        assertTrue(scn.GetDSHand().contains(scn.GetDSCard("walker")));
        assertEquals(0, scn.GetLSHandCount());
    }

    @Test
    public void FreeRideAndEndorCelebrationMayNotPeekAtEmptyHand() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertEquals(0, scn.GetDSHandCount());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
