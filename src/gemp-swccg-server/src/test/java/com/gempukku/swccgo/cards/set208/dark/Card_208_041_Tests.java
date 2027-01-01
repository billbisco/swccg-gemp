package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_208_041_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "13_29"); // Leia, Rebel Princess (may cancel a Force drain at a related site)
                    put("camp", "1_131"); // Tatooine: Jawa Camp
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("bounty", "208_41");
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                    put("tagge", "1_178"); // General Tagge (leader)
                    put("stormtrooper", "1_194");
                    put("fett", "5_91"); // Boba Fett (alien)
                    put("cantina", "1_290"); // Tatooine: Cantina
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void TarkinsBountyStatsAreCorrect() {
        /**
         * Title: Tarkin's Bounty
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Effect, Special Edition, Virtual Set 8
         * Keywords: Bounty, Deploys On Characters
         * Set: Virtual Set 8
         * Lore: 'You don't know how hard I found it signing the order to terminate your life.'
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("bounty").getBlueprint();

        assertEquals("Tarkin's Bounty", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("'You don't know how hard I found it signing the order to terminate your life.'", card.getLore());
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY);
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Deploying() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tarkin"), scn.GetDSCard("tagge"), scn.GetDSCard("stormtrooper"), scn.GetDSCard("fett"));
        scn.MoveCardsToDSHand(scn.GetDSCard("bounty"));
        DSReady(scn, 4);
        scn.MoveCardsToTopOfDSForcePile(scn.GetDSCard("cantina"));
        scn.DSDeployCard(scn.GetDSCard("bounty"));
        return scn;
    }

    @Test
    public void TarkinsBountyDeploysOnlyOnImperialLeader() {
        //test1: Imperial leaders; test2: an Imperial who is no leader; test3: an alien
        var scn = Deploying();
        assertTrue(DSMayChoose(scn, scn.GetDSCard("tarkin"))); //test1
        assertTrue(DSMayChoose(scn, scn.GetDSCard("tagge")));
        assertFalse(DSMayChoose(scn, scn.GetDSCard("stormtrooper"))); //test2
        assertFalse(DSMayChoose(scn, scn.GetDSCard("fett"))); //test3
    }

    @Test
    public void TarkinsBountyMayTakeAnyOneCardFromForcePileWhenDeployed() {
        //test1: taken; test2: only one
        var scn = Deploying();
        scn.DSChooseCard(scn.GetDSCard("tagge"));
        PassUntil(scn, () -> DSOffered(scn, scn.GetDSCard("bounty"), "Force Pile"));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("bounty"), "Force Pile");
        PassUntil(scn, () -> DSMayChoose(scn, scn.GetDSCard("cantina")));
        scn.DSChooseCard(scn.GetDSCard("cantina"));
        scn.PassAllResponses();
        assertInZone(Zone.HAND, scn.GetDSCard("cantina")); //test1
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test2
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("tagge"), scn.GetDSCard("bounty")));
    }

    @Test
    public void TarkinsBountyMayLeaveForcePileAloneWhenDeployed() {
        var scn = Deploying();
        scn.DSChooseCard(scn.GetDSCard("tagge"));
        PassUntil(scn, () -> DSOffered(scn, scn.GetDSCard("bounty"), "Force Pile"));
        int force = scn.GetDSForcePileCount();
        scn.DSPass();
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("tagge"), scn.GetDSCard("bounty")));
    }

    private boolean LeiaMayCancelDrain(String drainer, boolean bounty) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("camp"));
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetLSCard("camp"), scn.GetLSCard("leia"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("tagge"));
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSCard(drainer));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("trooper"));
        if (bounty) scn.AttachCardsTo(scn.GetDSCard("tagge"), scn.GetDSCard("bounty"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSCard("cantina"));
        for (int i = 0; i < 20 && scn.GetLSLostPileCount() == 1 && !scn.AwaitingLSForceLossPayment(); i++) {
            if (LSOffered(scn, scn.GetLSCard("leia"), "Cancel")) return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(scn.AwaitingLSForceLossPayment());
        return false;
    }

    @Test
    public void TarkinsBountyStopsLeiaCancelingForceDrainsWhereYouHaveImperial() {
        //test1: with an Imperial there; test2: with only an alien there; test3: without this Effect
        assertFalse(LeiaMayCancelDrain("stormtrooper", true)); //test1
        assertTrue(LeiaMayCancelDrain("fett", true)); //test2
        assertTrue(LeiaMayCancelDrain("stormtrooper", false)); //test3
    }

    private VirtualTableScenario On(String leader) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(leader));
        scn.AttachCardsTo(scn.GetDSCard(leader), scn.GetDSCard("bounty"));
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        return scn;
    }

    private void Peek(VirtualTableScenario scn, boolean own) {
        var top = own ? scn.GetTopOfDSReserveDeck() : scn.GetTopOfLSReserveDeck();
        scn.DSUseCardAction(scn.GetDSCard("bounty"), "Peek");
        scn.DSChooseCard(top);
        PassUntil(scn, () -> scn.DSDecisionAvailable("Top card") || scn.DSDecisionAvailable("top card"));
        assertTrue(scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(top.getBlueprintId(true)));
        Settle(scn);
    }

    @Test
    public void TarkinsBountyOnTarkinPeeksAtTopCardOfAnyReserveDeckOncePerTurn() {
        //test1: once per turn; test2: again in the opponent's turn
        for (boolean own : new boolean[]{true, false}) {
            var scn = On("tarkin");
            Peek(scn, own);
            StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
            assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("bounty"), "Peek")); //test1
            StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
            PassUntil(scn, () -> DSOffered(scn, scn.GetDSCard("bounty"), "Peek")); //test2
        }
    }

    @Test
    public void TarkinsBountyOnAnotherLeaderMayNotPeek() {
        var scn = On("tagge");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("bounty"), "Peek"));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private void StepTo(VirtualTableScenario scn, String player, Phase phase) {
        for (int i = 0; i < 300 && !(scn.GetCurrentPlayer().equals(player) && scn.GetCurrentPhase() == phase
                && player.equals(scn.GetDecidingPlayer()) && scn.DecisionAvailable(player, " action or Pass")); i++) Step(scn);
        assertEquals(player, scn.GetCurrentPlayer());
        assertEquals(phase, scn.GetCurrentPhase());
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private boolean DSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        return mayChoose(scn, VirtualTableScenario.DS, card);
    }

    private boolean DSOffered(VirtualTableScenario scn, PhysicalCardImpl card, String text) {
        return VirtualTableScenario.DS.equals(scn.GetDecidingPlayer()) && scn.DSCardActionAvailable(card, text);
    }

    private boolean LSOffered(VirtualTableScenario scn, PhysicalCardImpl card, String text) {
        return VirtualTableScenario.LS.equals(scn.GetDecidingPlayer()) && scn.LSCardActionAvailable(card, text);
    }

    private void PassUntil(VirtualTableScenario scn, BooleanSupplier reached) {
        for (int i = 0; i < 80 && !reached.getAsBoolean(); i++) Step(scn);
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
