package com.gempukku.swccgo.cards.set1111.dark;

import com.gempukku.swccgo.common.CardSubtype;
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
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1111_016_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wait", "3_44");
                    put("assault", "1_113");
                    put("yerka", "1_69");
                    put("bacta", "3_32");
                    put("goo", "7_62");
                    put("patient", "1_28");
                }},
                new HashMap<>() {{
                    put("cold", "1111_16");
                    put("starting", "13_69");
                    put("grabber", "2_127");
                    put("shield", "1100_16");
                    put("vader", "1_168");
                    put("stormtrooper", "1_194");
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
    public void ColdFeetStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("cold").getBlueprint();
        assertEquals("Cold Feet", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.INTERRUPT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ColdFeetSitsInHandAsAUsedInterrupt() {
        var scn = GetScenario();
        var cold = scn.GetDSCard("cold");
        scn.StartGame();
        scn.MoveCardsToDSHand(cold);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertEquals(Zone.HAND, cold.getZone());
        assertEquals(CardSubtype.USED, cold.getBlueprint().getCardSubtype());
    }

    private void coldFeetInHand(VirtualTableScenario scn, boolean yourTurn, Phase phase) {
        scn.MoveCardsToDSHand(scn.GetDSCard("cold"));
        if (yourTurn) {
            scn.SkipToDSTurn(phase);
        } else {
            scn.SkipToLSTurn(phase);
        }
    }

    @Test
    public void ColdFeetTakesAGrabberIntoHandFromUnderYourStartingEffect() {
        var scn = GetScenario();
        var cold = scn.GetDSCard("cold");
        var grabber = scn.GetDSCard("grabber");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("starting"));
        scn.StackCardsFaceDownOn(scn.GetDSCard("starting"), grabber);
        coldFeetInHand(scn, true, Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(cold, "Defensive Shield"));
        scn.DSPlayCard(cold, "grabber");
        scn.PassAllResponses();
        assertInHand(grabber);
        assertInZone(Zone.TOP_OF_USED_PILE, cold);
    }

    @Test
    public void ColdFeetPlaysADefensiveShieldFromUnderYourStartingEffect() {
        var scn = GetScenario();
        var cold = scn.GetDSCard("cold");
        var shield = scn.GetDSCard("shield");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("starting"));
        scn.StackCardsFaceDownOn(scn.GetDSCard("starting"), shield);
        coldFeetInHand(scn, true, Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(cold, "grabber"));
        scn.DSPlayCard(cold, "Defensive Shield");
        scn.DSChooseCard(shield);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, shield);
        assertInZone(Zone.TOP_OF_USED_PILE, cold);
    }

    @Test
    public void ColdFeetHasNothingToDoWithoutAnyOfItsTargets() {
        var scn = GetScenario();
        scn.StartGame();
        coldFeetInHand(scn, true, Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("cold")));
    }

    @Test
    public void ColdFeetCancelsItCanWait() {
        var scn = GetScenario();
        var cold = scn.GetDSCard("cold");
        var wait = scn.GetLSCard("wait");
        var trooper = scn.GetDSCard("stormtrooper");
        scn.StartGame();
        scn.MoveCardsToDSHand(trooper);
        scn.MoveCardsToLSHand(wait);
        coldFeetInHand(scn, true, Phase.DEPLOY);
        scn.EnsureDSForcePile(1);
        scn.EnsureLSForcePile(3);
        scn.DSDeployCard(trooper);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        assertTrue(offered(scn, scn.LS, wait, ""));
        scn.LSPlayCard(wait);
        assertTrue(offered(scn, scn.DS, cold, "Cancel"));
        scn.DSPlayCard(cold, "Cancel");
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), trooper);
        assertTrue(scn.GetLSLostPile().contains(wait));
    }

    @Test
    public void ColdFeetCancelsSurpriseAssault() {
        var scn = GetScenario();
        var cold = scn.GetDSCard("cold");
        var assault = scn.GetLSCard("assault");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("stormtrooper"));
        scn.MoveCardsToLSHand(assault);
        coldFeetInHand(scn, true, Phase.CONTROL);
        scn.EnsureLSForcePile(1);
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
        assertTrue(offered(scn, scn.LS, assault, ""));
        scn.LSPlayCard(assault);
        assertTrue(offered(scn, scn.DS, cold, "Cancel"));
        scn.DSPlayCard(cold, "Cancel");
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(assault));
        assertTrue(scn.AwaitingLSForceLossPayment());
    }

    @Test
    public void ColdFeetCancelsYerkaMigOnTable() {
        var scn = GetScenario();
        var cold = scn.GetDSCard("cold");
        var yerka = scn.GetLSCard("yerka");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("stormtrooper"));
        scn.MoveCardsToLSHand(yerka);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(yerka);
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.LSChooseCard(scn.GetDSCard("stormtrooper"));
        scn.PassAllResponses();
        coldFeetInHand(scn, true, Phase.CONTROL);
        scn.DSPlayCard(cold, "Yerka Mig");
        scn.PassAllResponses();
        if (scn.DSHasCardChoiceAvailable(yerka)) {
            scn.DSChooseCard(yerka);
            scn.PassAllResponses();
        }
        assertTrue(scn.GetLSLostPile().contains(yerka));
    }

    @Test
    public void ColdFeetSuspendsGooNeeTayForTheRemainderOfTheTurn() {
        var scn = GetScenario();
        var cold = scn.GetDSCard("cold");
        var goo = scn.GetLSCard("goo");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(goo);
        coldFeetInHand(scn, true, Phase.CONTROL);
        assertEquals(8, scn.GetDeployCost(vader));
        scn.DSPlayCard(cold, "Suspend");
        scn.DSChooseCard(goo);
        scn.PassAllResponses();
        assertEquals(6, scn.GetDeployCost(vader));
        assertTrue(goo.isSuspended());
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertEquals(scn.LS, scn.GetCurrentPlayer());
        assertEquals(8, scn.GetDeployCost(vader));
    }

    @Test
    public void ColdFeetSuspendsBactaTankAndThePatientStaysThere() {
        var scn = GetScenario();
        var cold = scn.GetDSCard("cold");
        var bacta = scn.GetLSCard("bacta");
        var patient = scn.GetLSCard("patient");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(bacta);
        scn.StackCardsOn(bacta, patient);
        coldFeetInHand(scn, true, Phase.CONTROL);
        scn.DSPlayCard(cold, "Suspend");
        scn.DSChooseCard(bacta);
        scn.PassAllResponses();
        assertTrue(bacta.isSuspended());
        assertTrue(scn.IsStackedOn(bacta, patient));
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertEquals(scn.LS, scn.GetCurrentPlayer());
        assertFalse(bacta.isSuspended());
        assertTrue(scn.IsStackedOn(bacta, patient));
    }

    /** Passes optional responses until this response is offered to this player; false if there are none left. */
    private boolean offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 80; i++) {
            var decision = scn.GetCurrentDecision();
            if (decision == null || !decision.getText().contains("ptional response")) {
                return false;
            }
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, text)) {
                return true;
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
