package com.gempukku.swccgo.achievements.b12;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Headhunter Cover (headhunter-cover), Ships and places, 3 points, Light Side.
 * Catalog wording: "Your scout adds a battle destiny with Close Air Support."
 * Close Air Support (9_32) is on Light's side of the table and a Z-95 Headhunter (106_9) occupies the Endor system
 * (8_68). Light's scout Corporal Delevar (8_5) battles a Biker Scout Trooper (8_92) at Endor: Back Door (8_69), and
 * Light uses Close Air Support to add one battle destiny.
 * The combo card Close Air Support &amp; Commando Training (15_28) has the same Close Air Support text and counts too.
 * Near miss: the Z-95 is at Kashyyyk (2_64), not Endor, so Close Air Support has nothing to offer.
 */
public class Achievement_headhunter_cover_Tests {
    private static final String ID = "headhunter-cover";
    private static final String ADD = "Add one battle destiny";

    /** The battle at the Back Door has started; the Z-95 is at {@code system}. */
    private static VirtualTableScenario battleWithZ95At(String system) {
        return battleWithZ95At(system, "cas");
    }

    /** The same with {@code casKey} on table: Close Air Support ("cas") or its combo card ("casCombo"). */
    private static VirtualTableScenario battleWithZ95At(String system, String casKey) {
        var scn = SpaceBattleHarness.scenario(
                Map.of("endor", "8_68", "backDoor", "8_69", "kashyyyk", "2_64", "z95", "106_9", "delevar", "8_5",
                        "cas", "9_32", "casCombo", "15_28"),
                Map.of("biker", "8_92"));
        scn.StartGame();
        var backDoor = scn.GetLSCard("backDoor");
        scn.MoveLocationToTable(scn.GetLSCard("endor"));
        scn.MoveLocationToTable(backDoor);
        scn.MoveLocationToTable(scn.GetLSCard("kashyyyk"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard(casKey));
        scn.MoveCardsToLocation(scn.GetLSCard(system), scn.GetLSCard("z95"));
        scn.MoveCardsToLocation(backDoor, scn.GetLSCard("delevar"), scn.GetDSCard("biker"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.LSInitiateBattle(backDoor);
        scn.PassBattleStartResponses();
        return scn;
    }

    @Test
    public void HeadhunterCoverCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Headhunter Cover", row.name());
        assertEquals("Your scout adds a battle destiny with Close Air Support.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void AddingABattleDestinyWithCloseAirSupportEarnsItForLightOnly() {
        var scn = battleWithZ95At("endor");
        var awards = AchievementRecorder.attach(scn);

        scn.LSUseCardAction(scn.GetLSCard("cas"), ADD);
        scn.PassAllResponses();

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void WithTheZ95AtAnotherSystemNothingIsAddedOrEarned() {
        var scn = battleWithZ95At("kashyyyk");
        var awards = AchievementRecorder.attach(scn);

        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("cas"), ADD));
        scn.SkipToDamageSegment(false);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void AddingABattleDestinyWithCloseAirSupportAndCommandoTrainingEarnsItForLightOnly() {
        var scn = battleWithZ95At("endor", "casCombo");
        var awards = AchievementRecorder.attach(scn);

        scn.LSUseCardAction(scn.GetLSCard("casCombo"), ADD);
        scn.PassAllResponses();

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }
}
