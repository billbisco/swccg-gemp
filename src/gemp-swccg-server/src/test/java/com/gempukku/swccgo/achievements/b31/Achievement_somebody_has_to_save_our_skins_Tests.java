package com.gempukku.swccgo.achievements.b31;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Somebody Has To Save Our Skins (somebody-has-to-save-our-skins), Battle, 3 points, Light Side.
 * Catalog wording: "Your Leia's Sporting Blaster or Leia's Blaster Rifle hits a target."
 * <p>
 * Leia's Sporting Blaster (Premiere): "May target a character, creature or vehicle for free. Draw destiny. Target hit if
 * destiny -1 > defense value." Leia Organa carries it at Tatooine: Marketplace against a Stormtrooper (defense value 1).
 * Near miss: the shot misses. Dark has no Leia weapon, so Dark never earns it.
 */
public class Achievement_somebody_has_to_save_our_skins_Tests {
    private static final String ID = "somebody-has-to-save-our-skins";

    private static VirtualTableScenario table() {
        return B31Table.open(
                new HashMap<>() {{
                    put("leia", "1_17");         // Leia Organa
                    put("blaster", "1_156");     // Leia's Sporting Blaster
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");     // Stormtrooper, defense value 1
                }});
    }

    private static void leiaFires(VirtualTableScenario scn, int destiny) {
        var marketplace = scn.GetDSStartingLocation();
        var blaster = scn.GetLSCard("blaster");
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("leia"), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetLSCard("leia"), blaster);
        scn.LSActivateForceCheat(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(marketplace);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(blaster, "Fire");
        scn.LSChooseCard(scn.GetDSCard("trooper"));
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
    }

    @Test
    public void SomebodyHasToSaveOurSkinsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Somebody Has To Save Our Skins", row.name());
        assertEquals("Your Leia's Sporting Blaster or Leia's Blaster Rifle hits a target.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void LeiasSportingBlasterHittingAStormtrooperEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 3 - 1 = 2 > defense value 1: hit.
        leiaFires(scn, 3);

        assertTrue(scn.GetDSCard("trooper").isHit());
        awards.AssertEarned(scn.LS, ID);
        assertEquals("Stormtrooper", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LeiasSportingBlasterMissingEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 2 - 1 = 1, not > defense value 1: miss.
        leiaFires(scn, 2);

        assertFalse(scn.GetDSCard("trooper").isHit());
        awards.AssertNobodyEarned(ID);
    }
}
