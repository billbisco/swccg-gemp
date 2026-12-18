package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Light's Sense ("Cancel one Interrupt by drawing a destiny < ability of your highest-ability character on table") and
 * Alter ("Cancel one Effect ... by drawing a destiny < ability of your highest-ability character on table").
 * Obi-Wan Kenobi (ability 5) is Light's highest-ability character, so a destiny of 2 succeeds and a 6 fails.
 */
final class SenseAlter {
    private SenseAlter() {
    }

    static VirtualTableScenario scenario() {
        return PlaysTable.open(
                new HashMap<>() {{
                    put("sense", "1_109");
                    put("alter", "1_071");
                    put("sensecombo", "10_21");   // Sense & Recoil In Fear: its Sense half is the same text
                    put("altercombo", "10_1");    // Alter & Friendly Fire: its Alter half is the same text
                    put("obiwan", "1_021");
                    put("figrin", "1_009");   // something in Light's hand for Scanning Crew to look at
                    put("bith", "1_115");     // The Bith Shuffle: Light's own Interrupt
                    put("yarna", "6_059");    // Yarna d'al' Gargan: Light's own Effect
                }},
                new HashMap<>() {{
                    put("crew", "1_266");     // Scanning Crew: Dark's Interrupt
                    put("presence", "1_227"); // Presence Of The Force: Dark's Effect
                }});
    }

    private static void obiWanOnTable(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
    }

    /** Dark plays Scanning Crew; Light answers with Sense, drawing {@code destiny}. */
    static void lightSensesScanningCrew(VirtualTableScenario scn, int destiny) {
        lightSensesScanningCrew(scn, "sense", destiny);
    }

    /** Dark plays Scanning Crew; Light answers with {@code senseKey} (Sense or Sense &amp; Recoil In Fear), drawing {@code destiny}. */
    static void lightSensesScanningCrew(VirtualTableScenario scn, String senseKey, int destiny) {
        obiWanOnTable(scn);
        scn.MoveCardsToHand(scn.GetDSCard("crew"), scn.GetLSCard(senseKey), scn.GetLSCard("figrin"));
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PrepareLSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("crew"));
        scn.PassResponses("Use 1 Force");
        sense(scn, senseKey);
    }

    /** Light plays The Bith Shuffle and answers its own Interrupt with Sense, drawing {@code destiny}. */
    static void lightSensesItsOwnBithShuffle(VirtualTableScenario scn, int destiny) {
        lightSensesItsOwnBithShuffle(scn, "sense", destiny);
    }

    /** Light plays The Bith Shuffle and answers its own Interrupt with {@code senseKey}, drawing {@code destiny}. */
    static void lightSensesItsOwnBithShuffle(VirtualTableScenario scn, String senseKey, int destiny) {
        obiWanOnTable(scn);
        scn.MoveCardsToHand(scn.GetLSCard("bith"), scn.GetLSCard(senseKey));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayCard(scn.GetLSCard("bith"));
        scn.LSChooseCard(scn.GetTopOfDSReserveDeck());
        scn.DSPass();
        sense(scn, senseKey);
    }

    private static void sense(VirtualTableScenario scn, String senseKey) {
        scn.LSPlayCard(scn.GetLSCard(senseKey));
        scn.LSChooseCard(scn.GetLSCard("obiwan"));
        scn.PassAllResponses();
    }

    /** Light's Alter targets {@code effect} (already on table) in Light's deploy phase, drawing {@code destiny}. */
    static void lightAlters(VirtualTableScenario scn, PhysicalCardImpl effect, int destiny) {
        lightAlters(scn, "alter", effect, destiny);
    }

    /** Light's {@code alterKey} (Alter or Alter &amp; Friendly Fire) targets {@code effect} in Light's deploy phase, drawing {@code destiny}. */
    static void lightAlters(VirtualTableScenario scn, String alterKey, PhysicalCardImpl effect, int destiny) {
        obiWanOnTable(scn);
        scn.MoveCardsToHand(scn.GetLSCard(alterKey));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayCard(scn.GetLSCard(alterKey));
        scn.LSChooseCard(effect);
        scn.LSChooseCard(scn.GetLSCard("obiwan"));
        scn.PassAllResponsesUntil("Choose Deploy action or Pass");
    }

    /** Dark's Presence Of The Force on Dark's site; Light alters it. */
    static void lightAltersPresence(VirtualTableScenario scn, int destiny) {
        lightAltersPresence(scn, "alter", destiny);
    }

    /** Dark's Presence Of The Force on Dark's site; Light alters it with {@code alterKey}. */
    static void lightAltersPresence(VirtualTableScenario scn, String alterKey, int destiny) {
        var presence = scn.GetDSCard("presence");
        scn.AttachCardsTo(scn.GetDSStartingLocation(), presence);
        lightAlters(scn, alterKey, presence, destiny);
    }

    /** Light's Yarna d'al' Gargan on Light's side of table; Light alters it. */
    static void lightAltersYarna(VirtualTableScenario scn, int destiny) {
        lightAltersYarna(scn, "alter", destiny);
    }

    /** Light's Yarna d'al' Gargan on Light's side of table; Light alters it with {@code alterKey}. */
    static void lightAltersYarna(VirtualTableScenario scn, String alterKey, int destiny) {
        var yarna = scn.GetLSCard("yarna");
        scn.MoveCardsToLSSideOfTable(yarna);
        lightAlters(scn, alterKey, yarna, destiny);
    }

    /** A canceled card goes to its owner's Lost Pile, on top. */
    static void assertCanceled(PhysicalCardImpl card) {
        assertEquals(Zone.TOP_OF_LOST_PILE, card.getZone());
    }

    static void assertStillThere(PhysicalCardImpl card) {
        assertTrue(card.getZone().isInPlay());
    }

    static void assertZone(Zone zone, PhysicalCardImpl card) {
        assertEquals(zone, card.getZone());
    }
}
