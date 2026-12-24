package com.gempukku.swccgo.cards.set221.dark;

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
import static org.junit.Assert.assertTrue;

public class Card_221_038_Tests {
    private static final StartingSetup DS_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("outside", "7_312"); // Dewback
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "1_21");
                    put("saber", "1_155"); // Jedi Lightsaber
                    put("luke", "1_19");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("td", "221_38");
                    put("dewback", "7_312"); // Dewback
                    put("skiff", "6_173"); // Skiff
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, DS_OUTSIDE_DECK, VirtualTableScenario.Open);
    }

    @Test
    public void TD4445StatsAreCorrect() {
        /**
         * Title: TD-4445
         * Side: Dark
         * Type: Imperial
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Armor: 4
         * Forfeit: 3
         * Icons: Imperial, Warrior, Virtual Set 21
         * Keywords: Sandtrooper
         * Set: Virtual Set 21
         * Lore: Sandtrooper.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("td").getBlueprint();

        assertEquals("TD-4445", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Sandtrooper.", card.getLore());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SANDTROOPER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void TD4445RevealsToDeploySimultaneouslyWithDewbackFromOutsideYourDeckOncePerGame() {
        //test1: only in your deploy phase; test2: both deploy, aboard; test3: once per game
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("td"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(6);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("td"), "Reveal")); //test1
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(scn.GetDSCard("td"), "Reveal");
        for (int i = 0; i < 20 && !scn.IsAboard(scn.GetDSCard("outside"), scn.GetDSCard("td")); i++) {
            if (DSMayChoose(scn, "outside")) scn.DSChooseCard(scn.GetDSCard("outside"));
            else if (mayChoose(scn, VirtualTableScenario.DS, scn.GetDSStartingLocation())) scn.DSChooseCard(scn.GetDSStartingLocation());
            else Step(scn);
        }
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("outside")); //test2
        assertTrue(scn.IsAboard(scn.GetDSCard("outside"), scn.GetDSCard("td")));
        Settle(scn);
        scn.MoveCardsToDSHand(scn.GetDSCard("td"));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("td"), "Reveal")); //test3
    }

    @Test
    public void TD4445DeploysForTwoLessAboardDewback() {
        for (String vehicle : List.of("dewback", "skiff")) {
            var scn = Start();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(vehicle));
            scn.MoveCardsToDSHand(scn.GetDSCard("td"));
            DSReady(scn, 4);
            int force = scn.GetDSForcePileCount();
            scn.DSDeployCard(scn.GetDSCard("td"));
            scn.DSChooseCard(scn.GetDSCard(vehicle));
            Settle(scn);
            assertTrue(scn.IsAboard(scn.GetDSCard(vehicle), scn.GetDSCard("td")));
            assertEquals(vehicle.equals("dewback") ? 0 : 2, force - scn.GetDSForcePileCount());
        }
    }

    private boolean MayBeTargeted(String weapon, boolean stormAboard, boolean tdHere) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("dewback"), scn.GetLSCard("obiwan"));
        scn.MoveCardsToLocation(tdHere ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("td"));
        if (stormAboard) scn.BoardAsPassenger(scn.GetDSCard("dewback"), scn.GetDSCard("storm"));
        else scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"));
        scn.AttachCardsTo(scn.GetLSCard("obiwan"), scn.GetLSCard(weapon));
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard(weapon), "Fire");
        scn.LSUseCardAction(scn.GetLSCard(weapon), "Fire");
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("storm"));
    }

    @Test
    public void TD4445StopsLightsabersFromTargetingYourCharactersAboardDewbacksHere() {
        //test1: aboard a dewback here; test2: not aboard; test3: a blaster; test4: TD-4445 elsewhere
        assertFalse(MayBeTargeted("saber", true, true)); //test1
        assertTrue(MayBeTargeted("saber", false, true)); //test2
        assertTrue(MayBeTargeted("blaster", true, true)); //test3
        assertTrue(MayBeTargeted("saber", true, false)); //test4
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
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

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 100 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
