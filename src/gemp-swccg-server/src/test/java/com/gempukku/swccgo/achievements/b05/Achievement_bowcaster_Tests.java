package com.gempukku.swccgo.achievements.b05;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Bowcaster (bowcaster), People, 3 points, Light Side.
 * Catalog wording: "Your Bowcaster or your Chewbacca's Bowcaster hits a character."
 * <p>
 * Bowcaster (Hoth): "Draw destiny. Add 1 if targeting a character. Target hit if total destiny > defense value."
 * Chewbacca's Bowcaster (Endor): "Draw two destiny. Target hit if total destiny > defense value." Both fired in a
 * battle at Dark's Tatooine: Marketplace at a Stormtrooper (defense value = ability 1).
 */
public class Achievement_bowcaster_Tests {
    private static final String ID = "bowcaster";

    private static VirtualTableScenario table() {
        return B05Table.open(
                new HashMap<>() {{
                    put("wookiee", "7_50");     // Wookiee (Bowcaster's X = 1 on him)
                    put("bowcaster", "2_77");   // Bowcaster
                    put("chewie", "8_2");       // Chewbacca Of Kashyyyk
                    put("chewiesbow", "8_86");  // Chewbacca's Bowcaster
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");    // Stormtrooper, ability 1
                }});
    }

    @Test
    public void BowcasterCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Bowcaster", row.name());
        assertEquals("Your Bowcaster or your Chewbacca's Bowcaster hits a character.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void BowcasterHittingAStormtrooperEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var trooper = scn.GetDSCard("trooper");
        var bowcaster = scn.GetLSCard("bowcaster");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("wookiee"), trooper);
        scn.AttachCardsTo(scn.GetLSCard("wookiee"), bowcaster);
        scn.LSActivateForceCheat(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(marketplace);
        // Destiny 1 + 1 (targeting a character) = 2 > defense value 1: hit.
        scn.PrepareLSDestiny(1);

        scn.LSUseCardAction(bowcaster, "Fire");
        scn.LSChooseCard(trooper);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        assertTrue(trooper.isHit());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void ChewbaccasBowcasterHittingAStormtrooperEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var trooper = scn.GetDSCard("trooper");
        var bowcaster = scn.GetLSCard("chewiesbow");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("chewie"), trooper);
        scn.AttachCardsTo(scn.GetLSCard("chewie"), bowcaster);
        scn.LSActivateForceCheat(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(marketplace);
        // Destiny 1 + 1 = 2 > defense value 1: hit.
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(1);

        scn.LSUseCardAction(bowcaster, "Fire");
        scn.LSChooseCard(trooper);
        scn.PassWeaponFireWithDestinyDraw(2);
        scn.PassAllResponses();
        assertTrue(trooper.isHit());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void BowcasterMissingEarnsNothing() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var trooper = scn.GetDSCard("trooper");
        var bowcaster = scn.GetLSCard("bowcaster");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("wookiee"), trooper);
        scn.AttachCardsTo(scn.GetLSCard("wookiee"), bowcaster);
        scn.LSActivateForceCheat(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(marketplace);
        // Destiny 0 + 1 = 1, not > defense value 1: miss.
        scn.PrepareLSDestiny(0);

        scn.LSUseCardAction(bowcaster, "Fire");
        scn.LSChooseCard(trooper);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        assertFalse(trooper.isHit());

        awards.AssertNobodyEarned(ID);
    }
}
