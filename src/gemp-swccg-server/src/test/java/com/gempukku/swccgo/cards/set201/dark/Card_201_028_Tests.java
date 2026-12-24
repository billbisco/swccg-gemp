package com.gempukku.swccgo.cards.set201.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.effects.FlipCardEffect;
import com.gempukku.swccgo.filters.Filters;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_201_028_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("despair", "201_28");
                    put("vader", "1_168");
                    put("boba", "5_91");
                    put("objective", "7_296"); // Carbon Chamber Testing / My Favorite Decoration
                    put("audience", "6_162"); // Jabba's Palace: Audience Chamber
                    put("tower", "5_172"); // Cloud City: Security Tower, no battleground
                    put("scum", "6_149"); // Scum And Villainy
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void DespairStatsAreCorrect() {
        /**
         * Title: Despair
         * Side: Dark
         * Type: Effect
         * Destiny: 6
         * Uniqueness: UNIQUE
         * Icons: Effect, Cloud City, Virtual Set 1
         * Keywords: none
         * Set: Virtual Set 1
         * Lore: The carbonite froze more than just Han's body.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("despair").getBlueprint();

        assertEquals("Despair", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals("The carbonite froze more than just Han's body.", card.getLore());
        assertEquals(ExpansionSet.SET_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.EFFECT)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.EFFECT, Icon.CLOUD_CITY, Icon.VIRTUAL_SET_1)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start(boolean effect) {
        var scn = GetScenario();
        scn.MoveOutOfPlay(scn.GetDSCard("objective"));
        scn.StartGame();
        if (effect) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("despair"));
        return scn;
    }

    @Test
    public void DespairDeploysOnTable() {
        var scn = Start(false);
        scn.MoveCardsToDSHand(scn.GetDSCard("despair"));
        DSReady(scn, 6);
        scn.DSDeployCard(scn.GetDSCard("despair"));
        Settle(scn);
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("despair"));
    }

    private void Captive(VirtualTableScenario scn, PhysicalCardImpl site, boolean frozen) {
        scn.MoveCardsToLocation(site, scn.GetDSCard("boba"), scn.GetLSCard("luke"));
        scn.CaptureCardWith(scn.GetDSCard("boba"), scn.GetLSCard("luke"));
        if (frozen) scn.FreezeCard(scn.GetLSCard("luke"));
    }

    private float Drain(VirtualTableScenario scn, PhysicalCardImpl site, String player) {
        return scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), site, player);
    }

    @Test
    public void DespairAddsOneToYourForceDrainsAtBattlegroundWithFrozenCaptive() {
        //test1: a frozen captive; test2: a captive not frozen; test3: elsewhere; test4: opponent's Force drains
        for (boolean frozen : new boolean[]{true, false}) {
            var plain = Start(false);
            Captive(plain, plain.GetDSStartingLocation(), frozen);
            var scn = Start(true);
            Captive(scn, scn.GetDSStartingLocation(), frozen);
            assertEquals(frozen ? 1 : 0, Drain(scn, scn.GetDSStartingLocation(), VirtualTableScenario.DS) - Drain(plain, plain.GetDSStartingLocation(), VirtualTableScenario.DS), scn.epsilon); //test1 //test2
            assertEquals(Drain(plain, plain.GetLSStartingLocation(), VirtualTableScenario.DS), Drain(scn, scn.GetLSStartingLocation(), VirtualTableScenario.DS), scn.epsilon); //test3
            assertEquals(Drain(plain, plain.GetDSStartingLocation(), VirtualTableScenario.LS), Drain(scn, scn.GetDSStartingLocation(), VirtualTableScenario.LS), scn.epsilon); //test4
        }
    }

    @Test
    public void DespairDoesNotAddToForceDrainsAtNonBattleground() {
        var plain = Start(false);
        var scn = Start(true);
        for (var each : List.of(plain, scn)) {
            each.MoveLocationToTable(each.GetDSCard("tower"));
            Captive(each, each.GetDSCard("tower"), true);
        }
        assertFalse(Filters.battleground.accepts(scn.game(), scn.GetDSCard("tower")));
        assertEquals(Drain(plain, plain.GetDSCard("tower"), VirtualTableScenario.DS), Drain(scn, scn.GetDSCard("tower"), VirtualTableScenario.DS), scn.epsilon);
    }

    private int BattlePower(boolean effect, boolean scum, boolean frozen, boolean here) {
        var scn = Start(effect);
        var audience = scn.GetDSCard("audience");
        scn.MoveLocationToTable(audience);
        if (scum) scn.AttachCardsTo(audience, scn.GetDSCard("scum"));
        Captive(scn, here ? audience : scn.GetLSStartingLocation(), frozen);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("trooper"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        assertEquals(1, scn.GetLSTotalPower());
        return scn.GetDSTotalPower();
    }

    @Test
    public void DespairAddsThreeToYourTotalPowerInAllBattlesWhileFrozenCaptiveWithScumAndVillainy() {
        //test1: +3 in a battle elsewhere; test2: not without the Effect, Scum And Villainy, a frozen captive or it being there
        assertEquals(6 + 3, BattlePower(true, true, true, true)); //test1
        assertEquals(6, BattlePower(false, true, true, true)); //test2
        assertEquals(6, BattlePower(true, false, true, true));
        assertEquals(6, BattlePower(true, true, false, true));
        assertEquals(6, BattlePower(true, true, true, false));
    }

    @Test
    public void DespairKeepsMyFavoriteDecorationFromBeingPlacedOutOfPlay() {
        //test1: with no frozen captive on table it is placed out of play; test2: not with Despair
        for (boolean effect : new boolean[]{false, true}) {
            var scn = Start(effect);
            var objective = scn.GetDSCard("objective");
            objective.setObjectiveDeploymentComplete(true);
            scn.MoveCardsToSideOfTable(objective);
            Captive(scn, scn.GetDSStartingLocation(), true);
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSExecuteAdHocEffect(objective, new FlipCardEffect(null, objective));
            Settle(scn);
            assertEquals(Title.My_Favorite_Decoration, objective.getBlueprint().getTitle());
            assertEquals(Zone.SIDE_OF_TABLE, objective.getZone());
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("luke"));
            StepUntil(scn, () -> objective.getZone() == Zone.OUT_OF_PLAY || scn.GetCurrentPhase() == Phase.MOVE);
            assertEquals(effect ? Zone.SIDE_OF_TABLE : Zone.OUT_OF_PLAY, objective.getZone()); //test1 //test2
        }
    }

    @Test
    public void DespairIsImmuneToAlter() {
        var scn = Start(true);
        assertTrue(ImmuneTo(scn, scn.GetDSCard("despair"), Title.Alter));
        assertFalse(ImmuneTo(scn, scn.GetDSCard("despair"), Title.Sense));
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

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
    }

    private void StepUntil(VirtualTableScenario scn, BooleanSupplier reached) {
        for (int i = 0; i < 300 && !reached.getAsBoolean(); i++) Step(scn);
        assertTrue(reached.getAsBoolean());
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
