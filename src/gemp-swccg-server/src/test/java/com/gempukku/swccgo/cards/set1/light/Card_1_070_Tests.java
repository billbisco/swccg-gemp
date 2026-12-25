package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.cards.ResponseSteps;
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
import static org.junit.Assert.assertTrue;

/** A Few Maneuvers */
public class Card_1_070_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("luke", "1_19"); // Luke Skywalker
                    put("gold", "1_141"); // Gold 1
                    put("card", "1_70"); // A Few Maneuvers
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                    put("pilot", "1_180"); // Imperial Pilot
                    put("isd", "1_302"); // Imperial-Class Star Destroyer
                    put("cannon", "2_158"); // Enhanced TIE Laser Cannon
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AFewManeuversStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("A Few Maneuvers", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(6, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    @Test
    public void AFewManeuversAddsTwoToHyperspeedAndManeuverForTheRestOfTheTurn() {
        var scn = GetScenario();
        scn.StartGame();
        var ship = scn.GetLSCard("xwing");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), ship, scn.GetDSCard("isd"));
        scn.BoardAsPilot(ship, scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int hyperspeed = scn.GetHyperspeed(ship), maneuver = scn.GetManeuver(ship);
        scn.LSPlayCard(scn.GetLSCard("card"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("isd")));
        scn.LSChooseCard(ship);
        scn.PassAllResponses();
        assertEquals(hyperspeed + 2, scn.GetHyperspeed(ship));
        assertEquals(maneuver + 2, scn.GetManeuver(ship));
        scn.SkipToPhase(Phase.DRAW);
        assertEquals(maneuver + 2, scn.GetManeuver(ship));
        scn.SkipToDSTurn();
        assertEquals(hyperspeed, scn.GetHyperspeed(ship));
        assertEquals(maneuver, scn.GetManeuver(ship));
    }

    /**
     * "Any starfighter" must have both values: a starship without hyperdrive has an undefined hyperspeed, which cannot be changed,
     * and an unpiloted one cannot use maneuver or hyperspeed (Players Committee Advanced Rulebook, "Implied Target Rule").
     */
    @Test
    public void AFewManeuversNeedsAPilotedStarfighterWithHyperspeed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("gold"), scn.GetDSCard("tie"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
        scn.BoardAsPilot(scn.GetLSCard("gold"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("gold")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("tie")));
    }

    /** Played right after the destiny draw that targets the X-wing's defense value: the shot misses after all. */
    @Test
    public void AFewManeuversMayChangeTheResultOfADestinyJustDrawn() {
        assertTrue(FireAtXwing(false));
        assertFalse(FireAtXwing(true));
    }

    private boolean FireAtXwing(boolean play) {
        var scn = GetScenario();
        scn.StartGame();
        var system = scn.GetLSStartingLocation();
        var ship = scn.GetLSCard("xwing");
        scn.MoveCardsToLocation(system, ship, scn.GetDSCard("tie"));
        scn.BoardAsPilot(ship, scn.GetLSCard("luke"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("pilot"));
        scn.AttachCardsTo(scn.GetDSCard("tie"), scn.GetDSCard("cannon"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(5);
        scn.DSInitiateBattle(system);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(scn.GetDSCard("cannon"));
        scn.DSChooseCard(ship);
        if (play) {
            ResponseSteps.passUntilOffered(scn, scn.GetLSCard("card"));
            scn.LSPlayCard(scn.GetLSCard("card"));
            scn.LSChooseCard(ship);
        }
        scn.PassAllResponses();
        return ship.isHit();
    }
}
