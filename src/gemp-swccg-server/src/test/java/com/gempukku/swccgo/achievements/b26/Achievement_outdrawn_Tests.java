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
 * Outdrawn (outdrawn), People, 3 points, Light Side.
 * Catalog wording: "Your Kal'Falnl C'ndros resets an opponent's total battle destiny to 0."
 * <p>
 * Kal'Falnl C'ndros (1_15, power 1): "When in a battle, if both players draw only one battle destiny and yours is
 * higher, reduces opponent's total battle destiny to zero." Kal'Falnl and Luke Skywalker (1_19, power 3) battle Darth
 * Vader (1_168, power 6, forfeit 8: "adds 1 to each of your battle destiny draws", immune to attrition &lt; 5) at
 * Dark's Tatooine: Marketplace. Each player draws one battle destiny.
 */
public class Achievement_outdrawn_Tests {
    private static final String ID = "outdrawn";

    private static VirtualTableScenario table() {
        return B26Table.open(Map.of("luke", "1_19", "kal", "1_15"), Map.of("vader", "1_168"));
    }

    @Test
    public void OutdrawnCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Outdrawn", row.name());
        assertEquals("Your Kal'Falnl C'ndros resets an opponent's total battle destiny to 0.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    /** Light battles at the Marketplace; Light draws {@code lightDestiny}, Dark draws {@code darkDestiny} (+1 from Vader). */
    private static void battle(VirtualTableScenario scn, int lightDestiny, int darkDestiny) {
        var marketplace = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("vader"), scn.GetLSCard("kal"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(3);
        scn.LSInitiateBattle(marketplace);
        scn.PrepareLSDestiny(lightDestiny);
        scn.PrepareDSDestiny(darkDestiny);
        scn.SkipToDamageSegment(true);
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSBattleDestinyCount());
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void AHigherDestinyResetsVadersTotalAndEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        battle(scn, 5, 2);
        // Light's 5 beats Dark's 2 + 1 = 3, so Dark's total battle destiny is 0. 3 + 1 + 5 = 9 against 6 + 0:
        // Dark owes 3 and attrition 5; Vader (forfeit 8) is forfeited for both.
        assertEquals(0, scn.GetDSTotalDestiny(), scn.epsilon);
        assertEquals(3, scn.GetUnpaidDSBattleDamage());
        scn.DSPayBattleDamageFromCardInPlay(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void ADestinyThatIsNotHigherEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        battle(scn, 3, 3);
        // Light's 3 is not higher than Dark's 3 + 1 = 4: no reset. 3 + 1 + 3 = 7 against 6 + 4 = 10: Light owes 3 and
        // attrition 4; Luke (forfeit 7) is forfeited for both. Dark's attrition of 3 does not touch Vader (immune < 5).
        assertEquals(4, scn.GetDSTotalDestiny(), scn.epsilon);
        assertEquals(3, scn.GetUnpaidLSBattleDamage());
        scn.LSPayBattleDamageFromCardInPlay(scn.GetLSCard("luke"));
        scn.DSExpectDecision("Choose a card from battle to forfeit (if desired)");
        scn.DSPass();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertNobodyEarned(ID);
    }
}
