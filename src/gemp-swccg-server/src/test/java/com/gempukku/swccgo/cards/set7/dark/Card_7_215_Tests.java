package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Womp Rat (7_215): "* Ferocity = destiny. Habitat: exterior planet sites. Ferocity +1 for each other womp rat at same
 * site. Lost if 'bullseyed' by Luke's T-16 Skyhopper present."
 * Luke's T-16 Skyhopper (102_4): "... May 'bullseye' one Womp Rat per turn. ..."
 * <p>
 * swccg-guild/work#1705: GEMP's Womp Rat looked for Luke's X-34 Landspeeder, so a rat bullseyed by the Skyhopper stayed.
 */
public class Card_7_215_Tests {

    private VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("t16", "102_4");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("rat", "7_215");
                    put("rat2", "7_215");
                    put("desert", "6_169");
                }},
                10, 10,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void WompRatBullseyedByLukesSkyhopperPresentIsLost() {
        var scn = table();
        var desert = scn.GetDSCard("desert");
        var t16 = scn.GetLSCard("t16");
        var rat = scn.GetDSCard("rat");
        scn.StartGame();
        scn.MoveLocationToTable(desert);
        scn.MoveCardsToLocation(desert, t16, rat);
        scn.BoardAsPilot(t16, scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);

        scn.LSUseCardAction(t16, "'Bullseye' a Womp Rat");
        scn.LSChooseCard(rat);
        scn.PassAllResponses();

        assertTrue(scn.GetDSLostPile().contains(rat));
        assertTrue(t16.getZone().isInPlay());
    }

    @Test
    public void OnlyTheBullseyedRatIsLostNotTheOtherRatAtTheSameSite() {
        var scn = table();
        var desert = scn.GetDSCard("desert");
        var t16 = scn.GetLSCard("t16");
        var rat = scn.GetDSCard("rat");
        var rat2 = scn.GetDSCard("rat2");
        scn.StartGame();
        scn.MoveLocationToTable(desert);
        scn.MoveCardsToLocation(desert, t16, rat, rat2);
        scn.BoardAsPilot(t16, scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);

        scn.LSUseCardAction(t16, "'Bullseye' a Womp Rat");
        scn.LSChooseCard(rat);
        scn.PassAllResponses();

        assertTrue(scn.GetDSLostPile().contains(rat));
        assertTrue("near miss: the rat not bullseyed stays", rat2.getZone().isInPlay());
    }

    @Test
    public void SkyhopperAtAnotherSiteCannotBullseyeTheRat() {
        var scn = table();
        var desert = scn.GetDSCard("desert");
        var t16 = scn.GetLSCard("t16");
        var rat = scn.GetDSCard("rat");
        scn.StartGame();
        scn.MoveLocationToTable(desert);
        scn.MoveCardsToLocation(desert, rat);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), t16);
        scn.BoardAsPilot(t16, scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);

        assertFalse(scn.LSCardActionAvailable(t16, "'Bullseye'"));
        assertTrue(rat.getZone().isInPlay());
    }
}
