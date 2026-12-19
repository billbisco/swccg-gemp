package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.GameUtils;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Fire In The Hole (fire-in-the-hole), Battle, 3 points, Generic.
 * Catalog wording: "Your Concussion Grenade or Bossk's Mortar Gun makes 1 or more of an opponent's cards lost."
 * <p>
 * Concussion Grenade (3_73, Light) on a Rebel Trooper (1_28, destiny 1): "May 'throw' at same or adjacent site. Draw
 * destiny. All characters, weapons and devices with that destiny number present at that site are lost. (Only your
 * warrior is lost if destiny = 0.) Concussion Grenade also lost." Bossk's Mortar Gun (4_175, Dark) on Bossk (4_92,
 * destiny 1): "May fire using 2 Force. Draw destiny. If destiny &gt; 0, one card with that destiny number at same site
 * is lost (your choice)." The targets, at Tatooine: Marketplace: a Snowtrooper (3_91) and an Echo Base Trooper (3_6),
 * both destiny 3.
 */
public class Achievement_fire_in_the_hole_Tests {
    private static final String ID = "fire-in-the-hole";

    @Test
    public void FireInTheHoleCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Fire In The Hole", row.name());
        assertEquals("Your Concussion Grenade or Bossk's Mortar Gun makes 1 or more of an opponent's cards lost.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    private static VirtualTableScenario table() {
        var scn = B24Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");
                    put("grenade", "3_73");
                    put("echo", "3_6");
                }},
                new HashMap<>() {{
                    put("bossk", "4_92");
                    put("mortar", "4_175");
                    put("snow", "3_91");
                }});
        scn.StartGame();
        return scn;
    }

    /** The Rebel Trooper with the grenade and the Snowtrooper at the Marketplace; Light battles there and throws it. */
    private static void rebelThrows(VirtualTableScenario scn, int destiny) {
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("rebel"), scn.GetDSCard("snow"));
        scn.AttachCardsTo(scn.GetLSCard("rebel"), scn.GetLSCard("grenade"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("grenade"), "Fire");
        scn.LSExpectDecision("Choose site to 'throw' grenade");
        scn.LSChooseCard(site);
    }

    @Test
    public void TheGrenadeMakingTheSnowtrooperLostEarnsItForLightOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 3: the Snowtrooper's destiny number.
        rebelThrows(scn, 3);
        scn.PassAllResponses();
        // The Concussion Grenade is destiny 3 too: Light picks the order of the cards lost at once.
        scn.LSExpectDecision("Choose card to be lost");
        scn.LSChooseCard(scn.GetDSCard("snow"));
        scn.PassAllResponses();

        assertEquals(Zone.LOST_PILE, GameUtils.getZoneFromZoneTop(scn.GetDSCard("snow").getZone()));
        awards.AssertEarned(scn.LS, ID);
        assertEquals("Snowtrooper", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void BossksMortarGunMakingTheEchoBaseTrooperLostEarnsItForDarkOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var site = scn.GetDSStartingLocation();
        var echo = scn.GetLSCard("echo");
        scn.MoveCardsToLocation(site, scn.GetDSCard("bossk"), echo);
        scn.AttachCardsTo(scn.GetDSCard("bossk"), scn.GetDSCard("mortar"));
        scn.DSActivateForceCheat(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);

        // Destiny 3: the Echo Base Trooper's destiny number.
        scn.PrepareDSDestiny(3);
        scn.DSUseCardAction(scn.GetDSCard("mortar"), "Fire");
        scn.PassAllResponses();

        assertEquals(Zone.LOST_PILE, GameUtils.getZoneFromZoneTop(echo.getZone()));
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AGrenadeDestinyOfZeroLosesOnlyTheThrowerAndEarnsNothing() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 0: only Light's own warrior is lost.
        rebelThrows(scn, 0);
        scn.PassAllResponses();
        // The Rebel Trooper goes to the Lost Pile with the grenade on it: Light picks their order.
        scn.LSExpectDecision("Choose card to put on Lost Pile");
        scn.LSChooseCard(scn.GetLSCard("rebel"));
        scn.PassAllResponses();

        assertEquals(Zone.LOST_PILE, GameUtils.getZoneFromZoneTop(scn.GetLSCard("rebel").getZone()));
        assertTrue(scn.GetDSCard("snow").getZone().isInPlay());
        awards.AssertNobodyEarned(ID);
    }
}
