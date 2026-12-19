package com.gempukku.swccgo.achievements.b29;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Better Together (better-together), Plays, 5 points, Generic.
 * Catalog wording: "Your Gift Of The Mentor & Skywalkers or Dark Collaboration & Charming To The Last adds 4 battle destiny in one battle."
 * Light: Luke Skywalker (1_19), Obi-Wan Kenobi (1_21) and Leia Organa (1_17) battle at Light's site; Gift Of The Mentor &
 * Skywalkers (15_82) adds 4 battle destiny. Dark: Grand Moff Tarkin (1_179), Admiral Motti (1_164) and Leia battle;
 * Dark Collaboration & Charming To The Last (15_230) adds 4. Near miss: Luke is with Obi-Wan only, so Gift adds 2.
 */
public class Achievement_better_together_Tests {
    private static final String ID = "better-together";

    private static VirtualTableScenario scenario() {
        return B29Harness.scenario(Map.of("luke", "1_19", "obiwan", "1_21", "leia", "1_17", "gift", "15_82"),
                Map.of("tarkin", "1_179", "motti", "1_164", "collaboration", "15_230"));
    }

    /** Light battles at its site with Luke and {@code companions} against a Dark filler. */
    private static VirtualTableScenario lightBattles(String... companions) {
        var scn = scenario();
        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSFiller(1));
        for (String key : companions)
            scn.MoveCardsToLocation(site, scn.GetLSCard(key));
        scn.MoveCardsToLSHand(scn.GetLSCard("gift"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void GiftOfTheMentorAddingFourEarnsItForLightOnly() {
        var scn = lightBattles("obiwan", "leia");
        var awards = AchievementRecorder.attach(scn);
        int before = scn.GetLSBattleDestinyCount();

        scn.LSPlayCard(scn.GetLSCard("gift"));
        scn.PassAllResponses();

        // Luke with Obi-Wan and Leia: four battle destiny added.
        assertEquals(before + 4, scn.GetLSBattleDestinyCount());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkCollaborationAddingFourEarnsItForDarkOnly() {
        var scn = scenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("tarkin"), scn.GetDSCard("motti"), scn.GetLSCard("luke"), scn.GetLSCard("leia"));
        scn.MoveCardsToDSHand(scn.GetDSCard("collaboration"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(4);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        var awards = AchievementRecorder.attach(scn);
        int before = scn.GetDSBattleDestinyCount();

        scn.DSPlayCard(scn.GetDSCard("collaboration"));
        scn.DSChooseCard(scn.GetDSCard("tarkin"));
        scn.DSChooseCard(scn.GetDSCard("motti"));
        scn.DSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();

        // Tarkin with Motti, and with Leia: two plus two more battle destiny.
        assertEquals(before + 4, scn.GetDSBattleDestinyCount());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void GiftOfTheMentorAddingTwoEarnsNothing() {
        var scn = lightBattles("obiwan");
        var awards = AchievementRecorder.attach(scn);
        int before = scn.GetLSBattleDestinyCount();

        scn.LSPlayCard(scn.GetLSCard("gift"));
        scn.PassAllResponses();

        assertEquals(before + 2, scn.GetLSBattleDestinyCount());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void BetterTogetherCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Better Together", row.name());
        assertEquals("Your Gift Of The Mentor & Skywalkers or Dark Collaboration & Charming To The Last adds 4 battle destiny in one battle.", row.description());
        assertEquals(5, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }
}
