package com.gempukku.swccgo.cards.set223.dark;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_223_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("solo", "204_11");
                    put("traffic", "2_53");
                    put("barrier", "1_105");
                    put("commander", "2_17");
                    put("bothan", "7_5");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("trooper2", "1_28");
                    put("trooper3", "1_28");
                    put("jawa", "1_12");
                    put("jawa2", "1_12");
                    put("pilot", "1_27");
                    put("pilot2", "1_27");
                    put("leia", "1_17");
                }},
                new HashMap<>()
                {{
                    put("gesture", "223_7");
                    put("dstrooper", "1_194");
                    put("dstrooper2", "1_194");
                    put("vader", "1_168");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void AUselessGestureAndDeathStarSentryStatsAndKeywordsAreCorrect() {
        /**
         * Title: A Useless Gesture & Death Star Sentry
         * Side: Dark
         * Type: Defensive Shield
         * Uniqueness: Unique
         * Destiny: 0
         * Game Text: Plays on table. In order to play an Interrupt from Lost Pile, opponent must first stack it here
         *              (if possible) and use +1 Force for each card here, even if Interrupt is normally free. For
         *              opponent to deploy a character, starship, or vehicle for free (except by that card’s own game
         *              text), opponent must first use 2 Force. Opponent must first use X Force to deploy a
         *              non-unique card (except a Jawa) to a location, where X = the number of copies of that card at
         *              that location.
         */
        var scn = GetScenario();

        var card = scn.GetDSCard("gesture").getBlueprint();

        assertEquals("A Useless Gesture & Death Star Sentry", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.DEFENSIVE_SHIELD, card.getCardCategory());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.GRABBER);
            add(Icon.VIRTUAL_DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void AUselessGestureAndDeathStarSentryCostsOneForceForEachCopyAtLocationToDeployNonUniqueCard() {
        var scn = GetScenario();

        var pilot = scn.GetLSCard("pilot");
        var pilot2 = scn.GetLSCard("pilot2");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var luke = scn.GetLSCard("luke");
        var gesture = scn.GetDSCard("gesture");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSSideOfTable(gesture);
        scn.MoveCardsToLocation(marketplace, pilot, trooper);
        scn.MoveCardsToLSHand(pilot2);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        //Rebel Pilot costs 2, and one copy is there
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(pilot2);
        scn.LSChooseCard(marketplace);
        scn.PassAllResponses();
        assertAtLocation(marketplace, pilot2);
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void AUselessGestureAndDeathStarSentryDoesNotAddCostWhereNoCopyIs() {
        var scn = GetScenario();

        var pilot = scn.GetLSCard("pilot");
        var pilot2 = scn.GetLSCard("pilot2");
        var trooper = scn.GetLSCard("trooper");
        var gesture = scn.GetDSCard("gesture");
        var marketplace = scn.GetDSCard("starting-location");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSSideOfTable(gesture);
        scn.MoveCardsToLocation(marketplace, pilot);
        scn.MoveCardsToLocation(chasm, trooper);
        scn.MoveCardsToLSHand(pilot2);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(pilot2);
        scn.LSChooseCard(chasm);
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void AUselessGestureAndDeathStarSentryDoesNotAddCostToJawasOrYourOwnCards() {
        var scn = GetScenario();

        var jawa = scn.GetLSCard("jawa");
        var jawa2 = scn.GetLSCard("jawa2");
        var gesture = scn.GetDSCard("gesture");
        var dstrooper = scn.GetDSCard("dstrooper");
        var dstrooper2 = scn.GetDSCard("dstrooper2");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSSideOfTable(gesture);
        scn.MoveCardsToLocation(marketplace, jawa, dstrooper);
        scn.MoveCardsToDSHand(dstrooper2);
        scn.MoveCardsToLSHand(jawa2);
        scn.DSActivateForceCheat(4);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(dstrooper2);
        scn.DSChooseCard(marketplace);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(jawa2);
        scn.LSChooseCard(marketplace);
        //no more than its deploy cost of 1 from each Force Pile
        scn.PassAllResponses();
        assertAtLocation(marketplace, jawa2);
    }

    @Test
    public void AUselessGestureAndDeathStarSentryMakesFreeDeploymentByAnotherCardCostTwoForce() {
        var scn = GetScenario();

        var commander = scn.GetLSCard("commander");
        var bothan = scn.GetLSCard("bothan");
        var gesture = scn.GetDSCard("gesture");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSSideOfTable(gesture);
        scn.MoveCardsToLocation(marketplace, commander);
        scn.MoveCardsToLSHand(bothan);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(bothan);
        scn.LSChooseCard(marketplace);
        scn.PassAllResponses();
        assertAtLocation(marketplace, bothan);
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void AUselessGestureAndDeathStarSentryDoesNotAddCostToCardFreeByItsOwnGameText() {
        var scn = GetScenario();

        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var leia = scn.GetLSCard("leia");
        var gesture = scn.GetDSCard("gesture");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSSideOfTable(gesture);
        scn.MoveCardsToLocation(marketplace, luke);
        scn.MoveCardsToLSHand(trooper);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(trooper);
        scn.LSChooseCard(marketplace);
        scn.PassAllResponses();
        assertAtLocation(marketplace, trooper);
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void AUselessGestureAndDeathStarSentryStacksInterruptPlayedFromLostPileAndMakesItCostOneForceForEachCardHere() {
        var scn = GetScenario();

        var solo = scn.GetLSCard("solo");
        var barrier = scn.GetLSCard("barrier");
        var gesture = scn.GetDSCard("gesture");
        var dstrooper = scn.GetDSCard("dstrooper");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSSideOfTable(gesture);
        scn.MoveCardsToLocation(marketplace, solo);
        scn.MoveCardsToTopOfOwnLostPile(barrier);
        scn.MoveCardsToDSHand(dstrooper);
        scn.DSActivateForceCheat(4);
        scn.LSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(dstrooper);
        scn.DSChooseCard(marketplace);
        scn.PassForceUseResponses();
        scn.PassResponses("Deploying");
        //Rebel Barrier costs 1, and Solo plays it from Lost Pile
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(solo);
        scn.LSChooseCard(barrier);
        scn.PassAllResponses();
        //it is stacked first, so it counts itself
        assertEquals(force - 2, scn.GetLSForcePileCount());
        assertTrue(scn.IsStackedOn(gesture, barrier));
    }

    @Test
    public void AUselessGestureAndDeathStarSentryCountsCardsAlreadyStackedForInterruptPlayedFromLostPile() {
        var scn = GetScenario();

        var solo = scn.GetLSCard("solo");
        var barrier = scn.GetLSCard("barrier");
        var traffic = scn.GetLSCard("traffic");
        var gesture = scn.GetDSCard("gesture");
        var dstrooper = scn.GetDSCard("dstrooper");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSSideOfTable(gesture);
        scn.StackCardsOn(gesture, traffic);
        scn.MoveCardsToLocation(marketplace, solo);
        scn.MoveCardsToTopOfOwnLostPile(barrier);
        scn.MoveCardsToDSHand(dstrooper);
        scn.DSActivateForceCheat(4);
        scn.LSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(dstrooper);
        scn.DSChooseCard(marketplace);
        scn.PassForceUseResponses();
        scn.PassResponses("Deploying");
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(solo);
        scn.LSChooseCard(barrier);
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetLSForcePileCount());
        assertTrue(scn.IsStackedOn(gesture, barrier));
    }

    @Test
    public void AUselessGestureAndDeathStarSentryDoesNotAddCostToInterruptPlayedFromHand() {
        var scn = GetScenario();

        var barrier = scn.GetLSCard("barrier");
        var gesture = scn.GetDSCard("gesture");
        var dstrooper = scn.GetDSCard("dstrooper");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSSideOfTable(gesture);
        scn.MoveCardsToLSHand(barrier);
        scn.MoveCardsToDSHand(dstrooper);
        scn.DSActivateForceCheat(4);
        scn.LSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(dstrooper);
        scn.DSChooseCard(marketplace);
        scn.PassForceUseResponses();
        scn.PassResponses("Deploying");
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(barrier);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertInZone(Zone.USED_PILE, barrier);
    }
}
