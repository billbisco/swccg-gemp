package com.gempukku.swccgo.cards.set203.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_203_023_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tibrin", "6_87"); // Tibrin
                    put("ben", "15_9"); // Old Ben Kenobi
                }},
                new HashMap<>() {{
                    put("keeg", "203_23");
                    put("scout", "1_305"); // TIE Scout (hyperspeed 5)
                    put("tatooine", "1_289"); // Tatooine
                    put("vigo", "10_53"); // Vigo (Black Sun agent)
                    put("vigo2", "10_53"); // Vigo
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("baba", "1_190"); // Ponda Baba (no Black Sun agent)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void BanissKeegPilotInstructorStatsAreCorrect() {
        /**
         * Title: Baniss Keeg, Pilot Instructor
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 3
         * Power: 2
         * Ability: 3
         * Forfeit: 5
         * Icons: Alien, Pilot, Virtual Set 3
         * Keywords: Information Broker, Scout, Smuggler, Female
         * Species: Duros
         * Set: Virtual Set 3
         * Lore: Female Duros information broker, scout, and smuggler.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("keeg").getBlueprint();

        assertEquals("Baniss Keeg, Pilot Instructor", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Female Duros information broker, scout, and smuggler.", card.getLore());
        assertEquals(Species.DUROS, card.getSpecies());
        assertEquals(ExpansionSet.SET_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.VIRTUAL_SET_3);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.INFORMATION_BROKER);
            add(Keyword.SCOUT);
            add(Keyword.SMUGGLER);
            add(Keyword.FEMALE);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void BanissKeegPilotInstructorAddsThreeToPowerAndOneToHyperspeedOfAnythingShePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetDSCard("scout"), scn.GetDSCard("destroyer"));
        int power = scn.GetPower(scn.GetDSCard("scout")), speed = scn.GetHyperspeed(scn.GetDSCard("scout")), other = scn.GetHyperspeed(scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetDSCard("scout"), scn.GetDSCard("keeg"));
        assertEquals(power + 3, scn.GetPower(scn.GetDSCard("scout")));
        assertEquals(speed + 1, scn.GetHyperspeed(scn.GetDSCard("scout")));
        assertEquals(other, scn.GetHyperspeed(scn.GetDSCard("destroyer")));
    }

    /** She pilots a starship at the first system; the character deploys aboard a Star Destroyer at the second. */
    private VirtualTableScenario DeployAboard(String character, boolean sameSystem) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetDSCard("scout"));
        scn.BoardAsPilot(scn.GetDSCard("scout"), scn.GetDSCard("keeg"));
        scn.MoveCardsToLocation(sameSystem ? scn.GetLSCard("tibrin") : scn.GetDSCard("tatooine"), scn.GetDSCard("destroyer"));
        scn.MoveCardsToDSHand(scn.GetDSCard(character), scn.GetDSCard("vigo2"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard(character));
        scn.DSChooseCard(scn.GetDSCard("destroyer"));
        for (int i = 0; i < 8 && !scn.DSDecisionAvailable("capacity"); i++) Step(scn);
        scn.DSChoose("Pilot");
        for (int i = 0; i < 12 && !scn.AwaitingLSDeployPhaseActions() && !Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("keeg"), "Draw top card"); i++) {
            Step(scn);
        }
        assertTrue(scn.IsAboard(scn.GetDSCard("destroyer"), scn.GetDSCard(character)));
        return scn;
    }

    @Test
    public void BanissKeegPilotInstructorMayDrawCardWhenBlackSunAgentDeploysToSameSystemOncePerTurn() {
        var scn = DeployAboard("vigo", true);
        int hand = scn.GetDSHandCount();
        scn.DSUseCardAction(scn.GetDSCard("keeg"), "Draw top card");
        scn.PassAllResponses();
        assertEquals(hand + 1, scn.GetDSHandCount());
        scn.LSPass();
        scn.DSDeployCard(scn.GetDSCard("vigo2"));
        scn.DSChooseCard(scn.GetDSCard("destroyer"));
        for (int i = 0; i < 8 && !scn.DSDecisionAvailable("capacity"); i++) Step(scn);
        scn.DSChoose("Pilot");
        for (int i = 0; i < 12 && !scn.AwaitingLSDeployPhaseActions(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("keeg"), "Draw top card"));
            Step(scn);
        }
        assertTrue(scn.IsAboard(scn.GetDSCard("destroyer"), scn.GetDSCard("vigo2")));
    }

    @Test
    public void BanissKeegPilotInstructorDrawsNothingForOtherSystemOrCharacter() {
        assertTrue(DeployAboard("vigo", false).AwaitingLSDeployPhaseActions());
        assertTrue(DeployAboard("baba", true).AwaitingLSDeployPhaseActions());
    }

    @Test
    public void BanissKeegPilotInstructorMakesYourCharactersHereImmuneToCantinaBrawlAndFallenPortal() {
        //test1: she and your others here; test2: not elsewhere, not opponent's
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("keeg"), scn.GetDSCard("vigo"), scn.GetLSCard("ben"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vigo2"));
        for (String title : List.of("Cantina Brawl", "Fallen Portal")) {
            assertTrue(ImmuneTo(scn, scn.GetDSCard("keeg"), title)); //test1
            assertTrue(ImmuneTo(scn, scn.GetDSCard("vigo"), title));
            assertFalse(ImmuneTo(scn, scn.GetDSCard("vigo2"), title)); //test2
            assertFalse(ImmuneTo(scn, scn.GetLSCard("ben"), title));
        }
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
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

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
