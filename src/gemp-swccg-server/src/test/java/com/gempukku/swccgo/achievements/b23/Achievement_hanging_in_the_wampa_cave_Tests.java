package com.gempukku.swccgo.achievements.b23;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/**
 * Hanging In The Wampa Cave (hanging-in-the-wampa-cave), People, 1 points, Dark Side.
 * Catalog wording: "You deploy Frozen Dinner."
 * <p>
 * Frozen Dinner (3_102, Hoth Immediate Effect): "Deploy on opponent's character alone at Wampa Cave. Character is power
 * = 0 and may not move." The Virtual Frozen Dinner (1240_24) is a different card (an Effect deployed on table) and does
 * not count.
 */
public class Achievement_hanging_in_the_wampa_cave_Tests {
    private static final String ID = "hanging-in-the-wampa-cave";

    @Test
    public void HangingInTheWampaCaveCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Hanging In The Wampa Cave", row.name());
        assertEquals("You deploy Frozen Dinner.", row.description());
        assertEquals(1, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void DeployingFrozenDinnerOnTheTrooperEarnsItForDarkOnly() {
        var scn = CreatureTable.table();
        var cave = scn.GetDSCard("cave");
        var trooper = scn.GetLSCard("trooper");
        var dinner = scn.GetDSCard("dinner");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(cave);
        scn.MoveCardsToLocation(cave, trooper);
        scn.MoveCardsToDSHand(dinner);
        scn.SkipToPhase(Phase.DEPLOY);

        scn.DSPlayCard(dinner);
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertEquals(trooper, dinner.getAttachedTo());
        assertEquals(0, scn.GetPower(trooper), 0);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void TheVirtualFrozenDinnerOnTableEarnsNothing() {
        var scn = CreatureTable.table();
        var vdinner = scn.GetDSCard("vdinner");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToDSHand(vdinner);
        scn.SkipToPhase(Phase.DEPLOY);

        scn.DSPlayCard(vdinner);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, vdinner);

        awards.AssertNobodyEarned(ID);
    }
}
