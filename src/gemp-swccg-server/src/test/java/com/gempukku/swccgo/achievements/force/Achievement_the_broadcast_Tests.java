package com.gempukku.swccgo.achievements.force;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * The Broadcast (the-broadcast), Force group, 1 point.
 * Catalog wording: "You lose Force to an opponent's Imperial Atrocity or Imperial Propaganda."
 */
public class Achievement_the_broadcast_Tests {
    private static final String ID = "the-broadcast";
    private static final String ATROCITY = "atrocity";

    @Test
    public void TheBroadcastCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Broadcast", row.name());
        assertEquals("You lose Force to an opponent's Imperial Atrocity or Imperial Propaganda.", row.description());
        assertEquals(1, row.points());
        assertEquals("Force", row.group());
    }

    @Test
    public void LosingToImperialAtrocityEarnsItForDarkSide() {
        var scn = Atrocities.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        Atrocities.darkDrainsLightForThree(scn);
        Atrocities.playAtrocity(scn);
        Atrocities.darkLosesTwo(scn);

        assertEquals(2, awards.Count(scn.DS, ID));
        assertEquals(2, awards.Count(scn.LS, ATROCITY));
    }

    @Test
    public void LosingToImperialPropagandaEarnsItForLightSide() {
        var scn = Atrocities.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        Atrocities.lightDrainsDarkForThree(scn);
        Atrocities.playPropaganda(scn);
        Atrocities.lightLosesTwo(scn);

        assertEquals(2, awards.Count(scn.LS, ID));
        assertEquals(2, awards.Count(scn.DS, ATROCITY));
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
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(farm);
        scn.PassForceDrainStartResponses();
        assertEquals(2, scn.GetForceDrainTotal());
        Atrocities.payOneLight(scn);
        Atrocities.payOneLight(scn);
        scn.PassAllResponses();

        awards.AssertNobodyEarned(ID);
    }
}
