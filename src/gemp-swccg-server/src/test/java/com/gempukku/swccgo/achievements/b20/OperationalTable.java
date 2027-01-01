package com.gempukku.swccgo.achievements.b20;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * That Thing's Operational (9_135, Dark Epic Event) on Death Star II: Reactor Core (9_146): "While Death Star II orbits a
 * system you occupy (except Endor), once during each of your control phases, opponent loses X Force, where X = 2 plus
 * number of related battleground sites you occupy."
 * <p>
 * Death Star II (9_142), laid out by Endor (8_157), orbits Tatooine (1_289), where Dark's TIE Fighter (1_304) occupies the system. Dark's starting
 * site, Tatooine: Marketplace (12_176), and Tatooine: Mos Eisley (1_295) are battleground sites (both sides' Force
 * icons); a Stormtrooper (Dark's filler) occupies each one asked for.
 */
final class OperationalTable {
    private OperationalTable() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("deathStarII", "9_142");
                    put("reactor", "9_146");
                    put("operational", "9_135");
                    put("tatooine", "1_289");
                    put("mosEisley", "1_295");
                    put("tie", "1_304");
                    put("endor", "8_157");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    /**
     * Death Star II orbits Tatooine with That Thing's Operational on its Reactor Core; Dark occupies the system and
     * {@code sites} (0, 1 or 2) related battleground sites. Ends in Dark's first control phase.
     */
    static void ready(VirtualTableScenario scn, int sites) {
        var reactor = scn.GetDSCard("reactor");
        var tatooine = scn.GetDSCard("tatooine");
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(scn.GetDSCard("mosEisley"));
        // Death Star II is laid out next to Endor, then moves on to orbit Tatooine.
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveLocationToTable(scn.GetDSCard("deathStarII"));
        scn.GetDSCard("deathStarII").setSystemOrbited("Tatooine");
        scn.MoveLocationToTable(reactor);
        scn.AttachCardsTo(reactor, scn.GetDSCard("operational"));
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("tie"));
        if (sites >= 1)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSFiller(1));
        if (sites == 2)
            scn.MoveCardsToLocation(scn.GetDSCard("mosEisley"), scn.GetDSFiller(2));
        scn.SkipToPhase(Phase.CONTROL); // Dark's first turn
    }

    /** Dark uses That Thing's Operational; Light loses {@code x} Force from its Reserve Deck. */
    static void makeLightLose(VirtualTableScenario scn, int x) {
        int reserve = scn.GetLSReserveDeckCount();
        scn.DSUseCardAction(scn.GetDSCard("operational"), "Make opponent lose " + x + " Force");
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(x, reserve - scn.GetLSReserveDeckCount());
    }
}
