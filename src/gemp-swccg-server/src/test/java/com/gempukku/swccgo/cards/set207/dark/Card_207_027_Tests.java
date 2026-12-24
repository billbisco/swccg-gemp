package com.gempukku.swccgo.cards.set207.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_207_027_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("obiwan", "1_21");
                    put("han", "1_11");
                    put("chewie", "2_3");
                    put("alter", "1_71");
                }},
                new HashMap<>() {{
                    put("specter", "207_27");
                    put("menace", "12_139"); // The Phantom Menace
                    put("kylo", "204_43"); // Kylo Ren
                    put("saber", "204_58"); // Kylo Ren's Lightsaber
                    put("vader", "1_168");
                    put("vaderSaber", "1_324"); // Vader's Lightsaber
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void SpecterOfTheSupremeLeaderStatsAreCorrect() {
        /**
         * Title: Specter Of The Supreme Leader
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 7
         * Icons: Effect, Episode Vii, Virtual Set 7
         * Keywords: Hologram
         * Set: Virtual Set 7
         * Lore: Hologram.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("specter").getBlueprint();

        assertEquals("Specter Of The Supreme Leader", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(7, card.getDestiny(), scn.epsilon);
        assertEquals("Hologram.", card.getLore());
        assertEquals(ExpansionSet.SET_7, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_7);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.HOLOGRAM);
        }});
    }

    private VirtualTableScenario Start(boolean withEffect) {
        var scn = GetScenario();
        scn.StartGame();
        if (withEffect) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("specter"));
        return scn;
    }

    @Test
    public void SpecterOfTheSupremeLeaderDeploysOnTable() {
        var scn = Start(false);
        scn.MoveCardsToDSHand(scn.GetDSCard("specter"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("specter"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("specter"));
    }

    @Test
    public void SpecterOfTheSupremeLeaderCancelsThePhantomMenace() {
        //test1: already on table; test2: as it is played
        var scn = Start(true);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("menace"));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("menace")); //test1
        scn = Start(true);
        scn.MoveCardsToDSHand(scn.GetDSCard("menace"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("menace"));
        for (int i = 0; i < 10 && !scn.AwaitingLSDeployPhaseActions(); i++) Step(scn);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("menace")); //test2
    }

    private int DarkForceLostToKylo(boolean withEffect) {
        var scn = Start(withEffect);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("kylo"), scn.GetLSCard("obiwan"), scn.GetLSCard("han"), scn.GetLSCard("chewie"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        int amount = 0;
        for (int i = 0; i < 60 && scn.IsActiveBattle(); i++) {
            amount += scn.DSDecisionAvailable("Choose Force to lose") && !scn.DSDecisionAvailable("battle") ? 1 : 0;
            Step(scn);
        }
        assertFalse(scn.IsActiveBattle());
        return amount;
    }

    @Test
    public void SpecterOfTheSupremeLeaderKeepsYouFromLosingForceToKylo() {
        assertEquals(2, DarkForceLostToKylo(false));
        assertEquals(0, DarkForceLostToKylo(true));
    }

    private VirtualTableScenario Lose(String character, String weapon, String lost) {
        var scn = Start(true);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(character));
        if (weapon != null) scn.AttachCardsTo(scn.GetDSCard(character), scn.GetDSCard(weapon));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSExecuteAdHocEffect(scn.GetLSCard("luke"), new LoseCardFromTableEffect(new TopLevelGameTextAction(scn.GetLSCard("luke"), 1), scn.GetDSCard(lost)));
        return scn;
    }

    private boolean TakeOffered(VirtualTableScenario scn) {
        for (int i = 0; i < 8 && !scn.AwaitingLSControlPhaseActions(); i++) {
            if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("specter"), "in hand")) return true;
            Step(scn);
        }
        return false;
    }

    @Test
    public void SpecterOfTheSupremeLeaderIsLostToTakeKyloOrHisLightsaberIntoHand() {
        for (String lost : List.of("kylo", "saber")) {
            var scn = Lose("kylo", "saber", lost);
            assertTrue(TakeOffered(scn));
            scn.DSUseCardAction(scn.GetDSCard("specter"), "in hand");
            scn.PassAllResponses();
            assertInHand(scn.GetDSCard(lost));
            assertInZone(Zone.LOST_PILE, scn.GetDSCard("specter"));
        }
    }

    @Test
    public void SpecterOfTheSupremeLeaderTakesForfeitedKyloIntoHand() {
        var scn = Start(true);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("kylo"), scn.GetLSCard("obiwan"), scn.GetLSCard("han"), scn.GetLSCard("chewie"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        ChooseWhenAsked(scn, VirtualTableScenario.DS, scn.GetDSCard("kylo"));
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("specter"), "in hand");
        scn.DSUseCardAction(scn.GetDSCard("specter"), "in hand");
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("kylo"));
    }

    @Test
    public void SpecterOfTheSupremeLeaderIsNotOfferedForOtherCards() {
        assertFalse(TakeOffered(Lose("vader", null, "vader")));
        assertFalse(TakeOffered(Lose("vader", "vaderSaber", "vaderSaber")));
    }

    @Test
    public void SpecterOfTheSupremeLeaderIsImmuneToAlter() {
        var scn = Start(true);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
    }

    private void ChooseWhenAsked(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && !scn.HasCardChoiceAvailable(player, card); i++) Step(scn);
        scn.ChooseCards(player, card);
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

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
