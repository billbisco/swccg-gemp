package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** He's All Yours, Bounty Hunter */
public class Card_5_144_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("pursuit", "5_37"); // Captive Pursuit
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                    put("rebel", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("boba", "5_91"); // Boba Fett
                    put("trooper", "1_194"); // Stormtrooper
                    put("vader", "1_168"); // Darth Vader
                    put("ig", "4_101"); // IG-88
                    put("card", "5_144"); // He's All Yours, Bounty Hunter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HesAllYoursBountyHunterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("He's All Yours, Bounty Hunter", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    /** Dark Side's move phase: Boba Fett escorts Luke, a stormtrooper is present with him. */
    private VirtualTableScenario GetMovePhase() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("boba"), scn.GetDSCard("trooper"), scn.GetLSCard("luke"), scn.GetLSCard("leia"));
        scn.CaptureCardWith(scn.GetDSCard("boba"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        return scn;
    }

    @Test
    public void HesAllYoursBountyHunterTransfersACaptiveToAnotherWarriorPresent() {
        var scn = GetMovePhase();
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSPlayLostInterruptAvailable(scn.GetDSCard("card")));
        scn.SkipToPhase(Phase.MOVE);
        scn.DSPlayLostInterrupt(scn.GetDSCard("card"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("boba")));
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("trooper"), scn.GetLSCard("luke")));
        assertTrue(scn.GetLSCard("luke").isCaptive());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
    }

    /** Only a captive that another character escorts can be transferred, not one the new escort already has. */
    @Test
    public void HesAllYoursBountyHunterOffersOnlyCaptivesOfAnotherEscort() {
        var scn = GetMovePhase();
        scn.CaptureCardWith(scn.GetDSCard("trooper"), scn.GetLSCard("leia"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.MOVE);
        scn.DSPlayLostInterrupt(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        scn.DSChooseCard(scn.GetDSCard("vader"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("luke"), scn.GetLSCard("leia")));
        scn.DSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("vader"), scn.GetLSCard("leia")));
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("boba"), scn.GetLSCard("luke")));
    }

    @Test
    public void HesAllYoursBountyHunterNeedsAnotherBountyHunterOrWarriorPresent() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("boba"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("trooper"));
        scn.CaptureCardWith(scn.GetDSCard("boba"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }
}
