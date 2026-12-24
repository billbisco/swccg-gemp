package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.common.*;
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

public class Card_219_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ben", "15_9"); // Old Ben Kenobi (Jedi)
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("elan", "219_4");
                    put("bay", "12_166"); // Coruscant: Docking Bay
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ElanSleazebagganoStatsAreCorrect() {
        /**
         * Title: Elan Sleazebaggano
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Deploy: 2
         * Power: 2
         * Ability: 1
         * Forfeit: 3
         * Icons: Alien, Episode I, Virtual Set 19
         * Keywords: Information Broker
         * Species: Balosar
         * Set: Virtual Set 19
         * Lore: Balosar information broker.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("elan").getBlueprint();

        assertEquals("Elan Sleazebaggano", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Balosar information broker.", card.getLore());
        assertEquals(Species.BALOSAR, card.getSpecies());
        assertEquals(ExpansionSet.SET_19, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_19);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.INFORMATION_BROKER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void ElanSleazebagganoIsPowerAndForfeitPlusTwoAtCoruscantLocation() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveCardsToLocation(scn.GetDSCard("bay"), scn.GetDSCard("elan"));
        assertEquals(4, scn.GetPower(scn.GetDSCard("elan")));
        assertEquals(5, scn.GetForfeit(scn.GetDSCard("elan")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("elan"));
        assertEquals(2, scn.GetPower(scn.GetDSCard("elan")));
        assertEquals(3, scn.GetForfeit(scn.GetDSCard("elan")));
    }

    /** Goes to the moment that the opponent has activated Force and is about to begin the control phase. */
    private VirtualTableScenario OpponentsControlPhaseBegins(String present, int force) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("elan"));
        if (present != null) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(present));
        scn.SkipToLSTurn();
        scn.LSActivateMaxForceAndPass();
        scn.DrainLSForcePileTo(force);
        for (int i = 0; i < 6 && !scn.LSDecisionAvailable("death sticks") && !scn.AwaitingLSControlPhaseActions(); i++) Step(scn);
        return scn;
    }

    @Test
    public void ElanSleazebagganoSellsDeathSticksAtBeginningOfOpponentsControlPhaseForOneForceUsed() {
        var scn = OpponentsControlPhaseBegins("trooper", 3);
        int force = scn.GetLSForcePileCount(), used = scn.GetLSUsedPileCount();
        scn.LSExpectDecision("death sticks");
        scn.LSChooseOption("Use 1 Force");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertEquals(used + 1, scn.GetLSUsedPileCount());
        assertEquals(0, scn.GetLSLostPileCount());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("elan"));
        assertTrue(scn.AwaitingLSControlPhaseActions());
    }

    @Test
    public void ElanSleazebagganoSellsDeathSticksForOneForceLostInstead() {
        var scn = OpponentsControlPhaseBegins("trooper", 3);
        scn.LSExpectDecision("death sticks");
        scn.LSChooseOption("Lose 1 Force");
        scn.PassAllResponses();
        while (scn.AwaitingLSForceLossPayment()) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        assertEquals(1, scn.GetLSLostPileCount());
    }

    @Test
    public void ElanSleazebagganoIsPlacedInUsedPileIfJediPresent() {
        var scn = OpponentsControlPhaseBegins("ben", 3);
        scn.LSExpectDecision("death sticks");
        scn.LSChooseOption("Use 1 Force");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("elan"));
    }

    @Test
    public void ElanSleazebagganoSellsNothingWithoutOpponentsCharacterPresent() {
        var scn = OpponentsControlPhaseBegins(null, 3);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertEquals(0, scn.GetLSLostPileCount());
    }

    @Test
    public void ElanSleazebagganoSellsNothingDuringYourOwnControlPhase() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("elan"), scn.GetLSCard("trooper"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("elan")));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSDecisionAvailable("death sticks"));
        assertEquals(0, scn.GetLSLostPileCount());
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
        else if (prompt.startsWith("Choose card to p")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }
}
