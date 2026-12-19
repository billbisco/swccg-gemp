package com.gempukku.swccgo.achievements.b27;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Two Is Enough (two-is-enough), People, 3 points, Light Side.
 * Catalog wording: "You draw 2 battle destiny in a battle at a site in which your Freon Drevan takes part."
 * <p>
 * Freon Drevan (12_5, Coruscant): "While in a battle at a site, your battle destiny draws may not be canceled, and you
 * may not draw more than two battle destiny." Light battles a Stormtrooper (1_194) at Tatooine: Marketplace with Freon
 * Drevan (ability 3), Sergeant Hollis (7_42, ability 2: "When in battle with another Echo Base trooper, adds one battle
 * destiny") and an Echo Base Trooper (3_6): total ability 6 draws one battle destiny and Hollis adds the second. The
 * near miss leaves the Echo Base Trooper out: one battle destiny.
 */
public class Achievement_two_is_enough_Tests {
    private static final String ID = "two-is-enough";

    private static VirtualTableScenario table() {
        var scn = B27Table.open(
                new HashMap<>() {{
                    put("freon", "12_5");
                    put("hollis", "7_42");
                    put("echo", "3_6");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }});
        scn.StartGame();
        return scn;
    }

    /** Light battles at the Marketplace and draws all its battle destiny; Dark draws none. */
    private static void lightBattles(VirtualTableScenario scn) {
        var site = scn.GetDSStartingLocation();
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(1);
        scn.LSInitiateBattle(site);
        scn.SkipToEndOfPowerSegment(true);
    }

    @Test
    public void TwoIsEnoughCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Two Is Enough", row.name());
        assertEquals("You draw 2 battle destiny in a battle at a site in which your Freon Drevan takes part.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void FreonDrevanBattlingWithTwoBattleDestinyEarnsItForLightOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("freon"), scn.GetLSCard("hollis"), scn.GetLSCard("echo"), scn.GetDSCard("trooper"));

        lightBattles(scn);
        assertEquals(2, scn.GetLSBattleDestinyCount());
        scn.PassResponses("INITIAL_ATTRITION_CALCULATED");
        // The battle result is determined before Dark pays its battle damage.
        scn.PassAllResponsesUntil("Choose Force to lose or a card from battle to forfeit");

        awards.AssertEarned(scn.LS, ID);
        assertEquals("2", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void FreonDrevanBattlingWithOneBattleDestinyEarnsNothing() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("freon"), scn.GetLSCard("hollis"), scn.GetDSCard("trooper"));

        lightBattles(scn);
        assertEquals(1, scn.GetLSBattleDestinyCount());
        scn.PassResponses("INITIAL_ATTRITION_CALCULATED");
        // The battle result is determined before Dark pays its battle damage.
        scn.PassAllResponsesUntil("Choose Force to lose or a card from battle to forfeit");

        awards.AssertNobodyEarned(ID);
    }
}
