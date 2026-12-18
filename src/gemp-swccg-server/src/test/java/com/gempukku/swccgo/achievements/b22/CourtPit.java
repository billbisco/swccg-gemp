package com.gempukku.swccgo.achievements.b22;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Court Of The Vile Gangster / I Shall Enjoy Watching You Die, flipped and flipped back through their own text.
 * <ul>
 *   <li>Front: "Flip this card if you have two captives (or a captive of ability &gt; 2) at any Jabba's Palace
 *   site(s)." Luke Skywalker (ability 4) is a captive of a Stormtrooper in the Audience Chamber.</li>
 *   <li>Back: "Captives targeted by trap door are immediately relocated to Rancor Pit (do not draw destiny) ...
 *   Opponent loses Force equal to forfeit value of each opponent's character eaten by a Rancor or Sarlacc (place that
 *   character out of play). Flip this card if you have no captives at Tatooine sites and opponent has no character at
 *   same site as Rancor."</li>
 *   <li>Trap Door (6_159): "If you have no characters at Rancor Pit at the end of your deploy phase, target a character
 *   (even a captive) at Audience Chamber ... target relocated to Rancor Pit, and, if captive, released".</li>
 *   <li>Rancor (6_139): ferocity 8 + destiny.</li>
 * </ul>
 * The objective starts outside the deck and is put on the table with its deploy text done.
 */
final class CourtPit {
    private CourtPit() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("audience", "6_162"); // Jabba's Palace: Audience Chamber
                    put("pit", "6_166"); // Jabba's Palace: Rancor Pit
                    put("rancor", "6_139"); // Rancor
                    put("trapDoor", "6_159"); // Trap Door
                }},
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                new StartingSetup() {
                    @Override
                    public HashMap<String, String> Cards() {
                        var cards = new HashMap<String, String>();
                        cards.put("objective", "110_6"); // Court Of The Vile Gangster / I Shall Enjoy Watching You Die
                        return cards;
                    }

                    @Override
                    public void Setup(VirtualTableScenario scn) {
                    }
                },
                VirtualTableScenario.Open
        );
    }

    /**
     * The objective, the Audience Chamber and the Rancor Pit on table; a Stormtrooper holds Luke captive in the Audience
     * Chamber; Trap Door in Dark's hand; {@code rancor}: the Rancor is in the Rancor Pit; {@code secondCaptive}: a
     * second Stormtrooper holds a Rebel Trooper captive there too. At the next phase change the objective flips to
     * I Shall Enjoy Watching You Die.
     */
    static void setUp(VirtualTableScenario scn, boolean rancor, boolean secondCaptive) {
        var objective = scn.GetDSCard("objective");
        objective.setObjectiveDeploymentComplete(true);
        scn.MoveCardsToSideOfTable(objective);
        var audience = scn.GetDSCard("audience");
        var pit = scn.GetDSCard("pit");
        scn.MoveLocationToTable(audience);
        scn.MoveLocationToTable(pit);
        scn.MoveCardsToLocation(audience, scn.GetDSFiller(1), scn.GetLSCard("luke"));
        scn.CaptureCardWith(scn.GetDSFiller(1), scn.GetLSCard("luke"));
        if (secondCaptive) {
            scn.MoveCardsToLocation(audience, scn.GetDSFiller(2), scn.GetLSFiller(1));
            scn.CaptureCardWith(scn.GetDSFiller(2), scn.GetLSFiller(1));
        }
        if (rancor)
            scn.MoveCardsToLocation(pit, scn.GetDSCard("rancor"));
        scn.MoveCardsToDSHand(scn.GetDSCard("trapDoor"));
        assertFalse(objective.isFlipped());
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(objective.isFlipped());
    }

    /** At the end of Dark's deploy phase Trap Door targets captive Luke: he is relocated to the Rancor Pit and released. */
    static void trapDoor(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPass();
        scn.LSPass();
        scn.DSPlayCard(scn.GetDSCard("trapDoor"));
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertFalse(luke.isCaptive());
        assertTrue(scn.CardsAtLocation(scn.GetDSCard("pit"), luke));
    }

    static PhysicalCardImpl objective(VirtualTableScenario scn) {
        return scn.GetDSCard("objective");
    }

    /**
     * In Dark's battle phase the Rancor attacks Luke in the Rancor Pit: ferocity 8 + 3 = 11 against Luke's power 3.
     * Luke is defeated and eaten; I Shall Enjoy Watching You Die makes Light lose 7 Force (Luke's forfeit) and places
     * him out of play.
     */
    static void rancorEatsLuke(VirtualTableScenario scn) {
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(3);
        scn.DSUseCardAction(scn.GetDSCard("rancor"), "Initiate attack");
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw 1 destiny?");
        scn.LSChooseNo();
        scn.PassResponses();
        scn.DSExpectDecision("just eaten by");
        scn.DSChooseAction("Make Light Side Player lose 7 Force");
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponsesUntil("Choose Battle action");
    }
}
