package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_077_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jedi", "13_33"); // Obi-Wan Kenobi, Jedi Knight
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("power", "601_77");
                    put("emperor", "9_109"); // Emperor Palpatine
                    put("vader", "1_168");
                    put("sim", "9_120"); // Sim Aloo (an Imperial Council member)
                    put("janus", "9_110"); // Janus Greejatus (an Imperial Council member)
                    put("trooper", "1_194");
                    put("platform", "9_147"); // Death Star II: Throne Room
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void EmperorsPowerStatsAreCorrect() {
        /**
         * Title: Emperor's Power
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Effect, Death Star Ii, Legacy Block 3
         * Keywords: Deploys On Characters
         * Set: Virtual Block 3
         * Lore: From his throne room aboard the second Death Star, Emperor Palpatine monitors activity throughout the galaxy.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("power").getBlueprint();

        assertEquals("Emperor's Power", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("From his throne room aboard the second Death Star, Emperor Palpatine monitors activity throughout the galaxy.", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DEATH_STAR_II);
            add(Icon.LEGACY_BLOCK_3);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Table(boolean effect, String... companions) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("emperor"));
        for (String card : companions) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(card));
        if (effect) scn.AttachCardsTo(scn.GetDSCard("emperor"), scn.GetDSCard("power"));
        return scn;
    }

    @Test
    public void EmperorsPowerDeploysOnEmperorOnly() {
        var scn = Table(false, "vader");
        scn.MoveCardsToDSHand(scn.GetDSCard("power"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("power"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("emperor")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("vader")));
        scn.DSChooseCard(scn.GetDSCard("emperor"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("emperor"), scn.GetDSCard("power")));
    }

    @Test
    public void EmperorsPowerMakesJediPowerMinusOneAndDeployPlusOne() {
        for (boolean effect : new boolean[]{true, false}) {
            var scn = Table(effect);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("jedi"), scn.GetLSCard("luke"));
            assertEquals(effect ? 5 : 6, scn.GetPower(scn.GetLSCard("jedi")));
            assertEquals(3, scn.GetPower(scn.GetLSCard("luke")));
            scn.MoveCardsToLSHand(scn.GetLSCard("jedi"), scn.GetLSCard("luke"));
            assertEquals(effect ? 8 : 7, scn.GetDeployCost(scn.GetLSCard("jedi")));
            assertEquals(3, scn.GetDeployCost(scn.GetLSCard("luke")));
        }
    }

    private int LossInControlPhase(String... companions) {
        var scn = Table(true, companions);
        scn.SkipToPhase(Phase.CONTROL);
        int life = scn.GetLSLifeForceRemaining();
        if (scn.DSCardActionAvailable(scn.GetDSCard("power"), "loses 1 Force")) {
            scn.DSUseCardAction(scn.GetDSCard("power"), "loses 1 Force");
            scn.PassAllResponses();
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
            scn.LSPass();
            assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("power"), "loses 1 Force"));
        }
        StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
        return life - scn.GetLSLifeForceRemaining();
    }

    @Test
    public void EmperorsPowerMakesOpponentLoseOneForceIfEmperorPresentWithVaderOrTwoCouncilMembers() {
        //test1: Vader; test2: two Imperial Council members; test3: one of them; test4: others
        assertEquals(1, LossInControlPhase("vader")); //test1
        assertEquals(1, LossInControlPhase("sim", "janus")); //test2
        assertEquals(0, LossInControlPhase("sim", "trooper")); //test3
        assertEquals(0, LossInControlPhase("trooper")); //test4
    }

    @Test
    public void EmperorsPowerCausesForceLossAtEndOfControlPhaseIfNotUsedBefore() {
        var scn = Table(true, "vader");
        scn.SkipToPhase(Phase.CONTROL);
        int life = scn.GetLSLifeForceRemaining();
        StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
        assertEquals(1, life - scn.GetLSLifeForceRemaining());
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
        else if (prompt.startsWith("Choose card to put on Lost Pile") || prompt.startsWith("Choose card to be lost")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }
}
