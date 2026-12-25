package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Shared helpers for the tests of older Virtual Modern texts (docs/legacy-versions.md, "Text states"). */
public final class OlderVmTexts {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();

    private OlderVmTexts() {
    }

    /** Anything Goes game; each card is "L:name=id" or "D:name=id". */
    public static VirtualTableScenario scenario(String... cards) {
        HashMap<String, String> light = new HashMap<>();
        HashMap<String, String> dark = new HashMap<>();
        for (String card : cards) {
            String[] nameAndId = card.substring(2).split("=");
            (card.startsWith("L:") ? light : dark).put(nameAndId[0], nameAndId[1]);
        }
        return new VirtualTableScenario(light, dark, 20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
    }

    private static SwccgCardBlueprint state(String id, String label, LocalDate printedOn) {
        SwccgCardBlueprint card = LIBRARY.getSwccgoCardBlueprint(id);
        assertNotNull(id, card);
        TextState state = card.getTextState();
        assertEquals(TextState.currentIdOf(id), state.currentId());
        assertEquals(label, state.label());
        assertEquals(printedOn, state.printedOn());
        assertNull(LIBRARY.getSwccgoCardBlueprint(state.currentId()).getTextState());
        return card;
    }

    /** Checks the text-state information and the exact game text, and that the current card has another text. */
    public static SwccgCardBlueprint info(String id, String label, LocalDate printedOn, String gameText) {
        SwccgCardBlueprint card = state(id, label, printedOn);
        assertEquals(gameText, card.getGameText());
        return card;
    }

    /** As {@link #info} for a site. */
    public static SwccgCardBlueprint siteInfo(String id, String label, LocalDate printedOn, String lightSideText, String darkSideText) {
        SwccgCardBlueprint card = state(id, label, printedOn);
        assertEquals(lightSideText, card.getLocationLightSideGameText());
        assertEquals(darkSideText, card.getLocationDarkSideGameText());
        SwccgCardBlueprint current = LIBRARY.getSwccgoCardBlueprint(TextState.currentIdOf(id));
        assertNotEquals(current.getLocationLightSideGameText() + current.getLocationDarkSideGameText(), lightSideText + darkSideText);
        return card;
    }

    public static boolean immune(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
    }

    /** Passes responses until a player has a phase or segment action to choose. */
    public static void settle(VirtualTableScenario scn) {
        for (int i = 0; i < 40; ++i) {
            String player = scn.GetDecidingPlayer();
            if (player == null)
                return;
            String text = scn.GetAwaitingDecision(player).getText().toLowerCase();
            if (text.contains("action to play or pass") || text.contains("action or pass"))
                return;
            scn.PlayerPass(player);
        }
    }

    /** Is this action of the card offered to its performing player now? */
    public static boolean offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    /** Is an action with this text offered to the player now (e.g. of a card that is not on table)? */
    public static boolean offered(VirtualTableScenario scn, String player, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionText")
                && scn.GetADParamAsList(player, "actionText").stream().anyMatch(action -> action.contains(text));
    }

    /** Is the player asked a question with this answer now? */
    public static boolean asked(VirtualTableScenario scn, String player, String answer) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionType() == AwaitingDecisionType.MULTIPLE_CHOICE
                && scn.GetADParamAsList(player, "results").stream().anyMatch(result -> result.contains(answer));
    }

    /** Takes the default choice (draw battle destiny, pay from Reserve Deck, first required choice, else pass) until done. */
    public static void stepUntil(VirtualTableScenario scn, BooleanSupplier done) {
        for (int i = 0; i < 80 && !done.getAsBoolean(); ++i)
            step(scn);
        assertTrue(scn.DescribeDecision(scn.GetDecidingPlayer()), done.getAsBoolean());
    }

    private static void step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        var decision = scn.GetAwaitingDecision(decider);
        String prompt = decision.getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (decision.getDecisionType() == AwaitingDecisionType.MULTIPLE_CHOICE) scn.PlayerDecided(decider, "0");
        else if (decision.getDecisionType() == AwaitingDecisionType.CARD_SELECTION && !scn.GetADParamAsList(decider, "min").getFirst().equals("0"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (decision.getDecisionType() == AwaitingDecisionType.ARBITRARY_CARDS && !scn.GetADParamAsList(decider, "min").getFirst().equals("0"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").get(scn.GetADParamAsList(decider, "selectable").indexOf("true")));
        else scn.PlayerPass(decider);
    }

    /** The pile or place the card is in (top of a pile counts as that pile). */
    public static Zone zone(PhysicalCardImpl card) {
        return GameUtils.getZoneFromZoneTop(card.getZone());
    }

    /** Puts a new copy of a card (e.g. an Objective, which would change the start of the game) on its owner's side of table. */
    public static PhysicalCardImpl onTable(VirtualTableScenario scn, String owner, String id) {
        var card = (PhysicalCardImpl) scn.gameState().createPhysicalCard(owner, VirtualTableScenario._cardLibrary, id);
        card.setObjectiveDeploymentComplete(true);
        scn.gameState().addCardToZone(card, Zone.SIDE_OF_TABLE, owner);
        return card;
    }

    /** Skips to that phase of the player's next (or current) turn, with exactly that much Force in the player's Force Pile. */
    public static void toPhase(VirtualTableScenario scn, String player, Phase phase, int force) {
        if (!player.equals(scn.GetCurrentPlayer()) || scn.GetCurrentPhase().ordinal() > Phase.CONTROL.ordinal())
            scn.SkipToNextTurn(player);
        scn.SkipToPhase(Phase.CONTROL);
        keepTestCardsOutOfForce(scn, player);
        scn.EnsureForcePile(player, force);
        scn.DrainForcePileTo(player, force);
        scn.SkipToPhase(phase);
        stepUntil(scn, () -> scn.GetDecidingPlayer().equals(player));
    }

    /** Moves the named cards of the scenario in Reserve Deck under it, below the filler cards. */
    private static void keepTestCardsOutOfForce(VirtualTableScenario scn, String player) {
        Map<String, Long> copies = scn.GetReserveDeck(player).stream()
                .collect(Collectors.groupingBy(card -> card.getBlueprintId(true), Collectors.counting()));
        for (var card : scn.GetReserveDeck(player).stream().toList()) {
            if (copies.get(card.getBlueprintId(true)) < 5)
                scn.MoveCardsToBottomOfOwnReserveDeck((PhysicalCardImpl) card);
        }
    }

    /** Lets both players pass until the player has a phase action to choose again. */
    public static void again(VirtualTableScenario scn, String player) {
        stepUntil(scn, () -> {
            var decision = scn.GetAwaitingDecision(player);
            return decision != null && decision.getText().toLowerCase().contains("action or pass");
        });
    }

    /** Is the player choosing cards now, and may this one be chosen? */
    public static boolean selectable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        var decision = scn.GetAwaitingDecision(player);
        if (decision == null || decision.getDecisionParameters().containsKey("actionId") || !decision.getDecisionParameters().containsKey("cardId")
                || !scn.HasCardChoiceAvailable(player, card))
            return false;
        if (!decision.getDecisionParameters().containsKey("selectable"))
            return true;
        var blueprints = scn.GetADParamAsList(player, "blueprintId");
        int index = blueprints.indexOf(card.getBlueprintId(true));
        return index >= 0 && scn.GetADParamAsList(player, "selectable").get(index).equals("true");
    }
}
