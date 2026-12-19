package com.gempukku.swccgo.achievements.b30;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Coruscant Command (coruscant-command), Ships and places, 3 points, Dark Side.
 * Catalog wording: "You win a battle at a battleground while your general is at Coruscant: Imperial City."
 * <p>
 * Coruscant: Imperial City (7_277; dark side: "If your general here, during battles at all battlegrounds, add one
 * destiny to your total power only."). General Veers (3_87, power 3) is a general. Darth Vader (1_168, power 6) battles a
 * Rebel Trooper (1_28, power 1) at Dark's Tatooine: Marketplace, a battleground. Nobody draws battle destiny.
 */
public class Achievement_coruscant_command_Tests {
    private static final String ID = "coruscant-command";

    private static VirtualTableScenario table() {
        var scn = B30Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("imperialCity", "7_277");
                    put("veers", "3_87");
                    put("vader", "1_168");
                }});
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("imperialCity"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("rebel"));
        return scn;
    }

    /** Light owes {@code damage}, pays it from its Reserve Deck, and the battle ends. */
    private static void lightPays(VirtualTableScenario scn, int damage) {
        assertEquals(damage, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void CoruscantCommandCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Coruscant Command", row.name());
        assertEquals("You win a battle at a battleground while your general is at Coruscant: Imperial City.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void WinningWithVeersAtImperialCityEarnsItForDarkOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetDSCard("imperialCity"), scn.GetDSCard("veers"));
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassBattleStartResponses();
        scn.PassWeaponsSegmentActions();
        // Imperial City's destiny is drawn first and added to Dark's total power; Dark draws no battle destiny.
        scn.PrepareDSDestiny(2);
        scn.PassAllResponsesUntil("Do you want to draw 1 battle destiny?");
        scn.DSChooseNo();
        scn.PassAllResponses();

        // 6 + the added destiny 2 = 8 against 1: Light owes 7.
        lightPays(scn, 7);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void WinningWithVeersInTheBattleInsteadDoesNotEarnIt() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("veers"));

        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);

        // 6 + 3 = 9 against 1: Light owes 8.
        lightPays(scn, 8);

        awards.AssertNobodyEarned(ID);
    }
}
