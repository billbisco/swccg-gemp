package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.modifiers.querying.Cards;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_296B_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("luke", "1_19");
                    put("han", "1_11");
                }},
                new HashMap<>()
                {{
                    put("audience", "6_162");
                    put("bay94", "1_291");
                    put("platform", "5_169");
                    put("deal", "5_115");
                    put("boba", "5_91");
                    put("cavern", "6_165");
                    put("jquille", "6_110");
                    put("scum", "6_149");
                    put("cloudCity", "5_165");
                    put("ship", "1_305");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.CarbonChamberObjective,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void CarbonChamberTestingStatsAndKeywordsAreCorrect() {
        /**
         * Front Title: Carbon Chamber Testing
         * Back Title : My Favorite Decoration
         * Side: Dark
         * Type: Objective
         * Destiny: 0/7
         * Front Game Text: Deploy Carbonite Chamber, Carbonite Chamber Console and Security Tower with a Rebel
         *             (opponent's choice) from opponent's Reserve Deck (if possible) imprisoned there. While this side up,
         *             once during each of your deploy phases, you may deploy from Reserve Deck one Audience Chamber,
         *             Docking Bay 94 or East Platform; reshuffle. You may not play Dark Deal. Flip this card if you move a
         *             frozen captive to Audience Chamber (or if no Rebel was in opponent's Reserve Deck at start of game).
         * Back Game Text : While this side up, your aliens and starships are immune to attrition < 4 and, once during
         *             each of your control phases, you may retrieve 1 Force. While you have a frozen captive at Audience
         *             Chamber, Scum And Villainy is immune to Alter and during your deploy phase, you may deploy Scum And
         *             Villainy from Reserve Deck; reshuffle. Place out of play if there are no frozen captives on table
         *             (unless no Rebel was in opponent's Reserve Deck at start of game).
         * Set: Special Edition
         * Rarity: R
         */

        var scn = GetScenario();

        var card = scn.GetDSCard("testing").getBlueprint();

        assertEquals(Title.Carbon_Chamber_Testing, card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());

        var back = scn.GetDSCard("testing").getOtherSideBlueprint();

        assertEquals(Title.My_Favorite_Decoration, back.getTitle());
        assertEquals(Side.DARK, back.getSide());
        assertEquals(7, back.getDestiny(), scn.epsilon);
        scn.BlueprintIconCheck(back, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(back, new ArrayList<>());
    }

    @Test
    public void CarbonChamberTestingDeploysItsLocationsConsoleAndJabbasPrizeImprisonedAndFrozen() {
        var scn = GetScenario();

        var tower = scn.GetDSCard("tower");
        var prize = scn.GetDSCard("prize");

        scn.StartGame();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("chamber"), tower);
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("chamber"), scn.GetDSCard("console")));
        assertTrue(scn.IsAttachedTo(tower, prize));
        assertTrue(prize.isImprisoned());
        assertTrue(prize.isFrozen());
        assertFalse(scn.GetDSCard("testing").isFlipped());
    }

    private static final StartingSetup WithoutJabbasPrize = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("testing", "7_296");
                put("chamber", "5_166");
                put("tower", "5_172");
                put("console", "5_107");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.DSExpectDecision("On which side");
            scn.DSChoose("Left");
            scn.DSExpectDecision("Choose a location to deploy ");
            scn.DSChooseCard(scn.GetDSCard("chamber"));
            scn.DSExpectDecision("On which side");
            scn.DSChoose("Left");
        }
    };

    private VirtualTableScenario GetScenarioWithoutJabbasPrize() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("boba", "5_91");
                    put("cavern", "6_165");
                    put("audience", "6_162");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                WithoutJabbasPrize,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void CarbonChamberTestingImprisonsARebelOfOpponentsChoice() {
        var scn = GetScenarioWithoutJabbasPrize();

        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(luke.isImprisoned());
        assertFalse(luke.isFrozen());
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("tower"), luke));
        assertFalse(scn.GetDSCard("testing").isFlipped());
    }

    @Test
    public void CarbonChamberTestingDeploysOneSiteFromReserveDeckOncePerDeployPhase() {
        var scn = GetScenario();
        //test1: Audience Chamber, Docking Bay 94 or East Platform
        //test2: once per deploy phase

        var testing = scn.GetDSCard("testing");
        var audience = scn.GetDSCard("audience");

        scn.StartGame();
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(testing, "Deploy card from Reserve Deck");
        assertEquals(3, scn.DSGetSelectableCount()); //test1
        assertTrue(scn.DSHasCardChoicesAvailable(audience, scn.GetDSCard("bay94"), scn.GetDSCard("platform"))); //test1
        scn.DSChooseCard(audience);
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, audience);
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(testing)); //test2
    }

    @Test
    public void CarbonChamberTestingStopsYouFromPlayingDarkDeal() {
        var scn = GetScenario();
        //test1: with this objective, Dark Deal may not be deployed

        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("cloudCity"));
        scn.MoveLocationToTable(scn.GetDSCard("platform"));
        scn.MoveCardsToDSHand(scn.GetDSCard("deal"));
        scn.MoveCardsToLocation(scn.GetDSCard("cloudCity"), scn.GetDSCard("ship"));
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSFiller(1));
        scn.MoveCardsToLocation(scn.GetDSCard("tower"), scn.GetDSFiller(2));
        scn.MoveCardsToLocation(scn.GetDSCard("platform"), scn.GetDSFiller(3));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("deal"))); //test1

        // the control: once the objective is on its other side Dark Deal may be deployed
        scn.gameState().flipCard(scn.game(), scn.GetDSCard("testing"), true);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("deal"))); //test1
    }

    @Test
    public void CarbonChamberTestingFlipsWhenYouMoveAFrozenCaptiveToAudienceChamber() {
        var scn = GetScenario();
        //test1: a captive that is not frozen does not flip it
        //test2: a frozen one does

        var testing = scn.GetDSCard("testing");
        MoveCaptiveToAudienceChamber(scn, false);
        assertFalse(testing.isFlipped()); //test1

        scn = GetScenario();
        MoveCaptiveToAudienceChamber(scn, true);
        assertTrue(scn.GetDSCard("testing").isFlipped()); //test2
    }

    /** Boba Fett walks from the Entrance Cavern to the Audience Chamber with Luke as his captive. */
    private void MoveCaptiveToAudienceChamber(VirtualTableScenario scn, boolean frozen) {
        scn.StartGame();
        MoveCaptiveToAudienceChamber(scn, scn.GetLSCard("luke"), frozen);
    }

    private void MoveCaptiveToAudienceChamber(VirtualTableScenario scn, PhysicalCardImpl captive, boolean frozen) {
        var boba = scn.GetDSCard("boba");
        var cavern = scn.GetDSCard("cavern");
        var audience = scn.GetDSCard("audience");
        scn.MoveLocationToTable(cavern);
        scn.MoveLocationToTable(audience);
        scn.MoveCardsToLocation(cavern, boba, captive);
        scn.CaptureCardWith(boba, captive);
        if (frozen)
            scn.FreezeCard(captive);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSMoveCard(boba, audience);
        scn.PassAllResponses();
        assertAtLocation(audience, boba);
    }

    @Test
    public void MyFavoriteDecorationRetrievesOneForceOncePerControlPhaseAndDeploysScumAndVillainy() {
        var scn = GetScenario();
        //test1: retrieves 1 Force once in your control phase
        //test2: with the frozen captive at Audience Chamber, Scum And Villainy may be deployed from Reserve Deck

        var testing = scn.GetDSCard("testing");
        var scum = scn.GetDSCard("scum");

        MoveCaptiveToAudienceChamber(scn, true);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.SkipToDSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(testing, "Retrieve 1 Force");
        scn.PassAllResponses();
        assertEquals(lost - 1, scn.GetDSLostPileCount()); //test1
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(testing)); //test1

        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scum);
        scn.DSUseCardAction(testing, "Deploy Scum And Villainy from Reserve Deck");
        scn.DSChooseCard(scum);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("audience"), scum)); //test2
    }

    @Test
    public void MyFavoriteDecorationMakesYourAliensImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        //test1: your alien gets immunity to attrition < 4
        //test2: your Imperial does not

        var jquille = scn.GetDSCard("jquille");
        var trooper = scn.GetDSFiller(1);

        MoveCaptiveToAudienceChamber(scn, true);
        scn.MoveCardsToLocation(scn.GetDSCard("audience"), jquille, trooper);
        var query = scn.game().getModifiersQuerying();
        assertEquals(4, query.getImmunityToAttritionLessThan(scn.gameState(), jquille), scn.epsilon); //test1
        assertEquals(0, query.getImmunityToAttritionLessThan(scn.gameState(), trooper), scn.epsilon); //test2
    }

    @Test
    public void MyFavoriteDecorationIsPlacedOutOfPlayWithoutAFrozenCaptive() {
        var scn = GetScenarioWithoutJabbasPrize();
        //test1: the frozen Han keeps it on table
        //test2: once he is gone, an unfrozen captive (Luke) does not

        var testing = scn.GetDSCard("testing");
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        MoveCaptiveToAudienceChamber(scn, han, true);
        assertTrue(testing.isFlipped()); //test1
        assertInZone(Zone.SIDE_OF_TABLE, testing); //test1

        scn.MoveCardsToTopOfLSLostPile(han);
        scn.SkipToPhase(Phase.DRAW);
        scn.PassAllResponses();
        assertTrue(luke.isCaptive()); //test2
        assertInZone(Zone.OUT_OF_PLAY, testing); //test2
    }
}
