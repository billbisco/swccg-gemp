package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_209_015_Tests {
    private static final StartingSetup DS_START = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("bhbm", "9_151");
                put("throne", "9_147"); // Death Star II: Throne Room
                put("rebellion", "9_127"); // Insignificant Rebellion
                put("destiny", "9_134"); // Your Destiny
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("another", "209_15");
                    put("aggression", "200_35"); // Anger, Fear, Aggression
                    put("leia", "1_17");
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("bait", "5_128"); // We're The Bait
                    put("st1", "1_194");
                    put("battleground", "1_293");
                    put("emperor", "9_109");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, DS_START,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ThereIsAnotherStatsAreCorrect() {
        /**
         * Title: There Is Another
         * Side: Light
         * Type: Defensive Shield
         * Uniqueness: UNIQUE
         * Destiny: 0
         * Icons: Defensive Shield, Virtual Defensive Shield
         * Set: Virtual Set 9
         * Lore: Princess Leia Organa. Alderaanian senator. Targeted by Vader for capture and interrogation. The Dark Lord of the Sith wanted her alive.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("another").getBlueprint();

        assertEquals("There Is Another", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals("Princess Leia Organa. Alderaanian senator. Targeted by Vader for capture and interrogation. The Dark Lord of the Sith wanted her alive.", card.getLore());
        assertEquals(ExpansionSet.SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.VIRTUAL_DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario WithShieldUnderStartingEffect() {
        var scn = Start();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("aggression"));
        scn.StackCardsFaceDownOn(scn.GetLSCard("aggression"), scn.GetLSCard("another"));
        return scn;
    }

    private void DeployInLSTurn(VirtualTableScenario scn, String card) {
        scn.MoveCardsToLSHand(scn.GetLSCard(card));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard(card));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        scn.DSPass();
    }

    @Test
    public void ThereIsAnotherPlaysOnYourDestinyUnlessLeiaOrLukeHasBeenDeployed() {
        //test1: plays on Your Destiny, also after another character was deployed; test2: not after Leia or Luke was deployed
        var scn = WithShieldUnderStartingEffect();
        DeployInLSTurn(scn, "han");
        scn.LSUseCardAction(scn.GetLSCard("aggression"));
        scn.LSChooseCard(scn.GetLSCard("another"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("destiny"), scn.GetLSCard("another"))); //test1
        for (String card : new String[]{"leia", "luke"}) {
            scn = WithShieldUnderStartingEffect();
            DeployInLSTurn(scn, card);
            assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("aggression"))); //test2
        }
    }

    private VirtualTableScenario WithShield(boolean shield) {
        var scn = Start();
        if (shield) scn.AttachCardsTo(scn.GetDSCard("destiny"), scn.GetLSCard("another"));
        return scn;
    }

    @Test
    public void ThereIsAnotherMakesWereTheBaitLost() {
        for (boolean shield : new boolean[]{true, false}) {
            var scn = WithShield(shield);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"));
            scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetDSCard("bait"));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(shield, scn.GetDSCard("bait").getZone() == Zone.TOP_OF_LOST_PILE);
        }
    }

    @Test
    public void ThereIsAnotherMakesBringHimBeforeMeTargetLeiaInsteadOfLuke() {
        //test1: Leia is captured by Vader and the Objective flips; test2: Luke is not
        for (String hero : new String[]{"leia", "luke"}) {
            var scn = WithShield(true);
            var site = scn.GetLSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetLSCard(hero), scn.GetDSCard("vader"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(hero.equals("leia"), scn.GetLSCard(hero).isCaptive()); //test1 test2
            assertEquals(hero.equals("leia"), scn.GetDSCard("bhbm").isFlipped());
        }
    }

    private int ForceLostToYourDestiny(boolean shield, String hero) {
        var scn = WithShield(shield);
        scn.MoveLocationToTable(scn.GetDSCard("battleground"));
        scn.MoveLocationToTable(scn.GetLSStartingLocation());
        scn.MoveCardsToLocation(scn.GetDSCard("battleground"), scn.GetDSCard("vader"));
        if (hero != null) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard(hero));
        scn.SkipToLSTurn();
        int lost = scn.GetLSLostPileCount();
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        return scn.GetLSLostPileCount() - lost;
    }

    @Test
    public void ThereIsAnotherMakesYourDestinyLookForLeiaInsteadOfLuke() {
        //test1: without the shield Luke at a battleground site stops the loss, Leia does not
        //test2: with it Leia stops the loss, Luke does not
        assertEquals(0, ForceLostToYourDestiny(false, "luke")); //test1
        assertEquals(3, ForceLostToYourDestiny(false, "leia"));
        assertEquals(0, ForceLostToYourDestiny(true, "leia")); //test2
        assertEquals(3, ForceLostToYourDestiny(true, "luke"));
    }

    @Test
    public void ThereIsAnotherSubtractsTwoFromAttemptsToCrossLeiaOver() {
        for (boolean shield : new boolean[]{true, false}) {
            var scn = WithShield(shield);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"), scn.GetLSCard("luke"));
            var query = scn.game().getModifiersQuerying();
            assertEquals(shield ? 8 : 10, query.getCrossoverAttemptTotal(scn.gameState(), scn.GetLSCard("leia"), 10), scn.epsilon);
            assertEquals(10, query.getCrossoverAttemptTotal(scn.gameState(), scn.GetLSCard("luke"), 10), scn.epsilon);
        }
    }

    private int DarkForceLostAtEndOfTurn(boolean shield) {
        var scn = WithShield(shield);
        String hero = shield ? "leia" : "luke";
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard(hero), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.DRAW);
        assertTrue(scn.GetDSCard("bhbm").isFlipped());
        int lost = scn.GetDSLostPileCount();
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        return scn.GetDSLostPileCount() - lost;
    }

    @Test
    public void ThereIsAnotherOpponentLosesNoForceToTheirObjective() {
        assertEquals(1, DarkForceLostAtEndOfTurn(false));
        assertEquals(0, DarkForceLostAtEndOfTurn(true));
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
        else if (prompt.startsWith("Choose card to put on Lost Pile")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }
}
