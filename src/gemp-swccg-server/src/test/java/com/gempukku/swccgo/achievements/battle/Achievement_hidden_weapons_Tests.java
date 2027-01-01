package com.gempukku.swccgo.achievements.battle;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Hidden Weapons (hidden-weapons), Battle group, 3 points.
 * Catalog wording: "You resolve Hidden Weapons."
 * Boba Fett is present in the weapons phase. Destiny 6 is the lost result. Destiny 1 is no effect.
 */
public class Achievement_hidden_weapons_Tests {
    private static final String ID = "hidden-weapons";

    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_028");
                }},
                new HashMap<>() {{
                    put("boba", "5_091");
                    put("hidden", "6_154");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HiddenWeaponsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Hidden Weapons", row.name());
        assertEquals("You resolve Hidden Weapons.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ResolvingHiddenWeaponsOnASixEarnsItForDarkSideOnly() {
        var scn = scenario();
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Destiny 6 is the lost result, which is a resolved Hidden Weapons.
        playHiddenWeapons(scn, trooper, 6);
        assertTrue(scn.GetLSLostPile().contains(trooper));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DestinyOneHasNoEffectAndDoesNotEarnIt() {
        var scn = scenario();
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Destiny 0-1 is no effect, so Hidden Weapons was played and not resolved.
        playHiddenWeapons(scn, trooper, 1);
        assertFalse(scn.GetLSLostPile().contains(trooper));
        assertTrue(trooper.getZone().isInPlay());

        awards.AssertNobodyEarned(ID);
    }

    private static void playHiddenWeapons(VirtualTableScenario scn, com.gempukku.swccgo.game.PhysicalCardImpl trooper, int destiny) {
        var site = scn.GetDSStartingLocation();
        var hidden = scn.GetDSCard("hidden");
        scn.MoveCardsToLocation(site, scn.GetDSCard("boba"), trooper);
        scn.MoveCardsToHand(hidden);
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(hidden);
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
    }
}
