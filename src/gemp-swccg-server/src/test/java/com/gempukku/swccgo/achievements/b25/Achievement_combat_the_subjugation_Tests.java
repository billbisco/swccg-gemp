package com.gempukku.swccgo.achievements.b25;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Combat The Subjugation (combat-the-subjugation), People, 3 points, Light Side.
 * Catalog wording: "Your Orrimaarko makes an opponent lose 2 Force after a battle you win against an Imperial."
 * <p>
 * Orrimaarko (Endor), power 4: "When Orrimaarko is in a battle you just won against an Imperial, opponent must lose 2
 * Force." Light's Orrimaarko attacks at Dark's Tatooine: Marketplace. No battle destiny is drawn.
 */
public class Achievement_combat_the_subjugation_Tests {
    private static final String ID = "combat-the-subjugation";

    private static VirtualTableScenario table() {
        return B25Table.open(
                new HashMap<>() {{
                    put("orrimaarko", "8_23");  // Orrimaarko, power 4
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");    // Stormtrooper (Imperial), power 1
                    put("rodian", "2_104");     // Rodian (alien), power 2
                }});
    }

    @Test
    public void CombatTheSubjugationCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Combat The Subjugation", row.name());
        assertEquals("Your Orrimaarko makes an opponent lose 2 Force after a battle you win against an Imperial.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    /** Light's Orrimaarko battles {@code defender} at the Marketplace and wins; Dark owes {@code damage} battle damage. */
    private static void orrimaarkoWins(VirtualTableScenario scn, PhysicalCardImpl defender, int damage) {
        var marketplace = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("orrimaarko"), defender);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        scn.LSInitiateBattle(marketplace);
        scn.SkipToDamageSegment(false);
        assertEquals(damage, scn.GetUnpaidDSBattleDamage());
    }

    @Test
    public void WinningAgainstAStormtrooperEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // 4 against 1: Dark owes 3.
        orrimaarkoWins(scn, scn.GetDSCard("trooper"), 3);
        // Orrimaarko's trigger fires as the battle is won, before the damage segment's payments: Dark loses 2 Force,
        // then pays the 3 battle damage, all from the Reserve Deck (5 cards to the Lost Pile).
        int lostBefore = scn.GetDSLostPileCount();
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertEquals(2 + 3, scn.GetDSLostPileCount() - lostBefore);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void WinningAgainstARodianDoesNotEarnIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // The Rodian is no Imperial: 4 against 2, Dark owes 2 and loses no more Force.
        orrimaarkoWins(scn, scn.GetDSCard("rodian"), 2);
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertNobodyEarned(ID);
    }
}
