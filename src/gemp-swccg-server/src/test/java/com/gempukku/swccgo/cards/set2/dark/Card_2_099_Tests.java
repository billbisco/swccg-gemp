package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** R2-Q2 (Artoo-Kyootoo) */
public class Card_2_099_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("falcon", "109_10"); // Dengar In Punishing One
                    put("boba", "1_180"); // Imperial Pilot
                    put("card", "2_99"); // R2-Q2 (Artoo-Kyootoo)
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void R2Q2ArtooKyootooStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("R2-Q2 (Artoo-Kyootoo)", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    @Test
    public void R2Q2ArtooKyootooAddsOneToPowerManeuverAndHyperspeedOfAStarfighter() {
        var scn = GetScenario();
        scn.StartGame();
        var ship = scn.GetDSCard("falcon");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), ship);
        int power = scn.GetPower(ship), maneuver = scn.GetManeuver(ship), hyperspeed = scn.GetHyperspeed(ship);
        scn.BoardAsPassenger(ship, scn.GetDSCard("card"));
        assertEquals(power + 1, scn.GetPower(ship));
        assertEquals(maneuver + 1, scn.GetManeuver(ship));
        assertEquals(hyperspeed + 1, scn.GetHyperspeed(ship));
    }

    /** The Chasm Walkway has a Scomp link. */
    @Test
    public void R2Q2ArtooKyootooPeeksAtThreeCardsInYourDrawPhaseAtAScompLink() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        scn.SkipToPhase(Phase.DRAW);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(3, scn.DSGetBPChoices().size());
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }
}
