package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.GameUtils;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Tuskens On The Dune Turn (tuskens-on-the-dune-turn), Ships and places, 3 points, Generic.
 * Catalog wording: "You remove one of an opponent's race destinies."
 * <p>
 * Played with real cards in {@link PodraceTable} (Boonta Eve Podrace):
 * <ul>
 *     <li>Tusken Raider (12_124, Dark) at the arena: "if opponent just placed race destiny on their Podracer, once per
 *     turn may use 3 Force to 'shoot' ... Draw destiny. If destiny &gt; 3, place race destiny in opponent's hand."</li>
 *     <li>A Step Backward (11_30, Light Interrupt): "Place the top race destiny of all Podracers in owner's Used
 *     Pile."</li>
 *     <li>Podracer Collision (11_85, Dark Interrupt), LOST: "Lose 1 Force to remove a race destiny (random selection)
 *     from any Podracer and place it in owner's hand."</li>
 *     <li>Ben Quadinaros' Podracer (11_95, Dark): "Once during each of your control phases may lose 2 Force to exchange
 *     the topmost race destiny here with topmost race destiny of another Podracer."</li>
 * </ul>
 */
public class Achievement_tuskens_on_the_dune_turn_Tests {
    private static final String ID = "tuskens-on-the-dune-turn";

    @Test
    public void TuskensOnTheDuneTurnCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Tuskens On The Dune Turn", row.name());
        assertEquals("You remove one of an opponent's race destinies.", row.description());
        assertEquals(3, row.points());
        assertEquals("Podracing & Sabacc", row.group());
        assertEquals("Generic", row.side());
    }

    /**
     * Anakin's Podracer and a Tusken Raider at the arena; the race starts and Light draws two race destiny (a 7, then
     * Bionic Hand, also a 7) and stacks the first on Anakin's Podracer.
     */
    private static VirtualTableScenario lightStacksASeven() {
        var scn = PodraceTable.ready(true, false, Map.of(), Map.of("tusken", "12_124"));
        scn.MoveCardsToLocation(scn.GetDSCard("arena"), scn.GetDSCard("tusken"));
        PodraceTable.initiate(scn);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("seven"), scn.GetLSDestiny(7));
        scn.LSUseCardAction(scn.GetDSCard("boonta"), "Draw race destiny");
        scn.PassAllResponses();
        scn.LSExpectDecision("as a race destiny");
        scn.LSChooseYes();
        return scn;
    }

    /**
     * Dark's Tusken Raider shoots the race destiny just stacked, destiny {@code destiny}; then Light stacks its second
     * race destiny.
     */
    private static void tuskenShoots(VirtualTableScenario scn, int destiny) {
        scn.DSActivateForceCheat(3);
        scn.PrepareDSDestiny(destiny);
        scn.DSExpectDecision("Race destiny just stacked");
        scn.DSUseCardAction(scn.GetDSCard("tusken"), "'Shoot'");
        scn.PassAllResponses();
        scn.LSExpectDecision("as a race destiny");
        scn.LSChooseYes();
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Control action");
    }

    @Test
    public void TheTuskenRaiderShootingLightsRaceDestinyEarnsItForDarkOnly() {
        var scn = lightStacksASeven();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 4 > 3: the 7 goes back to Light's hand.
        tuskenShoots(scn, 4);

        assertEquals(Zone.HAND, scn.GetLSDestiny(7).getZone());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheTuskenRaiderMissingEarnsNothing() {
        var scn = lightStacksASeven();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 3, not more than 3: the 7 stays on Anakin's Podracer.
        tuskenShoots(scn, 3);

        assertEquals(Zone.STACKED, scn.GetLSDestiny(7).getZone());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void AStepBackwardRemovingSebulbasRaceDestinyEarnsItForLightOnly() {
        var scn = PodraceTable.ready(true, true, Map.of("stepBackward", "11_30"), Map.of());
        var stepBackward = scn.GetLSCard("stepBackward");
        scn.MoveCardsToLSHand(stepBackward);
        PodraceTable.initiate(scn);
        scn.LSPass();
        PodraceTable.darkDrawsOne(scn, scn.GetDSDestiny(7));
        var awards = AchievementRecorder.attach(scn);

        // Only Sebulba's Podracer has a race destiny: it goes to Dark's Used Pile.
        scn.LSPlayCard(stepBackward, "Place top race destinies in Used Pile");
        scn.PassAllResponses();

        assertEquals(Zone.USED_PILE, GameUtils.getZoneFromZoneTop(scn.GetDSDestiny(7).getZone()));
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AStepBackwardRemovingOnlyLightsOwnRaceDestinyEarnsNothing() {
        var scn = PodraceTable.ready(true, true, Map.of("stepBackward", "11_30"), Map.of());
        var stepBackward = scn.GetLSCard("stepBackward");
        scn.MoveCardsToLSHand(stepBackward);
        PodraceTable.initiate(scn);
        PodraceTable.lightDrawsTwo(scn, scn.GetLSDestiny(7), scn.GetLSCard("seven"));
        scn.DSPass();
        var awards = AchievementRecorder.attach(scn);

        // Only Anakin's Podracer has race destiny (7 + 7): its top one goes to Light's own Used Pile.
        scn.LSPlayCard(stepBackward, "Place top race destinies in Used Pile");
        scn.PassAllResponses();

        assertEquals(7, PodraceTable.raceTotal(scn, scn.LS), scn.epsilon);
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void BenQuadinarosPodracerSwappingRaceDestinyEarnsItForDarkOnly() {
        var scn = PodraceTable.ready(true, false, Map.of(), Map.of("ben", "11_95"));
        var ben = scn.GetDSCard("ben");
        scn.MoveCardsToLocation(scn.GetDSCard("arena"), ben);
        PodraceTable.initiate(scn);
        PodraceTable.lightDrawsTwo(scn, scn.GetLSDestiny(7), scn.GetLSCard("seven"));
        PodraceTable.darkDrawsOne(scn, scn.GetDSDestiny(2));
        scn.LSPass();
        var awards = AchievementRecorder.attach(scn);

        // Dark loses 2 Force to swap its 2 (topmost on Ben's Podracer) with Light's topmost 7.
        scn.DSUseCardAction(ben, "Exchange topmost race destiny");
        scn.DSExpectDecision("Choose a Podracer");
        scn.DSChooseCard(scn.GetLSCard("anakins"));
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Force to lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();

        // Ben's Podracer adds 1 to each of Dark's race destiny here: Light's 7 now counts 7 + 1 for Dark; Light has 7 + 2.
        assertEquals(8, PodraceTable.raceTotal(scn, scn.DS), scn.epsilon);
        assertEquals(9, PodraceTable.raceTotal(scn, scn.LS), scn.epsilon);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void PodracerCollisionReturningLightsRaceDestinyEarnsItForDarkOnly() {
        var scn = PodraceTable.ready(true, true, Map.of(), Map.of("collision", "11_85"));
        var collision = scn.GetDSCard("collision");
        scn.MoveCardsToDSHand(collision);
        PodraceTable.initiate(scn);
        PodraceTable.lightDrawsTwo(scn, scn.GetLSDestiny(7), scn.GetLSCard("seven"));
        var awards = AchievementRecorder.attach(scn);

        // Dark loses 1 Force; one of Light's two race destiny (picked at random, both 7) goes back to Light's hand.
        scn.DSPlayLostInterrupt(collision);
        scn.DSExpectDecision("Choose Podracer");
        scn.DSChooseCard(scn.GetLSCard("anakins"));
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Force to lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();

        assertEquals(7, PodraceTable.raceTotal(scn, scn.LS), scn.epsilon);
        assertEquals(1, scn.GetLSHandCount());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }
}
