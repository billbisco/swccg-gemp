package com.gempukku.swccgo.achievements.b28;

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
 * Paired With A Veteran (paired-with-a-veteran), People, 1 point, Generic.
 * Catalog wording: "Your Rebel Trooper Recruit or Stormtrooper Cadet adds 1 to the power of another non-unique Rebel or
 * Imperial warrior, or is forfeited at the same site as your leader or veteran trooper."
 * <p>
 * Rebel Trooper Recruit / Stormtrooper Cadet (Official Tournament Sealed Deck): "Once per turn, may target a non-unique
 * Rebel [Imperial] warrior present; target is power +1 for remainder of turn. When forfeited at same site as a Rebel
 * [Imperial] leader (or non-recruit [non-cadet] trooper), also satisfies all remaining attrition against you."
 */
public class Achievement_paired_with_a_veteran_Tests {
    private static final String ID = "paired-with-a-veteran";

    private static VirtualTableScenario table() {
        return B28Table.open(
                new HashMap<>() {{
                    put("recruit", "106_6");    // Rebel Trooper Recruit
                    put("rebel", "1_28");       // Rebel Trooper: a veteran trooper
                }},
                new HashMap<>() {{
                    put("cadet", "106_16");     // Stormtrooper Cadet
                    put("trooper", "1_194");    // Stormtrooper
                    put("guard1", "9_119");     // Royal Guard
                    put("guard2", "9_119");
                }});
    }

    /** Dark's Royal Guards (power 3 each) battle at the Chasm Walkway; Light forfeits its recruit, then pays the rest from Reserve Deck. */
    private static void darkBattlesAndLightForfeitsTheRecruit(VirtualTableScenario scn, int damage) {
        var walkway = scn.GetLSStartingLocation();
        PhysicalCardImpl recruit = scn.GetLSCard("recruit");
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(walkway);
        scn.SkipToDamageSegment(false);
        assertEquals(damage, scn.GetUnpaidLSBattleDamage());
        scn.LSPayBattleDamageFromCardInPlay(recruit);
        scn.PassAllResponses();
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertFalse(recruit.getZone().isInPlay());
    }

    @Test
    public void PairedWithAVeteranCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Paired With A Veteran", row.name());
        assertEquals("Your Rebel Trooper Recruit or Stormtrooper Cadet adds 1 to the power of another non-unique Rebel or Imperial warrior, or is forfeited at the same site as your leader or veteran trooper.", row.description());
        assertEquals(1, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void CadetAddingOneToAStormtrooperEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var trooper = scn.GetDSCard("trooper");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("cadet"), trooper);
        int before = scn.GetPower(trooper);

        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(scn.GetDSCard("cadet"), "Add 1 to an Imperial's power");
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();

        assertEquals(before + 1, scn.GetPower(trooper));
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void RecruitAddingOneToARebelTrooperEarnsItForLightOnly() {
        var scn = table();
        var walkway = scn.GetLSStartingLocation();
        var rebel = scn.GetLSCard("rebel");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("recruit"), rebel);
        int before = scn.GetPower(rebel);

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(scn.GetLSCard("recruit"), "Add 1 to a Rebel's power");
        scn.LSChooseCard(rebel);
        scn.PassAllResponses();

        assertEquals(before + 1, scn.GetPower(rebel));
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void RecruitForfeitedWithARebelTrooperAtItsSiteEarnsItForLightOnly() {
        var scn = table();
        var walkway = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("recruit"), scn.GetLSCard("rebel"), scn.GetDSCard("guard1"), scn.GetDSCard("guard2"));

        // Royal Guards 3 + 3 = 6 against the recruit's 1 and the Rebel Trooper's 1: Light owes 4.
        darkBattlesAndLightForfeitsTheRecruit(scn, 4);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void RecruitForfeitedAloneDoesNotEarnIt() {
        var scn = table();
        var walkway = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("recruit"), scn.GetDSCard("guard1"), scn.GetDSCard("guard2"));

        // 6 against the recruit's 1: Light owes 5.
        darkBattlesAndLightForfeitsTheRecruit(scn, 5);

        awards.AssertNobodyEarned(ID);
    }
}
