package com.gempukku.swccgo.achievements.b16;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Back To The Hangar (back-to-the-hangar), Plays, 3 points, Generic.
 * Catalog wording: "Your I'll Take The Leader or Fighters Coming In relocates your just-lost starfighter to a related docking
 * bay."
 * Light: I'll Take The Leader (9_4) on table. Dark's Imperial-Class Star Destroyer (1_302, power 8) beats Light's X-wing
 * (1_146, power 3) at Tatooine (1_289); the order makes both power -2 (no pilot character aboard): Light owes 5, forfeits the X-wing (forfeit 4) and relocates it to Tatooine:
 * Docking Bay 94 (1_129); the last 1 comes from Reserve Deck. Dark: Fighters Coming In (9_94) on table. Light's X-wing
 * beats Dark's TIE Fighter (1_304, power 1), both -2: Dark owes 1, forfeits the TIE (forfeit 2) and relocates it to Docking Bay 94.
 * Near miss: Light forfeits the X-wing and declines to relocate it.
 * Hook: both orders report the card fact starfighter-relocated-to-docking-bay once the starfighter is back on table.
 */
public class Achievement_back_to_the_hangar_Tests {
    private static final String ID = "back-to-the-hangar";

    private static VirtualTableScenario ready() {
        var scn = OrdersHarness.scenario(
                Map.of("leader", "9_4", "xwing", "1_146", "db94", "1_129"),
                Map.of("tatooine", "1_289", "isd", "1_302", "tie", "1_304", "fighters", "9_94"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetLSCard("db94"));
        return scn;
    }

    /** Dark's Star Destroyer beats Light's X-wing; Light forfeits the X-wing and is offered I'll Take The Leader. */
    private static void lightForfeitsTheXwing(VirtualTableScenario scn) {
        var tatooine = scn.GetDSCard("tatooine");
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("isd"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("leader"));
        // I'll Take The Leader: starships without a pilot character aboard are power -2, so 8 - 2 = 6 against 3 - 2 = 1:
        // Light owes 5.
        OrdersHarness.darkBattlesAndWins(scn, tatooine, 5);
        scn.LSChooseCard(scn.GetLSCard("xwing"));
        scn.DSPass();
        scn.LSExpectDecision("Just forfeited");
    }

    @Test
    public void IllTakeTheLeaderRelocatingTheXwingEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        lightForfeitsTheXwing(scn);
        scn.LSUseCardAction(scn.GetLSCard("leader"));
        scn.LSChooseCard(scn.GetLSCard("db94"));
        scn.LSChooseCard(scn.GetLSCard("xwing"));
        scn.PassAllResponsesUntil("Choose Force to lose or a card from battle to forfeit");
        // Forfeit 4 paid 4 of the 5; the last 1 from Reserve Deck.
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();

        assertFalse(scn.IsActiveBattle());
        assertTrue(scn.CardsAtLocation(scn.GetLSCard("db94"), scn.GetLSCard("xwing")));
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void FightersComingInRelocatingTheTieEarnsItForDarkOnly() {
        var scn = ready();
        var tatooine = scn.GetDSCard("tatooine");
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("fighters"));
        var awards = AchievementRecorder.attach(scn);

        // Fighters Coming In: starships without a pilot character aboard are power -2, so 3 - 2 = 1 against 1 - 2 (0):
        // Dark owes 1, paid by forfeiting the TIE (forfeit 2).
        OrdersHarness.lightBattlesAndWins(scn, tatooine, 1);
        scn.DSChooseCard(scn.GetDSCard("tie"));
        scn.LSPass();
        scn.DSExpectDecision("Just forfeited");
        scn.DSUseCardAction(scn.GetDSCard("fighters"));
        scn.DSChooseCard(scn.GetLSCard("db94"));
        scn.DSChooseCard(scn.GetDSCard("tie"));
        scn.PassAllResponses();

        assertFalse(scn.IsActiveBattle());
        assertTrue(scn.CardsAtLocation(scn.GetLSCard("db94"), scn.GetDSCard("tie")));
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DecliningTheRelocationEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        lightForfeitsTheXwing(scn);
        scn.LSPass();
        scn.PassAllResponsesUntil("Choose Force to lose or a card from battle to forfeit");
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();

        assertFalse(scn.IsActiveBattle());
        assertEquals(Zone.LOST_PILE, scn.GetLSCard("xwing").getZone());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void BackToTheHangarCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Back To The Hangar", row.name());
        assertEquals("Your I'll Take The Leader or Fighters Coming In relocates your just-lost starfighter to a related docking bay.", row.description());
        assertEquals(3, row.points());
        assertEquals("Starfighters", row.group());
        assertEquals("Generic", row.side());
    }
}
