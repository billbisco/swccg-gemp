package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * No Disintegrations (no-disintegrations), Battle, 3 points, Generic.
 * Catalog wording: "Your weapon captures an opponent's character or returns it to their hand."
 * <p>
 * Zuckuss' Snare Rifle (4_180, Dark) on Zuckuss (4_107): "May target a character or creature using 2 Force. Draw
 * destiny. Character captured if destiny -1 &gt; defense value." Stun Blaster (112_8, Light) on a Rebel Trooper
 * (1_28): "May target a character ... using 2 Force. Draw destiny. Return character (and cards deployed on character)
 * to owner's hand if destiny +1 &gt; defense value." Battles at Tatooine: Marketplace against a defense value 1
 * Rebel Trooper or Stormtrooper (1_194).
 */
public class Achievement_no_disintegrations_Tests {
    private static final String ID = "no-disintegrations";

    @Test
    public void NoDisintegrationsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("No Disintegrations", row.name());
        assertEquals("Your weapon captures an opponent's character or returns it to their hand.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    private static VirtualTableScenario table() {
        var scn = B24Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");
                    put("rebel2", "1_28");
                    put("stunBlaster", "112_8");
                }},
                new HashMap<>() {{
                    put("zuckuss", "4_107");
                    put("snareRifle", "4_180");
                    put("stormtrooper", "1_194");
                }});
        scn.StartGame();
        return scn;
    }

    /** Zuckuss and the Rebel Trooper at the Marketplace; Dark battles there and fires the Snare Rifle, destiny {@code destiny}. */
    private static void zuckussFires(VirtualTableScenario scn, int destiny) {
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("zuckuss"), scn.GetLSCard("rebel"), scn.GetLSCard("rebel2"));
        scn.AttachCardsTo(scn.GetDSCard("zuckuss"), scn.GetDSCard("snareRifle"));
        scn.DSActivateForceCheat(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("snareRifle"), "Fire");
        scn.DSExpectDecision("Choose target");
        scn.DSChooseCard(scn.GetLSCard("rebel"));
        scn.PassAllResponses();
    }

    @Test
    public void ZuckussSnareRifleCapturingTheRebelTrooperEarnsItForDarkOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 3 - 1 = 2 > defense value 1.
        zuckussFires(scn, 3);
        scn.DSExpectDecision("Choose option for capturing");
        scn.DSChooseSeizeCaptive();
        scn.PassAllResponses();

        assertTrue(scn.GetLSCard("rebel").isCaptive());
        awards.AssertEarned(scn.DS, ID);
        assertEquals("Rebel Trooper", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheStunBlasterReturningTheStormtrooperToHandEarnsItForLightOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var site = scn.GetDSStartingLocation();
        var stormtrooper = scn.GetDSCard("stormtrooper");
        scn.MoveCardsToLocation(site, scn.GetLSCard("rebel"), stormtrooper);
        scn.AttachCardsTo(scn.GetLSCard("rebel"), scn.GetLSCard("stunBlaster"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(3);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();

        // Destiny 1 + 1 = 2 > defense value 1.
        scn.PrepareLSDestiny(1);
        scn.LSUseCardAction(scn.GetLSCard("stunBlaster"), "Fire");
        scn.LSExpectDecision("Choose target");
        scn.LSChooseCard(stormtrooper);
        scn.PassAllResponses();

        assertEquals(Zone.HAND, stormtrooper.getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ZuckussSnareRifleMissingEarnsNothing() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 2 - 1 = 1, not more than defense value 1.
        zuckussFires(scn, 2);

        assertTrue(scn.GetLSCard("rebel").getZone().isInPlay());
        assertFalse(scn.GetLSCard("rebel").isCaptive());
        awards.AssertNobodyEarned(ID);
    }
}
