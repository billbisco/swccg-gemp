package com.gempukku.swccgo.achievements.b16;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Point Blank Range (point-blank-range), Plays, 3 points, Generic.
 * Catalog wording: "You reduce an opponent's capital starship's defense value by 4 with Taking Them With Us or Intensify
 * The Forward Batteries, and your starship weapon hits it in the same battle."
 * Light: Taking Them With Us (9_5) on table; a Mon Calamari Star Cruiser (9_79) armed with a Heavy Turbolaser Battery
 * (9_89) battles an Imperial-Class Star Destroyer (1_302, armor 6) at Kashyyyk (2_64). Light reduces the Star Destroyer's
 * defense value to 2, then fires: destiny 2 + 2 - 1 = 3 > 2, hit. Dark: Intensify The Forward Batteries (9_95) on table;
 * the Star Destroyer armed with a Heavy Turbolaser Battery (9_180) does the same to the Star Cruiser (armor 5 - 4 = 1) at
 * Tatooine (1_289).
 * Near miss: Light fires without the reduction and hits anyway (destiny 4 + 4 - 1 = 7 > 6).
 * Hook: both orders report the card fact capital-defense-reduced with the target.
 */
public class Achievement_point_blank_range_Tests {
    private static final String ID = "point-blank-range";

    private static VirtualTableScenario ready() {
        var scn = OrdersHarness.scenario(
                Map.of("kashyyyk", "2_64", "cruiser", "9_79", "htb", "9_89", "ttwu", "9_5", "cruiser2", "9_79"),
                Map.of("tatooine", "1_289", "isd", "1_302", "isd2", "1_302", "htb", "9_180", "itfb", "9_95"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        var tatooine = scn.GetDSCard("tatooine");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("cruiser"), scn.GetDSCard("isd"));
        scn.AttachCardsTo(scn.GetLSCard("cruiser"), scn.GetLSCard("htb"));
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("isd2"), scn.GetLSCard("cruiser2"));
        scn.AttachCardsTo(scn.GetDSCard("isd2"), scn.GetDSCard("htb"));
        return scn;
    }

    private static void lightBattles(VirtualTableScenario scn) {
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(5);
        scn.LSInitiateBattle(scn.GetLSCard("kashyyyk"));
        scn.PassBattleStartResponses();
    }

    /** Light fires the Heavy Turbolaser Battery at the Star Destroyer, drawing {@code first} and {@code second}. */
    private static void lightFires(VirtualTableScenario scn, int first, int second) {
        scn.PrepareLSDestiny(second);
        scn.PrepareLSDestiny(first);
        scn.LSUseCardAction(scn.GetLSCard("htb"));
        scn.LSChooseCard(scn.GetDSCard("isd"));
        scn.PassAllResponsesUntil("Choose weapons segment action");
    }

    @Test
    public void ReducingThenHittingTheStarDestroyerEarnsItForLightOnly() {
        var scn = ready();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("ttwu"));
        var awards = AchievementRecorder.attach(scn);

        lightBattles(scn);
        scn.LSUseCardAction(scn.GetLSCard("ttwu"), "Reduce defense value");
        scn.LSChooseCard(scn.GetDSCard("isd"));
        scn.PassAllResponsesUntil("Choose weapons segment action");
        // Armor 6 - 4 = 2.
        assertEquals(2, scn.GetDefense(scn.GetDSCard("isd")));
        scn.DSPass();
        // 2 + 2 - 1 = 3 > 2: hit.
        lightFires(scn, 2, 2);

        assertTrue(scn.GetDSCard("isd").isHit());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ReducingThenHittingTheStarCruiserEarnsItForDarkOnly() {
        var scn = ready();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("itfb"));
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(5);
        scn.DSInitiateBattle(scn.GetDSCard("tatooine"));
        scn.PassBattleStartResponses();
        scn.DSUseCardAction(scn.GetDSCard("itfb"), "Reduce defense value");
        scn.DSChooseCard(scn.GetLSCard("cruiser2"));
        scn.PassAllResponsesUntil("Choose weapons segment action");
        // Armor 5 - 4 = 1.
        assertEquals(1, scn.GetDefense(scn.GetLSCard("cruiser2")));
        scn.LSPass();
        scn.PrepareDSDestiny(2);
        scn.PrepareDSDestiny(2);
        scn.DSUseCardAction(scn.GetDSCard("htb"));
        scn.DSChooseCard(scn.GetLSCard("cruiser2"));
        scn.PassAllResponsesUntil("Choose weapons segment action");

        // 2 + 2 - 1 = 3 > 1: hit.
        assertTrue(scn.GetLSCard("cruiser2").isHit());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void HittingWithoutTheReductionEarnsNothing() {
        var scn = ready();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("ttwu"));
        var awards = AchievementRecorder.attach(scn);

        lightBattles(scn);
        // 4 + 4 - 1 = 7 > armor 6: hit, with no reduction.
        lightFires(scn, 4, 4);

        assertTrue(scn.GetDSCard("isd").isHit());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void PointBlankRangeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Point Blank Range", row.name());
        assertEquals("You reduce an opponent's capital starship's defense value by 4 with Taking Them With Us or Intensify The Forward Batteries, and your starship weapon hits it in the same battle.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }
}
