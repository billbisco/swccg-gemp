package com.gempukku.swccgo.achievements.b25;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Friend And Protector (friend-and-protector), People, 3 points, Light Side.
 * Catalog wording: "Your Talz forfeits itself in place of your other character hit by a weapon at the same site,
 * restoring that character."
 * <p>
 * Talz (Premiere): "May forfeit in place of any other character hit by a weapon at same site, restoring that character
 * to normal." Dark battles at its Tatooine: Marketplace and a Stormtrooper's Blaster Rifle hits Kabe (destiny 3 + 1
 * against her defense value 1). In the damage segment Light either uses the Talz or forfeits Kabe.
 */
public class Achievement_friend_and_protector_Tests {
    private static final String ID = "friend-and-protector";

    private static VirtualTableScenario table() {
        return B25Table.open(
                new HashMap<>() {{
                    put("talz", "1_31");        // Talz
                    put("kabe", "1_14");        // Kabe
                }},
                new HashMap<>() {{
                    put("trooper1", "1_194");   // Stormtrooper
                    put("trooper2", "1_194");   // Stormtrooper
                    put("rifle", "1_312");      // Blaster Rifle
                }});
    }

    @Test
    public void FriendAndProtectorCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Friend And Protector", row.name());
        assertEquals("Your Talz forfeits itself in place of your other character hit by a weapon at the same site, restoring that character.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Light Side", row.side());
    }

    /** Dark battles at the Marketplace, its Blaster Rifle hits Kabe, and the battle reaches the damage segment. */
    private static void kabeIsHitInABattle(VirtualTableScenario scn) {
        var marketplace = scn.GetDSStartingLocation();
        var trooper = scn.GetDSCard("trooper1");
        var rifle = scn.GetDSCard("rifle");
        var kabe = scn.GetLSCard("kabe");
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("talz"), kabe, trooper, scn.GetDSCard("trooper2"));
        scn.AttachCardsTo(trooper, rifle);
        scn.DSActivateForceCheat(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(marketplace);
        scn.PrepareDSDestiny(3);
        scn.DSUseCardAction(rifle, "Fire");
        scn.DSChooseCard(kabe);
        scn.PassForceUseResponses();
        scn.PassResponses("Fire ");
        scn.PassDestinyDrawResponses();
        scn.PassAllResponses();
        assertTrue(kabe.isHit());
        scn.PassWeaponsSegmentActions();
        scn.SkipToDamageSegment(false);
        scn.LSExpectDecision("Battle damage segment");
    }

    @Test
    public void TalzForfeitingInPlaceOfKabeEarnsItForLightOnly() {
        var scn = table();
        var talz = scn.GetLSCard("talz");
        var kabe = scn.GetLSCard("kabe");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        kabeIsHitInABattle(scn);
        scn.LSUseCardAction(talz, "Forfeit to restore 'hit' character");
        scn.LSChooseCard(kabe);
        scn.PassAllResponses();

        assertFalse(kabe.isHit());
        assertEquals(Zone.TOP_OF_LOST_PILE, talz.getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void ForfeitingKabeHerselfDoesNotEarnIt() {
        var scn = table();
        var talz = scn.GetLSCard("talz");
        var kabe = scn.GetLSCard("kabe");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        kabeIsHitInABattle(scn);
        // Light passes on the Talz and forfeits the 'hit' Kabe.
        scn.LSPass();
        scn.LSExpectDecision("Choose a card from battle to forfeit");
        scn.LSChooseCard(kabe);
        scn.PassAllResponses();

        assertEquals(Zone.TOP_OF_LOST_PILE, kabe.getZone());
        assertTrue(talz.getZone().isInPlay());
        awards.AssertNobodyEarned(ID);
    }
}
