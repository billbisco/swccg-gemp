package com.gempukku.swccgo.achievements.b26;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * The Next Write-Off (the-next-write-off), Characters, 3 points, Dark Side.
 * Catalog wording: "You Force drain at your Mosep's site or an adjacent site and an opponent loses Force from their Reserve Deck."
 * <p>
 * Changed by Bill 21 Dec 2026: the row is Mosep's own effect, any amount (it was "You Force drain for 2 or more at
 * your Mosep's site or an adjacent site"). Mosep (2_97): "When opponent is losing Force from Force drains at the same or an adjacent site, lost Force must
 * come from Reserve Deck if possible." A Dark Stormtrooper (1_194) drains. Tatooine: Lars' Moisture Farm (1_132) has
 * 2 Light Side icons (a drain of 2); Dark's Tatooine: Marketplace has 1 (a drain of 1).
 */
public class Achievement_the_next_write_off_Tests {
    private static final String ID = "the-next-write-off";

    private static VirtualTableScenario table() {
        return B26Table.open(Map.of("farm", "1_132"), Map.of("mosep", "2_97", "trooper", "1_194"));
    }

    @Test
    public void TheNextWriteOffCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Next Write-Off", row.name());
        assertEquals("You Force drain at your Mosep's site or an adjacent site and an opponent loses Force from their Reserve Deck.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    /** The Moisture Farm on table next to the Marketplace. */
    private static PhysicalCardImpl farm(VirtualTableScenario scn) {
        var farm = scn.GetLSCard("farm");
        scn.MoveLocationToTable(farm);
        assertTrue(scn.IsAdjacentTo(farm, scn.GetDSStartingLocation()));
        return farm;
    }

    /** Dark's control phase: the Stormtrooper drains at {@code site}; Light loses {@code amount} from its Reserve Deck. */
    private static void drain(VirtualTableScenario scn, PhysicalCardImpl site, int amount) {
        int reserve = scn.GetLSReserveDeckCount();
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(amount, scn.GetLSLostPileCount());
        assertEquals(amount, reserve - scn.GetLSReserveDeckCount());
    }

    @Test
    public void DrainOf2AtMosepsSiteEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var farm = farm(scn);
        scn.MoveCardsToLocation(farm, scn.GetDSCard("mosep"), scn.GetDSCard("trooper"));

        drain(scn, farm, 2);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void DrainOf2NextToMosepEarnsIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var farm = farm(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("mosep"));
        scn.MoveCardsToLocation(farm, scn.GetDSCard("trooper"));

        drain(scn, farm, 2);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DrainOf1AtMosepsSiteNowEarnsIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var marketplace = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("mosep"), scn.GetDSCard("trooper"));

        drain(scn, marketplace, 1);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DrainOf2FarFromMosepEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var farm = farm(scn);
        // Mosep is at Light's Cloud City: Chasm Walkway, not next to the Moisture Farm.
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("mosep"));
        scn.MoveCardsToLocation(farm, scn.GetDSCard("trooper"));

        drain(scn, farm, 2);

        awards.AssertNobodyEarned(ID);
    }
}
