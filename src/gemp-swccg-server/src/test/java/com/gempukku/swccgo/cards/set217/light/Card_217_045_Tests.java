package com.gempukku.swccgo.cards.set217.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_217_045_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("r3a2", "217_45");
                    put("xwing", "1_146"); // X-wing (power 3)
                    put("xwing2", "1_146");
                    put("xwing3", "1_146");
                    put("falcon", "1_143"); // Millennium Falcon
                    put("arfive", "1_25"); // R4-E1 (astromech)
                    put("threepio", "1_5"); // C-3PO (no astromech)
                    put("tibrin", "6_87");
                    put("hoth", "3_55");
                    put("bay", "3_59"); // Hoth: Echo Docking Bay
                    put("kessel", "1_126");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("lateral", "1_222"); // Lateral Damage
                    put("dantooine", "1_282");
                    put("arfour", "1_193"); // R4-M9 (astromech)
                    put("destroyer", "1_302");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void R3A2ArthreeAytooStatsAreCorrect() {
        /**
         * Title: R3-A2 (Arthree-Aytoo)
         * Side: Light
         * Type: Droid
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 2
         * Power: 1
         * Forfeit: 3
         * Icons: Droid, Special Edition, Nav Computer, Virtual Set 17
         * Set: Virtual Set 17
         * Lore: Special-purpose astromech capable of coordinating piloting coordinates and approach angles during combat.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("r3a2").getBlueprint();

        assertEquals("R3-A2 (Arthree-Aytoo)", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Special-purpose astromech capable of coordinating piloting coordinates and approach angles during combat.", card.getLore());
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.SPECIAL_EDITION);
            add(Icon.NAV_COMPUTER);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.ASTROMECH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario At(String system) {
        var scn = Start();
        for (String name : List.of("tibrin", "hoth", "bay", "kessel")) scn.MoveLocationToTable(scn.GetLSCard(name));
        scn.MoveCardsToLocation(scn.GetLSCard(system), scn.GetLSCard("xwing"), scn.GetLSCard("xwing2"), scn.GetLSCard("falcon"));
        scn.BoardAsPassenger(scn.GetLSCard("xwing"), scn.GetLSCard("r3a2"));
        return scn;
    }

    @Test
    public void R3A2AddsOneToPowerOfYourStarshipsHereWithAstromechCharacterAboard() {
        //test1: his own starship; test2: not one without an astromech; test3: one with another astromech
        var scn = At("tibrin");
        assertEquals(3 + 1, scn.GetPower(scn.GetLSCard("xwing"))); //test1
        assertEquals(3, scn.GetPower(scn.GetLSCard("xwing2"))); //test2
        scn.BoardAsPassenger(scn.GetLSCard("xwing2"), scn.GetLSCard("threepio"));
        assertEquals(3, scn.GetPower(scn.GetLSCard("xwing2")));
        scn.BoardAsPassenger(scn.GetLSCard("xwing2"), scn.GetLSCard("arfive"));
        assertEquals(3 + 1, scn.GetPower(scn.GetLSCard("xwing2"))); //test3
    }

    @Test
    public void R3A2DoesNotAffectStarshipsElsewhereOrOpponents() {
        var scn = At("tibrin");
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("xwing3"));
        scn.BoardAsPassenger(scn.GetLSCard("xwing3"), scn.GetLSCard("arfive"));
        assertEquals(3, scn.GetPower(scn.GetLSCard("xwing3")));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetDSCard("destroyer"));
        scn.BoardAsPassenger(scn.GetDSCard("destroyer"), scn.GetDSCard("arfour"));
        assertEquals(8, scn.GetPower(scn.GetDSCard("destroyer")));
    }

    @Test
    public void R3A2AddsTwoToPowerAtHothSystemAndHothSites() {
        assertEquals(3 + 2, At("hoth").GetPower(At("hoth").GetLSCard("xwing")));
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("hoth"));
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("xwing"), scn.GetLSCard("r3a2"));
        scn.BoardAsPassenger(scn.GetLSCard("xwing"), scn.GetLSCard("arfive"));
        assertEquals(3 + 2, scn.GetPower(scn.GetLSCard("xwing")));
    }

    @Test
    public void R3A2MakesStarshipsHereWithAstromechImmuneToLateralDamage() {
        var scn = At("tibrin");
        assertTrue(ImmuneTo(scn, scn.GetLSCard("xwing"), "Lateral Damage"));
        assertFalse(ImmuneTo(scn, scn.GetLSCard("xwing2"), "Lateral Damage"));
        scn.MoveCardsToHand(scn.GetDSCard("lateral"));
        DSReady(scn, 4);
        scn.DSDeployCard(scn.GetDSCard("lateral"));
        for (int i = 0; i < 6 && !mayChoose(scn, VirtualTableScenario.DS, scn.GetLSCard("xwing2")); i++) {
            if (mayChoose(scn, VirtualTableScenario.DS, scn.GetLSCard("kessel"))) scn.DSChooseCard(scn.GetLSCard("kessel"));
            else Step(scn);
        }
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetLSCard("xwing2")));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetLSCard("xwing")));
    }

    private VirtualTableScenario BattleAtHoth() {
        var scn = At("tibrin");
        scn.MoveCardsToLocation(scn.GetLSCard("hoth"), scn.GetLSCard("xwing3"), scn.GetDSCard("tie"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("hoth"));
        return scn;
    }

    @Test
    public void R3A2LetsStarshipHereWithAstromechMoveToSystemAsReact() {
        //test1: only the starship with an astromech; test2: it is in the battle
        var scn = BattleAtHoth();
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("r3a2"), "react");
        scn.LSUseCardAction(scn.GetLSCard("r3a2"), "react");
        for (int i = 0; i < 12 && !scn.CardsAtLocation(scn.GetLSCard("hoth"), scn.GetLSCard("xwing")); i++) {
            assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("falcon"))); //test1
            if (mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("xwing")) && scn.LSHasCardChoiceAvailable(scn.GetLSCard("xwing"))) scn.LSChooseCard(scn.GetLSCard("xwing"));
            else Step(scn);
        }
        assertAtLocation(scn.GetLSCard("hoth"), scn.GetLSCard("xwing")); //test2
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("xwing")));
    }

    @Test
    public void R3A2DoesNotLetStarshipReactToSite() {
        var scn = At("tibrin");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("threepio"), scn.GetDSCard("arfour"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("arfive"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("r3a2"), "react", scn::AwaitingDSWeaponsSegmentActions));
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 100 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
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
