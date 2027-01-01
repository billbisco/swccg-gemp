package com.gempukku.swccgo.achievements.b23;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Nothing, I'm All Right (nothing-im-all-right), Battle, 3 points, Light Side.
 * Catalog wording: "Your starship fires a weapon twice in one battle with Targeting Computer."
 * <p>
 * Targeting Computer (1_39, on Light's X-wing at Tibrin): "If this starship is using a weapon during a battle, you may
 * fire that weapon twice, separately or combined. Subtract 1 from each destiny draw when firing." The weapon is an
 * X-wing Laser Cannon (7_162, "may use X Force; destiny + X > defense value"): with X = 0, destiny 5 - 1 = 4 beats a TIE
 * Fighter's maneuver 3. Dark has the Stalker and two TIE Fighters there. See {@link SpaceTable}.
 */
public class Achievement_nothing_im_all_right_Tests {
    private static final String ID = "nothing-im-all-right";

    @Test
    public void NothingImAllRightCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Nothing, I'm All Right", row.name());
        assertEquals("Your starship fires a weapon twice in one battle with Targeting Computer.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Light Side", row.side());
    }

    /** The X-wing (Laser Cannon and Targeting Computer) against the Stalker and two TIEs; Light initiates battle. */
    private static void battle(VirtualTableScenario scn) {
        var system = scn.GetLSStartingLocation();
        var xwing = scn.GetLSCard("xwing");
        scn.MoveCardsToLocation(system, xwing, scn.GetDSCard("stalker"), scn.GetDSCard("tie"), scn.GetDSCard("tie2"));
        scn.AttachCardsTo(xwing, scn.GetLSCard("xwlc"), scn.GetLSCard("tc"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(system);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    /** One Laser Cannon shot at {@code target} with X = 0 and destiny 5. */
    private static void shot(VirtualTableScenario scn, com.gempukku.swccgo.game.PhysicalCardImpl target) {
        scn.LSChooseCard(target);
        scn.LSDecided(0);
        scn.PrepareLSDestiny(5);
        scn.PassForceUseResponses();
        scn.PassWeaponFireWithDestinyDraw();
        assertTrue(target.isHit());
    }

    @Test
    public void FiringTheLaserCannonTwiceEarnsItForLightOnly() {
        var scn = SpaceTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        battle(scn);

        scn.LSUseCardAction(scn.GetLSCard("tc"), "Fire a weapon twice");
        scn.LSChoose("Separately");
        shot(scn, scn.GetDSCard("tie"));
        awards.AssertNobodyEarned(ID);
        shot(scn, scn.GetDSCard("tie2"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void FiringTheLaserCannonOnceEarnsNothing() {
        var scn = SpaceTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        battle(scn);

        // The cannon's own fire action: one shot, Targeting Computer unused.
        scn.LSUseCardAction(scn.GetLSCard("xwlc"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("tie"));
        scn.LSDecided(0);
        scn.PrepareLSDestiny(5);
        scn.PassForceUseResponses();
        scn.PassWeaponFireWithDestinyDraw();
        assertTrue(scn.GetDSCard("tie").isHit());

        awards.AssertNobodyEarned(ID);
    }
}
