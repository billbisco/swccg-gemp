package com.gempukku.swccgo.cards.set226.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_226_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("blaster", "200_34"); // A Good Blaster At Your Side
                    put("gun", "1_152"); // Blaster
                    put("trooper", "1_28");
                    put("kid", "2_45"); // Blast The Door, Kid!
                    put("worse", "1_90"); // It Could Be Worse
                    put("hit", "106_5"); // It's A Hit!
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("ommni", "226_9");
                    put("storm", "1_194");
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void OmmniBoxItsWorseStatsAreCorrect() {
        /**
         * Title: Ommni Box & It's Worse
         * Side: Dark
         * Type: Interrupt
         * Subtype: USED_OR_LOST
         * Uniqueness: UNRESTRICTED
         * Destiny: 5
         * Icons: Interrupt, Reflections Ii, Virtual Set 26
         * Set: Virtual Set 26
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("ommni").getBlueprint();

        assertEquals("Ommni Box & It's Worse", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_26, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.REFLECTIONS_II);
            add(Icon.VIRTUAL_SET_26);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario LightSideControlPhase(boolean played) {
        var scn = Start();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("blaster"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("gun"));
        scn.MoveCardsToDSHand(scn.GetDSCard("ommni"));
        scn.SkipToLSTurn(Phase.CONTROL);
        if (played) {
            scn.LSPass();
            scn.DSPlayCard(scn.GetDSCard("ommni"), "Prevent");
            scn.PassAllResponses();
            assertInZone(Zone.USED_PILE, scn.GetDSCard("ommni"));
        }
        return scn;
    }

    private int ForceLostToGoodBlaster(VirtualTableScenario scn) {
        int lost = scn.GetDSLostPileCount();
        scn.LSUseCardAction(scn.GetLSCard("blaster"));
        for (int i = 0; i < 10 && !scn.AwaitingDSControlPhaseActions(); i++) Step(scn);
        return scn.GetDSLostPileCount() - lost;
    }

    @Test
    public void OmmniBoxAndItsWorsePreventsForceLossFromGoodBlasterForRemainderOfTurn() {
        //test1: normally 1; test2: prevented; test3: only this turn
        assertEquals(1, ForceLostToGoodBlaster(LightSideControlPhase(false))); //test1
        var scn = LightSideControlPhase(true);
        assertEquals(0, ForceLostToGoodBlaster(scn)); //test2
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(1, ForceLostToGoodBlaster(scn)); //test3
    }

    @Test
    public void OmmniBoxAndItsWorseDoesNotPreventOtherForceLoss() {
        var scn = LightSideControlPhase(true);
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
    }

    private VirtualTableScenario OpponentPlays(String interrupt) {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("ommni"));
        scn.MoveCardsToLSHand(scn.GetLSCard(interrupt), scn.GetLSCard("hit"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSCard("storm"));
        if (interrupt.equals("kid")) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.EnsureDSForcePile(3);
        if (interrupt.equals("kid")) {
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(scn.GetLSStartingLocation());
        } else {
            scn.DSForceDrainAt(scn.GetLSStartingLocation());
        }
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard(interrupt), "");
        scn.LSPlayCard(scn.GetLSCard(interrupt));
        if (interrupt.equals("worse")) {
            scn.LSExpectDecision("Choose amount of Force");
            scn.LSDecided("1");
        }
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("ommni"), "Cancel");
        return scn;
    }

    @Test
    public void OmmniBoxAndItsWorseCancelsBlastTheDoorKid() {
        var scn = OpponentPlays("kid");
        scn.DSPlayCard(scn.GetDSCard("ommni"), "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("kid"));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("ommni"));
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("vader"), scn.GetLSCard("luke")));
    }

    @Test
    public void OmmniBoxAndItsWorseCancelingIsImmuneToItsAHit() {
        var scn = OpponentPlays("kid");
        scn.DSPlayCard(scn.GetDSCard("ommni"), "Cancel");
        assertTrue(scn.LSDecisionAvailable("Playing"));
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("hit")));
    }

    private VirtualTableScenario PlayedAgainstItsAHit(String function) {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("ommni"));
        scn.MoveCardsToLSHand(scn.GetLSCard("hit"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("ommni"), function);
        if (scn.DSDecisionAvailable("Choose card pile")) scn.DSChooseCard(scn.GetTopOfDSReserveDeck());
        scn.LSExpectDecision("Playing");
        return scn;
    }

    @Test
    public void OmmniBoxAndItsWorseFunctionsBeforeTheImmunityAreImmuneToItsAHit() {
        //test1: the words before "Immune to It's A Hit!" are protected; test2: the function after them is not
        var scn = PlayedAgainstItsAHit("Prevent");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("hit"))); //test1
        scn = PlayedAgainstItsAHit("Shuffle");
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("hit"), "Cancel")); //test2
    }

    @Test
    public void OmmniBoxAndItsWorseShufflesAnyPlayersReserveDeckOrLostPile() {
        //test1: the four piles may be chosen; test2: the chosen Lost Pile keeps its cards
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("ommni"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("vader"), scn.GetDSCard("storm"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("luke"), scn.GetLSCard("trooper"));
        scn.DSPlayCard(scn.GetDSCard("ommni"), "Shuffle");
        assertEquals(4, scn.DSGetCardChoiceCount()); //test1
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetTopOfDSReserveDeck(), scn.GetTopOfLSReserveDeck(), scn.GetTopOfDSLostPile(), scn.GetTopOfLSLostPile()));
        scn.DSChooseCard(scn.GetTopOfLSLostPile());
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("luke"), scn.GetLSCard("trooper")); //test2
        assertInZone(Zone.USED_PILE, scn.GetDSCard("ommni"));
    }

    private VirtualTableScenario WonBattle(boolean darkWins) {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("ommni"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), darkWins ? scn.GetDSCard("vader") : scn.GetDSCard("storm"), darkWins ? scn.GetLSCard("trooper") : scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        for (int i = 0; i < 60 && scn.IsActiveBattle() && !Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("ommni"), "lose 2"); i++) Step(scn);
        return scn;
    }

    @Test
    public void OmmniBoxAndItsWorseCancelsItCouldBeWorse() {
        var scn = OpponentPlays("worse");
        scn.DSPlayCard(scn.GetDSCard("ommni"), "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("worse"));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("ommni"));
    }

    @Test
    public void OmmniBoxAndItsWorseMakesOpponentLoseTwoForceIfTheyJustLostBattle() {
        //test1: they lost; test2: they won
        var scn = WonBattle(true);
        scn.DSPlayCard(scn.GetDSCard("ommni"), "lose 2");
        int lost = 0;
        for (int i = 0; i < 20 && !scn.AwaitingDSBattlePhaseActions() && !scn.AwaitingLSBattlePhaseActions(); i++) {
            if (scn.AwaitingLSForceLossPayment() && !scn.LSDecisionAvailable("from battle")) lost++;
            Step(scn);
        }
        assertEquals(2, lost); //test1
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("ommni"));
        scn = WonBattle(false);
        assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("ommni"), "lose 2")); //test2
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (prompt.startsWith("Choose card to put on Lost Pile")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
