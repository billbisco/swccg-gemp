package com.gempukku.swccgo.achievements.b32;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Boushh's Disguise (boushhs-disguise), Battle, 3 points, Light Side.
 * Catalog wording: "You win a battle in which your Rebel wearing Mercenary Armor takes part."
 * <p>
 * Mercenary Armor (10_11): "Use 2 Force (free on Leia) to deploy on a Rebel without armor. Character gains spy skill,
 * power +3 ..." Leia Organa (1_17, power 3, a Rebel) wears it at Light's Cloud City: Chasm Walkway against a
 * Stormtrooper (1_194, power 1), and in the near miss also Darth Vader (1_168, power 6). Light deploys the armor on
 * Leia in its deploy phase.
 */
public class Achievement_boushhs_disguise_Tests {
    private static final String ID = "boushhs-disguise";

    @Test
    public void BoushhsDisguiseCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Boushh's Disguise", row.name());
        assertEquals("You win a battle in which your Rebel wearing Mercenary Armor takes part.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Light Side", row.side());
    }

    private static VirtualTableScenario leiaInTheArmor() {
        var scn = B32Table.open(Map.of("leia", "1_17", "armor", "10_11"), Map.of("storm", "1_194", "vader", "1_168"));
        scn.StartGame();
        var leia = scn.GetLSCard("leia");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leia, scn.GetDSCard("storm"));
        // Light deploys the armor on Leia, for free.
        scn.MoveCardsToLSHand(scn.GetLSCard("armor"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("armor"));
        scn.LSChooseCard(leia);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(leia, scn.GetLSCard("armor")));
        return scn;
    }

    @Test
    public void LeiaInTheArmorWinningEarnsItForLightOnly() {
        var scn = leiaInTheArmor();
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToPhase(Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        scn.LSInitiateBattle(scn.GetLSStartingLocation());
        scn.SkipToDamageSegment(false);
        // Leia (power 3; the armor's +3 does not apply in GEMP today, see batch-b32.md) against the Stormtrooper's 1.
        assertTrue(scn.LSWonBattle());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.LS, ID);
        assertEquals("Leia Organa", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LeiaInTheArmorLosingEarnsNothing() {
        var scn = leiaInTheArmor();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(1);
        scn.DSInitiateBattle(scn.GetLSStartingLocation());
        scn.SkipToDamageSegment(false);
        // Vader 6 + the Stormtrooper 1 = 7 against Leia: Dark wins whether or not the armor's +3 applies.
        assertTrue(scn.DSWonBattle());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertNobodyEarned(ID);
    }
}
