package com.gempukku.swccgo.cards.set3.dark;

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

/** Electro-Rangefinder */
public class Card_3_095_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("generators", "3_61"); // Hoth: Main Power Generators (1st Marker)
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("target", "3_115"); // Target The Main Generator
                    put("perimeter", "3_144"); // Hoth: Defensive Perimeter (3rd Marker)
                    put("corridor", "3_146"); // Hoth: Echo Corridor
                    put("ridge", "3_149"); // Hoth: North Ridge (4th Marker)
                    put("plains", "3_148"); // Hoth: Ice Plains (5th Marker)
                    put("walker", "3_155"); // Blizzard 2
                    put("walker2", "3_154"); // Blizzard 1
                    put("cannon", "3_158"); // AT-AT Cannon
                    put("veers", "3_87"); // General Veers
                    put("trooper", "1_194"); // Stormtrooper
                    put("card", "3_95"); // Electro-Rangefinder
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ElectroRangefinderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Electro-Rangefinder", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(6, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    @Test
    public void ElectroRangefinderUsesTwoForceToDeployOnAnAtAtCannon() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("ridge"));
        scn.MoveCardsToLocation(scn.GetDSCard("ridge"), scn.GetDSCard("walker"));
        scn.AttachCardsTo(scn.GetDSCard("walker"), scn.GetDSCard("cannon"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("walker")));
        scn.DSChooseCard(scn.GetDSCard("cannon"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("cannon"), scn.GetDSCard("card")));
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    /** A battle two sites away from the walker: may its cannon fire? */
    private boolean FiresTwoSitesAway(boolean rangefinder) {
        var scn = GetScenario();
        scn.StartGame();
        for (String site : new String[] {"perimeter", "ridge", "plains"})
            scn.MoveLocationToTable(scn.GetDSCard(site));
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetDSCard("walker"));
        scn.BoardAsPilot(scn.GetDSCard("walker"), scn.GetDSCard("veers"));
        scn.AttachCardsTo(scn.GetDSCard("walker"), scn.GetDSCard("cannon"));
        if (rangefinder)
            scn.AttachCardsTo(scn.GetDSCard("cannon"), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("perimeter"), scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
        scn.DSActivateForceCheat(4);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetDSCard("perimeter"));
        if (!scn.DSCardActionAvailable(scn.GetDSCard("cannon"), "Fire"))
            return false;
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard("cannon"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        return scn.GetLSCard("luke").isHit();
    }

    @Test
    public void ElectroRangefinderLetsTheCannonFireAtTargetsTwoSitesAway() {
        assertFalse(FiresTwoSitesAway(false));
        assertTrue(FiresTwoSitesAway(true));
    }

    /** With General Veers at the Defensive Perimeter, a destiny of 3 gives a total of 3 + 1 + 3 + 1 = 8, which is not enough. */
    private boolean BlowsAwayGenerators(boolean rangefinder) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("generators"));
        scn.MoveLocationToTable(scn.GetDSCard("perimeter"));
        scn.MoveCardsToLocation(scn.GetDSCard("perimeter"), scn.GetDSCard("walker"));
        scn.BoardAsPilot(scn.GetDSCard("walker"), scn.GetDSCard("veers"));
        scn.AttachCardsTo(scn.GetDSCard("walker"), scn.GetDSCard("cannon"));
        if (rangefinder)
            scn.AttachCardsTo(scn.GetDSCard("cannon"), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("target"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(3);
        scn.DSPlayCard(scn.GetDSCard("target"), "Attempt to 'blow away' Main Power Generators");
        scn.DSChooseCard(scn.GetDSCard("cannon"));
        scn.DSChooseCard(scn.GetDSCard("veers"));
        scn.PassAllResponses();
        if (scn.AwaitingLSForceLossPayment())
            scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        return scn.GetLSCard("generators").isBlownAway();
    }

    @Test
    public void ElectroRangefinderAddsOneToTheTotalOfTargetTheMainGenerator() {
        assertFalse(BlowsAwayGenerators(false));
        assertTrue(BlowsAwayGenerators(true));
    }
}
