package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.GameUtils;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Thermal Detonator (6_179, Dark): "Use 3 Force to deploy on any bounty hunter. ... may 'detonate' at same site. Draw 3
 * destiny. All cards (except Effects) with any of those destiny numbers at that site are lost. Thermal Detonator also
 * lost." Bossk (4_92, destiny 1) carries it at Tatooine: Marketplace, where Light's Echo Base Trooper (3_6, destiny 3)
 * stands. Dark battles there and detonates in its weapons segment.
 */
final class ThermalDetonatorTable {
    private ThermalDetonatorTable() {
    }

    static VirtualTableScenario table() {
        return B24Table.open(
                new HashMap<>() {{
                    put("trooper", "3_6");
                }},
                new HashMap<>() {{
                    put("bossk", "4_92");
                    put("detonator", "6_179");
                }});
    }

    /** Bossk with the Thermal Detonator faces the Echo Base Trooper at the Marketplace; Dark reaches its weapons segment. */
    static void ready(VirtualTableScenario scn) {
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("bossk"), scn.GetLSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard("bossk"), scn.GetDSCard("detonator"));
        scn.DSActivateForceCheat(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
    }

    /**
     * Dark detonates; the three destiny drawn are {@code first}, {@code second}, {@code third} in that order. Ends at the
     * next decision of the detonation (the order of cards lost, when more than one is lost at once).
     */
    static void detonate(VirtualTableScenario scn, int first, int second, int third) {
        scn.PrepareDSDestiny(third);
        scn.PrepareDSDestiny(second);
        scn.PrepareDSDestiny(first);
        scn.DSUseCardAction(scn.GetDSCard("detonator"), "Fire");
        scn.PassAllResponses();
    }

    static void assertDetonatorLost(VirtualTableScenario scn) {
        assertEquals(Zone.LOST_PILE, GameUtils.getZoneFromZoneTop(scn.GetDSCard("detonator").getZone()));
    }
}
