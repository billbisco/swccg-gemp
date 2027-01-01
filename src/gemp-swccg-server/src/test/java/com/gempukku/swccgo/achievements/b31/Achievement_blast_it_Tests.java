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
 * Blast It! (blast-it), Battle, 1 point, Generic.
 * Catalog wording: "Your Jawa Blaster or Bossk's Mortar Gun explodes, your Concussion Grenade draws a 0, or your Power
 * Harpoon crashes your own vehicle."
 * <p>
 * Jawa Blaster (Dark): "If destiny -1 > defense value, target hit. If destiny = 0, Jawa Blaster 'explodes' (weapon and
 * character firing it are lost)." Concussion Grenade (Light): "Draw destiny. All characters, weapons and devices with that
 * destiny number present at that site are lost. (Only your warrior is lost if destiny = 0.)" Near miss: the Jawa Blaster
 * draws a 3 and hits.
 */
public class Achievement_blast_it_Tests {
    private static final String ID = "blast-it";

    private static VirtualTableScenario table() {
        return B31Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");        // Rebel Trooper, warrior, defense value 1
                    put("grenade", "3_73");      // Concussion Grenade
                }},
                new HashMap<>() {{
                    put("jawa", "1_182");        // Jawa
                    put("blaster", "2_159");     // Jawa Blaster
                    put("trooper", "1_194");     // Stormtrooper
                }});
    }

    private static void jawaFires(VirtualTableScenario scn, int destiny) {
        var marketplace = scn.GetDSStartingLocation();
        var blaster = scn.GetDSCard("blaster");
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("jawa"), scn.GetDSCard("trooper"), scn.GetLSCard("rebel"));
        scn.AttachCardsTo(scn.GetDSCard("jawa"), blaster);
        scn.DSActivateForceCheat(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(marketplace);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(blaster, "Fire");
        scn.DSChooseCard(scn.GetLSCard("rebel"));
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
    }

    @Test
    public void BlastItCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Blast It!", row.name());
        assertEquals("Your Jawa Blaster or Bossk's Mortar Gun explodes, your Concussion Grenade draws a 0, or your Power Harpoon crashes your own vehicle.", row.description());
        assertEquals(1, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void AJawaBlasterThatDrawsZeroExplodesAndEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 0: the Jawa Blaster 'explodes'; the Jawa (and the blaster on him) are lost.
        jawaFires(scn, 0);
        // The Jawa goes to the Lost Pile with the blaster on him: Dark picks their order.
        scn.DSExpectDecision("Choose card to put on Lost Pile");
        scn.DSChooseCard(scn.GetDSCard("jawa"));
        scn.PassAllResponses();

        assertEquals(Zone.LOST_PILE, GameUtils.getZoneFromZoneTop(scn.GetDSCard("jawa").getZone()));
        assertEquals(Zone.LOST_PILE, GameUtils.getZoneFromZoneTop(scn.GetDSCard("blaster").getZone()));
        awards.AssertEarned(scn.DS, ID);
        assertEquals("Jawa Blaster", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AJawaBlasterThatDrawsThreeHitsAndEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 3 - 1 = 2 > defense value 1: the Rebel Trooper is hit; nothing explodes.
        jawaFires(scn, 3);

        assertTrue(scn.GetLSCard("rebel").isHit());
        assertTrue(scn.GetDSCard("jawa").getZone().isInPlay());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void AConcussionGrenadeThatDrawsZeroEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var rebel = scn.GetLSCard("rebel");
        var grenade = scn.GetLSCard("grenade");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, rebel, scn.GetDSCard("trooper"));
        scn.AttachCardsTo(rebel, grenade);
        scn.LSActivateForceCheat(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(marketplace);
        // Destiny 0: only Light's own warrior is lost, and the grenade with it.
        scn.PrepareLSDestiny(0);

        scn.LSUseCardAction(grenade, "Fire");
        scn.LSExpectDecision("Choose site to 'throw' grenade");
        scn.LSChooseCard(marketplace);
        scn.PassAllResponses();
        // The Rebel Trooper goes to the Lost Pile with the grenade on it: Light picks their order.
        scn.LSExpectDecision("Choose card to put on Lost Pile");
        scn.LSChooseCard(rebel);
        scn.PassAllResponses();

        assertEquals(Zone.LOST_PILE, GameUtils.getZoneFromZoneTop(rebel.getZone()));
        assertTrue(scn.GetDSCard("trooper").getZone().isInPlay());
        awards.AssertEarned(scn.LS, ID);
        assertEquals("Concussion Grenade", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }
}
