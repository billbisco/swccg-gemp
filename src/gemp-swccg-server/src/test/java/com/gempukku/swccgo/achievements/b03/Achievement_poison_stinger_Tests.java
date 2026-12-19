package com.gempukku.swccgo.achievements.b03;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Poison Stinger (poison-stinger), People, 3 points, Light Side.
 * Catalog wording: "Your Dice Ibegon's poison stinger 'hits' an opponent's character."
 * <p>
 * Dice Ibegon (Premiere): if present where an opponent's character just fired a weapon, may use 1 Force to target that
 * character; draw destiny; if destiny = its ability, it is 'hit'. Here a Stormtrooper (ability 1) fires its Blaster
 * Rifle at a Rebel Trooper in Dark's battle at Tatooine: Marketplace, where Dice is present.
 */
public class Achievement_poison_stinger_Tests {
    private static final String ID = "poison-stinger";

    private static VirtualTableScenario table() {
        return B03Table.open(
                new HashMap<>() {{
                    put("dice", "1_007");
                    put("rebel", "1_028");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("rifle", "1_312");
                }});
    }

    @Test
    public void PoisonStingerCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Poison Stinger", row.name());
        assertEquals("Your Dice Ibegon's poison stinger 'hits' an opponent's character.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    /** Dark battles at the Marketplace and the Stormtrooper fires at the Rebel Trooper (destiny 0: a miss); Dice answers. */
    private static void stormtrooperFiresAndDiceStings(VirtualTableScenario scn, int stingerDestiny) {
        var site = B03Table.marketplace(scn);
        var trooper = scn.GetDSCard("trooper");
        var rifle = scn.GetDSCard("rifle");
        var dice = scn.GetLSCard("dice");
        scn.MoveCardsToLocation(site, dice, scn.GetLSCard("rebel"), trooper);
        scn.AttachCardsTo(trooper, rifle);
        scn.LSActivateForceCheat(1);
        scn.DSActivateForceCheat(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        // Rifle destiny 0 + 1 = 1, not greater than the Rebel Trooper's defense 1: a miss.
        scn.PrepareDSDestiny(0);
        scn.DSUseCardAction(rifle, "Fire");
        scn.DSChooseCard(scn.GetLSCard("rebel"));
        scn.PassForceUseResponses();
        scn.PassResponses("Fire ");
        scn.PassDestinyDrawResponses();
        assertFalse(scn.GetLSCard("rebel").isHit());

        // "Fired Blaster Rifle" responses: Dice's poison stinger answers the Stormtrooper that just fired.
        scn.PrepareLSDestiny(stingerDestiny);
        scn.LSUseCardAction(dice, "poison stinger");
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
    }

    @Test
    public void StingerDestinyEqualToTheStormtroopersAbilityEarnsItForLightOnly() {
        var scn = table();
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);

        // Destiny 1 = the Stormtrooper's ability 1: hit.
        stormtrooperFiresAndDiceStings(scn, 1);
        assertTrue(scn.GetDSCard("trooper").isHit());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void StingerDestinyAboveTheAbilityDoesNotEarnIt() {
        var scn = table();
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);

        // Destiny 2 is not the Stormtrooper's ability 1: no hit.
        stormtrooperFiresAndDiceStings(scn, 2);
        assertFalse(scn.GetDSCard("trooper").isHit());

        awards.AssertNobodyEarned(ID);
    }
}
