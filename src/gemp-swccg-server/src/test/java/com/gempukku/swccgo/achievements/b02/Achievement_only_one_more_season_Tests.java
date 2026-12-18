package com.gempukku.swccgo.achievements.b02;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Only One More Season (only-one-more-season), People, 3 points, Light Side.
 * Catalog wording: "Your Harvest retrieves 4 cards."
 * <p>
 * Harvest: "If Owen or Beru is on table, retrieve any one card (two if both, four if both present at Lars' Moisture
 * Farm)." Light's Lost Pile holds 5 filler cards.
 */
public class Achievement_only_one_more_season_Tests {
    private static final String ID = "only-one-more-season";

    private static VirtualTableScenario table() {
        return B02Table.open(
                new HashMap<>() {{
                    put("farm", "1_132");       // Tatooine: Lars' Moisture Farm (Light)
                    put("owen", "1_022");       // Owen Lars
                    put("beru", "1_002");       // Beru Lars
                    put("harvest", "7_090");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }});
    }

    @Test
    public void OnlyOneMoreSeasonCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Only One More Season", row.name());
        assertEquals("Your Harvest retrieves 4 cards.", row.description());
        assertEquals(3, row.points());
        assertEquals("People", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void OwenAndBeruAtTheFarmLetHarvestRetrieveFourAndEarnItForLightOnly() {
        var scn = table();
        var farm = scn.GetLSCard("farm");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(farm, scn.GetLSCard("owen"), scn.GetLSCard("beru"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3), scn.GetLSFiller(4), scn.GetLSFiller(5));
        scn.MoveCardsToLSHand(scn.GetLSCard("harvest"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int usedBefore = scn.GetLSUsedPileCount();

        // Owen and Beru both present at Lars' Moisture Farm: retrieve four.
        scn.LSPlayCard(scn.GetLSCard("harvest"), "Retrieve four cards");
        scn.PassAllResponses();
        for (int i = 1; i <= 4; i++) {
            scn.LSChooseCard(scn.GetLSFiller(i));
            scn.PassAllResponses();
        }
        assertEquals(4, scn.GetLSUsedPileCount() - usedBefore);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void BeruAwayFromTheFarmLetsHarvestRetrieveOnlyTwo() {
        var scn = table();
        var farm = scn.GetLSCard("farm");
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(farm, scn.GetLSCard("owen"));
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("beru"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3), scn.GetLSFiller(4), scn.GetLSFiller(5));
        scn.MoveCardsToLSHand(scn.GetLSCard("harvest"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int usedBefore = scn.GetLSUsedPileCount();

        // Both on table but not both at the farm: retrieve two.
        scn.LSPlayCard(scn.GetLSCard("harvest"), "Retrieve two cards");
        scn.PassAllResponses();
        for (int i = 1; i <= 2; i++) {
            scn.LSChooseCard(scn.GetLSFiller(i));
            scn.PassAllResponses();
        }
        assertEquals(2, scn.GetLSUsedPileCount() - usedBefore);

        awards.AssertNobodyEarned(ID);
    }
}
