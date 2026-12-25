package com.gempukku.swccgo.cards.set111.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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
import static org.junit.Assert.assertTrue;

/** Artoo-Detoo In Red 5 */
public class Card_111_002_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("han", "1_11"); // Han Solo
                    put("wedge", "2_23"); // Wedge Antilles
                    put("card", "111_2"); // Artoo-Detoo In Red 5
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ArtooDetooInRed5StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Artoo-Detoo In Red 5", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(5, card.getForfeit(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getManeuver(), VirtualTableScenario.epsilon);
        assertEquals(5, card.getHyperspeed(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.NAV_COMPUTER);
            add(Icon.PREMIUM);
            add(Icon.SCOMP_LINK);
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RED_SQUADRON);
        }});
    }

    @Test
    public void ArtooDetooInRed5HasTwoDestinyNumbers() {
        var card = GetScenario().GetLSCard("card").getBlueprint();
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(7, card.getAlternateDestiny(), VirtualTableScenario.epsilon);
    }

    /** Printed power 3, maneuver 4, hyperspeed 5; the permanent R2-D2 adds 2 to each. */
    @Test
    public void ArtooDetooInRed5PermanentR2D2AddsTwoToPowerManeuverAndHyperspeed() {
        var scn = GetScenario();
        scn.StartGame();
        var ship = scn.GetLSCard("card");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), ship);
        scn.BoardAsPilot(ship, scn.GetLSCard("wedge"));
        assertEquals(6, scn.GetManeuver(ship));
        assertEquals(7, scn.GetHyperspeed(ship));
        assertTrue(scn.GetPower(ship) >= 5);
    }

    @Test
    public void ArtooDetooInRed5LukeOfAbilityLessThanFiveDeploysFreeAboard() {
        var scn = GetScenario();
        scn.StartGame();
        var ship = scn.GetLSCard("card");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), ship);
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"), scn.GetLSCard("han"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(1);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("han")));
        scn.LSDeployCard(scn.GetLSCard("luke"));
        scn.LSChooseCard(ship);
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(ship, scn.GetLSCard("luke")));
        assertEquals(1, scn.GetLSForcePileCount());
    }

    @Test
    public void ArtooDetooInRed5IsImmuneToAttritionLessThanFiveOnlyWhenLukePilots() {
        for (String pilot : new String[]{"luke", "wedge"}) {
            var scn = GetScenario();
            scn.StartGame();
            var ship = scn.GetLSCard("card");
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), ship);
            scn.BoardAsPilot(ship, scn.GetLSCard(pilot));
            assertEquals(pilot, pilot.equals("luke") ? 5 : 0,
                    scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), ship), VirtualTableScenario.epsilon);
        }
    }
}
