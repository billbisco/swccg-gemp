package com.gempukku.swccgo.cards.set227.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_227_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hope", "227_4");
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("jediLuke", "4_1"); // Son Of Skywalker (deploy 5)
                    put("beru", "1_2");
                    put("owen", "1_22");
                    put("cliegg", "217_32");
                    put("owenBeru", "10_18");
                    put("bail", "204_2");
                    put("leiaBig", "5_7"); // Princess Leia (deploy 4)
                    put("han", "1_11");
                    put("trooper", "1_28");
                    put("alderaan", "1_121");
                }},
                new HashMap<>() {{
                    put("st1", "1_194");
                    put("st2", "1_194");
                    put("vader", "1_168");
                    put("destructive", "5_139"); // End This Destructive Conflict
                    put("tatooine", "1_289");
                }},
                30, 30, StartingSetup.LSStartingLocation("1_136"), StartingSetup.DSStartingLocation("3_144"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ANewHopeStatsAreCorrect() {
        /**
         * Title: A New Hope
         * Side: Light
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Interrupt, A New Hope, Virtual Set 27
         * Set: Virtual Set 27
         * Lore: The heroes of the Rebellion know that where there is life, there is hope.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("hope").getBlueprint();

        assertEquals("A New Hope", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("The heroes of the Rebellion know that where there is life, there is hope.", card.getLore());
        assertEquals(ExpansionSet.SET_27, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.A_NEW_HOPE);
            add(Icon.VIRTUAL_SET_27);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void ANewHopeNeedsAlderaanOrTatooineLocationToTakeCardIntoHand() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("hope"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("hope"), "Take"));
        scn.MoveLocationToTable(scn.GetLSCard("alderaan"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("hope"), "Take"));
    }

    @Test
    public void ANewHopeTakesLukeALarsLeiaOrBailWithPrintedDeployLessThanFourIntoHand() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLSHand(scn.GetLSCard("hope"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("hope"), "Take");
        scn.PassAllResponses();
        for (String card : new String[]{"luke", "leia", "beru", "owen", "cliegg", "owenBeru", "bail", "jediLuke", "leiaBig", "han"}) {
            float deploy = scn.GetLSCard(card).getBlueprint().getDeployCost();
            assertEquals(deploy < 4 && !card.equals("han"), LSMayChoose(scn, card));
        }
        scn.LSChooseCard(scn.GetLSCard("cliegg"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("cliegg"));
        assertEquals(Zone.TOP_OF_USED_PILE, scn.GetLSCard("hope").getZone());
    }

    private VirtualTableScenario Battle(String... lightCards) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        for (String card : lightCards) scn.MoveCardsToLocation(site, scn.GetLSCard(card));
        scn.MoveCardsToLocation(site, scn.GetDSCard("st1"));
        scn.MoveCardsToLSHand(scn.GetLSCard("hope"));
        return scn;
    }

    private int BattleDestinyDrawsAfterANewHope(String hero, int before) {
        var scn = Battle(hero);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertEquals(before, scn.GetLSBattleDestinyCount());
        scn.LSPlayCard(scn.GetLSCard("hope"), "Draw battle destiny");
        scn.PassAllResponses();
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void ANewHopeDrawsOneBattleDestinyIfLeiaAloneAndUnableToOtherwise() {
        assertEquals(1, BattleDestinyDrawsAfterANewHope("leia", 0));
    }

    @Test
    public void ANewHopeAddsNoBattleDestinyIfLukeAloneAndAbleToDrawOtherwise() {
        assertEquals(1, BattleDestinyDrawsAfterANewHope("luke", 1));
    }

    @Test
    public void ANewHopeMayNotDrawBattleDestinyIfNotAloneOrAnotherCharacter() {
        var scn = Battle("luke", "trooper");
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("hope"), "Prevent"));
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("hope"), "Draw battle destiny"));
        scn = Battle("han");
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("hope"), "Draw battle destiny"));
    }

    private boolean OpponentMayCancelBattleDestiny(boolean playHope) {
        var scn = Battle("luke", "han");
        scn.MoveCardsToDSHand(scn.GetDSCard("destructive"));
        scn.DSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.BATTLE);
        if (playHope) {
            scn.LSPlayCard(scn.GetLSCard("hope"), "Prevent");
            scn.PassAllResponses();
            scn.DSPass();
        }
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        for (int i = 0; i < 40 && scn.IsActiveBattle(); i++) {
            if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("destructive"), "Cancel")) return true;
            Step(scn);
        }
        assertFalse(scn.IsActiveBattle());
        return false;
    }

    @Test
    public void ANewHopeStopsOpponentFromCancelingBattleDestinyDraws() {
        assertTrue(OpponentMayCancelBattleDestiny(false));
        assertFalse(OpponentMayCancelBattleDestiny(true));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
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

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
