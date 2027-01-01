package com.gempukku.swccgo.achievements.reach;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Imperial Walkers On The North Ridge (imperial-walkers-on-the-north-ridge), Reach group, 1 point. The "it happened to
 * you" row of Super Trample.
 * Catalog wording: "Your Jedi is Trampled by an opponent."
 * <p>
 * Trample (3_138, Dark): "If you have a piloted AT-AT or AT-ST present at a site, target opponent's character ...
 * Draw destiny. Character lost if destiny &gt; ability." A Jedi here is a Light Side character of ability 6 or more:
 * Obi-Wan Kenobi is ability 6, a Rebel Trooper is ability 1. Trample is Dark only, so only Light's Jedi can be Trampled.
 */
public class Achievement_imperial_walkers_on_the_north_ridge_Tests {
    private static final String ID = "imperial-walkers-on-the-north-ridge";

    @Test
    public void ImperialWalkersOnTheNorthRidgeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Imperial Walkers On The North Ridge", row.name());
        assertEquals("Your Jedi is Trampled by an opponent.", row.description());
        assertEquals(1, row.points());
        assertEquals("Vehicles", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ObiWanTrampledEarnsItForLightSideOnly() {
        VirtualTableScenario scn = table();
        PhysicalCardImpl obi = scn.GetLSCard("obi");
        PhysicalCardImpl site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToDSHand(scn.GetDSCard("trample"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("scout"), obi);
        assertEquals(6f, obi.getBlueprint().getAbility(), scn.epsilon);
        int lostBefore = scn.GetLSLostPileCount();

        scn.SkipToPhase(Phase.CONTROL);
        // Destiny 7 > ability 6: Obi-Wan is lost.
        scn.PrepareDSDestiny(7);
        scn.DSPlayCard(scn.GetDSCard("trample"));
        scn.DSChooseCard(obi);
        scn.PassAllResponses();
        assertEquals(lostBefore + 1, scn.GetLSLostPileCount());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        awards.AssertEarned(scn.DS, "super-trample");
    }

    @Test
    public void ARebelTrooperTrampledEarnsNothing() {
        VirtualTableScenario scn = table();
        PhysicalCardImpl trooper = scn.GetLSFiller(1);
        PhysicalCardImpl site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToDSHand(scn.GetDSCard("trample"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("scout"), trooper);
        assertEquals(1f, trooper.getBlueprint().getAbility(), scn.epsilon);
        int lostBefore = scn.GetLSLostPileCount();

        scn.SkipToPhase(Phase.CONTROL);
        // Destiny 2 > ability 1: the trooper is lost, but it is not a Jedi.
        scn.PrepareDSDestiny(2);
        scn.DSPlayCard(scn.GetDSCard("trample"));
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertEquals(lostBefore + 1, scn.GetLSLostPileCount());

        awards.AssertNobodyEarned(ID);
    }

    private static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_21");
                }},
                new HashMap<>() {{
                    put("trample", "3_138");
                    put("scout", "3_156");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }
}
