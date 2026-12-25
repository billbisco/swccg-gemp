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

/**
 * Text states of Hypo (2_112o; docs/legacy-versions.md "Text states").
 * As printed it needs a captive present with the IT-O (imprisoned captives came with the errata: "or with an imprisoned
 * captive"), and the added Force drain may be anywhere ("Increase Force drain by 1"; the errata: "where present").
 */
public class Card_2_112_TextStates_Tests extends TextStateTestBase {
    @Test
    public void HypoPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of(), Map.of("card", "2_112o"));
        var card = scn.GetDSCard("card");
        assertTextState(card, "2_112", "Printed",
                "Deploy on IT-O. If present with a captive during your control phase: You may ask one yes-or-no question about the cards in opponent's hand. Opponent must tell the truth or refuse to answer by losing 1 Force. OR Increase Force drain by 1.",
                LocalDate.of(1996, 7, 1), LocalDate.of(2013, 4, 16));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNRESTRICTED, blueprint.getUniqueness());
        assertEquals(5, blueprint.getDestiny(), VirtualTableScenario.epsilon);
    }

    private static VirtualTableScenario hypo(String id) {
        var scn = ground(Map.of("captive", "1_19"), Map.of("ito", "2_93", "hypo", id, "guard", "1_194", "escort", "1_194", "farm", "1_294", "prison", "1_284"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("farm"));
        scn.MoveLocationToTable(scn.GetDSCard("prison"));
        scn.AttachCardsTo(scn.GetDSCard("ito"), scn.GetDSCard("hypo"));
        return scn;
    }

    @Test
    public void HypoPrintedDoesNotCountAnImprisonedCaptive() {
        for (String id : List.of("2_112o", "2_112")) {
            var scn = hypo(id);
            var prison = scn.GetDSCard("prison");
            scn.MoveCardsToLocation(prison, scn.GetDSCard("ito"), scn.GetDSCard("guard"));
            scn.gameState().imprisonCharacter(scn.game(), scn.GetLSCard("captive"), prison);
            scn.MoveCardsToLSHand(scn.GetLSFiller(1));
            scn.SkipToDSTurn(Phase.CONTROL);
            assertEquals(id.equals("2_112"), darkMay(scn, scn.GetDSCard("hypo"), "Ask yes-or-no question"));
        }
    }

    @Test
    public void HypoPrintedMayIncreaseAForceDrainAnywhere() {
        for (String id : List.of("2_112o", "2_112")) {
            boolean printed = id.equals("2_112o");
            var scn = hypo(id);
            var farm = scn.GetDSCard("farm");
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("ito"), scn.GetDSCard("escort"));
            scn.CaptureCardWith(scn.GetDSCard("escort"), scn.GetLSCard("captive"));
            scn.MoveCardsToLocation(farm, scn.GetDSCard("guard"));
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.DSForceDrainAt(farm);
            scn.LSPass();
            assertEquals(printed, darkMay(scn, scn.GetDSCard("hypo"), "Add 1 to Force drain"));
            if (printed) {
                scn.DSUseCardAction(scn.GetDSCard("hypo"), "Add 1 to Force drain");
                scn.PassAllResponses();
                scn.PassForceDrainStartResponses();
                assertEquals(3, scn.GetForceDrainTotal());
            }
        }
    }
}
