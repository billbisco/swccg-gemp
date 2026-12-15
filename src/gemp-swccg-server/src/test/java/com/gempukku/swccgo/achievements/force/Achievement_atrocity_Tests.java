package com.gempukku.swccgo.achievements.force;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Atrocity (atrocity), Force group, 3 points.
 * Catalog wording: "An opponent loses Force to your Imperial Atrocity or your Imperial Propaganda."
 * <p>
 * Losing 2 Force reports the row once per Force lost, the same way a drain reports each Force.
 */
public class Achievement_atrocity_Tests {
    private static final String ID = "atrocity";
    private static final String BROADCAST = "the-broadcast";

    @Test
    public void AtrocityCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Atrocity", row.name());
        assertEquals("An opponent loses Force to your Imperial Atrocity or your Imperial Propaganda.", row.description());
        assertEquals(3, row.points());
        assertEquals("Force", row.group());
    }

    @Test
    public void ImperialAtrocityMakesDarkSideLoseForce() {
        var scn = Atrocities.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        Atrocities.darkDrainsLightForThree(scn);
        Atrocities.playAtrocity(scn);
        Atrocities.darkLosesTwo(scn);

        assertEquals(2, awards.Count(scn.LS, ID));
        assertEquals(2, awards.Count(scn.DS, BROADCAST));
    }

    @Test
    public void ImperialPropagandaMakesLightSideLoseForce() {
        var scn = Atrocities.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        Atrocities.lightDrainsDarkForThree(scn);
        Atrocities.playPropaganda(scn);
        Atrocities.lightLosesTwo(scn);

        assertEquals(2, awards.Count(scn.DS, ID));
        assertEquals(2, awards.Count(scn.LS, BROADCAST));
    }

    @Test
    public void LosingOnlyTwoForceEarnsNothing() {
        var scn = Atrocities.open();
        var farm = scn.GetLSCard("farm");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(farm, scn.GetDSFiller(1));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSFiller(1));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSFiller(2));
        scn.MoveCardsToHand(scn.GetLSCard("atrocity"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(farm);
        scn.PassForceDrainStartResponses();
        assertEquals(2, scn.GetForceDrainTotal());
        Atrocities.payOneLight(scn);
        Atrocities.payOneLight(scn);
        scn.PassAllResponses();

        awards.AssertNobodyEarned(ID);
        awards.AssertNobodyEarned(BROADCAST);
    }
}
