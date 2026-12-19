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
 * Super Trample (super-trample), Reach group, 5 points.
 * Catalog wording: "You Trample a Jedi."
 * <p>
 * A Jedi here is a Light Side character of ability 6 or more. Obi-Wan Kenobi is ability 6.
 * A Rebel Trooper is ability 1.
 */
public class Achievement_super_trample_Tests {
    private static final String ID = "super-trample";

    @Test
    public void SuperTrampleCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Super Trample", row.name());
        assertEquals("You Trample a Jedi.", row.description());
        assertEquals(5, row.points());
        assertEquals("Vehicles", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TramplingObiWanEarnsItForDarkSideOnly() {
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
        scn.PrepareDSDestiny(7);
        scn.DSPlayCard(scn.GetDSCard("trample"));
        scn.DSChooseCard(obi);
        scn.PassAllResponses();
        assertEquals(lostBefore + 1, scn.GetLSLostPileCount());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TramplingARebelTrooperEarnsNothing() {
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
