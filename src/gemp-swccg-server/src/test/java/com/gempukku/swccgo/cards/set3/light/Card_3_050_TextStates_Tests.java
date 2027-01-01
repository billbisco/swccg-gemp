package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.ArmorModifier;
import java.time.LocalDate;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Text states of Under Attack (3_50o; docs/legacy-versions.md "Text states").
 * As printed the vehicle and your warrior need only be at the same site, so your warrior may be aboard a vehicle (the errata:
 * "present with").
 */
public class Card_3_050_TextStates_Tests extends TextStateTestBase {
    @Test
    public void UnderAttackPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of("card", "3_50o"), Map.of());
        var card = scn.GetLSCard("card");
        assertTextState(card, "3_50", "Printed",
                "During your control phase, target a vehicle with armor at same site as one of your warriors. Draw destiny. If warrior has a Concussion Grenade or a lightsaber, add 3 to destiny draw (7 if both). Vehicle (and grenade) lost if total destiny > armor.",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNRESTRICTED, blueprint.getUniqueness());
        assertEquals(6, blueprint.getDestiny(), VirtualTableScenario.epsilon);
    }

    /** The only warrior at the AT-AT's site is aboard an enclosed Snowspeeder. */
    private static VirtualTableScenario atAt(String id) {
        var scn = ground(Map.of("attack", id, "speeder", "3_69", "warrior", "1_28"), Map.of("walker", "3_157"));
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("speeder"), scn.GetDSCard("walker"));
        scn.BoardAsPassenger(scn.GetLSCard("speeder"), scn.GetLSCard("warrior"));
        scn.MoveCardsToLSHand(scn.GetLSCard("attack"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void UnderAttackPrintedLetsAWarriorAboardAVehicleTakePart() {
        var scn = atAt("3_50o");
        // Two draws are not needed: 7 is not more than armor 7
        scn.ApplyAdHocModifier(new ArmorModifier(scn.GetDSCard("walker"), scn.GetDSCard("walker"), -1));
        scn.PrepareLSDestiny(7);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("attack")));
        scn.LSPlayCard(scn.GetLSCard("attack"));
        scn.LSChooseCard(scn.GetDSCard("walker"));
        scn.LSChooseCard(scn.GetLSCard("warrior"));
        scn.PassAllResponses();
        assertTrue(lost(scn.GetDSCard("walker")));
    }

    @Test
    public void UnderAttackNeedsAWarriorPresentWithTheVehicle() {
        var scn = atAt("3_50");
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("attack")));
    }
}
