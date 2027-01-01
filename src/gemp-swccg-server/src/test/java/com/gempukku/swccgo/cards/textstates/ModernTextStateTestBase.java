package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.logic.GameUtils;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/** Shared helpers for the tests of older Virtual Modern card texts (docs/legacy-versions.md, "Text states"). */
public abstract class ModernTextStateTestBase {
    protected static final String LS = VirtualTableScenario.LS;
    protected static final String DS = VirtualTableScenario.DS;

    /** Names and blueprint ids in turn. */
    protected static HashMap<String, String> cards(String... namesAndIds) {
        HashMap<String, String> cards = new HashMap<>();
        for (int i = 0; i < namesAndIds.length; i += 2)
            cards.put(namesAndIds[i], namesAndIds[i + 1]);
        return cards;
    }

    protected static VirtualTableScenario game(HashMap<String, String> light, HashMap<String, String> dark) {
        return game(light, dark, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation);
    }

    protected static VirtualTableScenario game(HashMap<String, String> light, HashMap<String, String> dark, StartingSetup lightStart, StartingSetup darkStart) {
        return new VirtualTableScenario(light, dark, 30, 30, lightStart, darkStart,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
    }

    /** The state's label, dates and bare id, and that it is the same card (title, side, persona) as the bare card. */
    protected static void assertTextState(PhysicalCardImpl card, String bareId, String label, LocalDate printedOn) {
        SwccgCardBlueprint blueprint = card.getBlueprint();
        TextState state = blueprint.getTextState();
        assertNotNull(state);
        assertEquals(bareId, state.currentId());
        assertEquals(label, state.label());
        assertEquals(printedOn, state.printedOn());
        assertTrue(state.supersededOn().isAfter(printedOn));
        assertTrue(GameUtils.getFullName(blueprint).endsWith("[" + label + "]"));
    }

    protected static void assertGameText(String text, PhysicalCardImpl card) {
        assertEquals(text, card.getBlueprint().getGameText());
    }

    protected static void assertLocationTexts(String darkText, String lightText, PhysicalCardImpl card) {
        assertEquals(darkText, card.getBlueprint().getLocationDarkSideGameText());
        assertEquals(lightText, card.getBlueprint().getLocationLightSideGameText());
    }

    /** Makes the default choice for whoever must decide: pass, activate, draw destiny, pay from Reserve Deck. */
    protected static void step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        var decision = scn.GetAwaitingDecision(decider);
        String prompt = decision.getText();
        boolean dark = decider.equals(DS);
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
        else if (prompt.startsWith("Choose card to p")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (decision.getDecisionParameters().containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    protected static boolean offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    /** Takes default choices until the action is offered; false if it is not before the end. */
    protected static boolean offeredBefore(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 80 && !end.getAsBoolean(); i++) {
            if (offered(scn, player, card, text)) return true;
            step(scn);
        }
        assertTrue("the end was not reached", end.getAsBoolean());
        return false;
    }

    /** Takes default choices until the action is offered, and takes it. */
    protected static void useWhenOffered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 80 && !offered(scn, player, card, text); i++)
            step(scn);
        if (player.equals(DS)) scn.DSUseCardAction(card, text);
        else scn.LSUseCardAction(card, text);
    }

    protected static void stepUntil(VirtualTableScenario scn, BooleanSupplier end) {
        for (int i = 0; i < 80 && !end.getAsBoolean(); i++)
            step(scn);
        assertTrue(end.getAsBoolean());
    }

    /** The player Force drains here, in their control phase; returns the size of the Force drain. */
    protected static int drain(VirtualTableScenario scn, String player, PhysicalCardImpl location) {
        if (player.equals(DS)) scn.DSForceDrainAt(location);
        else scn.LSForceDrainAt(location);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        int amount = scn.GetForceDrainTotal();
        scn.PassAllResponses();
        while (scn.AwaitingDSForceLossPayment() || scn.AwaitingLSForceLossPayment()) {
            if (scn.AwaitingDSForceLossPayment()) scn.DSPayForceLossFromReserveDeck();
            else scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return amount;
    }

    /** The player deploys the card here from hand, in their deploy phase; returns the Force it used. */
    protected static int pays(VirtualTableScenario scn, String player, PhysicalCardImpl card, PhysicalCardImpl location) {
        boolean dark = player.equals(DS);
        int force = dark ? scn.GetDSForcePileCount() : scn.GetLSForcePileCount();
        if (dark) scn.DSDeployCard(card);
        else scn.LSDeployCard(card);
        if (mayChoose(scn, player, location)) scn.ChooseCards(player, location);
        scn.PassAllResponses();
        assertAtLocation(location, card);
        return force - (dark ? scn.GetDSForcePileCount() : scn.GetLSForcePileCount());
    }

    /** Skips to this phase of the player's turn with at least this much Force. */
    protected static void ready(VirtualTableScenario scn, String player, Phase phase, int force) {
        if (player.equals(DS)) {
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.EnsureDSForcePile(force);
        } else {
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(force);
        }
        scn.SkipToPhase(phase);
    }
}
