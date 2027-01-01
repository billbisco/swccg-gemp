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
 * Text states of Rogue Gunner (3_17o; docs/legacy-versions.md "Text states").
 * As printed he adds to weapon destiny only aboard a starship (the errata: "anything he is aboard").
 */
public class Card_3_017_TextStates_Tests extends TextStateTestBase {
    @Test
    public void RogueGunnerPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of("card", "3_17o"), Map.of());
        var card = scn.GetLSCard("card");
        assertTextState(card, "3_17", "Printed",
                "If aboard a starship as a passenger, adds 1 to starship's weapon destiny draws.",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNRESTRICTED, blueprint.getUniqueness());
        assertEquals(1, blueprint.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(1, blueprint.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(1, blueprint.getPower(), VirtualTableScenario.epsilon);
        assertEquals(1, blueprint.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(1, blueprint.getForfeit(), VirtualTableScenario.epsilon);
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
    public void RogueGunnerPrintedAddsToWeaponDestinyAboardAStarshipOnly() {
        assertEquals(1, bonus("3_17o", "1_147", false), 0.01f);
        assertEquals(0, bonus("3_17o", "3_69", false), 0.01f);
        assertEquals(1, bonus("3_17", "3_69", false), 0.01f);
    }
}
