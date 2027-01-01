package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Helpers for text-state tests (docs/legacy-versions.md, "Text states"): an Anything Goes scenario, the text-state info
 * of a card, and playing on until a card's action is offered.
 */
public final class TextStateScenarios {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();

    private TextStateScenarios() {
    }

    /** The text state's blueprint, after checking its exact game text, label and dates. */
    public static SwccgCardBlueprint assertTextState(String id, String gameText, String label, String printedOn, String supersededOn) {
        SwccgCardBlueprint card = assertInfo(id, label, printedOn, supersededOn);
        assertEquals(id, gameText, card.getGameText());
        return card;
    }

    /** The same for a location. */
    public static SwccgCardBlueprint assertLocationTextState(String id, String darkText, String lightText, String label, String printedOn, String supersededOn) {
        SwccgCardBlueprint card = assertInfo(id, label, printedOn, supersededOn);
        assertEquals(id, darkText, card.getLocationDarkSideGameText());
        assertEquals(id, lightText, card.getLocationLightSideGameText());
        return card;
    }

    private static SwccgCardBlueprint assertInfo(String id, String label, String printedOn, String supersededOn) {
        SwccgCardBlueprint card = LIBRARY.getSwccgoCardBlueprint(id);
        assertNotNull(id, card);
        TextState state = card.getTextState();
        assertNotNull(id, state);
        assertEquals(TextState.currentIdOf(id), state.currentId());
        assertEquals(id, label, state.label());
        assertEquals(id, LocalDate.parse(printedOn), state.printedOn());
        assertEquals(id, LocalDate.parse(supersededOn), state.supersededOn());
        assertEquals(id, LIBRARY.getSwccgoCardBlueprint(state.currentId()).getTitle(), card.getTitle());
        return card;
    }

    public static VirtualTableScenario start(Map<String, String> light, Map<String, String> dark) {
        return start(light, dark, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation);
    }

    public static VirtualTableScenario start(Map<String, String> light, Map<String, String> dark, StartingSetup lightStart, StartingSetup darkStart) {
        var scn = new VirtualTableScenario(new HashMap<>(light), new HashMap<>(dark), 30, 30, lightStart, darkStart,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
        scn.StartGame();
        return scn;
    }

    /** Is the player being offered this card's action now? */
    public static boolean offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    /** Plays on (declining everything) until the player is offered this card's action, or until done. */
    public static boolean offeredBefore(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier done) {
        for (int i = 0; i < 120; ++i) {
            if (offered(scn, player, card, text))
                return true;
            if (done.getAsBoolean())
                return false;
            step(scn);
        }
        throw new AssertionError("Neither offered nor done");
    }

    public static void stepUntil(VirtualTableScenario scn, BooleanSupplier done) {
        for (int i = 0; i < 120 && !done.getAsBoolean(); ++i)
            step(scn);
        assertTrue(done.getAsBoolean());
    }

    /** One decision: draws battle destiny, pays with Reserve Deck cards or the first card that has to be chosen, passes the rest. */
    public static void step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        var parameters = scn.GetAwaitingDecision(decider).getDecisionParameters();
        if (prompt.contains("battle destiny?") || prompt.contains("still want to forfeit"))
            scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && parameters.get("actionId").length == 0)
            scn.PlayerPass(decider);
        else if (prompt.startsWith("Choose Activate action") && dark)
            scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action"))
            scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses"))
            scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark)
            scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle"))
            scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark)
            scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose"))
            scn.LSPayForceLossFromReserveDeck();
        else if ((prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
                || (parameters.containsKey("cardId") && parameters.containsKey("min") && !parameters.get("min")[0].equals("0")))
            scn.PlayerDecided(decider, parameters.get("cardId")[firstSelectable(parameters)]);
        else if (parameters.containsKey("results"))
            scn.PlayerDecided(decider, "0");
        else
            scn.PlayerPass(decider);
    }

    /** Is the card in this zone (the top card of a pile is in the pile)? */
    public static boolean isInZone(PhysicalCardImpl card, Zone zone) {
        return card.getZone() == zone || card.getZone().name().equals("TOP_OF_" + zone.name());
    }

    private static int firstSelectable(Map<String, String[]> parameters) {
        String[] selectable = parameters.get("selectable");
        for (int i = 0; selectable != null && i < selectable.length; ++i) {
            if (selectable[i].equals("true"))
                return i;
        }
        return 0;
    }

    /** Force the player used from the Force Pile while the action ran. */
    public static int forceUsed(VirtualTableScenario scn, String player, Runnable action) {
        boolean dark = player.equals(VirtualTableScenario.DS);
        int before = dark ? scn.GetDSForcePileCount() : scn.GetLSForcePileCount();
        action.run();
        return before - (dark ? scn.GetDSForcePileCount() : scn.GetLSForcePileCount());
    }
}
