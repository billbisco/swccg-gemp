package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import java.util.function.BooleanSupplier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_209_017_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("unprotected", "209_17");
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("docking", "1_129"); // Tatooine: Docking Bay 94
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("executor", "4_167"); // Executor (Super-Class Star Destroyer, immune to attrition < 12)
                    put("tie", "1_304");
                    put("bike", "8_169"); // Speeder Bike (may 'react')
                    put("scout", "8_92");
                    put("st1", "1_194");
                    put("vader", "1_168");
                    put("alterDS", "1_234");
                    put("dantooine", "1_282"); // Dantooine
                    put("eisley", "1_295"); // Tatooine: Mos Eisley
                    put("deathStarII", "9_142"); // Death Star II
                    put("endor", "8_157"); // Endor
                    put("reactor", "9_146"); // Death Star II: Reactor Core
                    put("capacitors", "9_143"); // Death Star II: Capacitors
                    put("operational", "9_135"); // That Thing's Operational
                    put("order", "8_118"); // Battle Order
                    put("freezing", "5_114"); // Carbon-Freezing
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void RelativelyUnprotectedStatsAreCorrect() {
        /**
         * Title: Relatively Unprotected
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 7
         * Icons: Effect, Virtual Set 9
         * Set: Virtual Set 9
         * Lore: 'With the Imperial Fleet spread throughout the galaxy in a vain effort to engage us, it is relatively unprotected.'
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("unprotected").getBlueprint();

        assertEquals("Relatively Unprotected", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(7, card.getDestiny(), scn.epsilon);
        assertEquals("'With the Imperial Fleet spread throughout the galaxy in a vain effort to engage us, it is relatively unprotected.'", card.getLore());
        assertEquals(ExpansionSet.SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        return scn;
    }

    private void Deploy(VirtualTableScenario scn, String target) {
        var effect = scn.GetLSCard("unprotected");
        scn.MoveCardsToLSHand(effect);
        scn.SkipToLSTurn(Phase.DEPLOY);
        // the choice is offered only while there is a Star Destroyer or vehicle on table
        if (scn.LSCardActionAvailable(effect, "side of table")) scn.LSUseCardAction(effect, target == null ? "side of table" : "Star Destroyer or vehicle");
        else scn.LSDeployCard(effect);
        if (target != null) {
            assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("tie")));
            scn.LSChooseCard(scn.GetDSCard(target));
        }
        scn.PassAllResponses();
    }

    @Test
    public void RelativelyUnprotectedDeploysOnTable() {
        var scn = Start();
        Deploy(scn, null);
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("unprotected"));
    }

    @Test
    public void RelativelyUnprotectedOnStarDestroyerReducesItsImmunityByFour() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("executor"), scn.GetDSCard("tie"), scn.GetDSCard("destroyer"));
        assertEquals(12, ImmunityOf(scn, scn.GetDSCard("executor")), scn.epsilon);
        Deploy(scn, "executor");
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("executor"), scn.GetLSCard("unprotected")));
        assertEquals(8, ImmunityOf(scn, scn.GetDSCard("executor")), scn.epsilon);
    }

    private boolean ReactOffered(String mode) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(scn.GetDSCard("eisley"), scn.GetDSCard("bike"));
        scn.BoardAsPilot(scn.GetDSCard("bike"), scn.GetDSCard("scout"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("tie"), scn.GetDSCard("destroyer"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("st1"));
        if (mode.equals("bike")) Deploy(scn, "bike");
        else if (mode.equals("table")) Deploy(scn, null);
        else scn.SkipToLSTurn();
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        return OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("bike"), "react",
                () -> scn.AwaitingDSWeaponsSegmentActions() || scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void RelativelyUnprotectedOnVehicleStopsItReacting() {
        assertTrue(ReactOffered("none"));
        assertFalse(ReactOffered("bike"));
        assertTrue(ReactOffered("table"));
    }

    private boolean AlterMayCancel(String target) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("tie"), scn.GetDSCard("destroyer"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        Deploy(scn, target);
        scn.MoveCardsToDSHand(scn.GetDSCard("alterDS"));
        scn.SkipToDSTurn(Phase.CONTROL);
        return scn.DSCardPlayAvailable(scn.GetDSCard("alterDS"));
    }

    @Test
    public void RelativelyUnprotectedIsImmuneToAlterOnlyOnTable() {
        assertFalse(AlterMayCancel(null));
        assertTrue(AlterMayCancel("destroyer"));
    }

    /** Dark Side makes Light Side lose 2 Force with That Thing's Operational; returns the Force lost. */
    private int LostToOperational(boolean effectOnTable, PhysicalCardImpl first, PhysicalCardImpl second, VirtualTableScenario scn) {
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveLocationToTable(scn.GetDSCard("deathStarII"));
        scn.GetDSCard("deathStarII").setSystemOrbited("Dantooine");
        scn.MoveLocationToTable(scn.GetDSCard("capacitors"));
        scn.MoveLocationToTable(scn.GetDSCard("reactor"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("tie"));
        if (first != null) scn.MoveCardsToLocation(first, scn.GetLSCard("luke"));
        if (second != null) scn.MoveCardsToLocation(second, scn.GetLSCard("leia"));
        if (effectOnTable) {
            Deploy(scn, null);
            scn.AttachCardsTo(scn.GetDSCard("reactor"), scn.GetDSCard("operational"));
            scn.SkipToDSTurn(Phase.CONTROL);
        } else {
            scn.AttachCardsTo(scn.GetDSCard("reactor"), scn.GetDSCard("operational"));
            scn.SkipToPhase(Phase.CONTROL);
        }
        int lost = scn.GetLSLostPileCount();
        scn.DSUseCardAction(scn.GetDSCard("operational"), "lose 2 Force");
        for (int i = 0; i < 20 && !scn.AwaitingLSControlPhaseActions(); i++) Step(scn);
        return scn.GetLSLostPileCount() - lost;
    }

    @Test
    public void RelativelyUnprotectedLimitsLossToThatThingsOperationalWhileYouOccupyTwoBattlegroundsOrOpponentsSite() {
        //test1: two battlegrounds; test2: opponent's site; test3: one battleground of your own; test4: not on table
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("docking"));
        assertEquals(1, LostToOperational(true, scn.GetLSStartingLocation(), scn.GetLSCard("docking"), scn)); //test1
        scn = Start();
        assertEquals(1, LostToOperational(true, scn.GetDSStartingLocation(), null, scn)); //test2
        scn = Start();
        assertEquals(2, LostToOperational(true, scn.GetLSStartingLocation(), null, scn)); //test3
        scn = Start();
        assertEquals(2, LostToOperational(false, scn.GetDSStartingLocation(), null, scn)); //test4
    }

    @Test
    public void RelativelyUnprotectedLimitsLossToCarbonFreezing() {
        var scn = Start();
        var query = scn.game().getModifiersQuerying();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("order"));
        Deploy(scn, null);
        assertEquals(1, query.getForceToLoseFromCardLimit(scn.gameState(), VirtualTableScenario.LS, scn.GetDSCard("freezing")), scn.epsilon);
        assertTrue(query.getForceToLoseFromCardLimit(scn.gameState(), VirtualTableScenario.LS, scn.GetDSCard("order")) > 1);
        assertTrue(query.getForceToLoseFromCardLimit(scn.gameState(), VirtualTableScenario.DS, scn.GetDSCard("freezing")) > 1);
    }

    private float ImmunityOf(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 40 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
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
}
