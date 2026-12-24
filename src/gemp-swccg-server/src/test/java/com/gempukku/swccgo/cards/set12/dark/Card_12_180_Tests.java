package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_180_Tests {
    /** The Objective deploys Watto's Junkyard and Mos Espa. */
    private static final StartingSetup OBJECTIVE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() { return new HashMap<>(); }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.DSExpectDecision("On which side");
            scn.DSChoose("Left");
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quigon", "11_11");
                    put("luke", "1_19");
                    put("revolution", "1_62");
                    put("jawa", "1_12");
                    put("murr", "12_18");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("objective", "12_180");
                    put("junkyard", "12_178");
                    put("mosespa", "11_93");
                    put("watto", "11_65");
                    put("trooper1", "1_194");
                    put("trooper2", "1_194");
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("raider", "1_196");
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                OBJECTIVE,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void NoMoneyNoPartsNoDealStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("objective").getBlueprint();

        assertEquals("No Money, No Parts, No Deal!", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertNull(card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.OBJECTIVE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Watto is present at Watto's Junkyard and Dark Side occupies Mos Espa, so the Objective flips. */
    private void FlipToSeven(VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSCard("junkyard"), scn.GetDSCard("watto"));
        scn.MoveCardsToLocation(scn.GetDSCard("mosespa"), scn.GetDSCard("trooper1"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.GetDSCard("objective").isFlipped());
    }

    @Test
    public void NoMoneyNoPartsNoDealDeploysWattosJunkyardAndMosEspa() {
        var scn = GetScenario();
        var objective = scn.GetDSCard("objective");
        var junkyard = scn.GetDSCard("junkyard");
        var mosespa = scn.GetDSCard("mosespa");

        scn.StartGame();
        assertInZone(Zone.LOCATIONS, junkyard, mosespa);
        assertFalse(objective.isFlipped());
    }

    @Test
    public void NoMoneyNoPartsNoDealMakesWattosJunkyardImmuneToRevolution() {
        var scn = GetScenario();
        //test1: Revolution may be deployed on another location, not on Watto's Junkyard
        var revolution = scn.GetLSCard("revolution");
        var junkyard = scn.GetDSCard("junkyard");
        var mosespa = scn.GetDSCard("mosespa");

        scn.StartGame();
        scn.MoveCardsToLSHand(revolution);
        scn.EnsureLSForcePile(3);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(revolution);
        assertTrue(scn.LSHasCardChoiceAvailable(mosespa)); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(junkyard));
    }

    @Test
    public void NoMoneyNoPartsNoDealLetsOpponentUseEightForceToPlaceWattoInUsedPile() {
        var scn = GetScenario();
        //test1: 8 Force used, Watto in Used Pile
        //test2: the Objective's owner chooses how much to retrieve, up to 4
        var objective = scn.GetDSCard("objective");
        var junkyard = scn.GetDSCard("junkyard");
        var watto = scn.GetDSCard("watto");

        scn.StartGame();
        scn.MoveCardsToLocation(junkyard, watto);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3), scn.GetDSFiller(4), scn.GetDSFiller(5));
        scn.EnsureLSForcePile(8);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(objective, "Place Watto in Used Pile");
        scn.LSChooseCard(watto);
        scn.PassAllResponses();
        assertEquals(force - 8, scn.GetLSForcePileCount()); //test1
        assertInZone(Zone.TOP_OF_USED_PILE, watto);
        scn.DSExpectDecision("Choose amount of Force to retrieve"); //test2
        assertEquals(0, scn.DSGetChoiceMin());
        assertEquals(4, scn.DSGetChoiceMax());
        scn.DSDecided(3);
        scn.PassAllResponses();
        assertEquals(2, scn.GetDSLostPileCount());
    }

    @Test
    public void NoMoneyNoPartsNoDealDoesNotLetOpponentPlaceWattoInUsedPileWithSevenForce() {
        var scn = GetScenario();
        var objective = scn.GetDSCard("objective");
        var junkyard = scn.GetDSCard("junkyard");
        var watto = scn.GetDSCard("watto");

        scn.StartGame();
        scn.MoveCardsToLocation(junkyard, watto);
        scn.EnsureLSForcePile(8);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(objective, "Place Watto in Used Pile"));
        scn.DrainLSForcePileTo(7);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(objective, "Place Watto in Used Pile"));
    }

    @Test
    public void NoMoneyNoPartsNoDealDoesNotLetOpponentPlaceWattoInUsedPileWhenHeIsAtAnotherSite() {
        var scn = GetScenario();
        var objective = scn.GetDSCard("objective");
        var mosespa = scn.GetDSCard("mosespa");
        var watto = scn.GetDSCard("watto");

        scn.StartGame();
        scn.MoveCardsToLocation(mosespa, watto);
        scn.EnsureLSForcePile(8);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(objective));
    }

    @Test
    public void NoMoneyNoPartsNoDealAddsThreeToPowerOfQuiGonOnlyWhileOnZeroSide() {
        var scn = GetScenario();
        //test1: 0 side
        //test2: 7 side
        var quigon = scn.GetLSCard("quigon");
        var luke = scn.GetLSCard("luke");
        var objective = scn.GetDSCard("objective");
        var junkyard = scn.GetDSCard("junkyard");
        var mosespa = scn.GetDSCard("mosespa");
        var watto = scn.GetDSCard("watto");
        var trooper1 = scn.GetDSCard("trooper1");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), quigon, luke);
        assertEquals(quigon.getBlueprint().getPower().intValue() + 3, scn.GetPower(quigon)); //test1
        assertEquals(luke.getBlueprint().getPower().intValue(), scn.GetPower(luke));
        scn.MoveCardsToLocation(junkyard, watto);
        scn.MoveCardsToLocation(mosespa, trooper1);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(objective.isFlipped());
        assertEquals(quigon.getBlueprint().getPower().intValue(), scn.GetPower(quigon)); //test2
    }

    /** Dark Side Force drains for 2 or more at the given site. Returns the Force lost by Light Side. */
    private int ForceDrainForAtLeastTwo(VirtualTableScenario scn, PhysicalCardImpl site) {
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        scn.MoveCardsToLocation(site, vader);
        scn.AttachCardsTo(vader, saber);
        scn.SkipToPhase(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.DSForceDrainAt(site);
        scn.LSPass();
        scn.DSUseCardAction(saber);
        scn.PassAllResponses();
        System.out.println("DBG Dark Side Force drai DS: " + scn.DescribeDecision(scn.DS) + " | LS: " + scn.DescribeDecision(scn.LS) + " phase " + scn.GetCurrentPhase() + " ACTIONS " + (scn.DSAnyDecisionsAvailable() && scn.DSGetADParam("actionText") != null ? java.util.Arrays.toString(scn.DSGetADParam("actionText")) : "") + (scn.LSAnyDecisionsAvailable() && scn.LSGetADParam("actionText") != null ? java.util.Arrays.toString(scn.LSGetADParam("actionText")) : ""));
        assertTrue(scn.GetForceDrainTotal() >= 2);
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        return scn.GetLSLostPileCount() - lost;
    }

    @Test
    public void NoMoneyNoPartsNoDealLimitsOpponentsLossFromYourForceDrainAtTatooineSiteToOne() {
        var scn = GetScenario();
        var mosespa = scn.GetDSCard("mosespa");

        scn.StartGame();
        assertEquals(1, ForceDrainForAtLeastTwo(scn, mosespa));
    }

    @Test
    public void NoMoneyNoPartsNoDealDoesNotLimitLossFromForceDrainAtSiteOnAnotherPlanet() {
        var scn = GetScenario();

        scn.StartGame();
        assertTrue(ForceDrainForAtLeastTwo(scn, scn.GetLSStartingLocation()) >= 2);
    }

    @Test
    public void NoMoneyNoPartsNoDealFlipsOnlyWhenWattoPresentAtJunkyardAndYouOccupyMosEspa() {
        var scn = GetScenario();
        //test1: only Watto at Watto's Junkyard
        //test2: both
        var objective = scn.GetDSCard("objective");
        var junkyard = scn.GetDSCard("junkyard");
        var mosespa = scn.GetDSCard("mosespa");
        var watto = scn.GetDSCard("watto");
        var trooper1 = scn.GetDSCard("trooper1");

        scn.StartGame();
        scn.MoveCardsToLocation(junkyard, watto);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(objective.isFlipped()); //test1
        scn.MoveCardsToLocation(mosespa, trooper1);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(objective.isFlipped()); //test2
    }

    @Test
    public void NoMoneyNoPartsNoDealDoesNotFlipWithAnotherCharacterAtJunkyard() {
        var scn = GetScenario();
        var objective = scn.GetDSCard("objective");
        var junkyard = scn.GetDSCard("junkyard");
        var mosespa = scn.GetDSCard("mosespa");
        var trooper1 = scn.GetDSCard("trooper1");
        var trooper2 = scn.GetDSCard("trooper2");

        scn.StartGame();
        scn.MoveCardsToLocation(junkyard, trooper2);
        scn.MoveCardsToLocation(mosespa, trooper1);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(objective.isFlipped());
    }

    @Test
    public void NoMoneyNoPartsNoDealFlipsBackWhenWattoLeavesJunkyard() {
        var scn = GetScenario();
        var objective = scn.GetDSCard("objective");
        var watto = scn.GetDSCard("watto");

        FlipToSeven(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), watto);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(objective.isFlipped());
    }

    @Test
    public void NoMoneyNoPartsNoDealFlipsBackWhenYouNoLongerOccupyMosEspa() {
        var scn = GetScenario();
        var objective = scn.GetDSCard("objective");
        var trooper1 = scn.GetDSCard("trooper1");

        FlipToSeven(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper1);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(objective.isFlipped());
    }

    /** On the 7 side, Dark Side places the given card face down in their deploy phase. */
    private void PlaceFaceDown(VirtualTableScenario scn, PhysicalCardImpl card) {
        var objective = scn.GetDSCard("objective");
        FlipToSeven(scn);
        scn.MoveCardsToDSHand(card, scn.GetDSCard("raider"));
        scn.EnsureLSForcePile(2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(objective, "Place card face down on side of table");
        scn.DSChooseCard(card);
    }

    @Test
    public void NoMoneyNoPartsNoDealPlacesFaceDownCardInUsedPileWhenOpponentLosesTwoForce() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");

        PlaceFaceDown(scn, vader);
        int lost = scn.GetLSLostPileCount();
        scn.LSChooseOption("Lose 2 Force (place card in Used Pile)");
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetLSLostPileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, vader);
    }

    @Test
    public void NoMoneyNoPartsNoDealDeploysFaceDownCardForFreeWhenOpponentUsesTwoForce() {
        var scn = GetScenario();
        //test1: the opponent used 2 Force
        //test2: the card deploys for free
        var mosespa = scn.GetDSCard("mosespa");
        var vader = scn.GetDSCard("vader");

        PlaceFaceDown(scn, vader);
        int force = scn.GetLSForcePileCount();
        int darkForce = scn.GetDSForcePileCount();
        scn.LSChooseOption("Use 2 Force (opponent deploys card for free)");
        scn.PassAllResponses();
        scn.DSChooseCard(mosespa);
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount()); //test1
        assertAtLocation(mosespa, vader); //test2
        assertEquals(darkForce, scn.GetDSForcePileCount());
    }

    @Test
    public void NoMoneyNoPartsNoDealLosesTwoForceAndCardWhenFaceDownCardCannotDeploy() {
        var scn = GetScenario();
        //test1: the TIE Fighter has no system to deploy to
        var tie = scn.GetDSCard("tie");

        PlaceFaceDown(scn, tie);
        int lost = scn.GetDSLostPileCount();
        scn.LSChooseOption("Use 2 Force (opponent deploys card for free)");
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, tie); //test1
        assertEquals(lost + 3, scn.GetDSLostPileCount());
    }

    @Test
    public void NoMoneyNoPartsNoDealPlacesCardFaceDownOnlyOncePerDeployPhase() {
        var scn = GetScenario();
        var objective = scn.GetDSCard("objective");
        var vader = scn.GetDSCard("vader");
        var raider = scn.GetDSCard("raider");

        PlaceFaceDown(scn, vader);
        scn.LSChooseOption("Lose 2 Force (place card in Used Pile)");
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertInHand(raider);
        assertFalse(scn.DSCardActionAvailable(objective, "Place card face down"));
    }

    @Test
    public void NoMoneyNoPartsNoDealMakesOpponentLoseTwoForceWhenTheyCannotUseTwo() {
        var scn = GetScenario();
        var objective = scn.GetDSCard("objective");
        var vader = scn.GetDSCard("vader");
        var raider = scn.GetDSCard("raider");

        FlipToSeven(scn);
        scn.MoveCardsToDSHand(vader, raider);
        scn.EnsureLSForcePile(1);
        scn.DrainLSForcePileTo(1);
        scn.SkipToPhase(Phase.DEPLOY);
        int lost = scn.GetLSLostPileCount();
        scn.DSUseCardAction(objective, "Place card face down on side of table");
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetLSLostPileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, vader);
    }

    @Test
    public void NoMoneyNoPartsNoDealAddsThreeToDeployCostOfOpponentsNonUniqueAliensOnlyWhileOnSevenSide() {
        var scn = GetScenario();
        //test1: 0 side
        //test2: 7 side: not a unique alien, not your own alien, not a Rebel
        var jawa = scn.GetLSCard("jawa");
        var murr = scn.GetLSCard("murr");
        var trooper = scn.GetLSCard("trooper");
        var objective = scn.GetDSCard("objective");
        var junkyard = scn.GetDSCard("junkyard");
        var mosespa = scn.GetDSCard("mosespa");
        var watto = scn.GetDSCard("watto");
        var trooper1 = scn.GetDSCard("trooper1");
        var raider = scn.GetDSCard("raider");

        scn.StartGame();
        scn.MoveCardsToLSHand(jawa, murr, trooper);
        scn.MoveCardsToDSHand(raider);
        int jawaCost = scn.GetDeployCost(jawa);
        int murrCost = scn.GetDeployCost(murr);
        int trooperCost = scn.GetDeployCost(trooper);
        int raiderCost = scn.GetDeployCost(raider);
        scn.MoveCardsToLocation(junkyard, watto);
        assertEquals(jawaCost, scn.GetDeployCost(jawa)); //test1
        scn.MoveCardsToLocation(mosespa, trooper1);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(objective.isFlipped());
        assertEquals(jawaCost + 3, scn.GetDeployCost(jawa)); //test2
        assertEquals(murrCost, scn.GetDeployCost(murr));
        assertEquals(raiderCost, scn.GetDeployCost(raider));
        assertEquals(trooperCost, scn.GetDeployCost(trooper));
    }

    @Test
    public void NoMoneyNoPartsNoDealLetsOpponentUseEightForceToPlaceWattoInUsedPileOnSevenSide() {
        var scn = GetScenario();
        var objective = scn.GetDSCard("objective");
        var watto = scn.GetDSCard("watto");

        FlipToSeven(scn);
        scn.EnsureLSForcePile(8);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(objective, "Place Watto in Used Pile");
        scn.LSChooseCard(watto);
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose amount of Force to retrieve");
        scn.DSDecided(0);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, watto);
        assertFalse(objective.isFlipped());
    }
}
