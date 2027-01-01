package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_066_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("terminated", "4_66");
                    put("field", "4_81");
                }},
                new HashMap<>() {{
                    put("holotable", "2_145");
                    put("molator", "1_225");
                    put("image", "3_105");
                    put("presence", "1_227");
                    put("field2", "4_155");
                    put("anoat", "4_154");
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
    public void TransmissionTerminatedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("terminated").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void TransmissionTerminatedCancelsHologramOnTable() {
        var scn = GetScenario();
        //test1: not an Effect that is no hologram
        var terminated = scn.GetLSCard("terminated");
        var molator = scn.GetDSCard("molator");
        var image = scn.GetDSCard("image");
        var presence = scn.GetDSCard("presence");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSSideOfTable(molator);
        scn.AttachCardsTo(site, presence, image);
        scn.MoveCardsToLSHand(terminated);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(terminated, "Cancel");
        assertTrue(scn.LSHasCardChoicesAvailable(molator, image));
        assertFalse(scn.LSHasCardChoiceAvailable(presence)); //test1
        scn.LSChooseCard(molator);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, molator, terminated);
        assertTrue(scn.IsAttachedTo(site, image));
    }

    @Test
    public void TransmissionTerminatedCancelsHologramBeingDeployed() {
        var scn = GetScenario();
        var terminated = scn.GetLSCard("terminated");
        var molator = scn.GetDSCard("molator");

        scn.StartGame();
        scn.MoveCardsToDSHand(molator);
        scn.MoveCardsToLSHand(terminated);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(molator);
        scn.PassForceUseResponses();
        scn.LSPlayCard(terminated, "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, molator, terminated);
    }

    /** Light Side uses 3 Force at the Imperial Holotable and draws this destiny. */
    private void LSAttempts(VirtualTableScenario scn, int destiny) {
        var terminated = scn.GetLSCard("terminated");
        var holotable = scn.GetDSCard("holotable");
        scn.MoveLocationToTable(holotable);
        scn.MoveCardsToLSHand(terminated);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.DrainLSForcePileTo(3);
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayCard(terminated, "Blow away");
        scn.LSChooseCard(holotable);
        scn.PassAllResponsesUntil("");
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void TransmissionTerminatedBlowsAwayImperialHolotableAndOpponentLosesFourForceWhenTotalDestinyIsMoreThanThree() {
        var scn = GetScenario();
        //test1: 4 Force and the Holotable itself
        var terminated = scn.GetLSCard("terminated");
        var holotable = scn.GetDSCard("holotable");

        scn.StartGame();
        int lost = scn.GetDSLostPileCount();
        LSAttempts(scn, 4);
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, holotable, terminated);
        assertEquals(lost + 4 + 1, scn.GetDSLostPileCount()); //test1
    }

    @Test
    public void TransmissionTerminatedDoesNothingWhenTotalDestinyIsThree() {
        var scn = GetScenario();
        var terminated = scn.GetLSCard("terminated");
        var holotable = scn.GetDSCard("holotable");

        scn.StartGame();
        LSAttempts(scn, 3);
        assertFalse(holotable.isBlownAway());
        assertInZone(Zone.LOST_PILE, terminated);
        assertTrue(scn.AwaitingDSControlPhaseActions());
    }

    @Test
    public void TransmissionTerminatedAddsOneToDestinyForEachAsteroidSectorOnTable() {
        var scn = GetScenario();
        //test1: 2 + 2 is enough
        var field = scn.GetLSCard("field");
        var field2 = scn.GetDSCard("field2");
        var anoat = scn.GetDSCard("anoat");

        scn.StartGame();
        scn.MoveLocationToTable(anoat);
        scn.MoveLocationToTable(field);
        scn.MoveLocationToTable(field2);
        LSAttempts(scn, 2);
        scn.DSExpectDecision("Force to lose"); //test1
    }

    @Test
    public void TransmissionTerminatedCannotBlowAwayWithOnlyTwoForce() {
        var scn = GetScenario();
        var terminated = scn.GetLSCard("terminated");
        var holotable = scn.GetDSCard("holotable");

        scn.StartGame();
        scn.MoveLocationToTable(holotable);
        scn.MoveCardsToLSHand(terminated);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.EnsureLSForcePile(2);
        scn.LSPass();
        scn.LSChooseYes();
        scn.DSPass();
        scn.LSExpectDecision("Choose Control action");
        assertFalse(scn.LSCardPlayAvailable(terminated));
    }
}
