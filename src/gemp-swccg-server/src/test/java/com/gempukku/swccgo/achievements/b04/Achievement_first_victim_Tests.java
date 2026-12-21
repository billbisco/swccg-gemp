package com.gempukku.swccgo.achievements.b04;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Head Hunter (first-victim), Characters, 3 points, Dark Side.
 * Catalog wording: "Your Amanaman or your Dannik Jerriko claims a victim."
 * <p>
 * Added by Bill 21 Dec 2026 (the old Head Hunter row, 2 victims, is now Serial Head Hunter).
 * Amanaman (Jabba's Palace): once per battle, may use 2 Force to 'behead' (place out of play) an opposing non-droid
 * character lost or forfeited where present. Dannik Jerriko (A New Hope): once per battle, may use 1 Force to 'eat the
 * soup' of (place out of play) an opposing non-droid character just lost or forfeited at the same site. Each battle here
 * is Dark's, at Tatooine: Marketplace, against one Rebel Trooper; nobody draws battle destiny and Light forfeits the
 * Rebel Trooper to pay the battle damage.
 */
public class Achievement_first_victim_Tests {
    private static final String ID = "first-victim";

    private static VirtualTableScenario table() {
        return B04Table.open(
                new HashMap<>() {{
                    put("rebel", "1_028");     // Rebel Trooper (Premiere), power 1, forfeit 2
                }},
                new HashMap<>() {{
                    put("amanaman", "6_092");     // Amanaman (Jabba's Palace), power 3
                    put("dannik", "2_084");     // Dannik Jerriko (A New Hope), power = 1 + total ability of its victims
                    put("trooper", "1_194");     // Stormtrooper (Premiere), power 1
                }});
    }

    @Test
    public void FirstVictimCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Head Hunter", row.name());
        assertEquals("Your Amanaman or your Dannik Jerriko claims a victim.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    /** Dark battles at the Marketplace and Light forfeits the Rebel Trooper to pay {@code damage}. */
    private static void darkBattlesAndLightForfeitsTheRebel(VirtualTableScenario scn, int damage) {
        var site = B04Table.marketplace(scn);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(damage, scn.GetUnpaidLSBattleDamage());
        // The Rebel Trooper's forfeit 2 pays it all.
        assertTrue(scn.AwaitingLSBattleDamagePayment());
        scn.LSChooseCard(scn.GetLSCard("rebel"));
    }

    /** {@code killer} takes the forfeited Rebel Trooper with {@code actionText}. */
    private static void takesTheRebel(VirtualTableScenario scn, PhysicalCardImpl killer, String actionText) {
        var rebel = scn.GetLSCard("rebel");
        scn.DSUseCardAction(killer, actionText);
        scn.PassAllResponses();
        assertEquals(Zone.OUT_OF_PLAY, rebel.getZone());
        scn.PassAllResponses();
    }

    @Test
    public void AmanamanBeheadingAVictimEarnsItForDarkOnly() {
        var scn = table();
        var amanaman = scn.GetDSCard("amanaman");
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(B04Table.marketplace(scn), amanaman, scn.GetLSCard("rebel"));

        // Amanaman 3 against 1: Light owes 2 and forfeits the Rebel Trooper; Amanaman 'beheads' it.
        darkBattlesAndLightForfeitsTheRebel(scn, 2);
        takesTheRebel(scn, amanaman, "'Behead'");

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        // One victim is not yet Serial Head Hunter.
        awards.AssertNobodyEarned("head-hunter");
    }

    @Test
    public void DannikJerrikoEatingTheSoupEarnsItForDarkOnly() {
        var scn = table();
        var dannik = scn.GetDSCard("dannik");
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(B04Table.marketplace(scn), dannik, scn.GetDSCard("trooper"), scn.GetLSCard("rebel"));

        // Dannik Jerriko 1 + Stormtrooper 1 = 2 against 1: Light owes 1 and forfeits the Rebel Trooper; Dannik Jerriko
        // eats its soup.
        darkBattlesAndLightForfeitsTheRebel(scn, 1);
        takesTheRebel(scn, dannik, "'Eat the soup'");

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AForfeitWithoutABeheadingDoesNotEarnIt() {
        var scn = table();
        var rebel = scn.GetLSCard("rebel");
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(B04Table.marketplace(scn), scn.GetDSCard("amanaman"), rebel);

        // Amanaman 3 against 1: Light forfeits the Rebel Trooper, and Dark does not 'behead' it.
        darkBattlesAndLightForfeitsTheRebel(scn, 2);
        scn.PassAllResponses();
        assertEquals("Lost Pile", rebel.getZone().getHumanReadable());

        awards.AssertNobodyEarned(ID);
    }
}
