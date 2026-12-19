package com.gempukku.swccgo.achievements.b31;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Top Of The Class (top-of-the-class), Force, 3 points, Dark Side.
 * Catalog wording: "You draw your trooper for destiny while your Raithal adds to its destiny, or an opponent loses Force
 * to Never Tell Me The Odds or 3,720 To 1 while your Raithal adds to your troopers' destiny."
 * <p>
 * Raithal (Dagobah, Dark): "All your troopers are destiny +1 (+2 if you control)." First part: Darth Vader battles a Rebel
 * Trooper and Luke Skywalker at Tatooine: Marketplace; Dark draws a Stormtrooper (destiny 1) for battle destiny while
 * Raithal is on table, and Light draws a Rebel Trooper (Raithal does nothing for Light's troopers). Second part: 3,720 To 1
 * ("When Effect reaches top it is lost and up to the three lowest destiny numbers of each player's characters on table are
 * totaled. Player with lower total loses Force equal to the difference.") resolves while Raithal adds to Dark's
 * Stormtroopers. Near misses: the same battle destiny, and the same 3,720 To 1, with no Raithal on table.
 */
public class Achievement_top_of_the_class_Tests {
    private static final String ID = "top-of-the-class";

    private static VirtualTableScenario table() {
        return B31Table.open(
                new HashMap<>() {{
                    put("luke", "1_19");         // Luke Skywalker, ability 4
                    put("rebel", "1_28");        // Rebel Trooper, destiny 1
                    put("rebeldestiny", "1_28");
                }},
                new HashMap<>() {{
                    put("raithal", "4_164");     // Raithal (Dark)
                    put("vader", "1_168");       // Darth Vader, ability 6
                    put("stdestiny", "1_194");   // Stormtrooper, destiny 1
                    put("toone", "4_114");       // 3,720 To 1
                }});
    }

    /** Vader battles at the Marketplace; both sides draw one battle destiny: Dark's Stormtrooper and Light's Rebel Trooper. */
    private static void battleWithTrooperDestinies(VirtualTableScenario scn) {
        var marketplace = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("vader"), scn.GetLSCard("luke"), scn.GetLSCard("rebel"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSActivateForceCheat(2);
        scn.DSInitiateBattle(marketplace);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("stdestiny"));
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("rebeldestiny"));
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(1, scn.GetDSBattleDestinyCount());
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void TopOfTheClassCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Top Of The Class", row.name());
        assertEquals("You draw your trooper for destiny while your Raithal adds to its destiny, or an opponent loses Force to Never Tell Me The Odds or 3,720 To 1 while your Raithal adds to your troopers' destiny.", row.description());
        assertEquals(3, row.points());
        assertEquals("Force", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void AStormtrooperDrawnForBattleDestinyWithRaithalOnTableEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(scn.GetDSCard("raithal"));

        // Stormtrooper destiny 1 + 1 (Raithal) + 1 (Vader adds 1 to each battle destiny) = 3.
        battleWithTrooperDestinies(scn);

        assertEquals(3, scn.GetDSTotalDestiny());
        assertEquals(1, scn.GetLSTotalDestiny());
        awards.AssertEarned(scn.DS, ID);
        assertEquals("Stormtrooper", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AStormtrooperDrawnForBattleDestinyWithoutRaithalEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        battleWithTrooperDestinies(scn);

        // Stormtrooper destiny 1 + 1 (Vader) = 2.
        assertEquals(2, scn.GetDSTotalDestiny());
        awards.AssertNobodyEarned(ID);
    }

    /**
     * Dark inserts 3,720 To 1 in Light's Reserve Deck, every other card is moved off it, and Light's next draw from the
     * Reserve Deck brings the insert to the top: it resolves. One Stormtrooper of Dark's stands at the Marketplace; Light
     * has no character on table and 4 Force in its Force Pile to pay with. Steps as in the Numbers tests.
     */
    private static void threeSevenTwentyToOneResolves(VirtualTableScenario scn) {
        var insert = scn.GetDSCard("toone");
        var trooper = scn.GetDSFiller(1);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSFiller(3));
        scn.MoveCardsToHand(insert, trooper);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.MoveCardsToTopOfLSForcePile(scn.GetLSFiller(4), scn.GetLSFiller(5), scn.GetLSFiller(6), scn.GetLSFiller(7));
        scn.DSDeployCard(insert);
        scn.PassAllResponses();
        var others = new ArrayList<PhysicalCardImpl>();
        for (var card : scn.gameState().getReserveDeck(scn.LS, false))
            others.add((PhysicalCardImpl) card);
        others.removeIf(PhysicalCardImpl::isInserted);
        for (var card : others)
            scn.MoveCardsToTopOfLSUsedPile(card);
        assertEquals(1, scn.gameState().getReserveDeck(scn.LS, false).size());
        scn.LSPass();
        scn.PassAllResponses();
        scn.DSDeployCard(trooper);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
    }

    @Test
    public void ThreeSevenTwentyToOneWithRaithalAddingToDarksTroopersEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(scn.GetDSCard("raithal"));
        int lsLost = scn.GetLSLostPileCount();

        threeSevenTwentyToOneResolves(scn);
        // Dark's one Stormtrooper on table: destiny 1 + 1 (Raithal) = 2 against Light's 0. Light loses 2 Force.
        scn.LSChooseCard(scn.GetTopOfLSForcePile());
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetTopOfLSForcePile());
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSLostPileCount() - lsLost);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("3,720 To 1", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ThreeSevenTwentyToOneWithoutRaithalEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        int lsLost = scn.GetLSLostPileCount();

        threeSevenTwentyToOneResolves(scn);
        // Dark's one Stormtrooper on table: destiny 1 against Light's 0. Light loses 1 Force; Numbers is earned, this is not.
        scn.LSChooseCard(scn.GetTopOfLSForcePile());
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSLostPileCount() - lsLost);

        awards.AssertEarned(scn.DS, "numbers");
        awards.AssertNobodyEarned(ID);
    }
}
