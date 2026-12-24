package com.gempukku.swccgo.cards.set202.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_202_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("barrier", "1_105"); // Rebel Barrier
                    put("trooper", "1_28");
                    put("lost", "1_146");
                }},
                new HashMap<>() {{
                    put("trophies", "202_12");
                    put("jabba", "6_109"); // Jabba The Hutt
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void JabbasTrophiesStatsAreCorrect() {
        /**
         * Title: Jabba's Trophies
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Effect, Virtual Set 2
         * Set: Virtual Set 2
         * Lore: Oola had to choose between giving in to Jabba's constant advances or resisting him and inciting his wrath.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("trophies").getBlueprint();

        assertEquals("Jabba's Trophies", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("Oola had to choose between giving in to Jabba's constant advances or resisting him and inciting his wrath.", card.getLore());
        assertEquals(ExpansionSet.SET_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_2);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side wins a battle where Jabba is; returns whether the top card of Light Side's Lost Pile is stacked on the trophies. */
    private boolean StacksAfterBattle(boolean jabbaBattles) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("trophies"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("trooper"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("lost"));
        if (jabbaBattles) scn.MoveCardsToLocation(site, scn.GetDSCard("jabba"));
        else {
            scn.MoveCardsToDSHand(scn.GetDSCard("jabba"));
            scn.MoveCardsToLSHand(scn.GetLSCard("barrier"));
            scn.LSActivateForceCheat(3);
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSActivateForceCheat(8);
            scn.SkipToPhase(Phase.DEPLOY);
            scn.DSDeployCard(scn.GetDSCard("jabba"));
            scn.DSChooseCard(site);
            PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("barrier"), "");
            scn.LSPlayCard(scn.GetLSCard("barrier"));
            scn.PassAllResponses();
        }
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        assertEquals(jabbaBattles, scn.IsParticipatingInBattle(scn.GetDSCard("jabba")));
        for (int i = 0; i < 80 && scn.IsActiveBattle(); i++) Step(scn);
        return !scn.GetStackedCards(scn.GetDSCard("trophies")).isEmpty();
    }

    @Test
    public void JabbasTrophiesNeedJabbaToWinTheBattleHimself() {
        assertTrue(StacksAfterBattle(true));
        assertFalse(StacksAfterBattle(false));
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
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.CARD_SELECTION && !scn.GetADParamAsList(decider, "min").getFirst().equals("0"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.ARBITRARY_CARDS && !scn.GetADParamAsList(decider, "min").getFirst().equals("0"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").get(scn.GetADParamAsList(decider, "selectable").indexOf("true")));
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
