package com.gempukku.swccgo.achievements.b20;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Fear Is My Ally (fear-is-my-ally), Duels and Lightsaber Combat, 3 points, Dark Side.
 * Catalog wording: "Your Dark Jedi wins lightsaber combat or a duel after using a combat card from Deep Hatred."
 * <p>
 * Played with real cards in CombatCardTable: Deep Hatred puts a destiny card under Darth Maul in Dark's deploy
 * phase, and Maul fights Obi-Wan in the lightsaber combat on the back of Let Them Make The First Move. Each player draws
 * 2 destiny; the lowest total loses 2 Force.
 */
public class Achievement_fear_is_my_ally_Tests {
    private static final String ID = "fear-is-my-ally";

    @Test
    public void FearIsMyAllyCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Fear Is My Ally", row.name());
        assertEquals("Your Dark Jedi wins lightsaber combat or a duel after using a combat card from Deep Hatred.", row.description());
        assertEquals(3, row.points());
        assertEquals("Duels and Lightsaber Combat", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void MaulWinningWithACombatCardEarnsItForDarkOnly() {
        var scn = CombatCardTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = CombatCardTable.darkReady(scn, 6);
        // Dark: combat card 6 + destiny 1 = 7. Light: 3 + 1 = 4. Dark wins by 3.
        CombatCardTable.stack(scn, 1, 0, 3, 1);

        CombatCardTable.darkStarts(scn, objective);
        CombatCardTable.darkUsesCombatCard(scn, scn.GetDSDestiny(6));
        scn.LSPayForceLossFromForcePile();
        scn.LSPayForceLossFromForcePile();
        scn.PassAllResponsesUntil("Choose Move action or Pass");
        assertEquals(Zone.AT_LOCATION, scn.GetLSCard("obi").getZone());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void MaulWinningWithoutUsingHisCombatCardDoesNotEarnIt() {
        var scn = CombatCardTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = CombatCardTable.darkReady(scn, 6);
        // Dark draws 5 + 4 = 9, Light 4 + 3 = 7: Dark wins by 2, and the combat card stays under Maul.
        CombatCardTable.stack(scn, 5, 4, 4, 3);

        CombatCardTable.darkStarts(scn, objective);
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.LSPayForceLossFromForcePile();
        scn.LSPayForceLossFromForcePile();
        scn.PassAllResponsesUntil("Choose Move action or Pass");
        assertEquals(Zone.STACKED_FACE_DOWN, scn.GetDSDestiny(6).getZone());

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void MaulLosingAfterUsingHisCombatCardDoesNotEarnIt() {
        var scn = CombatCardTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = CombatCardTable.darkReady(scn, 1);
        // Dark: combat card 1 + destiny 2 = 3. Light: 4 + 3 = 7. Light wins by 4.
        CombatCardTable.stack(scn, 2, 0, 4, 3);

        CombatCardTable.darkStarts(scn, objective);
        CombatCardTable.darkUsesCombatCard(scn, scn.GetDSDestiny(1));
        scn.DSPayForceLossFromForcePile();
        scn.DSPayForceLossFromForcePile();
        scn.PassAllResponsesUntil("Choose Move action or Pass");

        awards.AssertNobodyEarned(ID);
    }
}
