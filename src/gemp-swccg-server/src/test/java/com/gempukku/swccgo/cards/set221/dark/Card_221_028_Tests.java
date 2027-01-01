package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import java.util.function.BooleanSupplier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_028_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("clash", "5_38"); // Clash Of Sabers
                    put("luke", "1_19");
                    put("saber", "1_155");
                    put("cracken", "200_12"); // General Airen Cracken (scout)
                    put("bikeLS", "8_83");
                    put("alterLS", "1_71");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("escort", "221_28");
                    put("scout1", "8_92"); // Biker Scout Trooper
                    put("scout2", "8_92");
                    put("bike1", "8_169"); // Speeder Bike
                    put("pilot", "1_185"); // Lieutenant Tanbris
                    put("eisley", "1_295");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void RoyalEscortStatsAreCorrect() {
        /**
         * Title: Royal Escort
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, Death Star Ii, Virtual Set 21
         * Set: Virtual Set 21
         * Lore: When away from the Imperial Palace on Coruscant, the Emperor is protected by legions of troops. Typically this force includes soldiers trained to fight in the local environment.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("escort").getBlueprint();

        assertEquals("Royal Escort", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("When away from the Imperial Palace on Coruscant, the Emperor is protected by legions of troops. Typically this force includes soldiers trained to fight in the local environment.", card.getLore());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DEATH_STAR_II);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("escort"));
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        return scn;
    }

    @Test
    public void RoyalEscortGivesYourScoutPilotingSpeederBikeDefenseValueFive() {
        //test1: piloting; test2: as passenger; test3: on foot; test4: opponent's scout
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("bike1"), scn.GetDSCard("scout2"));
        int onFoot = scn.GetDefense(scn.GetDSCard("scout2"));
        scn.BoardAsPilot(scn.GetDSCard("bike1"), scn.GetDSCard("scout1"));
        assertEquals(5, scn.GetDefense(scn.GetDSCard("scout1"))); //test1
        assertEquals(1, scn.GetDefense(scn.GetDSCard("scout2"))); //test3
        scn.BoardAsPassenger(scn.GetDSCard("bike1"), scn.GetDSCard("scout2"));
        assertEquals(onFoot, scn.GetDefense(scn.GetDSCard("scout2"))); //test2
        scn.MoveCardsToLocation(site, scn.GetLSCard("bikeLS"));
        scn.BoardAsPilot(scn.GetLSCard("bikeLS"), scn.GetLSCard("cracken"));
        assertEquals(2, scn.GetDefense(scn.GetLSCard("cracken"))); //test4
    }

    @Test
    public void RoyalEscortMakesScoutPilotingSpeederBikeImmuneToClashOfSabers() {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("bike1"), scn.GetDSCard("scout2"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        scn.BoardAsPilot(scn.GetDSCard("bike1"), scn.GetDSCard("scout1"));
        scn.MoveCardsToLSHand(scn.GetLSCard("clash"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("clash"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("scout2")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("scout1")));
    }

    private boolean FollowOffered(VirtualTableScenario scn, PhysicalCardImpl to) {
        scn.LSMoveCard(scn.GetLSCard("luke"), to);
        return OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("escort"), "follow", () -> scn.AwaitingDSMovePhaseActions() || scn.AwaitingLSMovePhaseActions());
    }

    private VirtualTableScenario StartMove(String pilot, boolean bikeWithLuke) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(bikeWithLuke ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("bike1"));
        if (pilot != null) scn.BoardAsPilot(scn.GetDSCard("bike1"), scn.GetDSCard(pilot));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.MOVE);
        return scn;
    }

    @Test
    public void RoyalEscortSpeederBikeMayFollowOpponentsCharacterOncePerGame() {
        var scn = StartMove("scout1", true);
        assertTrue(FollowOffered(scn, scn.GetDSCard("eisley")));
        scn.DSUseCardAction(scn.GetDSCard("escort"), "follow");
        for (int i = 0; i < 6 && !scn.CardsAtLocation(scn.GetDSCard("eisley"), scn.GetDSCard("bike1")); i++) {
            if (mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("bike1"))) scn.DSChooseCard(scn.GetDSCard("bike1"));
            else Step(scn);
        }
        assertAtLocation(scn.GetDSCard("eisley"), scn.GetDSCard("bike1"));
        scn.PassAllResponses();
        scn.SkipToLSTurn(Phase.MOVE);
        assertFalse(FollowOffered(scn, scn.GetDSStartingLocation()));
    }

    @Test
    public void RoyalEscortFollowNeedsScoutPilotAtSameSite() {
        //test1: unpiloted; test2: piloted by another character; test3: at another site
        var scn = StartMove(null, true);
        assertFalse(FollowOffered(scn, scn.GetDSCard("eisley"))); //test1
        scn = StartMove("pilot", true);
        assertFalse(FollowOffered(scn, scn.GetDSCard("eisley"))); //test2
        scn = StartMove("scout1", false);
        assertFalse(FollowOffered(scn, scn.GetDSCard("eisley"))); //test3
    }

    @Test
    public void RoyalEscortIsImmuneToAlter() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alterLS"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("alterLS")));
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 40 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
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
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.MULTIPLE_CHOICE) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
