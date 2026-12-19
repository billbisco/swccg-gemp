package com.gempukku.swccgo.achievements.b09;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Concentrate All Fire (concentrate-all-fire), Battle, 3 points, Generic.
 * Catalog wording: "Your artillery weapon hits or crashes a vehicle."
 * <p>
 * Both battles are at Tatooine: Marketplace (an exterior site). Artillery needs a warrior present to fire it and a
 * power droid as its power source.
 */
public class Achievement_concentrate_all_fire_Tests {
    private static final String ID = "concentrate-all-fire";

    private static VirtualTableScenario table() {
        return B09Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");       // Rebel Trooper, a warrior, defense value 1
                    put("eg4", "3_8");          // EG-4, power droid
                    put("atgar", "3_72");       // Atgar Laser Cannon
                    put("snowspeeder", "3_69"); // Snowspeeder, maneuver 4
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");    // Stormtrooper, a warrior
                    put("eg6", "1_175");        // EG-6, power droid
                    put("eweb", "3_159");       // E-web Blaster
                    put("scout", "3_156");      // Blizzard Scout 1, armor 4
                }});
    }

    @Test
    public void ConcentrateAllFireCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Concentrate All Fire", row.name());
        assertEquals("Your artillery weapon hits or crashes a vehicle.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void EwebHittingASnowspeederEarnsItForDarkOnly() {
        var scn = table();
        var snowspeeder = scn.GetLSCard("snowspeeder");
        var awards = darkFiresEweb(scn, snowspeeder, 4);
        // 4 + 1 = 5 > maneuver 4: hit.
        assertTrue(snowspeeder.isHit());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void EwebHittingARebelTrooperDoesNotEarnIt() {
        var scn = table();
        var rebel = scn.GetLSCard("rebel");
        var awards = darkFiresEweb(scn, rebel, 4);
        // 4 + 1 = 5 > defense value 1: hit, but a character is no vehicle.
        assertTrue(rebel.isHit());

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void AtgarCrashingBlizzardScoutOneEarnsItForLightOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        var atgar = scn.GetLSCard("atgar");
        var scout = scn.GetDSCard("scout");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("eg4"), scn.GetLSCard("rebel"), scn.GetDSCard("trooper"), scout);
        scn.AttachCardsTo(site, atgar);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(3);
        scn.LSInitiateBattle(site);

        scn.LSUseCardAction(atgar, "Fire");
        scn.LSChooseCard(scn.GetLSCard("rebel"));
        scn.LSChooseCard(scout);
        // 3 + 2 = 5 > armor 4: Blizzard Scout 1 crashes.
        scn.PrepareLSDestiny(3);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        assertTrue(scout.isCrashed());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    /** Dark battles at the Marketplace and fires the E-web Blaster at {@code target}, drawing {@code destiny}. */
    private static AchievementRecorder darkFiresEweb(VirtualTableScenario scn, com.gempukku.swccgo.game.PhysicalCardImpl target, int destiny) {
        var site = scn.GetDSStartingLocation();
        var eweb = scn.GetDSCard("eweb");
        var trooper = scn.GetDSCard("trooper");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("eg6"), trooper, scn.GetLSCard("rebel"), scn.GetLSCard("snowspeeder"));
        scn.AttachCardsTo(site, eweb);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);

        scn.DSUseCardAction(eweb, "Fire");
        scn.DSChooseCard(trooper);
        scn.DSChooseCard(target);
        scn.PrepareDSDestiny(destiny);
        scn.PassAllResponses();
        return awards;
    }
}
