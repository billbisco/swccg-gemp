package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Docking Bay (docking-bay), Ships and places, 3 points, Generic.
 * Catalog wording: "Your Ketwol or Brangus Glee exchanges a docking bay with the top card of your Lost Pile."
 * Light: Ketwol (7_025). Dark: Brangus Glee (7_169). Each player holds a Tatooine: Docking Bay 94 and has one card in
 * its Lost Pile. Near miss: Brangus Glee (V) (1263_002) exchanges the same docking bay with a random Lost Pile card,
 * which is a different text.
 */
public class Achievement_docking_bay_Tests {
    private static final String ID = "docking-bay";

    private VirtualTableScenario ready() {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of("ketwol", "7_025", "bay", "1_129")),
                new HashMap<>(Map.of("brangus", "7_169", "bay", "1_291", "brangusV", "1263_02")),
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
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("bay"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1));
        scn.MoveCardsToDSHand(scn.GetDSCard("bay"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1));
        return scn;
    }

    @Test
    public void DockingBayCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Docking Bay", row.name());
        assertEquals("Your Ketwol or Brangus Glee exchanges a docking bay with the top card of your Lost Pile.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void KetwolExchangingDockingBay94EarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("ketwol"));
        scn.SkipToLSTurn(Phase.CONTROL);

        scn.LSUseCardAction(scn.GetLSCard("ketwol"), "Exchange docking bay with top card of Lost Pile");
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Control action");

        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("bay").getZone());
        assertEquals(Zone.HAND, scn.GetLSFiller(1).getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void BrangusGleeExchangingDockingBay94EarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("brangus"));
        scn.SkipToDSTurn(Phase.CONTROL);

        scn.DSUseCardAction(scn.GetDSCard("brangus"), "Exchange docking bay with top card of Lost Pile");
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose Control action");

        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("bay").getZone());
        assertEquals(Zone.HAND, scn.GetDSFiller(1).getZone());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void BrangusGleeVExchangingWithARandomLostPileCardEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        // Tatooine: Marketplace is a battleground, which Brangus Glee (V) needs.
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("brangusV"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSActivateForceCheat(1);

        scn.DSUseCardAction(scn.GetDSCard("brangusV"), "Exchange hand card with random Lost Pile card");
        // The docking bay is Dark's only card in hand, so it is chosen without a prompt.
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose Control action");

        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("bay").getZone());
        assertEquals(Zone.HAND, scn.GetDSFiller(1).getZone());
        awards.AssertNobodyEarned(ID);
    }
}
