package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_044_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("planet", "221_44");
                    put("credits", "221_56"); // Credits Will Do Fine (V)
                    put("espa", "11_43"); // Tatooine: Mos Espa
                    put("luke", "1_19");
                    put("saber", "3_71"); // Anakin's Lightsaber
                    put("quigon", "11_10"); // Qui-Gon Jinn
                    put("jarjar", "11_4"); // Jar Jar Binks
                    put("amidala", "14_25"); // Queen Amidala
                    put("panaka", "12_2"); // Captain Panaka
                    put("win", "11_32"); // Either Way, You Win
                }},
                new HashMap<>() {{
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ARemotePlanetStatsAreCorrect() {
        /**
         * Title: A Remote Planet
         * Side: Light
         * Type: Effect
         * Destiny: 5
         * Uniqueness: UNIQUE
         * Icons: Effect, Reflections Iii, Episode I, Tatooine, Virtual Set 21
         * Keywords: Deploys On Site
         * Set: Virtual Set 21
         * Lore: In unfamiliar and potentially hostile territory, Qui-Gon knew that success would require patience and caution.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("planet").getBlueprint();

        assertEquals("A Remote Planet", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals("In unfamiliar and potentially hostile territory, Qui-Gon knew that success would require patience and caution.", card.getLore());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.EFFECT)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.EFFECT, Icon.REFLECTIONS_III, Icon.EPISODE_I, Icon.TATOOINE, Icon.VIRTUAL_SET_21)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>(List.of(Keyword.DEPLOYS_ON_SITE)));
    }

    private VirtualTableScenario Table(boolean credits, boolean effect) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("espa"));
        if (credits) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("credits"));
        if (effect) scn.AttachCardsTo(scn.GetLSCard("espa"), scn.GetLSCard("planet"));
        return scn;
    }

    @Test
    public void ARemotePlanetDeploysOnMosEspaOnlyIfCreditsWillDoFineOnTable() {
        //test1: not without it; test2: only on Mos Espa
        var without = Table(false, false);
        without.MoveCardsToLSHand(without.GetLSCard("planet"));
        LSReady(without, 4);
        assertFalse(without.LSCardPlayAvailable(without.GetLSCard("planet"))); //test1
        var scn = Table(true, false);
        scn.MoveCardsToLSHand(scn.GetLSCard("planet"));
        LSReady(scn, 4);
        scn.LSDeployCard(scn.GetLSCard("planet"));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSStartingLocation())); //test2
        if (mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("espa"))) scn.LSChooseCard(scn.GetLSCard("espa"));
        Settle(scn);
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("espa"), scn.GetLSCard("planet")));
    }

    private int[] DrainAt(String site, boolean effect) {
        var scn = Table(true, effect);
        var location = site == null ? scn.GetLSStartingLocation() : scn.GetLSCard(site);
        scn.MoveCardsToLocation(location, scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(location);
        int before = scn.GetDSLostPileCount();
        int total = 0;
        for (int i = 0; i < 100 && scn.GetCurrentPhase() == Phase.CONTROL && scn.IsActiveForceDrain(); i++) {
            if (Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("saber"), "")) scn.LSUseCardAction(scn.GetLSCard("saber"));
            else Step(scn);
            if (scn.IsActiveForceDrain()) total = Math.max(total, scn.GetForceDrainTotal());
        }
        return new int[]{total, scn.GetDSLostPileCount() - before, scn.GetStackedCards(scn.GetLSCard("credits")).size()};
    }

    @Test
    public void ARemotePlanetStacksOnlyFirstForceLostToForceDrainHere() {
        var drain = DrainAt("espa", true);
        assertTrue(drain[0] > 1);
        assertEquals(1, drain[2]);
        assertEquals(drain[0] - 1, drain[1]);
    }

    @Test
    public void ARemotePlanetStacksNothingFromForceDrainsElsewhere() {
        var elsewhere = DrainAt(null, true);
        assertTrue(elsewhere[1] > 0);
        assertEquals(0, elsewhere[2]);
        assertEquals(0, DrainAt("espa", false)[2]);
    }

    private VirtualTableScenario Deploy(String card, boolean here) {
        var scn = Table(true, true);
        scn.MoveCardsToLSHand(scn.GetLSCard(card));
        LSReady(scn, 12);
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("win"));
        scn.LSDeployCard(scn.GetLSCard(card));
        StepUntil(scn, () -> mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("espa")));
        scn.LSChooseCard(here ? scn.GetLSCard("espa") : scn.GetLSStartingLocation());
        return scn;
    }

    private boolean Uploads(String card, boolean here) {
        var scn = Deploy(card, here);
        return OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("planet"), "Either Way", () -> scn.AwaitingDSDeployPhaseActions() || scn.AwaitingLSDeployPhaseActions());
    }

    @Test
    public void ARemotePlanetTakesEitherWayYouWinIntoHandAfterDeployingAmidalaJarJarOrJediHere() {
        //test1: Amidala, Jar Jar or a Jedi; test2: another character; test3: elsewhere; test4: taken into hand
        assertTrue(Uploads("amidala", true)); //test1
        assertTrue(Uploads("jarjar", true));
        assertFalse(Uploads("panaka", true)); //test2
        assertFalse(Uploads("quigon", false)); //test3
        var scn = Deploy("quigon", true);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("planet"), "Either Way");
        scn.LSUseCardAction(scn.GetLSCard("planet"), "Either Way");
        StepUntil(scn, () -> mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("win")));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("jarjar")));
        scn.LSChooseCard(scn.GetLSCard("win"));
        Settle(scn);
        assertInHand(scn.GetLSCard("win")); //test4
    }

    @Test
    public void ARemotePlanetMayDeclineToTakeEitherWayYouWin() {
        var scn = Deploy("quigon", true);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("planet"), "Either Way");
        scn.LSDecline();
        Settle(scn);
        assertInZone(Zone.RESERVE_DECK, scn.GetLSCard("win"));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 100 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 100 && !Offered(scn, player, card, text); i++) Step(scn);
        assertTrue(Offered(scn, player, card, text));
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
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
