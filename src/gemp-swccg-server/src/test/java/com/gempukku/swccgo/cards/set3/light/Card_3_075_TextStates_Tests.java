package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Text states of Golan Laser Battery (3_75o; docs/legacy-versions.md "Text states").
 * As printed it targets only vehicles and characters (no creatures); a character is hit if destiny +2 > ability
 * (FireWeaponActionBuilder.characterDefenseValueIsAbility). "Cannot be moved" is the rule for artillery weapons.
 */
public class Card_3_075_TextStates_Tests extends TextStateTestBase {
    @Test
    public void GolanLaserBatteryPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of("card", "3_75o"), Map.of());
        var card = scn.GetLSCard("card");
        assertTextState(card, "3_75", "Printed",
                "Deploy on any exterior planet site. Cannot be moved. Your warrior present may target at same or adjacent site using 2 Force. Draw destiny. Vehicle hit if destiny > armor or maneuver. Character hit if destiny +2 > ability.",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNRESTRICTED, blueprint.getUniqueness());
        assertEquals(4, blueprint.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(3, blueprint.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, blueprint.getForfeit(), VirtualTableScenario.epsilon);
    }

    /** A Rebel Trooper fires the Golan Laser Battery at Boba Fett (ability 2, armor 5): destiny 1 + 2. */
    private static VirtualTableScenario fire(String id) {
        var scn = ground(Map.of("golan", id, "eg4", "3_8"), Map.of("boba", "105_4"));
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSFiller(1), scn.GetLSCard("eg4"), scn.GetDSCard("boba"));
        scn.AttachCardsTo(site, scn.GetLSCard("golan"));
        scn.LSActivateForceCheat(4);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(1);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("golan"), "Fire");
        if (scn.LSHasCardChoiceAvailable(scn.GetLSFiller(1))) {
            scn.LSChooseCard(scn.GetLSFiller(1));
        }
        scn.LSChooseCard(scn.GetDSCard("boba"));
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void GolanLaserBatteryPrintedHitsCharactersByAbility() {
        assertTrue(fire("3_75o").GetDSCard("boba").isHit());
        assertFalse(fire("3_75").GetDSCard("boba").isHit());
    }

    @Test
    public void GolanLaserBatteryPrintedTargetsNoCreatures() {
        for (String id : List.of("3_75o", "3_75")) {
            var scn = ground(Map.of("golan", id, "eg4", "3_8"), Map.of("bubo", "6_138"));
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetLSFiller(1), scn.GetLSCard("eg4"));
            scn.AttachCardsTo(site, scn.GetLSCard("golan"));
            scn.LSActivateForceCheat(4);
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.MoveCardsToLocation(site, scn.GetDSCard("bubo"));
            scn.PassDeployActions();
            scn.PassAllResponses();
            scn.LSUseCardAction(site, "Initiate attack on creature");
            scn.PassAllResponses();
            assertTrue(scn.AwaitingLSWeaponsSegmentActions());
            assertEquals(id.equals("3_75"), lightMay(scn, scn.GetLSCard("golan"), "Fire"));
        }
    }
}
