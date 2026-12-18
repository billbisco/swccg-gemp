package com.gempukku.swccgo.achievements.b17;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Force activation with the real "Activate Force" action. A player may activate up to their Force generation, which the
 * Force icons on table set, so each side gets its own set of locations:
 * <ul>
 *   <li>Light: Obi-Wan's Hut, Massassi War Room, Massassi Ruins, Massassi Headquarters, Jedi Council Chamber,
 *   Rendezvous Point, Mos Eisley, Casino, North Corridor and West Gallery: 21 Light Side icons, 4 Dark Side icons.</li>
 *   <li>Dark: Death Star (system), Death Star: War Room, Coruscant (system), Imperial Square, Kashyyyk, Fondor,
 *   Rendili and Upper Walkway: 17 Dark Side icons, 4 Light Side icons.</li>
 * </ul>
 * Hydroponics Station (1_37) on Mos Eisley: "The first Force you activate during your activate phase may be drawn into
 * hand instead. If a Vaporator on table, the second Force you activate may also be drawn into hand." Vaporator (1_41).
 * <p>
 * The game starts in Dark's first activate phase, with Dark's activation not yet chosen.
 */
final class ActivationTable {
    private ActivationTable() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hut", "1_134");
                    put("warRoom", "1_139");
                    put("ruins", "2_68");
                    put("headquarters", "7_134");
                    put("chamber", "12_76");
                    put("rendezvous", "7_123");
                    put("mosEisley", "1_133");
                    put("casino", "7_111");
                    put("northCorridor", "7_114");
                    put("westGallery", "7_115");
                    put("hydroponics", "1_37");
                    put("vaporator", "1_41");
                }},
                new HashMap<>() {{
                    put("deathStar", "2_143");
                    put("dsWarRoom", "1_287");
                    put("coruscant", "7_275");
                    put("imperialSquare", "7_278");
                    put("kashyyyk", "2_146");
                    put("fondor", "7_283");
                    put("rendili", "7_287");
                    put("upperWalkway", "7_273");
                }},
                40, 40,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    /** Light's ten locations. */
    static void lightLocations(VirtualTableScenario scn) {
        for (String site : new String[]{"hut", "warRoom", "ruins", "headquarters", "chamber", "rendezvous", "mosEisley",
                "casino", "northCorridor", "westGallery"})
            scn.MoveLocationToTable(scn.GetLSCard(site));
    }

    /** Dark's eight locations. */
    static void darkLocations(VirtualTableScenario scn) {
        for (String site : new String[]{"deathStar", "dsWarRoom", "coruscant", "imperialSquare", "kashyyyk", "fondor",
                "rendili", "upperWalkway"})
            scn.MoveLocationToTable(scn.GetDSCard(site));
    }

    /** Hydroponics Station on Mos Eisley, with or without a Vaporator (also on Mos Eisley). */
    static void hydroponics(VirtualTableScenario scn, boolean vaporator) {
        var mosEisley = scn.GetLSCard("mosEisley");
        scn.MoveLocationToTable(mosEisley);
        scn.AttachCardsTo(mosEisley, scn.GetLSCard("hydroponics"));
        if (vaporator)
            scn.AttachCardsTo(mosEisley, scn.GetLSCard("vaporator"));
    }

    /** In Light's activate phase, Light activates {@code amount} with one "Activate Force" action. */
    static void lightActivates(VirtualTableScenario scn, int amount) {
        int force = scn.GetLSForcePileCount();
        scn.LSChooseAction("Activate Force");
        scn.LSDecided(amount);
        scn.DSDecided(amount);
        scn.PassAllResponsesUntil("Choose Activate action");
        assertEquals(force + amount, scn.GetLSForcePileCount());
    }

    /** In Dark's activate phase, Dark activates {@code amount} with one "Activate Force" action. */
    static void darkActivates(VirtualTableScenario scn, int amount) {
        int force = scn.GetDSForcePileCount();
        scn.DSChooseAction("Activate Force");
        scn.DSDecided(amount);
        scn.LSDecided(amount);
        scn.PassAllResponsesUntil("Choose Activate action");
        assertEquals(force + amount, scn.GetDSForcePileCount());
    }

    /** Light has activated: Dark passes, then Light passes, and the activate phase ends with nothing more activated. */
    static void lightEndsActivation(VirtualTableScenario scn) {
        scn.DSPass();
        scn.LSPass();
        assertTrue(scn.GetCurrentPhase() != Phase.ACTIVATE);
    }

    /**
     * Light activates 3 and takes Hydroponics Station's draw for the first {@code draws} of them (1 or 2); any later
     * offer is passed. Light's activate phase.
     */
    static void lightActivatesAndDraws(VirtualTableScenario scn, int draws) {
        int hand = scn.GetLSHandCount();
        scn.LSChooseAction("Activate Force");
        scn.LSDecided(3);
        scn.DSDecided(3);
        for (int i = 0; i < draws; i++) {
            scn.LSExpectDecision("Force just activated");
            scn.LSChooseAction("Draw activated Force into hand");
            scn.PassResponses("PUT_TO_HAND_FROM_OFF_TABLE");
            scn.PassResponses("REMOVE_FROM_CARD_PILE");
        }
        scn.PassAllResponsesUntil("Choose Activate action");
        assertEquals(hand + draws, scn.GetLSHandCount());
    }
}
