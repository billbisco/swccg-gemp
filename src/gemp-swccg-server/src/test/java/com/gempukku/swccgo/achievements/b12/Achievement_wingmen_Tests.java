package com.gempukku.swccgo.achievements.b12;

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
 * Wingmen (wingmen), Ships and places, 3 points, Light Side.
 * Catalog wording: "Your Antilles Maneuver excludes an opponent's starfighter or combat vehicle from a battle."
 * Luke (1_19) in Red 5 (2_71) and Wedge (2_23) in Red 2 (2_70) battle a TIE Fighter (1_304) and a TIE Advanced x1
 * (1_303) at Kashyyyk. Light plays Antilles Maneuver (7_83) to exclude the TIE Advanced.
 * Near miss: in the same battle Light plays Antilles Maneuver for its other text, taking Corellian Slip (2_47) into hand.
 */
public class Achievement_wingmen_Tests {
    private static final String ID = "wingmen";

    private static VirtualTableScenario ready() {
        var scn = SpaceBattleHarness.scenario(
                Map.of("kashyyyk", "2_64", "red5", "2_71", "luke", "1_19", "red2", "2_70", "wedge", "2_23",
                        "antilles", "7_83", "slip", "2_47"),
                Map.of("tie", "1_304", "tieAdvanced", "1_303"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("red5"), scn.GetLSCard("red2"),
                scn.GetDSCard("tie"), scn.GetDSCard("tieAdvanced"));
        scn.BoardAsPilot(scn.GetLSCard("red5"), scn.GetLSCard("luke"));
        scn.BoardAsPilot(scn.GetLSCard("red2"), scn.GetLSCard("wedge"));
        scn.MoveCardsToLSHand(scn.GetLSCard("antilles"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("slip"));
        scn.LSInitiateBattle(kashyyyk);
        scn.PassBattleStartResponses();
        return scn;
    }

    @Test
    public void WingmenCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Wingmen", row.name());
        assertEquals("Your Antilles Maneuver excludes an opponent's starfighter or combat vehicle from a battle.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void ExcludingTheTieAdvancedEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var tieAdvanced = scn.GetDSCard("tieAdvanced");

        scn.LSPlayCard(scn.GetLSCard("antilles"), "Exclude");
        scn.LSChooseCard(tieAdvanced);
        scn.PassAllResponses();

        assertFalse(scn.IsParticipatingInBattle(tieAdvanced));
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TakingCorellianSlipInsteadEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        scn.LSPlayCard(scn.GetLSCard("antilles"), "Corellian Slip");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("slip"));
        scn.PassAllResponses();

        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("tieAdvanced")));
        awards.AssertNobodyEarned(ID);
    }
}
