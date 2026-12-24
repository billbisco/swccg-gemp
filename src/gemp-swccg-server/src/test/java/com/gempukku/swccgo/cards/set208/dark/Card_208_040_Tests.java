package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_208_040_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("blaster", "1_152");
                    put("lukeSaber", "108_3"); // Luke With Lightsaber
                    put("obiwan", "1_21");
                    put("alter", "1_71");
                }},
                new HashMap<>() {{
                    put("finish", "208_40");
                    put("kylo", "204_43"); // Kylo Ren
                    put("saber", "204_58"); // Kylo Ren's Lightsaber
                    put("rifle", "1_312"); // Blaster Rifle
                    put("vader", "1_168");
                    put("st1", "1_194");
                    put("barrier", "1_249"); // Imperial Barrier (Interrupt)
                    put("helrot", "1_243"); // Elis Helrot (Interrupt)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void IWillFinishWhatYouStartedStatsAreCorrect() {
        /**
         * Title: I Will Finish What You Started
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, Episode Vii, Virtual Set 8
         * Set: Virtual Set 8
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("finish").getBlueprint();

        assertEquals("I Will Finish What You Started", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start(boolean withEffect) {
        var scn = GetScenario();
        scn.StartGame();
        if (withEffect) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("finish"));
        return scn;
    }

    @Test
    public void IWillFinishWhatYouStartedMakesVaderLost() {
        //test1: Vader is lost when it deploys on table; test2: others stay
        var scn = Start(false);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSCard("kylo"));
        scn.MoveCardsToDSHand(scn.GetDSCard("finish"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("finish"));
        for (int i = 0; i < 10 && !scn.AwaitingLSDeployPhaseActions(); i++) Step(scn);
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("finish"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("vader")); //test1
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("kylo")); //test2
    }

    @Test
    public void IWillFinishWhatYouStartedMakesKyloPowerPlusOneForEachCardHere() {
        var scn = Start(true);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("kylo"), scn.GetDSCard("st1"));
        assertEquals(5, scn.GetPower(scn.GetDSCard("kylo")));
        scn.StackCardsOn(scn.GetDSCard("finish"), scn.GetDSCard("barrier"), scn.GetDSCard("helrot"));
        assertEquals(7, scn.GetPower(scn.GetDSCard("kylo")));
        assertEquals(1, scn.GetPower(scn.GetDSCard("st1")));
    }

    private VirtualTableScenario OpponentFires(String shooter, boolean atKylosSite, boolean interruptInHand) {
        var scn = Start(true);
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard(shooter), scn.GetDSCard("st1"));
        scn.MoveCardsToLocation(atKylosSite ? site : scn.GetDSStartingLocation(), scn.GetDSCard("kylo"));
        if (interruptInHand) scn.MoveCardsToDSHand(scn.GetDSCard("barrier"), scn.GetDSCard("helrot"), scn.GetDSCard("vader"));
        if (shooter.equals("han")) scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("blaster"));
        var weapon = scn.GetLSCard(shooter.equals("han") ? "blaster" : shooter);
        StepTo(scn, VirtualTableScenario.LS, Phase.BATTLE);
        scn.LSInitiateBattle(site);
        PassUntil(scn, VirtualTableScenario.LS, weapon, "Fire");
        scn.LSUseCardAction(weapon, "Fire");
        if (scn.LSHasCardChoiceAvailable(scn.GetDSCard("st1"))) scn.LSChooseCard(scn.GetDSCard("st1"));
        return scn;
    }

    private boolean CancelOffered(VirtualTableScenario scn) {
        for (int i = 0; i < 24 && !scn.AwaitingDSWeaponsSegmentActions(); i++) {
            if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("finish"), "Cancel weapon destiny")) return true;
            Step(scn);
        }
        return false;
    }

    @Test
    public void IWillFinishWhatYouStartedStacksInterruptToCancelWeaponDestinyAtKylosSite() {
        //test1: an Interrupt, face up here; test2: the target is not hit; also against a permanent weapon
        for (String shooter : List.of("han", "lukeSaber")) {
            var scn = OpponentFires(shooter, true, true);
            assertTrue(CancelOffered(scn));
            scn.DSUseCardAction(scn.GetDSCard("finish"), "Cancel weapon destiny");
            assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("barrier"), scn.GetDSCard("helrot")));
            assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("vader")));
            scn.DSChooseCard(scn.GetDSCard("barrier"));
            for (int i = 0; i < 24 && !scn.AwaitingDSWeaponsSegmentActions(); i++) {
                assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("finish"), "Cancel weapon destiny"));
                Step(scn);
            }
            assertTrue(scn.IsStackedOn(scn.GetDSCard("finish"), scn.GetDSCard("barrier"))); //test1
            assertInZone(Zone.STACKED, scn.GetDSCard("barrier"));
            if (shooter.equals("han")) assertFalse(scn.GetDSCard("st1").isHit()); //test2
        }
    }

    @Test
    public void IWillFinishWhatYouStartedNeedsKyloThereAndAnInterruptInHand() {
        assertFalse(CancelOffered(OpponentFires("han", false, true)));
        assertFalse(CancelOffered(OpponentFires("han", true, false)));
    }

    @Test
    public void IWillFinishWhatYouStartedDeploysLightsaberOncePerGame() {
        var scn = Start(true);
        var finish = scn.GetDSCard("finish");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("kylo"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("saber"), scn.GetDSCard("rifle"));
        scn.DSUseCardAction(finish, "Deploy a lightsaber");
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("saber")));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("rifle")));
        scn.DSChooseCard(scn.GetDSCard("saber"));
        for (int i = 0; i < 8 && !scn.AwaitingLSDeployPhaseActions(); i++) {
            if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("kylo"))) scn.DSChooseCard(scn.GetDSCard("kylo"));
            else Step(scn);
        }
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("kylo"), scn.GetDSCard("saber")));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(finish, "Deploy a lightsaber"));
    }

    @Test
    public void IWillFinishWhatYouStartedIsImmuneToAlter() {
        var scn = Start(true);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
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
        if (prompt.contains("battle destiny?") || prompt.contains("still want to forfeit")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (MustChooseCard(scn, decider)) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionParameters().containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean MustChooseCard(VirtualTableScenario scn, String decider) {
        var parameters = scn.GetAwaitingDecision(decider).getDecisionParameters();
        return parameters.containsKey("cardId") && parameters.containsKey("min") && !parameters.get("min")[0].equals("0");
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
