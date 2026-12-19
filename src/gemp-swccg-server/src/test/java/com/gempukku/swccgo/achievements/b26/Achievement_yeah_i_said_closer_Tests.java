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
 * Yeah, I Said Closer! (yeah-i-said-closer), People, 3 points, Light Side.
 * Catalog wording: "You win a battle in which your Nien Nunb and your General Calrissian both take part."
 * <p>
 * Nien Nunb (9_28, power 2): "When with General Calrissian may add one battle destiny." General Calrissian (9_13,
 * power 4). They battle at Dark's Tatooine: Marketplace; nobody draws battle destiny. Dark has a Stormtrooper (1_194,
 * power 1) and, in the losing game, Darth Vader (1_168, power 6).
 */
public class Achievement_yeah_i_said_closer_Tests {
    private static final String ID = "yeah-i-said-closer";

    private static VirtualTableScenario table() {
        return B26Table.open(
                Map.of("nien", "9_28", "lando", "9_13", "rebel", "1_28"),
                Map.of("trooper", "1_194", "vader", "1_168"));
    }

    @Test
    public void YeahISaidCloserCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Yeah, I Said Closer!", row.name());
        assertEquals("You win a battle in which your Nien Nunb and your General Calrissian both take part.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void NienNunbAndGeneralCalrissianWinningEarnItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("nien"), scn.GetLSCard("lando"), scn.GetDSCard("trooper"));

        // 2 + 4 = 6 against 1: Dark owes 5.
        B26Table.lightBattlesAndWins(scn, marketplace, 5);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void NienNunbWinningWithoutGeneralCalrissianEarnsNothing() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("nien"), scn.GetLSCard("rebel"), scn.GetDSCard("trooper"));

        // 2 + 1 = 3 against 1: Dark owes 2.
        B26Table.lightBattlesAndWins(scn, marketplace, 2);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void NienNunbAndGeneralCalrissianLosingEarnNothing() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("nien"), scn.GetLSCard("lando"),
                scn.GetDSCard("trooper"), scn.GetDSCard("vader"));

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        scn.LSInitiateBattle(marketplace);
        scn.SkipToDamageSegment(false);
        // 6 against 6 + 1 = 7: Light owes 1.
        assertEquals(1, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertNobodyEarned(ID);
    }
}
