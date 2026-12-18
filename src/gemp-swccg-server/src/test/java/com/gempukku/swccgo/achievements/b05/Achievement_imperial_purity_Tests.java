package com.gempukku.swccgo.achievements.b05;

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
 * Imperial Purity (imperial-purity), Force, 3 points, Dark Side.
 * Catalog wording: "Your Empire's New Order retrieves Force."
 * <p>
 * Empire's New Order (Endor): "while none of your ability on table is provided by aliens, retrieve 1 Force after
 * each battle in which opponent's alien is lost". Dark's Stormtroopers (power 1 each, no aliens) battle one Light
 * character at Dark's Tatooine: Marketplace; Light pays the damage by forfeiting that character, then from Reserve Deck.
 */
public class Achievement_imperial_purity_Tests {
    private static final String ID = "imperial-purity";

    private static VirtualTableScenario table() {
        return B05Table.open(
                new HashMap<>() {{
                    put("jawa", "1_12");        // Jawa (alien), forfeit 1
                    put("rebel", "1_28");       // Rebel Trooper (not an alien), forfeit 2
                }},
                new HashMap<>() {{
                    put("eno", "8_123");        // Empire's New Order
                    put("trooper1", "1_194");
                    put("trooper2", "1_194");
                    put("trooper3", "1_194");
                    put("trooper4", "1_194");
                }});
    }

    @Test
    public void ImperialPurityCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Imperial Purity", row.name());
        assertEquals("Your Empire's New Order retrieves Force.", row.description());
        assertEquals(3, row.points());
        assertEquals("Force", row.group());
        assertEquals("Dark Side", row.side());
    }

    /** Dark battles at the Marketplace; Light forfeits {@code victim}, then pays the rest from Reserve Deck. */
    private static void darkBattlesAndLightForfeits(VirtualTableScenario scn, PhysicalCardImpl victim, int damage) {
        var marketplace = scn.GetDSStartingLocation();
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.SkipToDamageSegment(false);
        assertEquals(damage, scn.GetUnpaidLSBattleDamage());
        scn.LSPayBattleDamageFromCardInPlay(victim);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void EmpiresNewOrderRetrievingAfterAJawaIsLostEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var jawa = scn.GetLSCard("jawa");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("eno"));
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("trooper1"), scn.GetDSCard("trooper2"), scn.GetDSCard("trooper3"), jawa);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1));
        int lostBefore = scn.GetDSLostPileCount();

        // 1 + 1 + 1 = 3 against the Jawa's 1: Light owes 2, forfeits the Jawa (an alien) and loses 1 more.
        darkBattlesAndLightForfeits(scn, jawa, 2);

        // Empire's New Order: 1 Force retrieved from Dark's Lost Pile.
        assertEquals(lostBefore - 1, scn.GetDSLostPileCount());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void ARebelTrooperLostEarnsNothing() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var rebel = scn.GetLSCard("rebel");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("eno"));
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("trooper1"), scn.GetDSCard("trooper2"), scn.GetDSCard("trooper3"), scn.GetDSCard("trooper4"), rebel);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1));
        int lostBefore = scn.GetDSLostPileCount();

        // 4 x 1 = 4 against the Rebel Trooper's 1: Light owes 3, forfeits the Rebel Trooper (forfeit 2, no alien)
        // and loses 1 more.
        darkBattlesAndLightForfeits(scn, rebel, 3);

        assertEquals(lostBefore, scn.GetDSLostPileCount());
        awards.AssertNobodyEarned(ID);
    }
}
