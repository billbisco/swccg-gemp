package com.gempukku.swccgo.achievements.b31;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.GameUtils;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Gall Garrison (gall-garrison), Battle, 3 points, Dark Side.
 * Catalog wording: "Your Gall makes a character just 'hit' by a blaster or rifle lost."
 * <p>
 * Gall (Death Star II, Dark Side text): "While you occupy, once per battle you may choose a target just 'hit' by a blaster
 * or rifle (except Permanent weapons) to be lost." Dark's TIE Fighter occupies Gall; at Tatooine: Marketplace Dark's
 * Stormtrooper hits a Rebel Trooper with a Blaster Rifle ("Target hit if destiny +1 &gt; defense value"). Near miss: Dark
 * lets the hit stand and does not use Gall. Light has no Gall text, so Light never earns it.
 */
public class Achievement_gall_garrison_Tests {
    private static final String ID = "gall-garrison";

    private static VirtualTableScenario table() {
        return B31Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");        // Rebel Trooper, defense value 1
                }},
                new HashMap<>() {{
                    put("gall", "9_148");        // Gall
                    put("tie", "1_304");         // TIE Fighter (permanent pilot)
                    put("trooper", "1_194");     // Stormtrooper
                    put("rifle", "1_312");       // Blaster Rifle
                }});
    }

    /** Dark occupies Gall, battles at the Marketplace and hits the Rebel Trooper; stops in the responses to the hit, where Gall's text may be used. */
    private static void darkHitsTheRebel(VirtualTableScenario scn) {
        var marketplace = scn.GetDSStartingLocation();
        var gall = scn.GetDSCard("gall");
        var rifle = scn.GetDSCard("rifle");
        scn.MoveLocationToTable(gall);
        scn.MoveCardsToLocation(gall, scn.GetDSCard("tie"));
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("trooper"), scn.GetLSCard("rebel"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), rifle);
        scn.DSActivateForceCheat(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(marketplace);
        // Destiny 1 + 1 = 2 > defense value 1: hit.
        scn.PrepareDSDestiny(1);
        scn.DSUseCardAction(rifle, "Fire");
        scn.DSChooseCard(scn.GetLSCard("rebel"));
        scn.PassResponses("Use 2 Force");
        scn.PassResponses("Fire ");
        scn.PassDestinyDrawResponses();
        scn.PassResponses("ABOUT_TO_BE_HIT");
        assertTrue(scn.GetLSCard("rebel").isHit());
    }

    @Test
    public void GallGarrisonCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Gall Garrison", row.name());
        assertEquals("Your Gall makes a character just 'hit' by a blaster or rifle lost.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void GallMakingTheHitRebelTrooperLostEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        darkHitsTheRebel(scn);

        // Light answers the hit first, then Dark uses Gall.
        scn.LSPass();
        scn.DSUseCardAction(scn.GetDSCard("gall"));
        scn.DSExpectDecision("Target character");
        scn.DSChooseCard(scn.GetLSCard("rebel"));
        scn.PassAllResponses();

        assertEquals(Zone.LOST_PILE, GameUtils.getZoneFromZoneTop(scn.GetLSCard("rebel").getZone()));
        awards.AssertEarned(scn.DS, ID);
        assertEquals("Rebel Trooper", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AHitThatGallLeavesAloneEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        darkHitsTheRebel(scn);

        scn.PassAllResponses();

        assertTrue(scn.GetLSCard("rebel").getZone().isInPlay());
        awards.AssertNobodyEarned(ID);
    }
}
