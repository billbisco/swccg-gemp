package com.gempukku.swccgo.cards.set205.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import java.util.function.BooleanSupplier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_205_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("obiwan", "1_21");
                    put("mace", "12_13"); // Mace Windu
                    put("chewie", "2_3");
                }},
                new HashMap<>() {{
                    put("dathcha", "205_11");
                    put("droid", "1_193"); // R4-M9
                    put("droid2", "1_186"); // LIN-V8M
                    put("ig88", "109_11"); // IG-88 With Riot Gun (droid with a permanent weapon)
                    put("st1", "1_194");
                    put("top1", "1_304");
                    put("top2", "1_308");
                    put("third", "1_249");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void DathchaStatsAreCorrect() {
        /**
         * Title: Dathcha
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Forfeit: 3
         * Icons: Alien, Warrior, Virtual Set 5
         * Keywords: Scavenger
         * Species: Jawa
         * Set: Virtual Set 5
         * Lore: Jawa adventurer and trader. Famous for taunting a krayt dragon and escaping to tell the tale. Wants to leave Tatooine to explore the galaxy.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("dathcha").getBlueprint();

        assertEquals("Dathcha", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Jawa adventurer and trader. Famous for taunting a krayt dragon and escaping to tell the tale. Wants to leave Tatooine to explore the galaxy.", card.getLore());
        assertEquals(Species.JAWA, card.getSpecies());
        assertEquals(ExpansionSet.SET_5, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_5);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCAVENGER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("dathcha"));
        return scn;
    }

    private void Deploy(VirtualTableScenario scn, String card, PhysicalCardImpl site) {
        scn.MoveCardsToDSHand(scn.GetDSCard(card));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard(card));
        scn.DSChooseCard(site);
    }

    private boolean PeekOffered(VirtualTableScenario scn) {
        return OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("dathcha"), "Peek", scn::AwaitingLSDeployPhaseActions);
    }

    @Test
    public void DathchaPeeksAtTopTwoCardsWhenYourDroidDeploysToSameSite() {
        //test1: two cards, one may be taken; test2: once per turn
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("droid2"));
        Deploy(scn, "droid", scn.GetDSStartingLocation());
        assertTrue(PeekOffered(scn));
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("third"));
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("top1"));
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("top2"));
        scn.DSUseCardAction(scn.GetDSCard("dathcha"), "Peek");
        scn.PassAllResponses();
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("top1")));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("third")));
        scn.DSChooseCard(scn.GetDSCard("top2"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("top2")); //test1
        assertEquals(scn.GetDSCard("top1"), scn.GetTopOfDSReserveDeck());
        scn.LSPass();
        scn.DSDeployCard(scn.GetDSCard("droid2"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        assertFalse(PeekOffered(scn)); //test2
    }

    @Test
    public void DathchaPeeksOnlyForYourDroidAtSameSite() {
        var scn = Start();
        Deploy(scn, "droid", scn.GetLSStartingLocation());
        assertFalse(PeekOffered(scn));
        scn = Start();
        Deploy(scn, "st1", scn.GetDSStartingLocation());
        assertFalse(PeekOffered(scn));
    }

    private VirtualTableScenario StartDamage(boolean dathchaInBattle) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        if (!dathchaInBattle) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("dathcha"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("droid"), scn.GetDSCard("ig88"), scn.GetDSCard("st1"), scn.GetLSCard("luke"), scn.GetLSCard("obiwan"), scn.GetLSCard("mace"), scn.GetLSCard("chewie"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        return scn;
    }

    private boolean ForfeitOffered(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && scn.IsActiveBattle(); i++) {
            if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("dathcha"), "Forfeit")) return true;
            if (scn.IsReachedDamageSegment() && scn.AwaitingDSBattleDamagePayment()) return false;
            Step(scn);
        }
        return false;
    }

    @Test
    public void DathchaMayForfeitHimselfOrDroidToUsedPileForThree() {
        //test1: himself or a droid without a permanent weapon; test2: to Used Pile; test3: for 3
        var scn = StartDamage(true);
        assertTrue(ForfeitOffered(scn));
        int damage = scn.GetUnpaidDSBattleDamage();
        scn.DSUseCardAction(scn.GetDSCard("dathcha"), "Forfeit");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("dathcha"), scn.GetDSCard("droid")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("ig88"))); //test1
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("st1")));
        scn.DSChooseCard(scn.GetDSCard("droid"));
        for (int i = 0; i < 12 && !scn.AwaitingDSBattleDamagePayment() && scn.IsActiveBattle(); i++) Step(scn);
        assertInZone(Zone.USED_PILE, scn.GetDSCard("droid")); //test2
        assertEquals(damage - 3, scn.GetUnpaidDSBattleDamage()); //test3
    }

    @Test
    public void DathchaDoesNotHelpInBattleElsewhere() {
        assertFalse(ForfeitOffered(StartDamage(false)));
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
