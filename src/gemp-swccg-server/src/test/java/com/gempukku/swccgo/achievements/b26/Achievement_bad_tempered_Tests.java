package com.gempukku.swccgo.achievements.b26;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Bad Tempered (bad-tempered), People, 1 point, Dark Side.
 * Catalog wording: "Your Sebulba makes an opponent's character power -3."
 * <p>
 * Sebulba (11_62, power 4, ability 2): "Once per battle, may use 1 Force to make an opponent's character of ability
 * &lt; 3 at same site power -3 for remainder of turn." Dark's Sebulba battles Light's Rebel Trooper (1_28, power 1,
 * ability 1) at Dark's Tatooine: Marketplace. Neither side draws battle destiny (ability 2 and 1).
 */
public class Achievement_bad_tempered_Tests {
    private static final String ID = "bad-tempered";

    private static VirtualTableScenario table() {
        return B26Table.open(Map.of("rebel", "1_28"), Map.of("sebulba", "11_62"));
    }

    @Test
    public void BadTemperedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Bad Tempered", row.name());
        assertEquals("Your Sebulba makes an opponent's character power -3.", row.description());
        assertEquals(1, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    /** Dark initiates a battle at the Marketplace and reaches its weapons segment action. */
    private static void startBattle(VirtualTableScenario scn) {
        var marketplace = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("sebulba"), scn.GetLSCard("rebel"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(3);
        scn.DSInitiateBattle(marketplace);
        scn.PassBattleStartResponses();
        scn.DSExpectDecision("Choose weapons segment action");
    }

    /** The rest of the battle with no battle destiny: Light owes {@code damage} and pays it from the Reserve Deck. */
    private static void finishBattle(VirtualTableScenario scn, int damage) {
        scn.SkipToDamageSegment(false);
        assertEquals(damage, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void SebulbaMakingTheRebelTrooperPowerMinus3EarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        startBattle(scn);

        scn.DSUseCardAction(scn.GetDSCard("sebulba"), "Reduce a character's power");
        scn.DSChooseCard(scn.GetLSCard("rebel"));
        scn.PassAllResponses();
        // 1 - 3: the Rebel Trooper is power 0.
        assertEquals(0, scn.GetPower(scn.GetLSCard("rebel")), scn.epsilon);
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);

        // Sebulba's 4 against 0: Light owes 4.
        finishBattle(scn, 4);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void ABattleWhereSebulbaDoesNotUseHisTextEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        startBattle(scn);

        // Sebulba's 4 against the Rebel Trooper's 1: Light owes 3.
        finishBattle(scn, 3);

        awards.AssertNobodyEarned(ID);
    }
}
