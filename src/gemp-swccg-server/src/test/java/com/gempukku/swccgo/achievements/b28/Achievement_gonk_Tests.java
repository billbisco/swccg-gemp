package com.gempukku.swccgo.achievements.b28;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Gonk! (gonk), People, 3 points, Generic.
 * Catalog wording: "Your power droid is drawn for battle destiny and doubles your total power."
 * <p>
 * EG-6 (Premiere, Dark) / EG-4 (Hoth, Light): "Destiny equals zero, but if drawn as a battle destiny where you have less
 * power than opponent, your total power present is doubled (once per battle)." The power droid is put on top of its
 * owner's Reserve Deck before the battle and drawn as the battle destiny. Battles are at Cloud City: Chasm Walkway, where
 * Cloud City Troopers are power 2.
 */
public class Achievement_gonk_Tests {
    private static final String ID = "gonk";

    private static VirtualTableScenario table() {
        return B28Table.open(
                new HashMap<>() {{
                    put("eg4", "3_8");          // EG-4 (Eegee-Four)
                    put("lando", "5_5");        // Lando Calrissian: power 2, ability 3
                    put("rebel", "1_28");       // Rebel Trooper: power 1, ability 1
                    put("cc1", "5_3");          // Cloud City Trooper: power 2, ability 1
                    put("cc2", "5_3");
                    put("cc3", "5_3");
                }},
                new HashMap<>() {{
                    put("eg6", "1_175");        // EG-6 (Eegee-Six)
                    put("emperor", "15_160");   // Emperor: power 4, ability 7
                    put("guard", "9_119");      // Royal Guard: power 3, ability 2
                    put("gunner", "3_88");      // Imperial Gunner: power 1, ability 1
                }});
    }

    @Test
    public void GonkCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Gonk!", row.name());
        assertEquals("Your power droid is drawn for battle destiny and doubles your total power.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void EG6DrawnWhileDarkHasLessPowerEarnsItForDarkOnly() {
        var scn = table();
        var walkway = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Emperor 4 against three Cloud City Troopers 2 + 2 + 2 = 6 (Light's ability 3 draws no battle destiny).
        scn.MoveCardsToLocation(walkway, scn.GetDSCard("emperor"), scn.GetLSCard("cc1"), scn.GetLSCard("cc2"), scn.GetLSCard("cc3"));

        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("eg6"));
        scn.DSInitiateBattle(walkway);
        scn.SkipToPowerSegment();
        scn.DSExpectDecision("draw 1 battle destiny");
        scn.DSChooseYes();
        scn.PassAllResponsesUntil("Choose Force to lose or a card from battle to forfeit");

        // 4 doubled = 8, plus destiny 0, against 6: Light owes 2.
        assertEquals(0, scn.GetDSTotalDestiny());
        assertTrue(scn.DSWonBattle());
        assertEquals(2, scn.GetUnpaidLSBattleDamage());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void EG4DrawnWhileLightHasLessPowerEarnsItForLightOnly() {
        var scn = table();
        var walkway = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Lando 2 + Rebel Trooper 1 = 3 (ability 4) against Royal Guard 3 + Imperial Gunner 1 = 4 (Dark's ability 3 draws none).
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("lando"), scn.GetLSCard("rebel"), scn.GetDSCard("guard"), scn.GetDSCard("gunner"));

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("eg4"));
        scn.LSInitiateBattle(walkway);
        scn.SkipToPowerSegment();
        scn.LSExpectDecision("draw 1 battle destiny");
        scn.LSChooseYes();
        scn.PassAllResponsesUntil("Choose Force to lose or a card from battle to forfeit");

        // 3 doubled = 6, plus destiny 0, against 4: Dark owes 2.
        assertEquals(0, scn.GetLSTotalDestiny());
        assertTrue(scn.LSWonBattle());
        assertEquals(2, scn.GetUnpaidDSBattleDamage());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void EG6DrawnWhileDarkAlreadyHasMorePowerDoesNotEarnIt() {
        var scn = table();
        var walkway = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Emperor 4 against one Cloud City Trooper 2: not less power, so nothing is doubled.
        scn.MoveCardsToLocation(walkway, scn.GetDSCard("emperor"), scn.GetLSCard("cc1"));

        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("eg6"));
        scn.DSInitiateBattle(walkway);
        scn.SkipToPowerSegment();
        scn.DSExpectDecision("draw 1 battle destiny");
        scn.DSChooseYes();
        scn.PassAllResponsesUntil("Choose Force to lose or a card from battle to forfeit");

        // 4 + destiny 0 against 2: Light owes 2.
        assertTrue(scn.DSWonBattle());
        assertEquals(2, scn.GetUnpaidLSBattleDamage());
        assertFalse(scn.IsBattleCanceled());
        awards.AssertNobodyEarned(ID);
    }
}
