package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_190_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "1_21"); // Obi-Wan Kenobi (Jedi)
                    put("luke", "1_19"); // Luke Skywalker (immune to attrition < 3)
                    put("lukeSaber", "108_3"); // Luke With Lightsaber
                    put("han", "1_11");
                    put("trooper", "1_28");
                    put("alter", "1_71");
                }},
                new HashMap<>() {{
                    put("day", "601_190");
                    put("vader", "1_168"); // Darth Vader (immune to attrition < 5)
                    put("vaderSaber", "108_6"); // Darth Vader With Lightsaber
                    put("saber", "1_324"); // Vader's Lightsaber
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ADayLongRememberedStatsAreCorrect() {
        /**
         * Title: A Day Long Remembered
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 6
         * Icons: Effect, Special Edition, Legacy Block 4
         * Set: Virtual Block 4
         * Lore: 'It has seen the end of Kenobi and will soon see the end of the Rebellion.'
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("day").getBlueprint();

        assertEquals("A Day Long Remembered", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals("'It has seen the end of Kenobi and will soon see the end of the Rebellion.'", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
            add(Icon.LEGACY_BLOCK_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start(boolean withEffect) {
        var scn = GetScenario();
        scn.StartGame();
        if (withEffect) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("day"));
        return scn;
    }

    @Test
    public void ADayLongRememberedDeploysOnTable() {
        var scn = Start(false);
        scn.MoveCardsToDSHand(scn.GetDSCard("day"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("day"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("day"));
    }

    @Test
    public void ADayLongRememberedReducesAllImmunityToAttritionByThree() {
        for (boolean effect : new boolean[]{true, false}) {
            var scn = Start(effect);
            var site = scn.GetLSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
            var querying = scn.game().getModifiersQuerying();
            assertEquals(effect ? 2 : 5, querying.getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("vader")), scn.epsilon);
            assertEquals(effect ? 0 : 3, querying.getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("luke")), scn.epsilon);
        }
    }

    private boolean MayFire(boolean effect, boolean dark, boolean permanent) {
        var scn = Start(effect);
        var site = scn.GetLSStartingLocation();
        var swinger = !dark ? scn.GetLSCard("lukeSaber") : permanent ? scn.GetDSCard("vaderSaber") : scn.GetDSCard("vader");
        scn.MoveCardsToLocation(site, swinger, dark ? scn.GetLSCard("han") : scn.GetDSCard("st1"));
        if (dark && !permanent) scn.AttachCardsTo(swinger, scn.GetDSCard("saber"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSActivateForceCheat(3);
        if (dark) scn.DSInitiateBattle(site);
        else {
            StepTo(scn, VirtualTableScenario.LS, Phase.BATTLE);
            scn.LSInitiateBattle(site);
        }
        String player = dark ? VirtualTableScenario.DS : VirtualTableScenario.LS;
        for (int i = 0; i < 30 && !(dark ? scn.AwaitingDSWeaponsSegmentActions() : scn.AwaitingLSWeaponsSegmentActions()); i++) Step(scn);
        return Offered(scn, player, dark && !permanent ? scn.GetDSCard("saber") : swinger, "Fire");
    }

    @Test
    public void ADayLongRememberedStopsYouFromFiringPermanentWeapons() {
        //test1: your permanent weapon; test2: not without this Effect; test3: your other weapons; test4: opponent's permanent weapon
        assertFalse(MayFire(true, true, true)); //test1
        assertTrue(MayFire(false, true, true)); //test2
        assertTrue(MayFire(true, true, false)); //test3
        assertTrue(MayFire(true, false, true)); //test4
    }

    private int LostWhen(String lost) {
        var scn = Start(true);
        var card = lost.equals("st1") ? scn.GetDSCard(lost) : scn.GetLSCard(lost);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), card);
        scn.SkipToPhase(Phase.CONTROL);
        int before = scn.GetLSLifeForceRemaining();
        scn.DSExecuteAdHocEffect(scn.GetDSCard("vader"), new LoseCardFromTableEffect(new TopLevelGameTextAction(scn.GetDSCard("vader"), 1), card));
        for (int i = 0; i < 10 && !scn.AwaitingLSControlPhaseActions(); i++) Step(scn);
        assertInZone(Zone.LOST_PILE, card);
        return before - scn.GetLSLifeForceRemaining();
    }

    @Test
    public void ADayLongRememberedMakesOpponentLoseForceWhenTheirJediIsLost() {
        assertEquals(1, LostWhen("obiwan"));
        assertEquals(0, LostWhen("han"));
    }

    private int LostAfterBattle(boolean darkWins) {
        var scn = Start(true);
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, darkWins ? scn.GetDSCard("vader") : scn.GetDSCard("st1"), darkWins ? scn.GetLSCard("trooper") : scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        int amount = 0;
        for (int i = 0; i < 60 && scn.IsActiveBattle(); i++) {
            amount += scn.LSDecisionAvailable("Choose Force to lose") && !scn.LSDecisionAvailable("battle") ? 1 : 0;
            Step(scn);
        }
        assertFalse(scn.IsActiveBattle());
        return amount;
    }

    @Test
    public void ADayLongRememberedMakesOpponentLoseForceWhenTheyLoseBattle() {
        assertEquals(1, LostAfterBattle(true));
        assertEquals(0, LostAfterBattle(false));
    }

    @Test
    public void ADayLongRememberedCostsOneForceOrGoesToUsedPileInYourDrawPhase() {
        //test1: both choices, once; test2: the Force loss; test3: the Used Pile
        for (boolean loseForce : new boolean[]{true, false}) {
            var scn = Start(true);
            var day = scn.GetDSCard("day");
            scn.SkipToPhase(Phase.DRAW);
            assertTrue(scn.DSCardActionAvailable(day, "Lose 1 Force"));
            assertTrue(scn.DSCardActionAvailable(day, "Place in Used Pile"));
            int before = scn.GetDSLifeForceRemaining();
            scn.DSUseCardAction(day, loseForce ? "Lose 1 Force" : "Place in Used Pile");
            for (int i = 0; i < 10 && !scn.AwaitingLSDrawPhaseActions(); i++) Step(scn);
            if (loseForce) {
                assertEquals(before - 1, scn.GetDSLifeForceRemaining()); //test2
                assertInZone(Zone.SIDE_OF_TABLE, day);
                scn.LSPass();
                assertFalse(scn.DSCardActionAvailable(day)); //test1
                StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
                assertEquals(before - 1, scn.GetDSLifeForceRemaining());
            } else assertInZone(Zone.USED_PILE, day); //test3
        }
    }

    @Test
    public void ADayLongRememberedMustBePaidForAtEndOfYourDrawPhase() {
        var scn = Start(true);
        var day = scn.GetDSCard("day");
        scn.SkipToPhase(Phase.DRAW);
        for (int i = 0; i < 6 && !scn.DSDecisionAvailable("Choose effect"); i++) Step(scn);
        int before = scn.GetDSLifeForceRemaining();
        scn.DSChoose("Used Pile");
        scn.PassAllResponses();
        assertEquals(before + 1, scn.GetDSLifeForceRemaining());
        assertFalse(scn.GetDSCard("day").getZone().isInPlay());
    }

    @Test
    public void ADayLongRememberedIsImmuneToAlter() {
        var scn = Start(true);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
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

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
