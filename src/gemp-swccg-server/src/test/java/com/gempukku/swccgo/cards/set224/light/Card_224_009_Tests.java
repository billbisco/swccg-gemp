package com.gempukku.swccgo.cards.set224.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_224_009_Tests {
    private static final StartingSetup LS_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("corvette", "1_140"); // Corellian Corvette
                put("tantive", "2_73"); // Tantive IV
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("spin", "224_9");
                    put("red1", "1_144"); // Red 1
                    put("xwing", "1_146"); // X-wing
                    put("goldLeader", "103_1"); // Gold Leader In Gold 1
                    put("speeder", "201_20"); // Dash In Rogue 12
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("dantooine", "1_282"); // Dantooine
                    put("kessel", "1_288"); // Kessel
                    put("coruscant", "7_275"); // Coruscant (no Light Side icons)
                    put("cantina", "1_290"); // Tatooine: Cantina
                    put("alderaan", "1_281"); // Alderaan
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("7_277"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                LS_OUTSIDE_DECK, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void BalancedAttackDarklighterSpinStatsAreCorrect() {
        /**
         * Title: Balanced Attack & Darklighter Spin
         * Side: Light
         * Type: Interrupt
         * Subtype: USED_OR_LOST
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Interrupt, Virtual Set 24
         * Set: Virtual Set 24
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("spin").getBlueprint();

        assertEquals("Balanced Attack & Darklighter Spin", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_24, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_24);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("spin"));
        return scn;
    }

    @Test
    public void BalancedAttackTakesUniqueUnpilotedStarfighterIntoHand() {
        var scn = Start();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("red1"), scn.GetLSCard("xwing"), scn.GetLSCard("goldLeader"), scn.GetLSCard("speeder"));
        scn.LSPlayCard(scn.GetLSCard("spin"), "Take card into hand");
        scn.PassAllResponses();
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("red1")));
        for (String other : new String[]{"xwing", "goldLeader", "speeder"})
            assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(other)));
        scn.LSChooseCard(scn.GetLSCard("red1"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("red1"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("spin"));
    }

    private VirtualTableScenario AtLSDeployPhaseAfterOpponentDeployed(String... cards) {
        var scn = Start();
        for (String card : cards) scn.MoveCardsToDSHand(scn.GetDSCard(card));
        scn.SkipToPhase(Phase.DEPLOY);
        for (String card : cards) {
            scn.DSDeployLocation(scn.GetDSCard(card));
            scn.PassAllResponses();
            scn.LSPass();
        }
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("spin"), "Deploy card from outside"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSActivateForceCheat(5);
        return scn;
    }

    private boolean MayDeployCorvetteAfter(String... cards) {
        var scn = AtLSDeployPhaseAfterOpponentDeployed(cards);
        return scn.LSCardPlayAvailable(scn.GetLSCard("spin"), "Deploy card from outside");
    }

    @Test
    public void BalancedAttackNeedsTwoBattlegroundSystemsAndNoBattlegroundSitesDeployedByOpponent() {
        //test1: two battleground systems; test2: one; test3: the second is no battleground; test4: a battleground site was deployed
        assertTrue(MayDeployCorvetteAfter("dantooine", "kessel")); //test1
        assertFalse(MayDeployCorvetteAfter("dantooine")); //test2
        assertFalse(MayDeployCorvetteAfter("dantooine", "coruscant")); //test3
        assertFalse(MayDeployCorvetteAfter("dantooine", "kessel", "cantina")); //test4
    }

    @Test
    public void BalancedAttackDeploysNonUniqueCorvetteFromOutsideYourDeck() {
        var scn = AtLSDeployPhaseAfterOpponentDeployed("dantooine", "kessel");
        scn.LSPlayCard(scn.GetLSCard("spin"), "Deploy card from outside");
        scn.PassAllResponses();
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("tantive")));
        scn.LSChooseCard(scn.GetLSCard("corvette"));
        scn.LSChooseCard(scn.GetDSCard("dantooine"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("dantooine"), scn.GetLSCard("corvette"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("spin"));
        scn.MoveCardsToLSHand(scn.GetLSCard("spin"));
        StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
        StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("spin"), "Deploy card from outside")); //once per game
    }

    @Test
    public void BalancedAttackDeploysCorvetteWhenAlderaanIsBlownAway() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("alderaan"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("spin"), "Deploy card from outside"));
        scn.game().getModifiersQuerying().blownAway(scn.GetDSCard("alderaan"));
        scn.GetDSCard("alderaan").setBlownAway(true);
        scn.LSPass();
        scn.DSPass();
        StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("spin"), "Deploy card from outside"));
    }

    @Test
    public void BalancedAttackSubstitutesAbilityOfHighestAbilityPilotForBattleDestiny() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetLSCard("red1"), scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetLSCard("red1"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(3);
        scn.PrepareLSDestiny(1);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("dantooine"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("spin"), "Substitute");
        scn.LSPlayCard(scn.GetLSCard("spin"), "Substitute");

        scn.LSChooseCard(scn.GetLSCard("red1"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        for (int i = 0; i < 60 && !scn.IsReachedDamageSegment(); i++) Step(scn);
        assertEquals(4, scn.GetLSTotalDestiny());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("spin"));
    }

    @Test
    public void BalancedAttackMayNotSubstituteAtASite() {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        for (int i = 0; i < 60 && !scn.IsReachedDamageSegment(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("spin"), "Substitute"));
            Step(scn);
        }
        assertTrue(scn.IsReachedDamageSegment());
    }

    private void StepTo(VirtualTableScenario scn, String player, Phase phase) {
        for (int i = 0; i < 300 && !(scn.GetCurrentPlayer().equals(player) && scn.GetCurrentPhase() == phase
                && player.equals(scn.GetDecidingPlayer()) && scn.DecisionAvailable(player, " action or Pass")); i++) Step(scn);
        assertEquals(player, scn.GetCurrentPlayer());
        assertEquals(phase, scn.GetCurrentPhase());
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
