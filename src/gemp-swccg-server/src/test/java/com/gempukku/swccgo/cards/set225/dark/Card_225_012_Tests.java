package com.gempukku.swccgo.cards.set225.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class Card_225_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "1_21"); // (ability 6)
                    put("trooper", "1_28");
                    put("anakin", "200_2"); // Anakin Skywalker, Padawan Learner
                    put("yoda", "12_35"); // Yoda, Senior Council Member
                }},
                new HashMap<>() {{
                    put("baylan", "225_12");
                    put("lirin", "2_94"); // Lirin Car'n (mercenary)
                    put("saber", "1_314"); // Dark Jedi Lightsaber
                    put("storm", "1_194");
                    put("sidious", "14_78"); // Darth Sidious
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void BaylanSkollStatsAreCorrect() {
        /**
         * Title: Baylan Skoll
         * Side: Dark
         * Type: Sith
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 6
         * Power: 6
         * Ability: 6
         * Forfeit: 7
         * Icons: Sith, Warrior, Virtual Set 25
         * Keywords: Mercenary
         * Persona: Baylan
         * Set: Virtual Set 25
         * Lore: Mercenary.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("baylan").getBlueprint();

        assertEquals("Baylan Skoll", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals("Mercenary.", card.getLore());
        assertTrue(card.hasPersona(Persona.BAYLAN));
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.SITH);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SITH);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MERCENARY);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Searching() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("baylan"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(6);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("baylan"), "Reserve Deck"));
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("lirin"), scn.GetDSCard("saber"), scn.GetDSCard("storm"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(scn.GetDSCard("baylan"), "Reserve Deck");
        for (int i = 0; i < 10 && !DSMayChoose(scn, "lirin"); i++) Step(scn);
        return scn;
    }

    @Test
    public void BaylanSkollDeploysCardWithMercenaryInLoreFromReserveDeckOncePerGame() {
        //test1: a mercenary or a lightsaber; test2: anywhere; test3: once per game
        var scn = Searching();
        assertTrue(DSMayChoose(scn, "saber")); //test1
        assertTrue(DSOnlySees(scn, "storm"));
        scn.DSChooseCard(scn.GetDSCard("lirin"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSStartingLocation(), scn.GetLSStartingLocation())); //test2
        scn.DSChooseCard(scn.GetLSStartingLocation());
        Settle(scn);
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("lirin"));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("baylan"), "Reserve Deck")); //test3
    }

    @Test
    public void BaylanSkollDeploysLightsaberFromReserveDeckOnlyOnHimself() {
        var scn = Searching();
        scn.DSChooseCard(scn.GetDSCard("saber"));
        for (int i = 0; i < 10 && scn.GetDSCard("saber").getZone() != Zone.ATTACHED; i++) {
            assertTrue(!DSMayChoose(scn, "vader"));
            if (DSMayChoose(scn, "baylan")) scn.DSChooseCard(scn.GetDSCard("baylan"));
            else Step(scn);
        }
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("baylan"), scn.GetDSCard("saber")));
    }

    private int OpponentsBattleDestinies(String ally, boolean sidious, boolean baylanHere, String... opponents) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"));
        scn.MoveCardsToLocation(baylanHere ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("baylan"));
        if (baylanHere && ally == null) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("storm"));
        if (sidious) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("sidious"));
        for (String opponent : opponents) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(opponent));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(3);
        return BattleDestinyTotal(scn, VirtualTableScenario.LS);
    }

    @Test
    public void BaylanSkollInBattleAlonePreventsBattleDestinyOfSingleOpponentsCharacter() {
        //test1: one character; test2: two characters; test3: Anakin or Yoda
        assertEquals(0, OpponentsBattleDestinies(null, false, true, "obiwan")); //test1
        assertNotEquals(0, OpponentsBattleDestinies(null, false, true, "obiwan", "trooper")); //test2
        assertNotEquals(0, OpponentsBattleDestinies(null, false, true, "anakin")); //test3
        assertNotEquals(0, OpponentsBattleDestinies(null, false, true, "yoda"));
    }

    @Test
    public void BaylanSkollDoesNotPreventBattleDestinyWhenNotAloneOrNotInBattleOrWhileSidiousOnTable() {
        assertNotEquals(0, OpponentsBattleDestinies("storm", false, true, "obiwan"));
        assertNotEquals(0, OpponentsBattleDestinies("storm", false, false, "obiwan"));
        assertNotEquals(0, OpponentsBattleDestinies(null, true, true, "obiwan"));
    }

    @Test
    public void BaylanSkollImmuneToAttritionLessThanFive() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("baylan"));
        assertEquals(5, AttritionImmunity(scn, scn.GetDSCard("baylan")), scn.epsilon);
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private int BattleDestinyTotal(VirtualTableScenario scn, String player) {
        int best = 0;
        for (int i = 0; i < 60 && scn.IsActiveBattle() && !scn.IsReachedDamageSegment(); i++) {
            Step(scn);
            if (scn.IsActiveBattle()) best = Math.max(best, player.equals(VirtualTableScenario.LS) ? scn.GetLSTotalDestiny() : scn.GetDSTotalDestiny());
        }
        return best;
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
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("cardId") && scn.GetAwaitingDecisionParams(decider).containsKey("min")
                && !scn.GetADParam(decider, "min")[0].equals("0")) {
            var selectable = scn.GetAwaitingDecisionParams(decider).get("selectable");
            int first = selectable == null ? 0 : List.of(selectable).indexOf("true");
            scn.PlayerDecided(decider, scn.GetADParam(decider, "cardId")[first]);
        } else scn.PlayerPass(decider);
    }
}
