package com.gempukku.swccgo.cards.set215.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_215_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("larma", "215_15");
                    put("finn", "204_6");
                    put("poe", "204_8");
                    put("rey", "204_9");
                    put("leia", "1_17");
                    put("spyLS", "1_20"); // Momaw Nadon (a spy)
                    put("dunes", "1_130");
                }},
                new HashMap<>() {{
                    put("spy", "1_163"); // 5D6-RA-7 (a spy)
                    put("st1", "1_194");
                    put("huntDown", "7_297"); // Hunt Down And Destroy The Jedi / Their Fire Has Gone Out Of The Universe
                    put("vader", "1_168");
                    put("core", "1_283"); // Death Star: Central Core
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void LarmaDAcyStatsAreCorrect() {
        /**
         * Title: Larma D'Acy
         * Side: Light
         * Type: Resistance
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 3
         * Power: 3
         * Ability: 3
         * Forfeit: 5
         * Icons: Resistance, Pilot, Episode Vii, Virtual Set 15
         * Keywords: Female, Commander, Leader
         * Set: Virtual Set 15
         * Lore: Female commander. Leader.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("larma").getBlueprint();

        assertEquals("Larma D'Acy", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Female commander. Leader.", card.getLore());
        assertEquals(ExpansionSet.SET_15, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.RESISTANCE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.RESISTANCE);
            add(Icon.PILOT);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_15);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.COMMANDER);
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.MoveOutOfPlay(scn.GetDSCard("huntDown"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        return scn;
    }

    @Test
    public void LarmaDAcyAddsOneToPowerOfFinnAndPoeHere() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("larma"), scn.GetLSCard("finn"), scn.GetLSCard("poe"), scn.GetLSCard("rey"));
        assertEquals(5, scn.GetPower(scn.GetLSCard("finn")));
        assertEquals(4, scn.GetPower(scn.GetLSCard("poe")));
        assertEquals(4, scn.GetPower(scn.GetLSCard("rey")));
        assertEquals(3, scn.GetPower(scn.GetLSCard("larma")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("finn"));
        assertEquals(4, scn.GetPower(scn.GetLSCard("finn")));
    }

    private int LossWithOpponentsSpy(boolean undercover) {
        var scn = Start();
        var larma = scn.GetLSCard("larma");
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), larma, scn.GetDSCard("spy"));
        if (undercover) scn.MakeCardGoUndercover(scn.GetDSCard("spy"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.LSUseCardAction(larma, "Make opponent lose");
        scn.PassAllResponses();
        while (scn.AwaitingDSForceLossPayment()) {
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(larma, "Make opponent lose"));
        scn.SkipToPhase(Phase.DEPLOY);
        return scn.GetDSLostPileCount() - lost;
    }

    @Test
    public void LarmaDAcyWithOpponentsSpyMakesOpponentLoseForceOncePerControlPhase() {
        assertEquals(1, LossWithOpponentsSpy(false));
        assertEquals(2, LossWithOpponentsSpy(true));
    }

    @Test
    public void LarmaDAcyMakesOpponentLoseForceAtEndOfControlPhaseIfNotUsed() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("larma"), scn.GetDSCard("spy"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        for (int i = 0; i < 12 && !scn.AwaitingLSDeployPhaseActions(); i++) Step(scn);
        assertEquals(lost + 1, scn.GetDSLostPileCount());
    }

    @Test
    public void LarmaDAcyNeedsOpponentsSpyWithHerDuringYourControlPhase() {
        //test1: your own spy and opponent's non-spy with her; test2: opponent's spy elsewhere; test3: opponent's control phase
        var scn = Start();
        var larma = scn.GetLSCard("larma");
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), larma, scn.GetLSCard("spyLS"), scn.GetDSCard("st1"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("spy"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(larma, "Make opponent lose")); //test1 test2
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetDSCard("spy"));
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(larma, "Make opponent lose")); //test3
    }

    private VirtualTableScenario WithTheirFireHasGoneOut(PhysicalCardImpl leiaAt, VirtualTableScenario scn) {
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("huntDown"));
        scn.GetDSCard("huntDown").setObjectiveDeploymentComplete(true);
        scn.gameState().flipCard(scn.game(), scn.GetDSCard("huntDown"), true);
        assertTrue(scn.GetDSCard("huntDown").isFlipped());
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("larma"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(leiaAt, scn.GetLSCard("leia"));
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        return scn;
    }

    @Test
    public void LarmaDAcyFlipsTheirFireHasGoneOutWhileLeiaIsAtBattlegroundSite() {
        //test1: flips and may not flip back; test2: not with Leia at a non-battleground site
        var scn = Start();
        WithTheirFireHasGoneOut(scn.GetLSCard("dunes"), scn);
        assertFalse(scn.GetDSCard("huntDown").isFlipped()); //test1
        assertTrue(scn.game().getModifiersQuerying().cannotBeFlipped(scn.gameState(), scn.GetDSCard("huntDown")));
        scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("core"));
        WithTheirFireHasGoneOut(scn.GetDSCard("core"), scn);
        assertTrue(scn.GetDSCard("huntDown").isFlipped()); //test2
        assertFalse(scn.game().getModifiersQuerying().cannotBeFlipped(scn.gameState(), scn.GetDSCard("huntDown")));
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
}
