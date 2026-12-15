package com.gempukku.swccgo.achievements.force;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * It Could Be Worse (it-could-be-worse), Force group, 3 points.
 * Catalog wording: "You reduce a Force loss with It Could Be Worse."
 * <p>
 * Lars' Moisture Farm has 2 Light Side icons. Using 1 Force reduces that drain to 1.
 */
public class Achievement_it_could_be_worse_Tests {
    private static final String ID = "it-could-be-worse";

    private VirtualTableScenario open() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("farm", "1_132");
                    put("could", "1_090");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("worse", "1_252");
                }},
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ItCouldBeWorseCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("It Could Be Worse", row.name());
        assertEquals("You reduce a Force loss with It Could Be Worse.", row.description());
        assertEquals(3, row.points());
        assertEquals("Force", row.group());
    }

    @Test
    public void ReducingTheDrainEarnsItForLightSideOnly() {
        var scn = open();
        var farm = scn.GetLSCard("farm");
        var could = scn.GetLSCard("could");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToHand(could);
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(farm, scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(2);

        scn.DSForceDrainAt(farm);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        scn.PassResponses("FORCE_LOSS_INITIATED");
        scn.LSPlayCard(could, "Reduce Force loss");
        scn.LSDecided(1);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSLostPileCount());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AnUnreducedDrainEarnsNothing() {
        var scn = open();
        var farm = scn.GetLSCard("farm");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(farm, scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);

        scn.DSForceDrainAt(farm);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSLostPileCount());

        awards.AssertNobodyEarned(ID);
    }
}
