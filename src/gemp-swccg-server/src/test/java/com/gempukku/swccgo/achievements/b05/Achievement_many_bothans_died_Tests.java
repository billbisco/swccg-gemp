package com.gempukku.swccgo.achievements.b05;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * Many Bothans Died (many-bothans-died), People, 5 points, Light Side.
 * Catalog wording: "Your Death Star Plans targets your Bothan Spy and you retrieve Force with it."
 * <p>
 * Death Star Plans (Premiere): "Deploy on any Death Star site (except docking bay). Target one of your droids (not on
 * Death Star). When target reaches Utinni Effect, 'steal' plans. If target then moves to any Yavin 4 site, draw 3
 * destiny. Retrieve that much lost Force." Bothan Spy: "May be targeted (instead of a droid) by Death Star Plans ...
 * adds one destiny to Force retrieved with Death Star Plans." The target walks Yavin 4: Docking Bay -> Death Star:
 * Docking Bay -> Death Star: Trash Compactor (steals the plans) -> Death Star: Docking Bay -> Yavin 4: Docking Bay,
 * using the docking bays' transit.
 */
public class Achievement_many_bothans_died_Tests {
    private static final String ID = "many-bothans-died";

    private static VirtualTableScenario table() {
        return B05Table.open(
                new HashMap<>() {{
                    put("spy", "7_5");          // Bothan Spy
                    put("droid", "1_24");       // R2-X2
                    put("plans", "1_46");       // Death Star Plans
                    put("ds_site", "1_125");    // Death Star: Trash Compactor
                    put("ds_db", "1_124");      // Death Star: Docking Bay
                    put("yavin_db", "1_136");   // Yavin 4: Docking Bay
                }},
                new HashMap<>() {{
                }});
    }

    @Test
    public void ManyBothansDiedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Many Bothans Died", row.name());
        assertEquals("Your Death Star Plans targets your Bothan Spy and you retrieve Force with it.", row.description());
        assertEquals(5, row.points());
        assertEquals("Species", row.group());
        assertEquals("Light Side", row.side());
    }

    /** Light deploys Death Star Plans targeting {@code target}, which then steals the plans and carries them back. */
    private static void stealThePlansWith(VirtualTableScenario scn, PhysicalCardImpl target) {
        var plans = scn.GetLSCard("plans");
        var dsSite = scn.GetLSCard("ds_site");
        var dsDb = scn.GetLSCard("ds_db");
        var yavinDb = scn.GetLSCard("yavin_db");

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(plans);
        scn.LSChooseCard(dsSite);
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(dsSite, plans));

        scn.SkipToLSTurn(Phase.MOVE); // Yavin 4: Docking Bay -> Death Star: Docking Bay
        scn.LSUseCardAction(yavinDb);
        scn.LSChooseCard(dsDb);
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        scn.SkipToDSTurn();

        scn.SkipToLSTurn(Phase.MOVE); // Death Star: Docking Bay -> Trash Compactor: the plans are stolen
        scn.LSUseCardAction(target);
        scn.LSChooseCard(dsSite);
        scn.PassAllResponses();
        scn.SkipToDSTurn();

        scn.SkipToLSTurn(Phase.MOVE); // Trash Compactor -> Death Star: Docking Bay
        scn.LSUseCardAction(target);
        scn.LSChooseCard(dsDb);
        scn.PassAllResponses();
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.MOVE);
    }

    /** Puts 7 cards in Light's Lost Pile and the 4 given destiny values on top of the Reserve Deck (last on top). */
    private static void prepareRetrieval(VirtualTableScenario scn) {
        for (int i = 0; i < 7; i++)
            scn.MoveCardsToTopOfLSLostPile(scn.GetTopOfLSForcePile());
        assertEquals(7, scn.GetLSLostPileCount());
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(2);
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(0);
    }

    /** The target carries the plans from Death Star: Docking Bay to Yavin 4: Docking Bay. */
    private static void carryThePlansHome(VirtualTableScenario scn, PhysicalCardImpl target) {
        scn.LSUseCardAction(scn.GetLSCard("ds_db"));
        scn.LSChooseCard(scn.GetLSCard("yavin_db"));
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        scn.PassAllResponses();
    }

    @Test
    public void DeathStarPlansTargetingBothanSpyRetrievingEarnsItForLightOnly() {
        var scn = table();
        var spy = scn.GetLSCard("spy");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(scn.GetLSCard("ds_db"));
        scn.MoveLocationToTable(scn.GetLSCard("ds_site"));
        scn.MoveLocationToTable(scn.GetLSCard("yavin_db"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin_db"), spy);
        scn.MoveCardsToLSHand(scn.GetLSCard("plans"));

        stealThePlansWith(scn, spy);
        prepareRetrieval(scn);
        awards.AssertNobodyEarned(ID);
        carryThePlansHome(scn, spy);

        // Bothan Spy adds a 4th destiny: 0 + 1 + 2 + 3 = 6 retrieved; the plans are then lost: 7 - 6 + 1 = 2.
        assertEquals(2, scn.GetLSLostPileCount());
        assertSame(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("plans").getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void DeathStarPlansTargetingADroidDoesNotEarnIt() {
        var scn = table();
        var droid = scn.GetLSCard("droid");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(scn.GetLSCard("ds_db"));
        scn.MoveLocationToTable(scn.GetLSCard("ds_site"));
        scn.MoveLocationToTable(scn.GetLSCard("yavin_db"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin_db"), droid, scn.GetLSCard("spy"));
        scn.MoveCardsToLSHand(scn.GetLSCard("plans"));

        stealThePlansWith(scn, droid);
        prepareRetrieval(scn);
        carryThePlansHome(scn, droid);

        // R2-X2 carries the plans (Bothan Spy is on table, but not the target): 3 destiny, 0 + 1 + 2 = 3 retrieved;
        // 7 - 3 + 1 = 5.
        assertEquals(5, scn.GetLSLostPileCount());
        awards.AssertNobodyEarned(ID);
    }
}
