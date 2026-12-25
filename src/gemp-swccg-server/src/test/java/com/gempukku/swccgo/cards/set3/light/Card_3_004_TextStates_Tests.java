package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Text states of Dack Ralter (3_4o; docs/legacy-versions.md "Text states").
 * As printed he adds to weapon destiny only aboard a starship (the errata: "anything he is aboard"), or aboard Rogue 1,
 * which the text names (adds 3); with Luke he adds 3 aboard a starship.
 */
public class Card_3_004_TextStates_Tests extends TextStateTestBase {
    @Test
    public void DackRalterPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of("card", "3_4o"), Map.of());
        var card = scn.GetLSCard("card");
        assertTextState(card, "3_4", "Printed",
                "If aboard a starship as a passenger, adds 1 to starship's weapon destiny draws (adds 3 if aboard Rogue 1 or with Luke).",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNIQUE, blueprint.getUniqueness());
        assertEquals(2, blueprint.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, blueprint.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(2, blueprint.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, blueprint.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(5, blueprint.getForfeit(), VirtualTableScenario.epsilon);
    }

    /** Weapon destiny this passenger adds for the ship or vehicle he is aboard. */
    private static float bonus(String id, String shipId, boolean withLuke) {
        var scn = ground(Map.of("passenger", id, "ship", shipId, "system", "2_65", "luke", "1_19"), Map.of());
        var ship = scn.GetLSCard("ship");
        var passenger = scn.GetLSCard("passenger");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.MoveCardsToLocation(shipId.startsWith("3_") ? scn.GetDSStartingLocation() : scn.GetLSCard("system"), ship);
        scn.BoardAsPassenger(ship, passenger);
        if (withLuke) {
            scn.BoardAsPilot(ship, scn.GetLSCard("luke"));
        }
        float total = 0;
        for (Modifier modifier : scn.game().getModifiersQuerying().getModifiers(scn.gameState(), ModifierType.EACH_WEAPON_DESTINY)) {
            if (modifier.getSource(scn.gameState()) != null && modifier.getSource(scn.gameState()).getCardId() == passenger.getCardId()) {
                total += modifier.getWeaponDestinyModifier(scn.gameState(), scn.game().getModifiersQuerying(), ship, ship, null, Collections.emptyList());
            }
        }
        return total;
    }

    @Test
    public void DackRalterPrintedAddsToWeaponDestinyAboardAStarshipOrRogue1Only() {
        // Y-wing 1_147, Snowspeeder 3_69, Rogue 1 3_66
        assertEquals(1, bonus("3_4o", "1_147", false), 0.01f);
        assertEquals(3, bonus("3_4o", "1_147", true), 0.01f);
        assertEquals(3, bonus("3_4o", "3_66", false), 0.01f);
        assertEquals(0, bonus("3_4o", "3_69", false), 0.01f);
        assertEquals(0, bonus("3_4o", "3_69", true), 0.01f);
        assertEquals(1, bonus("3_4", "3_69", false), 0.01f);
        assertEquals(3, bonus("3_4", "3_69", true), 0.01f);
    }
}
