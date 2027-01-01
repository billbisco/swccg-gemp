package com.gempukku.swccgo.achievements.b02;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Weapon Training (weapon-training), People, 3 points, Light Side.
 * Catalog wording: "Your Captain Panaka 'hits' a character with a blaster and an opponent loses 2 Force."
 * <p>
 * Captain Panaka: "Once per turn, if Panaka just fired a blaster and 'hit' a character, opponent loses 2 Force."
 * Panaka's Blaster: "Draw destiny. Target hit if destiny +2 > defense value." Panaka fires it at a Stormtrooper
 * (defense value = ability 1) at Naboo: Theed Palace Throne Room during a battle.
 */
public class Achievement_weapon_training_Tests {
    private static final String ID = "weapon-training";

    private static VirtualTableScenario table() {
        return B02Table.open(
                new HashMap<>() {{
                    put("throne", "12_083");    // Naboo: Theed Palace Throne Room (Light)
                    put("panaka", "12_002");    // Captain Panaka
                    put("blaster", "12_096");   // Panaka's Blaster
                    put("protector", "14_023"); // Panaka, Protector Of The Queen
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }});
    }

    @Test
    public void WeaponTrainingCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Weapon Training", row.name());
        assertEquals("Your Captain Panaka 'hits' a character with a blaster and an opponent loses 2 Force.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void PanakaHittingAStormtrooperEarnsItForLightOnly() {
        var scn = table();
        var throne = scn.GetLSCard("throne");
        var trooper = scn.GetDSCard("trooper");
        var blaster = scn.GetLSCard("blaster");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(throne);
        scn.MoveCardsToLocation(throne, scn.GetLSCard("panaka"), trooper);
        scn.AttachCardsTo(scn.GetLSCard("panaka"), blaster);
        scn.LSActivateForceCheat(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(throne);
        // Destiny 3 + 2 = 5 > defense value 1: hit.
        scn.PrepareLSDestiny(3);

        scn.LSUseCardAction(blaster, "Fire");
        scn.LSChooseCard(trooper);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        assertTrue(trooper.isHit());
        // Two required triggers on the hit: Panaka's Force loss and the blaster's +3 total power.
        scn.LSChooseAction("Make opponent lose 2 Force");
        scn.PassAllResponses();
        int lostBefore = scn.GetDSLostPileCount();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        // Dark loses exactly 2 Force to Panaka's game text.
        assertEquals(2, scn.GetDSLostPileCount() - lostBefore);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void PanakaProtectorOfTheQueenHittingWithTheSameBlasterEarnsNothing() {
        var scn = table();
        var throne = scn.GetLSCard("throne");
        var trooper = scn.GetDSCard("trooper");
        var blaster = scn.GetLSCard("blaster");
        var protector = scn.GetLSCard("protector");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(throne);
        scn.MoveCardsToLocation(throne, protector, trooper);
        scn.AttachCardsTo(protector, blaster);
        scn.LSActivateForceCheat(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(throne);
        // The same hit (3 + 2 = 5 > 1), but Panaka, Protector Of The Queen has no 'lose 2 Force' text.
        scn.PrepareLSDestiny(3);
        int lostBefore = scn.GetDSLostPileCount();

        scn.LSUseCardAction(blaster, "Fire");
        scn.LSChooseCard(trooper);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        assertTrue(trooper.isHit());
        assertEquals(0, scn.GetDSLostPileCount() - lostBefore);

        awards.AssertNobodyEarned(ID);
    }
}
