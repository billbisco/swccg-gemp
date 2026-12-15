package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Dark Deal: "Deploy on Bespin: Cloud City if you control that sector and at least three related sites. ... Effect
 * canceled if opponent occupies four Bespin locations. (Immune to Alter.)"
 */
final class DarkDeal {
    private DarkDeal() {
    }

    static VirtualTableScenario scenario() {
        return PlaysTable.open(
                new HashMap<>() {{
                    put("plaza", "5_084");       // Cloud City: Upper Plaza Corridor
                    put("incinerator", "5_081"); // Cloud City: Incinerator
                    put("corridor", "5_082");    // Cloud City: Lower Corridor
                }},
                new HashMap<>() {{
                    put("deal", "5_115");
                    put("presence", "1_227");     // Presence Of The Force: another Effect for the same location
                    put("bespin", "5_164");
                    put("cloudcity", "5_165");    // Bespin: Cloud City
                    put("chamber", "5_166");
                    put("tower", "5_172");
                    put("dining", "5_168");
                }});
    }

    /** Dark occupies Bespin: Cloud City and three Cloud City sites with Stormtroopers. */
    static void darkControlsCloudCity(VirtualTableScenario scn) {
        int trooper = 1;
        for (String name : new String[]{"bespin", "cloudcity", "chamber", "tower", "dining"})
            scn.MoveLocationToTable(scn.GetDSCard(name));
        for (String name : new String[]{"cloudcity", "chamber", "tower", "dining"})
            scn.MoveCardsToLocation(scn.GetDSCard(name), scn.GetDSFiller(trooper++));
    }

    /** Dark deploys {@code effect} (4 Force) on Bespin: Cloud City in its deploy phase. */
    static void darkDeploysOnCloudCity(VirtualTableScenario scn, PhysicalCardImpl effect) {
        darkControlsCloudCity(scn);
        scn.MoveCardsToHand(effect);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(effect);
        scn.DSChooseCard(scn.GetDSCard("cloudcity"));
        scn.PassAllResponses();
        assertEquals(scn.GetDSCard("cloudcity"), effect.getAttachedTo());
    }

    /**
     * Dark Deal on Bespin: Cloud City; Light already occupies Chasm Walkway, Upper Plaza Corridor and Incinerator and
     * deploys a Rebel Trooper (1 Force) to a fourth Bespin location, Lower Corridor.
     */
    static void lightOccupiesAFourthBespinLocation(VirtualTableScenario scn) {
        lightDeploysTo(scn, "corridor", "plaza", "incinerator");
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("deal").getZone());
    }

    /** Light already occupies Chasm Walkway and Upper Plaza Corridor and deploys to Incinerator: three. */
    static void lightOccupiesThree(VirtualTableScenario scn) {
        lightDeploysTo(scn, "incinerator", "plaza");
        assertEquals(scn.GetDSCard("cloudcity"), scn.GetDSCard("deal").getAttachedTo());
    }

    /** Light's sites go on table, its Rebel Troopers occupy {@code occupied} and Chasm Walkway, one deploys to {@code target}. */
    private static void lightDeploysTo(VirtualTableScenario scn, String target, String... occupied) {
        darkControlsCloudCity(scn);
        scn.AttachCardsTo(scn.GetDSCard("cloudcity"), scn.GetDSCard("deal"));
        for (String name : new String[]{"plaza", "incinerator", "corridor"})
            scn.MoveLocationToTable(scn.GetLSCard(name));
        int trooper = 1;
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSFiller(trooper++));
        for (String name : occupied)
            scn.MoveCardsToLocation(scn.GetLSCard(name), scn.GetLSFiller(trooper++));
        var deployed = scn.GetLSFiller(trooper);
        scn.MoveCardsToLSHand(deployed);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(1);
        scn.LSDeployCard(deployed);
        scn.LSChooseCard(scn.GetLSCard(target));
        scn.PassAllResponses();
        assertEquals(scn.GetLSCard(target), deployed.getAtLocation());
    }
}
