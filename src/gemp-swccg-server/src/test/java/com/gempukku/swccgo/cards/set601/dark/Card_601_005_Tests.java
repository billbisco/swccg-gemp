package com.gempukku.swccgo.cards.set601.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_005_Tests {
    /** An Objective outside the deck, so that the game does not start with it. */
    private static final StartingSetup OBJECTIVE_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("operation", "601_29"); // Wookiee Slaving Operation: your Trandoshans are slavers
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wedge", "15_16"); // Wedge
                    put("solo", "15_14"); // Solo
                    put("ben", "15_9"); // Old Ben Kenobi
                }},
                new HashMap<>() {{
                    put("den", "601_5"); // Den Of Thieves & Special Delivery
                    put("platform", "601_14"); // Kashyyyk: Skyhook Platform
                    put("slaver1", "6_126"); // Trandoshan
                    put("slaver2", "6_126"); // Trandoshan
                    put("bossk", "4_92"); // Bossk, a unique Trandoshan
                    put("vader", "15_165"); // Lord Vader, Lord Of The Sith
                    put("fett", "15_157"); // Boba Fett
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, OBJECTIVE_OUTSIDE_DECK,
                VirtualTableScenario.Open);
    }

    @Test
    public void DenOfThievesAndSpecialDeliveryStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("den").getBlueprint();
        assertEquals("Den Of Thieves & Special Delivery", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle("Alter"));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.JABBAS_PALACE);
            add(Icon.LEGACY_BLOCK_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private void Prepare(VirtualTableScenario scn, boolean flipped) {
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("platform"));
        scn.GetDSCard("operation").setObjectiveDeploymentComplete(true);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("operation"), scn.GetDSCard("den"));
        if (flipped)
            scn.gameState().flipCard(scn.game(), scn.GetDSCard("operation"), true);
    }

    /** Dark Side battles Wedge at the Marketplace with these characters; Wedge is forfeited. May he be 'enslaved'? */
    private boolean MayEnslaveForfeited(VirtualTableScenario scn, String... characters) {
        var site = scn.GetDSStartingLocation();
        for (String character : characters)
            scn.MoveCardsToLocation(site, scn.GetDSCard(character));
        scn.MoveCardsToLocation(site, scn.GetLSCard("wedge"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToPowerSegment();
        for (int i = 0; i < 20 && !scn.LSDecisionAvailable("Choose Force to lose or a card from battle to forfeit"); ++i) {
            if (scn.DSDecisionAvailable("battle destiny?"))
                scn.DSChooseNo();
            else
                scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.LSChooseCard(scn.GetLSCard("wedge"));
        for (int i = 0; i < 10 && scn.IsActiveBattle() && !scn.LSDecisionAvailable("Choose Force to lose"); ++i) {
            if (scn.DSDecisionAvailable("optional") && scn.DSCardActionAvailable(scn.GetDSCard("den"), "'Enslave' character"))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("wedge"));
        return false;
    }

    @Test
    public void DenOfThievesAndSpecialDeliveryEnslavesCharacterForfeitedWithYourSlaver() {
        var scn = GetScenario();
        //test1: the character is stacked face down on Skyhook Platform
        //test2: placing him in owner's Lost Pile activates up to 3 Force
        var wedge = scn.GetLSCard("wedge");
        var den = scn.GetDSCard("den");
        Prepare(scn, false);
        assertTrue(MayEnslaveForfeited(scn, "slaver1", "vader"));
        scn.DSUseCardAction(den, "'Enslave' character");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetDSCard("platform"), wedge)); //test1
        assertInZone(Zone.STACKED_FACE_DOWN, wedge); //test1
        scn.SkipToDSTurn(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(den, "Activate up to 3 Force");
        if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(wedge))
            scn.DSChooseCard(wedge);
        scn.PassAllResponsesUntil("Choose amount of Force to activate");
        assertEquals("3", scn.DSGetFirstADParam("max"));
        scn.DSDecided(2);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, wedge); //test2
        assertEquals(force + 2, scn.GetDSForcePileCount()); //test2
        assertTrue(scn.gameState().getLostPile(scn.LS).contains(wedge)); //test2
    }

    @Test
    public void DenOfThievesAndSpecialDeliveryDoesNotEnslaveWithoutSlaverPresent() {
        var scn = GetScenario();
        Prepare(scn, false);
        scn.MoveCardsToLocation(scn.GetDSCard("platform"), scn.GetDSCard("slaver1"));
        assertFalse(MayEnslaveForfeited(scn, "fett", "vader"));
    }

    @Test
    public void DenOfThievesAndSpecialDeliveryDoesNotEnslaveWithoutSkyhookPlatform() {
        var scn = GetScenario();
        scn.StartGame();
        scn.GetDSCard("operation").setObjectiveDeploymentComplete(true);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("operation"), scn.GetDSCard("den"));
        assertFalse(MayEnslaveForfeited(scn, "slaver1", "vader"));
    }

    /** Light Side initiates a Force drain at its site; may Dark Side cancel it by placing a slaver on the Effect? */
    private boolean MayCancelForceDrain(VirtualTableScenario scn) {
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("wedge"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        for (int i = 0; i < 4 && !scn.DSDecisionAvailable("FORCE_DRAIN_INITIATED"); ++i)
            scn.LSPass();
        return scn.DSCardActionAvailable(scn.GetDSCard("den"), "Cancel Force drain");
    }

    @Test
    public void DenOfThievesAndSpecialDeliveryCancelsForceDrainOncePerTurnWithSlaverFromHand() {
        var scn = GetScenario();
        //test1: only a non-unique slaver may be placed
        //test2: the Force drain is canceled
        //test3: the slaver may deploy from here as if from hand
        var den = scn.GetDSCard("den");
        var slaver = scn.GetDSCard("slaver1");
        Prepare(scn, true);
        scn.MoveCardsToDSHand(slaver, scn.GetDSCard("slaver2"), scn.GetDSCard("bossk"), scn.GetDSCard("fett"));
        assertTrue(MayCancelForceDrain(scn));
        scn.DSUseCardAction(den, "Cancel Force drain");
        assertTrue(scn.DSHasCardChoicesAvailable(slaver, scn.GetDSCard("slaver2"))); //test1
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("bossk"), scn.GetDSCard("fett"))); //test1
        scn.DSChooseCard(slaver);
        scn.PassAllResponses();
        assertFalse(scn.AwaitingDSForceLossPayment()); //test2
        assertFalse(scn.IsActiveForceDrain()); //test2
        assertTrue(scn.IsStackedOn(den, slaver));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(slaver);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), slaver); //test3
    }

    @Test
    public void DenOfThievesAndSpecialDeliveryDoesNotCancelForceDrainWithoutIndenturedToTheEmpire() {
        var scn = GetScenario();
        Prepare(scn, false);
        scn.MoveCardsToDSHand(scn.GetDSCard("slaver1"));
        assertFalse(MayCancelForceDrain(scn));
    }

    @Test
    public void DenOfThievesAndSpecialDeliveryMayNotBeCanceled() {
        var scn = GetScenario();
        Prepare(scn, false);
        assertTrue(scn.game().getModifiersQuerying().mayNotBeCanceled(scn.gameState(), scn.GetDSCard("den")));
        assertFalse(scn.game().getModifiersQuerying().mayNotBeCanceled(scn.gameState(), scn.GetDSCard("platform")));
    }
}
