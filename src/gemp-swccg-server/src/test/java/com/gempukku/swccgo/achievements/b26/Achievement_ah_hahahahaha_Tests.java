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
 * Ah-hahahahaha! (ah-hahahahaha), People, 1 point, Dark Side.
 * Catalog wording: "Your Salacious Crumb makes an opponent's battle destiny card lost."
 * <p>
 * Salacious Crumb (6_122, power 0, forfeit 3): "At same or adjacent site, whenever an opponent draws a card for
 * battle destiny, if it is: Even, opponent must use 1 Force (if possible); Odd, destiny card is lost." Light's Luke
 * Skywalker (1_19, power 3, ability 4) battles Crumb and a Stormtrooper (1_194, power 1) at Dark's Tatooine:
 * Marketplace. Only Light draws battle destiny. In GEMP the lost card's destiny number still counts.
 */
public class Achievement_ah_hahahahaha_Tests {
    private static final String ID = "ah-hahahahaha";

    private static VirtualTableScenario table() {
        return B26Table.open(Map.of("luke", "1_19"), Map.of("crumb", "6_122", "trooper", "1_194"));
    }

    @Test
    public void AhHahahahahaCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Ah-hahahahaha!", row.name());
        assertEquals("Your Salacious Crumb makes an opponent's battle destiny card lost.", row.description());
        assertEquals(1, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    /**
     * Light battles at the Marketplace and draws a battle destiny of {@code destiny}; Crumb's text resolves. Then Dark
     * forfeits Crumb (forfeit 3, covering the attrition and 3 of the damage) and pays the rest from its Reserve Deck.
     */
    private static void lukeBattlesCrumb(VirtualTableScenario scn, int destiny, int lostFromLsLostPile, int forceUsed) {
        var marketplace = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("crumb"), scn.GetDSCard("trooper"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(3);
        int lost = scn.GetLSLostPileCount();
        int forcePile = scn.GetLSForcePileCount();
        scn.LSInitiateBattle(marketplace);
        scn.PrepareLSDestiny(destiny);
        scn.SkipToDamageSegment(true);
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSBattleDestinyCount());
        assertEquals(lostFromLsLostPile, scn.GetLSLostPileCount() - lost);
        assertEquals(forceUsed, forcePile - scn.GetLSForcePileCount());
        // Luke 3 + destiny against Crumb 0 + Stormtrooper 1; attrition = the destiny.
        assertEquals(3 + destiny - 1, scn.GetUnpaidDSBattleDamage());
        assertEquals(destiny, scn.GetUnpaidDSAttrition());
        scn.DSPayBattleDamageFromCardInPlay(scn.GetDSCard("crumb"));
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void AnOddBattleDestinyMadeLostEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // A destiny of 3 is odd: the destiny card goes to Light's Lost Pile. Light's Force Pile goes down 1 (the battle).
        lukeBattlesCrumb(scn, 3, 1, 1);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void AnEvenBattleDestinyEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // A destiny of 2 is even: the card is not lost; Light uses 1 more Force instead (2 in all).
        lukeBattlesCrumb(scn, 2, 0, 2);

        awards.AssertNobodyEarned(ID);
    }
}
