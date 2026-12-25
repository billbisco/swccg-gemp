package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.time.LocalDate;
import java.util.Map;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Text states of Double Agent (2_48o; docs/legacy-versions.md "Text states").
 * As printed the Tonnika Sisters cross over wherever they are at a site, also aboard a vehicle or starship (the errata:
 * "present at a site"). "Lost if destiny > 0" when Undercover is the errata's "add 2 ... > 2".
 */
public class Card_2_048_TextStates_Tests extends TextStateTestBase {
    @Test
    public void DoubleAgentPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of("card", "2_48o"), Map.of());
        var card = scn.GetLSCard("card");
        assertTextState(card, "2_48", "Printed",
                "If both players have a spy at the same site, draw destiny. Opponent's spy is lost if destiny > 2. If spy is Undercover, it is lost if destiny > 0. OR Tonnika Sisters cross to your side. Use as your own.",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNRESTRICTED, blueprint.getUniqueness());
        assertEquals(6, blueprint.getDestiny(), VirtualTableScenario.epsilon);
    }

    /** The Tonnika Sisters ride in a Sandcrawler at the Marketplace. */
    private static VirtualTableScenario sistersInSandcrawler(String id) {
        var scn = ground(Map.of("agent", id), Map.of("sisters", "1_195", "sandcrawler", "1_309"));
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("sandcrawler"));
        scn.BoardAsPassenger(scn.GetDSCard("sandcrawler"), scn.GetDSCard("sisters"));
        scn.MoveCardsToLSHand(scn.GetLSCard("agent"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void DoubleAgentPrintedConvertsTonnikaSistersAboardAVehicle() {
        var scn = sistersInSandcrawler("2_48o");
        var sisters = scn.GetDSCard("sisters");
        assertTrue(lightMay(scn, scn.GetLSCard("agent"), "Convert"));
        scn.LSPlayCard(scn.GetLSCard("agent"), "Convert");
        scn.LSChooseCard(sisters);
        scn.PassAllResponses();
        assertEquals(scn.LS, sisters.getOwner());
        assertAtLocation(scn.GetDSStartingLocation(), sisters);
    }

    @Test
    public void DoubleAgentConvertsTonnikaSistersOnlyWhenPresentAtASite() {
        var scn = sistersInSandcrawler("2_48");
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(lightMay(scn, scn.GetLSCard("agent"), "Convert"));
    }
}
