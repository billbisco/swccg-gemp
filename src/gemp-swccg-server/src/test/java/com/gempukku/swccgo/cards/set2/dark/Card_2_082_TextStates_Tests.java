package com.gempukku.swccgo.cards.set2.dark;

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
 * Text states of Advosze (2_82o; docs/legacy-versions.md "Text states").
 * As printed he adds 2 only to power of a starship he pilots (the errata: "anything he pilots"), and the limit is one
 * Advosze per site or starship, not per location (two aboard different starships at a system are allowed).
 */
public class Card_2_082_TextStates_Tests extends TextStateTestBase {
    @Test
    public void AdvoszePrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of(), Map.of("card", "2_82o"));
        var card = scn.GetDSCard("card");
        assertTextState(card, "2_82", "Printed",
                "Whenever you deploy a weapon or device from your hand at same location, immediately activate 1 Force as a 'kickback.' Adds 2 to power of any starship he pilots. Limit of one Advosze per site or starship.",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.RESTRICTED_3, blueprint.getUniqueness());
        assertEquals(2, blueprint.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(3, blueprint.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(2, blueprint.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, blueprint.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, blueprint.getForfeit(), VirtualTableScenario.epsilon);
    }

    private static VirtualTableScenario twoAdvosze(String id) {
        var scn = space(Map.of(), Map.of("advosze", id, "advosze2", id, "destroyer", "1_302", "destroyer2", "1_302", "vehicle", "3_157", "site", "1_290"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("site"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("destroyer"), scn.GetDSCard("destroyer2"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("advosze"));
        scn.MoveCardsToDSHand(scn.GetDSCard("advosze2"));
        scn.DSActivateForceCheat(6);
        scn.SkipToDSTurn(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void AdvoszePrintedLimitIsPerStarshipNotPerSystem() {
        var scn = twoAdvosze("2_82o");
        var advosze2 = scn.GetDSCard("advosze2");
        assertTrue(scn.DSDeployAvailable(advosze2));
        scn.DSDeployCard(advosze2);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("destroyer2")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("destroyer")));
        scn.DSChooseCard(scn.GetDSCard("destroyer2"));
        if (scn.DSDecisionAvailable("capacity slot")) {
            scn.DSChoose("Pilot");
        }
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(scn.GetDSCard("destroyer2"), advosze2));
        assertTrue(scn.IsAboard(scn.GetDSCard("destroyer"), scn.GetDSCard("advosze")));
    }

    @Test
    public void AdvoszeLimitIsPerLocation() {
        var scn = twoAdvosze("2_82");
        scn.DSDeployCard(scn.GetDSCard("advosze2"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("destroyer2")));
    }

    @Test
    public void AdvoszePrintedLimitIsOnePerSite() {
        var scn = twoAdvosze("2_82o");
        scn.MoveCardsToLocation(scn.GetDSCard("site"), scn.GetDSCard("advosze"));
        scn.DSDeployCard(scn.GetDSCard("advosze2"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("site")));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("destroyer")));
    }

    @Test
    public void AdvoszePrintedAddsTwoToPowerOfStarshipsHePilotsOnly() {
        for (String id : List.of("2_82o", "2_82")) {
            assertEquals(10, twoAdvosze(id).GetPower(twoAdvosze(id).GetDSCard("destroyer")));
            var scn = ground(Map.of(), Map.of("advosze", id, "vehicle", "3_157"));
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vehicle"));
            scn.BoardAsPilot(scn.GetDSCard("vehicle"), scn.GetDSCard("advosze"));
            assertEquals(id.equals("2_82o") ? 6 : 8, scn.GetPower(scn.GetDSCard("vehicle")));
        }
    }
}
