package com.gempukku.swccgo.cards.set10.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_10_016_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("combo", "10_16");
                    put("tibrin", "6_87");
                    put("field", "4_81");
                    put("bigone", "4_82");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("holotable", "2_145");
                    put("visage", "4_135");
                    put("holonet", "4_143");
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
    public void OutOfCommissionAndTransmissionTerminatedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("combo").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_II);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void OutOfCommissionAndTransmissionTerminatedPlacesRandomCardFromOpponentsLostPileOutOfPlay() {
        var scn = GetScenario();
        //test1: one of the two cards, for 1 Force
        //test2: played as a Used Interrupt
        var combo = scn.GetLSCard("combo");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");
        scn.StartGame();
        scn.MoveCardsToLSHand(combo);
        scn.MoveCardsToTopOfDSLostPile(vader, tarkin);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayUsedInterrupt(combo);
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSLostPileCount()); //test1
        assertTrue(vader.getZone() == Zone.OUT_OF_PLAY ^ tarkin.getZone() == Zone.OUT_OF_PLAY);
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertInZone(Zone.USED_PILE, combo); //test2
    }

    @Test
    public void OutOfCommissionAndTransmissionTerminatedNeedsOneForceAndACardInOpponentsLostPile() {
        var scn = GetScenario();
        //test1: Lost Pile empty
        //test2: no Force
        //test3: both
        var combo = scn.GetLSCard("combo");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToLSHand(combo);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(combo)); //test1
        scn.MoveCardsToTopOfDSLostPile(vader);
        scn.DrainLSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(combo)); //test2
        scn.EnsureLSForcePile(1);
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.LSCardPlayAvailable(combo)); //test3
    }

    @Test
    public void OutOfCommissionAndTransmissionTerminatedCancelsHologramOnTable() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        var visage = scn.GetDSCard("visage");
        scn.StartGame();
        scn.MoveCardsToLSHand(combo);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.MoveCardsToDSSideOfTable(visage);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(combo);
        scn.LSChooseCard(visage);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, visage, combo);
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void OutOfCommissionAndTransmissionTerminatedCancelsHologramBeingPlayed() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        var holonet = scn.GetDSCard("holonet");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToLSHand(combo);
        scn.MoveCardsToDSHand(holonet);
        scn.MoveCardsToTopOfDSUsedPile(vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(holonet);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(combo));
        scn.LSPlayCard(combo);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, holonet, combo);
    }

    /** Light Side targets Imperial Holotable with 4 Force and draws the destiny. */
    private void LSBlowsAwayHolotable(VirtualTableScenario scn, int destiny) {
        var combo = scn.GetLSCard("combo");
        var holotable = scn.GetDSCard("holotable");
        scn.MoveLocationToTable(holotable);
        scn.MoveCardsToLSHand(combo);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.DrainLSForcePileTo(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayLostInterrupt(combo);
        scn.LSChooseCard(holotable);
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSForcePileCount());
        assertInZone(Zone.LOST_PILE, combo);
    }

    @Test
    public void OutOfCommissionAndTransmissionTerminatedBlowsAwayImperialHolotableIfTotalDestinyMoreThanThree() {
        var scn = GetScenario();
        //test1: no other card is lost: this combination does not make opponent lose Force
        var holotable = scn.GetDSCard("holotable");
        scn.StartGame();
        LSBlowsAwayHolotable(scn, 4);
        assertInZone(Zone.LOST_PILE, holotable);
        assertEquals(1, scn.GetDSLostPileCount()); //test1
    }

    @Test
    public void OutOfCommissionAndTransmissionTerminatedDoesNotBlowAwayImperialHolotableOnThree() {
        var scn = GetScenario();
        var holotable = scn.GetDSCard("holotable");
        scn.StartGame();
        LSBlowsAwayHolotable(scn, 3);
        assertInZone(Zone.LOCATIONS, holotable);
    }

    @Test
    public void OutOfCommissionAndTransmissionTerminatedAddsOneToDestinyForEachAsteroidSectorOnTable() {
        var scn = GetScenario();
        //test1: 2 + 2 asteroid sectors
        var field = scn.GetLSCard("field");
        var bigone = scn.GetLSCard("bigone");
        var tibrin = scn.GetLSCard("tibrin");
        var holotable = scn.GetDSCard("holotable");
        scn.StartGame();
        scn.MoveLocationToTable(tibrin);
        scn.MoveLocationToTable(field);
        scn.MoveLocationToTable(bigone);
        LSBlowsAwayHolotable(scn, 2);
        assertInZone(Zone.LOST_PILE, holotable); //test1
    }

    @Test
    public void OutOfCommissionAndTransmissionTerminatedCannotBlowAwayImperialHolotableWithThreeForce() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        var holotable = scn.GetDSCard("holotable");
        scn.StartGame();
        scn.MoveLocationToTable(holotable);
        scn.MoveCardsToLSHand(combo);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.DrainLSForcePileTo(3);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(combo));
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }
}
