package com.gempukku.swccgo.achievements.b20;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Your Focus Determines Your Reality (your-focus-determines-your-reality), Duels and Lightsaber Combat, 3 points, Light Side.
 * Catalog wording: "Your Jedi wins lightsaber combat or a duel after using a combat card from Inner Strength."
 * <p>
 * Played with real cards in CombatCardTable: Inner Strength puts a destiny card under Obi-Wan in Light's deploy
 * phase, and Obi-Wan fights Darth Maul in the lightsaber combat on the back of We'll Handle This. Each player draws 2
 * destiny; the lowest total loses 2 Force.
 */
public class Achievement_your_focus_determines_your_reality_Tests {
    private static final String ID = "your-focus-determines-your-reality";

    @Test
    public void YourFocusDeterminesYourRealityCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Your Focus Determines Your Reality", row.name());
        assertEquals("Your Jedi wins lightsaber combat or a duel after using a combat card from Inner Strength.", row.description());
        assertEquals(3, row.points());
        assertEquals("Duels and Lightsaber Combat", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void ObiWanWinningWithACombatCardEarnsItForLightOnly() {
        var scn = CombatCardTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = CombatCardTable.lightReady(scn, 6);
        // Light: combat card 6 + destiny 1 = 7. Dark: 3 + 1 = 4. Light wins by 3.
        CombatCardTable.stack(scn, 3, 1, 1, 0);

        CombatCardTable.lightStarts(scn, objective);
        CombatCardTable.lightUsesCombatCard(scn, scn.GetLSDestiny(6));
        scn.DSPayForceLossFromForcePile();
        scn.DSPayForceLossFromForcePile();
        scn.PassAllResponsesUntil("Choose Move action or Pass");
        assertEquals(Zone.AT_LOCATION, scn.GetDSCard("maul").getZone());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void ObiWanWinningWithoutUsingHisCombatCardDoesNotEarnIt() {
        var scn = CombatCardTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = CombatCardTable.lightReady(scn, 6);
        // Light draws 5 + 4 = 9, Dark 4 + 3 = 7: Light wins by 2, and the combat card stays under Obi-Wan.
        CombatCardTable.stack(scn, 4, 3, 5, 4);

        CombatCardTable.lightStarts(scn, objective);
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.DSPayForceLossFromForcePile();
        scn.DSPayForceLossFromForcePile();
        scn.PassAllResponsesUntil("Choose Move action or Pass");
        assertEquals(Zone.STACKED_FACE_DOWN, scn.GetLSDestiny(6).getZone());

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ObiWanLosingAfterUsingHisCombatCardDoesNotEarnIt() {
        var scn = CombatCardTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = CombatCardTable.lightReady(scn, 1);
        // Light: combat card 1 + destiny 2 = 3. Dark: 4 + 3 = 7. Dark wins by 4.
        CombatCardTable.stack(scn, 4, 3, 2, 0);

        CombatCardTable.lightStarts(scn, objective);
        CombatCardTable.lightUsesCombatCard(scn, scn.GetLSDestiny(1));
        scn.LSPayForceLossFromForcePile();
        scn.LSPayForceLossFromForcePile();
        scn.PassAllResponsesUntil("Choose Move action or Pass");

        awards.AssertNobodyEarned(ID);
    }
}
