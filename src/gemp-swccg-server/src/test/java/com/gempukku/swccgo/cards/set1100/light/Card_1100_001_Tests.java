package com.gempukku.swccgo.cards.set1100.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_1100_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("shield", "1100_1");
                    put("bith1", "1_115");
                    put("bith2", "1_115");
                }},
                new HashMap<>() {{
                    put("omni1", "1_262");
                    put("omni2", "1_262");
                    put("omni3", "1_262");
                    put("fear", "4_141");
                    put("effect", "8_118");
                }},
                10, 10,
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
    public void ATragedyHasOccurredStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("shield").getBlueprint();

        assertEquals("A Tragedy Has Occurred", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.GRABBER);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SHIELDS, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ATragedyHasOccurredPlaysOnTable() {
        var scn = GetScenario();
        var shield = scn.GetLSCard("shield");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(shield);
        assertInZone(Zone.SIDE_OF_TABLE, shield);
    }

    /** Shield on table (or not), opponent's control phase, opponent holds Interrupts that are normally free. */
    private VirtualTableScenario atOpponentsControlPhase(int yourForce, int theirForce) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        scn.MoveCardsToDSHand(scn.GetDSCard("omni1"), scn.GetDSCard("omni2"), scn.GetDSCard("omni3"), scn.GetDSCard("fear"));
        scn.SkipToDSTurn();
        scn.EnsureLSForcePile(yourForce);
        scn.DrainLSForcePileTo(yourForce);
        scn.EnsureDSForcePile(theirForce);
        scn.DrainDSForcePileTo(theirForce);
        scn.DSPass();
        scn.DSChooseYes();
        scn.PassActivateActions();
        return scn;
    }

    private void opponentPlays(VirtualTableScenario scn, String key) {
        scn.DSPlayCard(scn.GetDSCard(key));
        scn.DSChooseCard(scn.GetTopOfDSReserveDeck());
        scn.PassForceUseResponses();
    }

    private void opponentPlaysAndYouGrab(VirtualTableScenario scn, String key) {
        opponentPlays(scn, key);
        scn.LSUseCardAction(scn.GetLSCard("shield"), "Grab");
        scn.PassAllResponses();
    }

    @Test
    public void ATragedyHasOccurredStacksAnInterruptJustPlayedForOneForce() {
        var scn = atOpponentsControlPhase(2, 0);
        opponentPlaysAndYouGrab(scn, "omni1");
        assertTrue(scn.IsStackedOn(scn.GetLSCard("shield"), scn.GetDSCard("omni1")));
        assertEquals(1, scn.GetLSForcePileCount());
        assertEquals(1, scn.GetLSUsedPileCount());
    }

    @Test
    public void ATragedyHasOccurredStackingIsOptional() {
        var scn = atOpponentsControlPhase(2, 0);
        opponentPlays(scn, "omni1");
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("shield"), "Grab"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("omni1"));
        assertEquals(2, scn.GetLSForcePileCount());
        scn.LSPass();
        //nothing is stacked, so the next one is still free
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("omni2")));
    }

    @Test
    public void ATragedyHasOccurredCannotStackWithoutOneForce() {
        var scn = atOpponentsControlPhase(0, 0);
        opponentPlays(scn, "omni1");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("shield")));
    }

    @Test
    public void ATragedyHasOccurredStacksOnlyOneInterruptNamePerGame() {
        var scn = atOpponentsControlPhase(3, 0);
        opponentPlaysAndYouGrab(scn, "omni1");
        scn.LSPass();
        scn.DSPlayCard(scn.GetDSCard("fear"));
        scn.PassForceUseResponses();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("shield")));
        scn.PassAllResponses();
        assertFalse(scn.IsStackedOn(scn.GetLSCard("shield"), scn.GetDSCard("fear")));
    }

    @Test
    public void ATragedyHasOccurredNextInterruptOfSameNameIsStackedAndCostsOneForEachInTheStack() {
        var scn = atOpponentsControlPhase(1, 5);
        var shield = scn.GetLSCard("shield");
        opponentPlaysAndYouGrab(scn, "omni1");
        scn.LSPass();
        //test1: second copy goes to the stack first, so it costs 2
        opponentPlays(scn, "omni2");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(shield, scn.GetDSCard("omni2")));
        assertEquals(3, scn.GetDSForcePileCount());
        scn.LSPass();
        //test2: third copy costs 3
        opponentPlays(scn, "omni3");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(shield, scn.GetDSCard("omni3")));
        assertEquals(0, scn.GetDSForcePileCount());
        assertEquals(3, scn.GetStackedCards(shield).size());
    }

    @Test
    public void ATragedyHasOccurredNextInterruptOfSameNameCannotBePlayedWithoutEnoughForce() {
        var scn = atOpponentsControlPhase(1, 1);
        opponentPlaysAndYouGrab(scn, "omni1");
        scn.LSPass();
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("omni2")));
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("fear")));
    }

    @Test
    public void ATragedyHasOccurredMayStackYourOwnInterruptAndThenYouPayToo() {
        var scn = GetScenario();
        var shield = scn.GetLSCard("shield");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(shield);
        scn.MoveCardsToLSHand(scn.GetLSCard("bith1"), scn.GetLSCard("bith2"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.DrainLSForcePileTo(3);
        scn.LSPlayCard(scn.GetLSCard("bith1"));
        scn.LSChooseCard(scn.GetTopOfLSReserveDeck());
        scn.DSPass();
        scn.LSUseCardAction(shield, "Grab");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(shield, scn.GetLSCard("bith1")));
        assertEquals(2, scn.GetLSForcePileCount());
        scn.DSPass();
        scn.LSPlayCard(scn.GetLSCard("bith2"));
        scn.LSChooseCard(scn.GetTopOfLSReserveDeck());
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(shield, scn.GetLSCard("bith2")));
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void ATragedyHasOccurredDoesNotStackAnEffect() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        scn.MoveCardsToDSHand(scn.GetDSCard("effect"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(1);
        scn.EnsureDSForcePile(5);
        scn.DSPlayCard(scn.GetDSCard("effect"));
        scn.PassForceUseResponses();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("shield")));
    }
}
