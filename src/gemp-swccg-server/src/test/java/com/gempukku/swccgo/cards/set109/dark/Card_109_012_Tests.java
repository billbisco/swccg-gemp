package com.gempukku.swccgo.cards.set109.dark;

import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class Card_109_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("gooNeeTay", "7_62");
                    put("glance", "5_71");
                    put("planet", "7_78");
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                    put("luke", "1_19");
                    put("quarters", "5_80");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("deal", "5_115");
                    put("bespin", "5_164");
                    put("cloudCity", "5_165");
                    put("occupation", "7_223");
                    put("plans", "7_240");
                    put("wrapped", "6_141");
                    put("corridor", "5_173");
                    put("dining", "5_168");
                    put("chamber", "5_166");
                    put("easy", "5_112");
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("ugnaught", "5_105");
                    put("greedo", "2_89");
                    put("boba", "5_91");
                    put("devastator", "1_302");
                    put("tie", "1_304");
                    put("marketplace", "12_176");
                    put("ignition", "2_130");
                    put("deathstar", "2_143");
                    put("laser", "2_161");
                    put("warroom", "1_287");
                    put("core", "1_283");
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation,
                DealObjective(),
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ThisDealIsGettingWorseAllTheTimeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("objective").getBlueprint();

        assertEquals("This Deal Is Getting Worse All The Time", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertNull(card.getUniqueness());
        assertEquals(ExpansionSet.ENHANCED_CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private static final String TAKE_CARD = "Take card into hand";
    private static final String BACK_TITLE = "Pray I Don't Alter It Any Further";

    private static StartingSetup DealObjective() {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>() {{
                    put("objective", "109_12");
                }};
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
                scn.DSExpectDecision("Choose Cloud City battleground site to deploy");
                assertEquals(2, scn.DSGetSelectableCount());
                scn.ChooseCardBPFromSelection(scn.DS, scn.GetDSCard("corridor"));
                scn.DSExpectDecision("On which side");
                scn.DSChoose("Left");
            }
        };
    }

    /** Starts the game with the Objective; the two optional Effects are deployed or not. */
    private VirtualTableScenario start(boolean optionalEffects) {
        var scn = GetScenario();
        scn.StartGame();
        scn.DSExpectDecision("Choose Secret Plans to deploy");
        if (optionalEffects)
            scn.DSChooseCard(scn.GetDSCard("plans"));
        else
            scn.DSPass();
        scn.DSExpectDecision("Choose All Wrapped Up to deploy");
        if (optionalEffects)
            scn.DSChooseCard(scn.GetDSCard("wrapped"));
        else
            scn.DSPass();
        assertTrue(scn.AwaitingDSActivatePhaseActions());
        return scn;
    }

    @Test
    public void ThisDealIsGettingWorseAllTheTimeDeploysCloudCityBattlegroundSiteAndOptionalEffects() {
        var scn = start(true);
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("corridor"));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("plans"), scn.GetDSCard("wrapped"));
        //not a battleground
        assertFalse(scn.GetDSCard("dining").getZone().isInPlay());

        var without = start(false);
        assertInZone(Zone.LOCATIONS, without.GetDSCard("corridor"));
        assertFalse(without.GetDSCard("plans").getZone().isInPlay());
        assertFalse(without.GetDSCard("wrapped").getZone().isInPlay());
    }

    @Test
    public void ThisDealIsGettingWorseAllTheTimeTakesOneListedCardIntoHandOnceDuringEachOfYourDeployPhases() {
        var scn = start(false);
        var objective = scn.GetDSCard("objective");
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(objective, TAKE_CARD));
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("bespin"), scn.GetDSCard("cloudCity"), scn.GetDSCard("deal"), scn.GetDSCard("occupation"), scn.GetDSCard("dining"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(objective, TAKE_CARD);
        assertEquals(4, scn.DSGetSelectableCount());
        scn.ChooseCardBPFromSelection(scn.DS, scn.GetDSCard("deal"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("deal"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(objective, TAKE_CARD));
    }

    private int forceToDeploy(VirtualTableScenario scn, String card, PhysicalCardImpl site) {
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard(card), site);
        scn.LSPass();
        return force - scn.GetDSForcePileCount();
    }

    private VirtualTableScenario deployPhaseWithGooNeeTay() {
        var scn = start(false);
        scn.MoveCardsToDSHand(scn.GetDSCard("boba"), scn.GetDSCard("vader"));
        scn.MoveCardsToSideOfTable(scn.DS, scn.GetLSCard("gooNeeTay"));
        scn.MoveLocationToTable(scn.GetDSCard("marketplace"));
        scn.DSActivateForceCheat(20);
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void ThisDealIsGettingWorseAllTheTimeMakesListedCharactersImmuneToGooNeeTayAtBespinLocations() {
        var toBespin = deployPhaseWithGooNeeTay();
        assertEquals(5, forceToDeploy(toBespin, "boba", toBespin.GetDSCard("corridor")));
        //no [Cloud City], [Jabba's Palace] or [Special Edition] icon
        assertEquals(6 + 2, forceToDeploy(toBespin, "vader", toBespin.GetDSCard("corridor")));

        var elsewhere = deployPhaseWithGooNeeTay();
        assertEquals(5 + 2, forceToDeploy(elsewhere, "boba", elsewhere.GetDSCard("marketplace")));
    }

    /** The Bespin system, the Cloud City sector, Guest Quarters and Dark Deal are on table; Dark Side occupies as told. */
    private VirtualTableScenario darkDeal(boolean dealOnTable, boolean occupySystem, boolean occupySector) {
        var scn = start(false);
        scn.MoveLocationToTable(scn.GetDSCard("bespin"));
        scn.MoveLocationToTable(scn.GetDSCard("cloudCity"));
        scn.MoveLocationToTable(scn.GetLSCard("quarters"));
        if (occupySystem) {
            scn.MoveCardsToLocation(scn.GetDSCard("bespin"), scn.GetDSCard("devastator"));
        }
        if (occupySector) {
            scn.MoveCardsToLocation(scn.GetDSCard("cloudCity"), scn.GetDSCard("tie"));
        }
        if (dealOnTable) {
            scn.AttachCardsTo(scn.GetDSCard("cloudCity"), scn.GetDSCard("deal"));
        }
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    private boolean flipped(VirtualTableScenario scn) {
        return scn.GetDSCard("objective").getTitle().equals(BACK_TITLE);
    }

    private VirtualTableScenario flippedObjective() {
        var scn = darkDeal(true, true, true);
        assertTrue(flipped(scn));
        return scn;
    }

    @Test
    public void ThisDealIsGettingWorseAllTheTimeFlipsWithDarkDealAndBespinSystemAndCloudCitySectorOccupied() {
        assertTrue(flipped(darkDeal(true, true, true)));
        assertFalse(flipped(darkDeal(false, true, true)));
        assertFalse(flipped(darkDeal(true, false, true)));
        assertFalse(flipped(darkDeal(true, true, false)));
    }

    @Test
    public void ThisDealIsGettingWorseAllTheTimeBackSideStatsAreCorrect() {
        var scn = flippedObjective();
        var card = scn.GetDSCard("objective").getBlueprint();
        assertEquals(7, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void PrayIDontAlterItAnyFurtherDoesNotTakeCardsIntoHandAnyMore() {
        var scn = flippedObjective();
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("objective"), TAKE_CARD));
    }

    @Test
    public void PrayIDontAlterItAnyFurtherKeepsSurreptitiousGlanceFromCancelingDarkDeal() {
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = darkDeal(true, flipped, true);
            assertEquals(flipped, flipped(scn));
            scn.MoveCardsToLSHand(scn.GetLSCard("glance"));
            scn.LSActivateForceCheat(6);
            scn.SkipToPhase(Phase.DEPLOY);
            scn.DSPass();
            assertEquals(!flipped, scn.LSCardPlayAvailable(scn.GetLSCard("glance")));
        }
    }

    /** Dark Side Force drain at Guest Quarters: 2 icons, -1 from its Light Side text, +2 from Dark Deal. */
    private int drainAtGuestQuarters(boolean flipped, String controller) {
        var scn = darkDeal(true, flipped, true);
        assertEquals(flipped, flipped(scn));
        scn.MoveCardsToLocation(scn.GetLSCard("quarters"), scn.GetDSCard(controller));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetLSCard("quarters"));
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void PrayIDontAlterItAnyFurtherKeepsOpponentFromModifyingForceDrainsWhereYouControlWithImperial() {
        assertEquals(2 + 2, drainAtGuestQuarters(true, "vader"));
        assertEquals(2 - 1 + 2, drainAtGuestQuarters(true, "greedo"));
        assertEquals(2 - 1 + 2, drainAtGuestQuarters(false, "vader"));
    }

    private int totalBattleDestiny(boolean flipped, String... characters) {
        var scn = darkDeal(true, flipped, true);
        var site = scn.GetDSCard("corridor");
        assertEquals(flipped, flipped(scn));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        for (var character : characters) {
            scn.MoveCardsToLocation(site, scn.GetDSCard(character));
        }
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(3);
        scn.SkipBattleDestinyDraws(true);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void PrayIDontAlterItAnyFurtherAddsToTotalBattleDestinyWithAlienAndImperialPair() {
        //Vader adds 1 to each battle destiny
        assertEquals(3 + 1 + 2, totalBattleDestiny(true, "vader", "greedo"));
        assertEquals(3 + 1 + 4, totalBattleDestiny(true, "vader", "ugnaught"));
        assertEquals(3 + 1, totalBattleDestiny(true, "vader"));
        assertEquals(3 + 1, totalBattleDestiny(false, "vader", "greedo"));
    }

    @Test
    public void PrayIDontAlterItAnyFurtherFlipsBackIfDarkDealIsCanceled() {
        var scn = flippedObjective();
        //four Bespin locations occupied by Light Side cancel Dark Deal
        scn.MoveCardsToLocation(scn.GetDSCard("bespin"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(scn.GetDSCard("cloudCity"), scn.GetLSCard("xwing2"));
        scn.MoveCardsToLocation(scn.GetLSCard("quarters"), scn.GetLSFiller(1));
        scn.MoveCardsToLocation(scn.GetDSCard("corridor"), scn.GetLSFiller(2));
        scn.SkipToPhase(Phase.DEPLOY);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("deal"));
        assertFalse(flipped(scn));
    }

    @Test
    public void PrayIDontAlterItAnyFurtherFlipsBackIfOpponentControlsBespinSystem() {
        var scn = flippedObjective();
        scn.MoveCardsToLocation(scn.GetDSCard("bespin"), scn.GetLSCard("xwing"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(flipped(scn));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("devastator"));
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(flipped(scn));
    }

    @Test
    public void PrayIDontAlterItAnyFurtherSuspendsThePlanetThatItsFarthestFromIfTargetingBespin() {
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = darkDeal(true, flipped, true);
            var planet = scn.GetLSCard("planet");
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            scn.MoveCardsToLSHand(planet);
            scn.MoveCardsToLocation(scn.GetLSCard("quarters"), scn.GetDSCard("greedo"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.LSDeployCard(planet);
            scn.LSChooseCard(scn.GetLSCard("tatooine"));
            scn.LSChooseCard(scn.GetDSCard("bespin"));
            scn.PassAllResponses();
            assertEquals(flipped, planet.isSuspended());
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.DSForceDrainAt(scn.GetLSCard("quarters"));
            scn.PassForceDrainStartResponses();
            //Dark Deal's +2 is canceled only while the Effect is not suspended
            assertEquals(flipped ? 2 - 1 + 2 : 2 - 1, scn.GetForceDrainTotal());
        }
    }

    @Test
    public void PrayIDontAlterItAnyFurtherMakesOpponentLoseEightForceWhenYouPlayAllTooEasy() {
        var scn = darkDeal(true, true, true);
        var chamber = scn.GetDSCard("chamber");
        var luke = scn.GetLSCard("luke");
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("vader"), luke);
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("easy"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(chamber);
        scn.PassBattleStartResponses();
        scn.DSUseCardAction(scn.GetDSCard("saber"));
        scn.PrepareDSDestiny(5);
        scn.PrepareDSDestiny(6);
        scn.DSChooseCard(luke);
        scn.PassResponses("Fire ");
        scn.PassDestinyDrawResponses();
        scn.PassDestinyDrawResponses();
        scn.LSPass();
        scn.DSExpectDecision("About to 'hit'");
        int lost = scn.GetLSLostPileCount();
        scn.DSUseCardAction(scn.GetDSCard("easy"));
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(8, scn.GetLSLostPileCount() - lost);
    }

    @Test
    public void PrayIDontAlterItAnyFurtherFlipsBackIfBespinIsBlownAway() {
        var scn = flippedObjective();
        var deathstar = scn.GetDSCard("deathstar");
        var ignition = scn.GetDSCard("ignition");
        scn.MoveLocationToTable(deathstar);
        scn.MoveLocationToTable(scn.GetDSCard("warroom"));
        scn.MoveLocationToTable(scn.GetDSCard("core"));
        scn.AttachCardsTo(deathstar, scn.GetDSCard("laser"));
        deathstar.setSystemOrbited(Title.Bespin);
        scn.MoveCardsToDSHand(ignition);
        scn.EnsureDSForcePile(10);
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(flipped(scn));
        scn.PrepareDSDestiny(7);
        scn.PrepareDSDestiny(7);
        scn.DSPlayCard(ignition);
        scn.PassAllResponsesUntil("Choose value for Z");
        scn.LSChoose("Total sites at Yavin 4");
        scn.PassAllResponses();
        //cards at Bespin go to their owner's Lost Pile one at a time
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().contains("Choose card to put on Lost Pile"); i++) {
            scn.PlayerDecided(scn.GetDecidingPlayer(), "temp0");
            scn.PassAllResponses();
        }
        assertTrue(scn.GetDSCard("bespin").isBlownAway());
        assertFalse(flipped(scn));
    }
}
