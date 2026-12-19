package com.gempukku.swccgo.achievements.b25;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Embezzlement (embezzlement), People, 3 points, Light Side.
 * Catalog wording: "You Force drain at a location where you have a non-unique alien while your Tessek is at the
 * Audience Chamber."
 * <p>
 * Tessek (Jabba's Palace): "While at Audience Chamber, adds 1 to your Force drains where you have a non-unique alien".
 * Light Force drains at Dark's Tatooine: Marketplace (1 Light Side icon). With Tessek at the Audience Chamber and a
 * Talz (non-unique) at the Marketplace, the drain is 1 + 1 = 2.
 */
public class Achievement_embezzlement_Tests {
    private static final String ID = "embezzlement";

    private static VirtualTableScenario table() {
        return B25Table.open(
                new HashMap<>() {{
                    put("tessek", "6_44");      // Tessek
                    put("chamber", "6_81");     // Jabba's Palace: Audience Chamber
                    put("talz", "1_31");        // Talz, non-unique alien
                    put("wioslea", "1_33");     // Wioslea, unique alien
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");    // Stormtrooper
                }});
    }

    @Test
    public void EmbezzlementCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Embezzlement", row.name());
        assertEquals("You Force drain at a location where you have a non-unique alien while your Tessek is at the Audience Chamber.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Light Side", row.side());
    }

    /** Light drains at {@code site} in its control phase; Dark pays {@code loss} from its Reserve Deck. */
    private static void lightDrains(VirtualTableScenario scn, PhysicalCardImpl site, int loss) {
        scn.SkipToLSTurn(Phase.CONTROL);
        int lostBefore = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(site);
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertEquals(loss, scn.GetDSLostPileCount() - lostBefore);
    }

    @Test
    public void DrainingWithTalzWhileTessekIsAtTheAudienceChamberEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var chamber = scn.GetLSCard("chamber");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("tessek"));
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("talz"));

        // 1 Light Side icon + 1 from Tessek: Dark loses 2.
        lightDrains(scn, marketplace, 2);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void DrainingWithTalzWhileTessekIsElsewhereDoesNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var chamber = scn.GetLSCard("chamber");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        var awards = AchievementRecorder.attach(scn);
        // Tessek is at the Marketplace with the Talz, not at the Audience Chamber: no +1.
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("tessek"), scn.GetLSCard("talz"));

        lightDrains(scn, marketplace, 1);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void DrainingWithOnlyAUniqueAlienThereDoesNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var chamber = scn.GetLSCard("chamber");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("tessek"));
        // Wioslea is unique: Tessek adds nothing here.
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("wioslea"));

        lightDrains(scn, marketplace, 1);

        awards.AssertNobodyEarned(ID);
    }
}
