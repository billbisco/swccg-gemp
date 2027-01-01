package com.gempukku.swccgo.cards.set214.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.filters.Filters;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 214_19 against the current card. */
public class Card_214_019_TextStates_Tests {
    @Test
    public void EndorChiefChirpasHutPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards("card", "214_19o"), cards());
        var card = scn.GetLSCard("card").getBlueprint();
        assertTextState(card, "214_19", "Printed", LocalDate.of(2021, 3, 18),
                null);
        assertEquals("You may not generate more than 2 Force at non-battlegrounds. Ewoks deploy -2 here.", card.getLocationLightSideGameText());
        assertEquals("Force generation here may not be prevented by Objectives.", card.getLocationDarkSideGameText());
        assertEquals(0, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(2, card.getIconCount(Icon.LIGHT_FORCE));
        assertTrue(card.hasVirtualSuffix());
    }

    @Test
    public void EndorChiefChirpasHutPrintedDeploysWithoutADeathStarIIObjective() {
        for (String id : new String[]{"214_19o", "214_19"}) {
            var scn = started(cards("hut", id), cards());
            scn.MoveCardsToHand(scn.GetLSCard("hut"));
            stepTo(scn, LS, Phase.DEPLOY);
            assertEquals(id.equals("214_19o"), scn.LSCardPlayAvailable(scn.GetLSCard("hut")));
        }
    }

    @Test
    public void EndorChiefChirpasHutPrintedMakesEwoksDeployForTwoLess() {
        var scn = started(cards("hut", "214_19o", "ewok", "210_22"), cards());
        scn.MoveLocationToTable(scn.GetLSCard("hut"));
        scn.MoveCardsToHand(scn.GetLSCard("ewok"));
        ready(scn, LS, 3, Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("ewok"));
        choose(scn, LS, scn.GetLSCard("hut"));
        settle(scn);
        assertAtLocation(scn.GetLSCard("hut"), scn.GetLSCard("ewok"));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void EndorChiefChirpasHutPrintedLimitsYourForceGenerationAtNonBattlegrounds() {
        for (String id : new String[]{"214_19o", "214_19"}) {
            // Yoda's Hut: two Light Side icons, no battleground
            var scn = started(cards("hut", id, "yodasHut", "4_89"), cards());
            var yodasHut = scn.GetLSCard("yodasHut");
            scn.MoveLocationToTable(scn.GetLSCard("hut"));
            scn.MoveLocationToTable(yodasHut);
            scn.ApplyAdHocModifier(new com.gempukku.swccgo.logic.modifiers.ForceGenerationModifier(yodasHut, Filters.or(yodasHut, scn.GetLSStartingLocation()), 3, LS));
            var modifiers = scn.game().getModifiersQuerying();
            assertEquals(id.equals("214_19o") ? 2 : 5, modifiers.getForceGenerationFromLocation(scn.gameState(), yodasHut, LS), 0.01);
            // Not at a battleground
            assertTrue(modifiers.getForceGenerationFromLocation(scn.gameState(), scn.GetLSStartingLocation(), LS) > 3);
        }
    }

    @Test
    public void EndorChiefChirpasHutPrintedForceGenerationMayNotBePreventedByObjectives() {
        for (String id : new String[]{"214_19o", "214_19"}) {
            var scn = table(cards("hut", id), cards(), StartingSetup.DefaultLSGroundLocation, StartingSetup.BHBMObjective);
            scn.StartGame();
            var hut = scn.GetLSCard("hut");
            scn.MoveLocationToTable(hut);
            var modifiers = scn.game().getModifiersQuerying();
            assertEquals(id.equals("214_19o"), modifiers.isImmuneToForceGenerationCancel(scn.gameState(), LS, hut, scn.GetDSCard("bhbm")));
        }
    }
}
