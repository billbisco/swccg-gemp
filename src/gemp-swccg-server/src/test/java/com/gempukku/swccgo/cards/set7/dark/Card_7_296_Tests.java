package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Zone;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_296_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                }},
                new HashMap<>()
                {{
                    put("audience", "6_162");
                    put("bay", "1_291");
                    put("platform", "5_169");
                    put("cavern", "6_165");
                    put("pote", "6_119");
                    put("slave", "5_177");
                    put("trooper", "1_194");
                    put("scum", "6_149");
                    put("mos", "1_295");
                }},
                60, 60,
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
    }

    /** Carbon Chamber Testing without Jabba's Prize; besides aliens, the Light Side deck holds the given card. */
    private VirtualTableScenario withoutJabbasPrize(String lightCard) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("light", lightCard);
                    for (int i = 0; i < 20; ++i) put("operative" + i, "7_1"); // Alderaan Operative, an alien
                }},
                new HashMap<>(),
                0, 10,
                StartingSetup.DefaultLSGroundLocation,
                new StartingSetup() {
                    @Override
                    public HashMap<String, String> Cards() {
                        var cards = StartingSetup.CarbonChamberObjective.Cards();
                        cards.remove("prize");
                        return cards;
                    }

                    @Override
                    public void Setup(VirtualTableScenario scn) {
                        StartingSetup.CarbonChamberObjective.Setup(scn);
                        var light = scn.GetLSCard("light");
                        if (Filters.Rebel.accepts(scn.game(), light)) scn.LSChooseCard(light);
                    }
                },
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private float immunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private void startFlipped(VirtualTableScenario scn) {
        scn.StartGame();
        scn.gameState().flipCard(scn.game(), scn.GetDSCard("testing"), true);
    }

    @Test
    public void CarbonChamberTestingDeploysItsSitesConsoleAndJabbasPrize() {
        var scn = GetScenario();
        var testing = scn.GetDSCard("testing");
        var chamber = scn.GetDSCard("chamber");
        var tower = scn.GetDSCard("tower");
        var console = scn.GetDSCard("console");
        var prize = scn.GetDSCard("prize");

        scn.StartGame();
        assertInZone(Zone.SIDE_OF_TABLE, testing);
        assertInZone(Zone.LOCATIONS, chamber, tower);
        assertTrue(scn.IsAttachedTo(chamber, console));
        assertTrue(prize.isImprisoned());
        assertTrue(prize.isFrozen());
        assertTrue(scn.IsAttachedTo(tower, prize));
        assertFalse(testing.isFlipped());
    }

    @Test
    public void CarbonChamberTestingLetsOpponentChooseARebelToImprison() {
        var scn = withoutJabbasPrize("1_17");
        scn.StartGame();
        var leia = scn.GetLSCard("light");
        assertTrue(leia.isImprisoned());
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("tower"), leia));
        assertFalse(scn.GetDSCard("testing").isFlipped());
    }

    @Test
    public void CarbonChamberTestingFlipsAtStartWhenOpponentHasNoRebel() {
        var scn = withoutJabbasPrize("7_1");
        scn.StartGame();
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.GetDSCard("testing").isFlipped());
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("testing")); //stays although there is no frozen captive
    }

    @Test
    public void CarbonChamberTestingDeploysOneOfItsSitesFromReserveDeckEachDeployPhase() {
        var scn = GetScenario();
        var testing = scn.GetDSCard("testing");
        var audience = scn.GetDSCard("audience");
        var bay = scn.GetDSCard("bay");
        var platform = scn.GetDSCard("platform");
        var mos = scn.GetDSCard("mos");
        var tower = scn.GetDSCard("tower");

        scn.StartGame();
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(audience, bay, platform, mos);
        scn.DSUseCardAction(testing, "Deploy card from Reserve Deck");
        scn.PassAllResponses();
        assertEquals(3, scn.DSGetSelectableCount()); //not Mos Eisley
        scn.DSChooseCard(platform);
        scn.PassAllResponses();
        scn.DSChooseCard(tower);
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, platform);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(testing));
    }

    @Test
    public void CarbonChamberTestingFlipsWhenYouMoveAFrozenCaptiveToAudienceChamber() {
        var scn = GetScenario();
        var testing = scn.GetDSCard("testing");
        var audience = scn.GetDSCard("audience");
        var cavern = scn.GetDSCard("cavern");
        var trooper = scn.GetDSCard("trooper");
        var prize = scn.GetDSCard("prize");

        scn.StartGame();
        scn.MoveLocationToTable(cavern);
        scn.MoveLocationToTable(audience);
        scn.MoveCardsToLocation(cavern, trooper);
        scn.CaptureCardWith(trooper, prize);
        prize.setFrozen(true);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSMoveCard(trooper, audience);
        scn.PassAllResponses();
        assertTrue(testing.isFlipped());
    }

    @Test
    public void MyFavoriteDecorationMakesYourAliensAndIndependentStarshipsImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        var pote = scn.GetDSCard("pote");
        var slave = scn.GetDSCard("slave");
        var trooper = scn.GetDSCard("trooper");
        var mos = scn.GetDSCard("mos");
        startFlipped(scn);
        scn.MoveLocationToTable(mos);
        scn.MoveCardsToLocation(mos, pote, slave, trooper);
        assertEquals(4, immunity(scn, pote), scn.epsilon);
        assertEquals(4, immunity(scn, slave), scn.epsilon);
        assertEquals(0, immunity(scn, trooper), scn.epsilon);
    }

    @Test
    public void MyFavoriteDecorationRetrievesOneForceOnceEachControlPhase() {
        var scn = GetScenario();
        var testing = scn.GetDSCard("testing");
        var trooper = scn.GetDSCard("trooper");
        var pote = scn.GetDSCard("pote");
        startFlipped(scn);
        scn.MoveCardsToTopOfOwnLostPile(trooper, pote);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(testing, "Retrieve 1 Force");
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSLostPileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(testing));
    }

    @Test
    public void MyFavoriteDecorationDeploysScumAndVillainyImmuneToAlterWithAFrozenCaptiveAtAudienceChamber() {
        var scn = GetScenario();
        var testing = scn.GetDSCard("testing");
        var audience = scn.GetDSCard("audience");
        var scum = scn.GetDSCard("scum");
        var trooper = scn.GetDSCard("trooper");
        var prize = scn.GetDSCard("prize");
        startFlipped(scn);
        scn.MoveLocationToTable(audience);
        scn.MoveCardsToLocation(audience, trooper);
        scn.CaptureCardWith(trooper, prize);
        prize.setFrozen(true);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scum);
        scn.DSUseCardAction(testing, "Deploy Scum And Villainy from Reserve Deck");
        scn.PassAllResponses();
        scn.DSChooseCard(scum);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(audience, scum));
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scum, Title.Alter));
    }

    @Test
    public void MyFavoriteDecorationDoesNotDeployScumAndVillainyWithoutAFrozenCaptiveAtAudienceChamber() {
        var scn = GetScenario();
        var testing = scn.GetDSCard("testing");
        var audience = scn.GetDSCard("audience");
        var scum = scn.GetDSCard("scum");
        startFlipped(scn);
        scn.MoveLocationToTable(audience);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scum);
        assertFalse(scn.DSCardActionAvailable(testing));
    }

    @Test
    public void MyFavoriteDecorationIsPlacedOutOfPlayWithoutFrozenCaptives() {
        var scn = GetScenario();
        var testing = scn.GetDSCard("testing");
        var prize = scn.GetDSCard("prize");
        startFlipped(scn);
        scn.SkipToPhase(Phase.CONTROL);
        assertInZone(Zone.SIDE_OF_TABLE, testing);
        scn.MoveOutOfPlay(prize);
        scn.SkipToPhase(Phase.DEPLOY);
        assertInZone(Zone.OUT_OF_PLAY, testing);
    }

    protected VirtualTableScenario GetScenarioWithOtherCards() {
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
    public void CarbonChamberTestingStopsYouFromPlayingDarkDeal() {
        var scn = GetScenarioWithOtherCards();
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
}
