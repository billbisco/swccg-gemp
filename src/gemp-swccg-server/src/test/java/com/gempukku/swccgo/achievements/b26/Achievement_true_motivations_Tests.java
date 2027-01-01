package com.gempukku.swccgo.achievements.b26;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * True Motivations (true-motivations), People, 3 points, Light Side.
 * Catalog wording: "Your Saelt-Marae uses 3 Force to peek at the top card of a Reserve Deck during a battle."
 * <p>
 * Saelt-Marae (6_37, power 2): "During battle, if an opponent's alien present, may use 3 Force to peek at top card of
 * any Reserve Deck." Light's Saelt-Marae and a Rebel Trooper (1_28, power 1) battle at Dark's Tatooine: Marketplace
 * against a Rodian (2_104, an alien, power 2) or a Stormtrooper (1_194, not an alien, power 1). Nobody draws battle
 * destiny.
 */
public class Achievement_true_motivations_Tests {
    private static final String ID = "true-motivations";

    private static VirtualTableScenario table() {
        return B26Table.open(Map.of("saelt", "6_37", "rebel", "1_28"), Map.of("rodian", "2_104", "trooper", "1_194"));
    }

    @Test
    public void TrueMotivationsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("True Motivations", row.name());
        assertEquals("Your Saelt-Marae uses 3 Force to peek at the top card of a Reserve Deck during a battle.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    /** Light initiates a battle at the Marketplace against Dark's {@code darkKey} and reaches its weapons segment action. */
    private static void startBattle(VirtualTableScenario scn, String darkKey) {
        var marketplace = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("saelt"), scn.GetLSCard("rebel"), scn.GetDSCard(darkKey));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(5);
        scn.LSInitiateBattle(marketplace);
        scn.PassBattleStartResponses();
        scn.LSExpectDecision("Choose weapons segment action");
    }

    /** The rest of the battle without battle destiny; Dark owes {@code damage}. */
    private static void finishBattle(VirtualTableScenario scn, int damage) {
        scn.SkipToDamageSegment(false);
        assertEquals(damage, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void PeekingAtDarksReserveDeckWithARodianPresentEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        startBattle(scn, "rodian");

        int forcePile = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("saelt"), "Peek at top card of Reserve Deck");
        // The pile is chosen by its top card.
        scn.LSChooseCard(scn.GetTopOfDSReserveDeck());
        scn.PassAllResponses();
        scn.LSExpectDecision("Top card of Dark Side Player's Reserve Deck");
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        assertEquals(3, forcePile - scn.GetLSForcePileCount());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);

        // 2 + 1 = 3 against 2: Dark owes 1.
        finishBattle(scn, 1);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void AgainstAStormtrooperSaeltMaraeCannotPeekAndNothingIsEarned() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        startBattle(scn, "trooper");

        // No opponent's alien is present: the action is not offered.
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("saelt"), "Peek"));
        // 2 + 1 = 3 against 1: Dark owes 2.
        finishBattle(scn, 2);

        awards.AssertNobodyEarned(ID);
    }
}
