package com.gempukku.swccgo.achievements.b26;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * A Sharp Legal Mind (a-sharp-legal-mind), People, 3 points, Dark Side.
 * Catalog wording: "Your Rune Haako's chosen number matches an opponent's destiny and resets it to 0."
 * <p>
 * Rune Haako (12_117, power 2, ability 3): "While in battle, may choose one number. If next card opponent draws for
 * destiny this battle has a printed destiny number matching this choice, that destiny is reduced to zero." Dark's
 * Rune battles Light's Luke Skywalker (1_19, power 3, ability 4) at Dark's Tatooine: Marketplace. Only Light draws
 * battle destiny (Rune's ability 3 is too low); Light's destiny is a 2.
 */
public class Achievement_a_sharp_legal_mind_Tests {
    private static final String ID = "a-sharp-legal-mind";

    private static VirtualTableScenario table() {
        return B26Table.open(Map.of("luke", "1_19"), Map.of("rune", "12_117"));
    }

    @Test
    public void ASharpLegalMindCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("A Sharp Legal Mind", row.name());
        assertEquals("Your Rune Haako's chosen number matches an opponent's destiny and resets it to 0.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    /**
     * Dark battles at the Marketplace (Rune's own "retrieve 1 Force" finds an empty Lost Pile), Rune chooses
     * {@code number} in the weapons segment, and Light draws a battle destiny of 2.
     */
    private static void battle(VirtualTableScenario scn, String number) {
        var marketplace = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("rune"), scn.GetLSCard("luke"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(2);
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponsesUntil("Choose weapons segment action");
        scn.DSUseCardAction(scn.GetDSCard("rune"), "Choose a number");
        scn.DSExpectDecision("Choose number");
        scn.DSChooseOption(number);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(2);
        scn.PassWeaponsSegmentActions();
        scn.SkipBattleDestinyDraws(true);
        scn.PassResponses("INITIAL_ATTRITION_CALCULATED");
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void ChoosingTwoResetsLightsDestinyOfTwoAndEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        battle(scn, "2");
        // Light's 2 is reset to 0: Luke's 3 against Rune's 2. Dark owes 1 and no attrition.
        assertEquals(0, scn.GetLSTotalDestiny(), scn.epsilon);
        assertEquals(1, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void ChoosingThreeAgainstADestinyOfTwoEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        battle(scn, "3");
        // No match: 3 + 2 = 5 against 2. Dark owes 3 and attrition 2; Rune (forfeit 6) is forfeited for both.
        assertEquals(2, scn.GetLSTotalDestiny(), scn.epsilon);
        assertEquals(3, scn.GetUnpaidDSBattleDamage());
        scn.DSPayBattleDamageFromCardInPlay(scn.GetDSCard("rune"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("rune").getZone());

        awards.AssertNobodyEarned(ID);
    }
}
