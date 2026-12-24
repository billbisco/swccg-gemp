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

public class Card_221_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("medal", "221_4");
                    put("han", "1_11");
                    put("chewie", "2_3"); // Chewbacca
                    put("wookiee", "7_50"); // Wookiee
                    put("luke", "1_19");
                    put("momaw", "1_20");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("storm", "1_194");
                    put("blaster", "1_317"); // Imperial Blaster
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void HansMedalStatsAreCorrect() {
        /**
         * Title: Han's Medal
         * Side: Light
         * Type: Device
         * Destiny: 5
         * Uniqueness: UNIQUE
         * Icons: Device, Episode Vii, Virtual Set 21
         * Keywords: Deploys On Characters
         * Set: Virtual Set 21
         * Lore: none
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("medal").getBlueprint();

        assertEquals("Han's Medal", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.DEVICE)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.DEVICE, Icon.EPISODE_VII, Icon.VIRTUAL_SET_21)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>(List.of(Keyword.DEPLOYS_ON_CHARACTERS)));
    }

    private VirtualTableScenario Deploy(String holder) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"), scn.GetLSCard("wookiee"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("medal"));
        LSReady(scn, 4);
        scn.MoveCardsToTopOfLSForcePile(scn.GetLSCard("momaw"));
        scn.LSDeployCard(scn.GetLSCard("medal"));
        StepUntil(scn, () -> mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("han")));
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("wookiee")));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("luke")));
        scn.LSChooseCard(scn.GetLSCard(holder));
        return scn;
    }

    @Test
    public void HansMedalDeploysOnHanOrAWookiee() {
        for (String holder : List.of("han", "wookiee")) {
            var scn = Deploy(holder);
            StepUntil(scn, () -> scn.IsAttachedTo(scn.GetLSCard(holder), scn.GetLSCard("medal")));
        }
    }

    @Test
    public void HansMedalTakesAnyCardFromForcePileIntoHandWhenDeployed() {
        var scn = Deploy("han");
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("medal"), "Force Pile");
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("medal"), "Force Pile");
        StepUntil(scn, () -> mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("momaw")));
        scn.LSChooseCard(scn.GetLSCard("momaw"));
        Settle(scn);
        assertInHand(scn.GetLSCard("momaw"));
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void HansMedalMayDeclineToTakeCardFromForcePile() {
        var scn = Deploy("han");
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("medal"), "Force Pile");
        int hand = scn.GetLSHandCount();
        scn.LSDecline();
        Settle(scn);
        assertEquals(hand, scn.GetLSHandCount());
    }

    @Test
    public void HansMedalTakesCardFromForcePileOncePerGame() {
        var scn = Deploy("han");
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("medal"), "Force Pile");
        scn.LSUseCardAction(scn.GetLSCard("medal"), "Force Pile");
        StepUntil(scn, () -> mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("momaw")));
        scn.LSChooseCard(scn.GetLSCard("momaw"));
        StepUntil(scn, scn::AwaitingLSDeployPhaseActions);
        scn.MoveCardsToLSHand(scn.GetLSCard("medal"));
        scn.SkipToDSTurn();
        LSReady(scn, 4);
        scn.LSDeployCard(scn.GetLSCard("medal"));
        StepUntil(scn, () -> mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("wookiee")));
        scn.LSChooseCard(scn.GetLSCard("wookiee"));
        assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("medal"), "Force Pile", scn::AwaitingDSDeployPhaseActions));
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("wookiee"), scn.GetLSCard("medal")));
    }

    private VirtualTableScenario Fire(String holder, String target) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetDSCard("storm"), scn.GetLSCard("han"), scn.GetLSCard("chewie"), scn.GetLSCard("wookiee"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("storm"), scn.GetDSCard("blaster"));
        scn.AttachCardsTo(scn.GetLSCard(holder), scn.GetLSCard("medal"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("blaster"), "Fire");
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard("blaster"), "Fire");
        StepUntil(scn, () -> mayChoose(scn, VirtualTableScenario.DS, scn.GetLSCard(target)));
        scn.DSChooseCard(scn.GetLSCard(target));
        return scn;
    }

    private boolean Cancels(String holder, String target) {
        var scn = Fire(holder, target);
        return OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("medal"), "Cancel destiny", () -> scn.GetLSCard(target).isHit());
    }

    @Test
    public void HansMedalOnChewiePlacedInUsedPileCancelsWeaponDestinyTargetingWookieeHere() {
        var scn = Fire("chewie", "wookiee");
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("medal"), "Cancel destiny");
        scn.LSUseCardAction(scn.GetLSCard("medal"), "Cancel destiny");
        StepUntil(scn, scn::IsReachedPowerSegment);
        assertFalse(scn.GetLSCard("wookiee").isHit());
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("medal"));
    }

    @Test
    public void HansMedalCancelsNoDestinyUnlessOnChewieAndTargetIsAWookiee() {
        assertTrue(Cancels("chewie", "chewie"));
        assertFalse(Cancels("chewie", "luke"));
        assertFalse(Cancels("han", "wookiee"));
        assertFalse(Cancels("wookiee", "wookiee"));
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
