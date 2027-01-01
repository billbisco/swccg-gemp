package com.gempukku.swccgo.achievements.b27;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Terrifying Scream (terrifying-scream), People, 1 point, Dark Side.
 * Catalog wording: "Your Makurth 'screams' in a battle, adding a destiny to your total power."
 * <p>
 * Makurth (7_189, Special Edition): "When in a battle at a site, may use 2 Force (or 1 Force if you initiated the
 * battle) to 'scream' (add one destiny to your total power only)." Dark's Makurth (power 2) and Darth Vader (1_168,
 * power 6) battle Luke Skywalker (1_19) at Tatooine: Marketplace; no battle destiny is drawn. The near miss does not
 * scream.
 */
public class Achievement_terrifying_scream_Tests {
    private static final String ID = "terrifying-scream";

    private static VirtualTableScenario table() {
        var scn = B27Table.open(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("makurth", "7_189");
                    put("vader", "1_168");
                }});
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("makurth"), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSActivateForceCheat(4);
        scn.DSInitiateBattle(site);
        return scn;
    }

    @Test
    public void TerrifyingScreamCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Terrifying Scream", row.name());
        assertEquals("Your Makurth 'screams' in a battle, adding a destiny to your total power.", row.description());
        assertEquals(1, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void MakurthScreamingEarnsItForDarkOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        scn.PassAllResponsesUntil("Choose weapons segment action");
        int force = scn.GetDSForcePileCount();
        // Dark initiated the battle: the scream costs 1 Force.
        scn.DSUseCardAction(scn.GetDSCard("makurth"), "'Scream'");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.PrepareDSDestiny(3);
        scn.PassAllResponsesUntil("Choose weapons segment action");
        scn.PassWeaponsSegmentActions();
        // The scream's destiny is drawn as the power segment starts, before battle destiny.
        scn.PassDestinyDrawResponses();
        scn.SkipBattleDestinyDraws(false);
        // 2 + 6 + the scream's destiny 3 = 11.
        assertEquals(11, scn.GetDSTotalPower());

        awards.AssertEarned(scn.DS, ID);
        assertEquals("3", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void MakurthNotScreamingEarnsNothing() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        scn.SkipToEndOfPowerSegment(false);
        assertEquals(8, scn.GetDSTotalPower());

        awards.AssertNobodyEarned(ID);
    }
}
