package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_170_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jsf", "601_170");
                    put("kenobi", "209_6"); // General Kenobi (pilot, Jedi)
                    put("plo", "210_23");
                    put("kit", "210_19"); // Kit Fisto (pilot, Jedi)
                    put("ric", "14_29"); // Ric Olie, Bravo Leader
                    put("tibrin", "6_87");
                }},
                new HashMap<>() {{
                    put("lateral", "1_222");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void JediStarfighterStatsAreCorrect() {
        /**
         * Title: Jedi Starfighter
         * Side: Light
         * Type: Starship
         * Subtype: STARFIGHTER
         * Uniqueness: RESTRICTED_2
         * Destiny: 2
         * Deploy: 3
         * Power: 2
         * Hyperspeed: 6
         * Forfeit: 5
         * Icons: Starship, Episode I, Republic, Nav Computer, Scomp Link, Death Star Ii, Legacy Block 5
         * Set: Legacy
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("jsf").getBlueprint();

        assertEquals("Jedi Starfighter", card.getTitle());
        assertEquals(Uniqueness.RESTRICTED_2, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(6, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.EPISODE_I);
            add(Icon.REPUBLIC);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.DEATH_STAR_II);
            add(Icon.LEGACY_BLOCK_5);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("jsf"));
        return scn;
    }

    @Test
    public void JediStarfighterManeuverIsPilotsAbility() {
        var scn = Start();
        var ship = scn.GetLSCard("jsf");
        assertEquals(0, scn.GetManeuver(ship));
        scn.BoardAsPilot(ship, scn.GetLSCard("ric"));
        assertEquals(3, scn.GetManeuver(ship));
        scn = Start();
        scn.BoardAsPilot(scn.GetLSCard("jsf"), scn.GetLSCard("plo"));
        assertEquals(7, scn.GetManeuver(scn.GetLSCard("jsf")));
    }

    @Test
    public void JediStarfighterHoldsOnePilotAndOneAstromech() {
        var bp = GetScenario().GetLSCard("jsf").getBlueprint();
        assertEquals(1, bp.getPilotCapacity());
        assertEquals(0, bp.getPassengerCapacity());
        assertEquals(1, bp.getAstromechCapacity());
    }

    @Test
    public void JediStarfighterMatchesObiWanAndPlo() {
        var scn = Start();
        var ship = scn.GetLSCard("jsf");
        assertTrue(scn.IsMatchingPilot(ship, scn.GetLSCard("kenobi")));
        assertTrue(scn.IsMatchingPilot(ship, scn.GetLSCard("plo")));
        assertFalse(scn.IsMatchingPilot(ship, scn.GetLSCard("kit")));
    }

    private int CostToDeployAboard(String pilot) {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard(pilot));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
        int pile = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(pilot));
        scn.LSChooseCard(scn.GetLSCard("jsf"));
        for (int i = 0; i < 6 && scn.GetLSCard(pilot).getZone() == Zone.HAND || scn.LSChoiceAvailable("Pilot"); i++) {
            if (scn.LSChoiceAvailable("Pilot")) scn.LSChoose("Pilot");
            else Step(scn);
        }
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(scn.GetLSCard("jsf"), scn.GetLSCard(pilot)));
        return pile - scn.GetLSForcePileCount();
    }

    @Test
    public void JediStarfighterObiWanAndPloDeployForTwoLessAboard() {
        assertEquals(4, CostToDeployAboard("kenobi"));
        assertEquals(3, CostToDeployAboard("plo"));
        assertEquals(3, CostToDeployAboard("ric"));
    }

    @Test
    public void JediStarfighterDeploysSimultaneouslyWithObiWanForTwoLess() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLSHand(scn.GetLSCard("jsf"), scn.GetLSCard("kenobi"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
        int pile = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("jsf"));
        for (int i = 0; i < 8 && !scn.IsAboardAsPilot(scn.GetLSCard("jsf"), scn.GetLSCard("kenobi")); i++) {
            if (scn.LSChoiceAvailable("Pilot")) scn.LSChoose("Pilot");
            else if (mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("kenobi"))) scn.LSChooseCard(scn.GetLSCard("kenobi"));
            else if (mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("tibrin"))) scn.LSChooseCard(scn.GetLSCard("tibrin"));
            else Step(scn);
        }
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("jsf"));
        assertEquals(pile - 7, scn.GetLSForcePileCount());
    }

    @Test
    public void JediStarfighterWithJediAboardIsStrongerAndImmune() {
        //test1: a Jedi aboard; test2: a non-Jedi aboard
        var scn = Start();
        var ship = scn.GetLSCard("jsf");
        scn.BoardAsPilot(ship, scn.GetLSCard("plo"));
        assertEquals(6, scn.GetPower(ship)); //test1
        assertEquals(5, ImmunityOf(scn, ship), scn.epsilon);
        scn = Start();
        ship = scn.GetLSCard("jsf");
        scn.BoardAsPilot(ship, scn.GetLSCard("ric"));
        assertEquals(5, scn.GetPower(ship)); //test2
        assertEquals(0, ImmunityOf(scn, ship), scn.epsilon);
    }

    private boolean LateralDamageMayTarget(String pilot) {
        var scn = Start();
        scn.BoardAsPilot(scn.GetLSCard("jsf"), scn.GetLSCard(pilot));
        scn.MoveCardsToDSHand(scn.GetDSCard("lateral"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        return scn.DSCardPlayAvailable(scn.GetDSCard("lateral"));
    }

    @Test
    public void JediStarfighterWithJediAboardIsImmuneToLateralDamage() {
        assertFalse(LateralDamageMayTarget("plo"));
        assertTrue(LateralDamageMayTarget("ric"));
    }

    private float ImmunityOf(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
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
}
