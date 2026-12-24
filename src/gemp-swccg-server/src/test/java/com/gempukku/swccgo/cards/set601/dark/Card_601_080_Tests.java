package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_080_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "1_21"); // Obi-Wan Kenobi (ability 6)
                    put("quigon", "12_16"); // Master Qui-Gon (ability 7)
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("push", "601_80");
                    put("vader", "1_168"); // Darth Vader (Dark Jedi, ability 6)
                    put("tagge", "1_178");
                    put("st1", "1_194");
                    put("card1", "1_312");
                    put("card2", "1_317");
                    put("card3", "1_314");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ForcePushStatsAreCorrect() {
        /**
         * Title: Force Push
         * Side: Dark
         * Type: Interrupt
         * Subtype: LOST
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Interrupt, Reflections Iii, Episode I, Legacy Block 5
         * Set: Virtual Block 5
         * Lore: A fully-trained Sith warrior has more weapons at his disposal than just a lightsaber.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("push").getBlueprint();

        assertEquals("Force Push", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("A fully-trained Sith warrior has more weapons at his disposal than just a lightsaber.", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
            add(Icon.LEGACY_BLOCK_5);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Battle(String dark, String... light) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard(dark), scn.GetDSCard("st1"));
        for (String card : light) scn.MoveCardsToLocation(site, scn.GetLSCard(card));
        scn.MoveCardsToDSHand(scn.GetDSCard("push"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        for (int i = 0; i < 12 && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
        return scn;
    }

    @Test
    public void ForcePushExcludesDarkJediAndOpponentsCharacterFromBattle() {
        //test1: equal ability may be chosen, higher may not; test2: both are excluded; test3: uses 2 Force; test4: Lost Interrupt
        var scn = Battle("vader", "obiwan", "quigon", "luke");
        int before = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("push"), "Exclude characters");
        if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader"))) scn.DSChooseCard(scn.GetDSCard("vader"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("obiwan"), scn.GetLSCard("luke"))); //test1
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("quigon")));
        scn.DSChooseCard(scn.GetLSCard("obiwan"));
        scn.PassAllResponses();
        assertFalse(scn.IsParticipatingInBattle(scn.GetDSCard("vader"))); //test2
        assertFalse(scn.IsParticipatingInBattle(scn.GetLSCard("obiwan")));
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("luke")));
        assertEquals(before - 2, scn.GetDSForcePileCount()); //test3
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("push")); //test4
    }

    @Test
    public void ForcePushNeedsDarkJediAndTwoForce() {
        //test1: no Dark Jedi; test2: only an opponent's character of greater ability; test3: 1 Force
        assertFalse(MayExclude(Battle("tagge", "luke"))); //test1
        assertFalse(MayExclude(Battle("vader", "quigon"))); //test2
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("push"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DrainDSForcePileTo(2);
        scn.DSInitiateBattle(site);
        for (int i = 0; i < 12 && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
        assertEquals(1, scn.GetDSForcePileCount());
        assertFalse(MayExclude(scn)); //test3
    }

    private boolean MayExclude(VirtualTableScenario scn) {
        return scn.DSCardPlayAvailable(scn.GetDSCard("push"), "Exclude characters");
    }

    private VirtualTableScenario WithHand(int cards) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("push"), scn.GetDSCard("card1"));
        if (cards == 2) scn.MoveCardsToDSHand(scn.GetDSCard("card2"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSForcePile(scn.GetDSCard("card3"));
        return scn;
    }

    @Test
    public void ForcePushExchangesTwoCardsFromHandWithOneFromForcePile() {
        var scn = WithHand(2);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("push"), "Exchange");
        for (int i = 0; i < 16 && !scn.AwaitingLSControlPhaseActions(); i++) {
            if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("card1"))) scn.DSChooseCard(scn.GetDSCard("card1"));
            else if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("card2"))) scn.DSChooseCard(scn.GetDSCard("card2"));
            else if (mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("card3"))) scn.DSChooseCard(scn.GetDSCard("card3"));
            else Step(scn);
        }
        assertInHand(scn.GetDSCard("card3"));
        assertInZone(Zone.FORCE_PILE, scn.GetDSCard("card1"), scn.GetDSCard("card2"));
        assertEquals(force + 1, scn.GetDSForcePileCount());
    }

    @Test
    public void ForcePushNeedsTwoOtherCardsInHandToExchange() {
        var scn = WithHand(1);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("push"), "Exchange"));
    }

    @Test
    public void ForcePushMayBeUsedOncePerGameForEitherChoice() {
        var scn = WithHand(2);
        scn.DSPlayCard(scn.GetDSCard("push"), "Exchange");
        for (int i = 0; i < 16 && !scn.AwaitingLSControlPhaseActions(); i++) {
            if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("card1"))) scn.DSChooseCard(scn.GetDSCard("card1"));
            else if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("card2"))) scn.DSChooseCard(scn.GetDSCard("card2"));
            else if (mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("card3"))) scn.DSChooseCard(scn.GetDSCard("card3"));
            else Step(scn);
        }
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        scn.MoveCardsToDSHand(scn.GetDSCard("push"), scn.GetDSCard("card1"), scn.GetDSCard("card2"));
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("push")));
        StepTo(scn, VirtualTableScenario.DS, Phase.BATTLE);
        scn.DSInitiateBattle(site);
        for (int i = 0; i < 12 && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
        assertFalse(MayExclude(scn));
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
        if (prompt.contains("battle destiny?") || prompt.contains("still want to forfeit")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (MustChooseCard(scn, decider)) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionParameters().containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean MustChooseCard(VirtualTableScenario scn, String decider) {
        var parameters = scn.GetAwaitingDecision(decider).getDecisionParameters();
        return parameters.containsKey("cardId") && parameters.containsKey("min") && !parameters.get("min")[0].equals("0");
    }
}
