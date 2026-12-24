package com.gempukku.swccgo.cards.set223.light;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_223_049_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("shield", "223_49");
                    put("rebel", "1_28");
                    put("rebel2", "1_28");
                }},
                new HashMap<>()
                {{
                    put("never", "13_91");
                    put("executor", "4_167");
                    put("bespin", "5_164");
                    put("pilot", "1_187");
                    put("pilot2", "1_187");
                    put("dstrooper", "1_194");
                    put("dstrooper2", "1_194");
                    put("vader", "1_168");
                    put("jawa", "1_182");
                    put("jawa2", "1_182");
                    put("tusken", "1_196");
                    put("tusken2", "1_196");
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
    public void YavinSentryAndGoldenrodStatsAndKeywordsAreCorrect() {
        /**
         * Title: Yavin Sentry & Goldenrod
         * Side: Light
         * Type: Defensive Shield
         * Uniqueness: Unique
         * Destiny: 0
         * Game Text: Plays on table. They Must Never Again Leave This City is suspended during opponent’s first
         *              turn. For opponent to deploy a character, starship, or vehicle for free (except by that
         *              card’s own game text), opponent must first use 2 Force. Opponent must first use X Force to
         *              deploy a non-unique card (except a Jawa or Tusken Raider) to a location, where X = the number
         *              of copies of that card at that location.
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("shield").getBlueprint();

        assertEquals("Yavin Sentry & Goldenrod", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.DEFENSIVE_SHIELD, card.getCardCategory());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.VIRTUAL_DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void YavinSentryAndGoldenrodCostsOneForceForEachCopyAtLocationToDeployNonUniqueCard() {
        var scn = GetScenario();

        var shield = scn.GetLSCard("shield");
        var dstrooper = scn.GetDSCard("dstrooper");
        var dstrooper2 = scn.GetDSCard("dstrooper2");
        var marketplace = scn.GetDSCard("starting-location");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLSSideOfTable(shield);
        scn.MoveCardsToLocation(marketplace, dstrooper);
        scn.MoveCardsToDSHand(dstrooper2);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        //Stormtrooper costs 1, and one copy is there
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(dstrooper2);
        scn.DSChooseCard(marketplace);
        scn.PassAllResponses();
        assertAtLocation(marketplace, dstrooper2);
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void YavinSentryAndGoldenrodDoesNotAddCostWhereNoCopyIs() {
        var scn = GetScenario();

        var shield = scn.GetLSCard("shield");
        var dstrooper = scn.GetDSCard("dstrooper");
        var dstrooper2 = scn.GetDSCard("dstrooper2");
        var marketplace = scn.GetDSCard("starting-location");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLSSideOfTable(shield);
        scn.MoveCardsToLocation(chasm, dstrooper);
        scn.MoveCardsToDSHand(dstrooper2);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(dstrooper2);
        scn.DSChooseCard(marketplace);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void YavinSentryAndGoldenrodDoesNotAddCostToJawasOrTuskenRaiders() {
        var scn = GetScenario();

        var shield = scn.GetLSCard("shield");
        var jawa = scn.GetDSCard("jawa");
        var jawa2 = scn.GetDSCard("jawa2");
        var tusken = scn.GetDSCard("tusken");
        var tusken2 = scn.GetDSCard("tusken2");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLSSideOfTable(shield);
        scn.MoveCardsToLocation(marketplace, jawa, tusken);
        scn.MoveCardsToDSHand(jawa2, tusken2);
        scn.DSActivateForceCheat(8);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(jawa2);
        scn.DSChooseCard(marketplace);
        scn.PassAllResponses();
        assertAtLocation(marketplace, jawa2);
        int jawaCost = force - scn.GetDSForcePileCount();
        scn.LSPass();
        scn.DSDeployCard(tusken2);
        scn.DSChooseCard(marketplace);
        scn.PassAllResponses();
        assertAtLocation(marketplace, tusken2);
        //Tusken Raider costs 2, and a Jawa takes 1 from each Force Pile
        assertEquals(1, jawaCost);
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    @Test
    public void YavinSentryAndGoldenrodDoesNotAddCostToYourOwnCards() {
        var scn = GetScenario();

        var shield = scn.GetLSCard("shield");
        var rebel = scn.GetLSCard("rebel");
        var rebel2 = scn.GetLSCard("rebel2");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLSSideOfTable(shield);
        scn.MoveCardsToLocation(marketplace, rebel);
        scn.MoveCardsToLSHand(rebel2);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(rebel2);
        scn.LSChooseCard(marketplace);
        scn.PassAllResponses();
        assertAtLocation(marketplace, rebel2);
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void YavinSentryAndGoldenrodDoesNotAddCostToCardFreeByItsOwnGameText() {
        var scn = GetScenario();

        var shield = scn.GetLSCard("shield");
        var vader = scn.GetDSCard("vader");
        var dstrooper = scn.GetDSCard("dstrooper");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLSSideOfTable(shield);
        scn.MoveCardsToLocation(marketplace, vader);
        scn.MoveCardsToDSHand(dstrooper);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(dstrooper);
        scn.DSChooseCard(marketplace);
        scn.PassAllResponses();
        assertAtLocation(marketplace, dstrooper);
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void YavinSentryAndGoldenrodSuspendsTheyMustNeverAgainLeaveThisCityDuringOpponentsFirstTurnOnly() {
        var scn = GetScenario();

        var shield = scn.GetLSCard("shield");
        var never = scn.GetDSCard("never");
        var executor = scn.GetDSCard("executor");
        var bespin = scn.GetDSCard("bespin");

        scn.StartGame();

        scn.MoveCardsToLSSideOfTable(shield);
        scn.MoveCardsToDSSideOfTable(never);
        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToDSHand(executor);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        //Executor costs 15, and is free only while the Effect is not suspended
        assertFalse(scn.DSDeployAvailable(executor));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.DEPLOY);
        //free to Bespin again, but not by its own game text
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(executor);
        scn.DSChooseCard(bespin);
        scn.PassAllResponses();
        assertAtLocation(bespin, executor);
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void YavinSentryAndGoldenrodDoesNotStopFreeDeploymentOnFirstTurnWithoutThisCard() {
        var scn = GetScenario();

        var never = scn.GetDSCard("never");
        var executor = scn.GetDSCard("executor");
        var bespin = scn.GetDSCard("bespin");

        scn.StartGame();

        scn.MoveCardsToDSSideOfTable(never);
        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToDSHand(executor);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(executor));
    }
}
