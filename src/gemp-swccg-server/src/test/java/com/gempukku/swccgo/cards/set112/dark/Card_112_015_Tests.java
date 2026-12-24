package com.gempukku.swccgo.cards.set112.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** My Kind Of Scum / Fearless And Inventive */
public class Card_112_015_Tests {
    /** The Objective, and the cards that it deploys at the start of the game. */
    private static final StartingSetup OBJECTIVE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "112_15"); // My Kind Of Scum
                put("heart", "112_20"); // Tatooine: Desert Heart
                put("chamber", "6_162"); // Jabba's Palace: Audience Chamber
                put("rep", "2_89"); // Greedo
                put("wellGuarded", "6_150"); // Well Guarded
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11"); // Han Solo
                    put("luke", "1_19"); // Luke Skywalker
                    put("alter", "1_71"); // Alter
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("cantina", "1_128"); // Tatooine: Cantina
                }},
                new HashMap<>() {{
                    put("rep2", "2_89"); // Greedo
                    put("rep3", "2_89"); // Greedo
                    put("rodian", "2_104"); // Rodian
                    put("gamorrean", "6_105"); // Gamorrean Guard
                    put("ponda", "1_190"); // Ponda Baba
                    put("operative", "7_174"); // Dantooine Operative
                    put("insert", "1_208"); // A Disturbance In The Force
                    put("noBargain", "7_233"); // No Bargain
                    put("badFeeling", "4_116"); // Bad Feeling Have I
                    put("jabba", "6_109"); // Jabba The Hutt
                    put("bib", "6_98"); // Bib Fortuna
                    put("wounded", "6_161"); // Wounded Wookiee
                    put("walkway", "5_167"); // Cloud City: Chasm Walkway
                    put("boba", "5_91"); // Boba Fett
                }},
                20, 20,
                StartingSetup.LSStartingLocation("1_131"), OBJECTIVE,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MyKindOfScumStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("objective").getBlueprint();

        assertEquals("My Kind Of Scum", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertNull(card.getUniqueness());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Is the card offered in the pending Dark Side choice from a card pile, and may it be chosen? */
    private boolean DSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.DSGetADParamAsList("blueprintId");
        var selectable = scn.DSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    /** Starts the game with Greedo as your Rep. Every location on table is a Tatooine location. */
    private VirtualTableScenario GetStartedScenario(boolean wellGuarded) {
        var scn = GetScenario();
        scn.StartGame();
        while (!scn.DSDecisionAvailable("Choose Rep")) {
            if (scn.DSDecisionAvailable("On which side"))
                scn.DSChoose("Left");
            else
                scn.DSChooseCard(scn.GetLSStartingLocation());
        }
        scn.DSExpectDecision("Choose Rep");
        assertTrue(DSMayChoose(scn, scn.GetDSCard("rep")));
        assertTrue(DSMayChoose(scn, scn.GetDSCard("ponda")));
        assertFalse(DSMayChoose(scn, scn.GetDSCard("rodian"))); // not unique
        assertFalse(DSMayChoose(scn, scn.GetDSCard("boba"))); // no species
        scn.DSChooseCard(scn.GetDSCard("rep"));
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Well Guarded to deploy");
        if (wellGuarded)
            scn.DSChooseCard(scn.GetDSCard("wellGuarded"));
        else
            scn.DSPass();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSActivatePhaseActions());
        // the opening hands were drawn after these choices
        for (var card : new ArrayList<>(scn.GetDSHand()))
            scn.MoveCardsToBottomOfDSReserveDeck((PhysicalCardImpl) card);
        for (var card : new ArrayList<>(scn.GetLSHand()))
            scn.MoveCardsToBottomOfLSReserveDeck((PhysicalCardImpl) card);
        return scn;
    }

    /** You occupy two battleground sites; Dark's first control phase. */
    private VirtualTableScenario GetFlippedScenario() {
        var scn = GetStartedScenario(false);
        scn.MoveCardsToLocation(scn.GetDSCard("heart"), scn.GetDSCard("boba"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSFiller(1));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.GetDSCard("objective").isFlipped());
        return scn;
    }

    @Test
    public void MyKindOfScumDeploysDesertHeartAndJabbasPalaceSiteAndOptionallyWellGuarded() {
        for (boolean wellGuarded : new boolean[]{false, true}) {
            var scn = GetStartedScenario(wellGuarded);
            assertInZone(Zone.LOCATIONS, scn.GetDSCard("heart"), scn.GetDSCard("chamber"));
            assertEquals(wellGuarded, scn.GetDSCard("wellGuarded").getZone().isInPlay());
            assertInZone(Zone.RESERVE_DECK, scn.GetDSCard("rep"));
            assertFalse(scn.GetDSCard("objective").isFlipped());
        }
    }

    @Test
    public void MyKindOfScumMakesYourRepALeaderOnBothSides() {
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = flipped ? GetFlippedScenario() : GetStartedScenario(false);
            scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSCard("rep2"), scn.GetDSCard("ponda"));
            assertTrue(scn.HasKeyword(scn.GetDSCard("rep2"), Keyword.LEADER));
            assertFalse(scn.HasKeyword(scn.GetDSCard("ponda"), Keyword.LEADER));
        }
    }

    @Test
    public void MyKindOfScumMakesWellGuardedImmuneToAlter() {
        var scn = GetStartedScenario(true);
        // Well Guarded itself is immune only while you occupy two battlegrounds
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("noBargain"), scn.GetDSCard("wellGuarded"));
        scn.MoveCardsToLSSideOfTable(scn.GetDSCard("badFeeling"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obi"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("alter"));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("wellGuarded")));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("badFeeling")));
    }

    @Test
    public void MyKindOfScumStopsYouFromDeployingInsertCardsAndOperatives() {
        var scn = GetStartedScenario(false);
        scn.MoveCardsToDSHand(scn.GetDSCard("insert"), scn.GetDSCard("operative"), scn.GetDSCard("ponda"));
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("ponda")));
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("operative")));
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("insert")));
    }

    /** What a character pays to deploy to Audience Chamber on Light's turn. */
    private int GetPaidDeployCost(boolean frozenHan, String effect, String character) {
        var scn = GetStartedScenario(false);
        var card = scn.GetLSCard(character);
        if (effect.equals("noBargain"))
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard(effect));
        else
            scn.MoveCardsToLSSideOfTable(scn.GetDSCard(effect));
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSCard("boba"));
        if (frozenHan) {
            scn.CaptureCardWith(scn.GetDSCard("boba"), scn.GetLSCard("han"));
            scn.FreezeCard(scn.GetLSCard("han"));
        }
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(card, scn.GetDSCard("chamber"));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void MyKindOfScumMakesRebelsImmuneToNoBargainAndBadFeelingHaveIWhileFrozenHanOnTable() {
        // Rebel Trooper prints deploy 1, Luke deploy 3
        assertEquals(1 + 2, GetPaidDeployCost(false, "noBargain", "filler-01"));
        assertEquals(1, GetPaidDeployCost(true, "noBargain", "filler-01"));
        assertEquals(3 + 2, GetPaidDeployCost(false, "badFeeling", "luke"));
        assertEquals(3, GetPaidDeployCost(true, "badFeeling", "luke"));
    }

    @Test
    public void MyKindOfScumFlipsWhenYouOccupyTwoBattlegroundSites() {
        for (int sites = 1; sites <= 2; ++sites) {
            var scn = GetStartedScenario(false);
            scn.MoveCardsToLocation(scn.GetDSCard("heart"), scn.GetDSFiller(1));
            if (sites == 2)
                scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSFiller(2));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(sites == 2, scn.GetDSCard("objective").isFlipped());
        }
    }

    @Test
    public void MyKindOfScumNeedsThirdSiteWithNonUniqueAlienOfRepsSpeciesIfNonTatooineLocationOnTable() {
        //test1: two battleground sites, one of them with a Rodian
        //test2: a third with a Rodian
        //test3: a third with the unique Rep
        //test4: a third with a non-unique alien of another species
        for (int test = 1; test <= 4; ++test) {
            var scn = GetStartedScenario(false);
            scn.MoveLocationToTable(scn.GetDSCard("walkway"));
            scn.MoveCardsToLocation(scn.GetDSCard("heart"), test == 1 ? scn.GetDSCard("rodian") : scn.GetDSFiller(1));
            scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSFiller(2));
            if (test != 1)
                scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard(test == 2 ? "rodian" : test == 3 ? "rep2" : "gamorrean"));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(test == 2, scn.GetDSCard("objective").isFlipped());
        }
    }

    @Test
    public void FearlessAndInventiveCancelsForceDrainByPlacingRepFromHandAndRepMayDeployFromThere() {
        var scn = GetFlippedScenario();
        var objective = scn.GetDSCard("objective");
        var rep = scn.GetDSCard("rep2");
        var cantina = scn.GetLSCard("cantina");
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(rep, scn.GetDSCard("rep3"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(cantina);
        assertTrue(scn.DSCardActionAvailable(objective, "Cancel Force drain"));
    System.out.println("\nDBG "+scn.GetCurrentPhase()+" DS:"+scn.DescribeDecision(scn.DS)+scn.DSGetADParamAsList("actionText")+scn.DSGetADParamAsList("results")+" LS:"+scn.DescribeDecision(scn.LS)+scn.LSGetADParamAsList("actionText")+scn.LSGetADParamAsList("results")+scn.DSGetADParamAsList("cardId")+scn.DSGetADParamAsList("blueprintId")+objective.getCardId());
        scn.DSUseCardAction(objective, "Cancel Force drain");
        scn.DSChooseCard(rep);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(objective, rep));
        assertFalse(scn.IsActiveForceDrain());
        assertFalse(scn.AwaitingDSForceLossPayment());

        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(objective.isFlipped());
        assertTrue(scn.DSDeployAvailable(rep));
        scn.DSDeployCardAndPassResponses(rep, scn.GetDSCard("chamber"));
        assertAtLocation(scn.GetDSCard("chamber"), rep);
    }

    @Test
    public void FearlessAndInventiveMayNotCancelWithoutRepInHand() {
        var scn = GetFlippedScenario();
        var cantina = scn.GetLSCard("cantina");
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("rodian"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(cantina);
        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("objective")));
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
    }

    @Test
    public void FearlessAndInventiveCancelsJustDrawnBattleDestinyOncePerTurn() {
        var scn = GetFlippedScenario();
        var objective = scn.GetDSCard("objective");
        var site = scn.GetDSCard("heart");
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("obi"));
        scn.MoveCardsToDSHand(scn.GetDSCard("rep2"), scn.GetDSCard("rep3"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(5);
        scn.PassWeaponsSegmentActions();
        while (!scn.DSDecisionAvailable("Just drew")) {
            if (scn.DSDecisionAvailable("battle destiny?"))
                scn.DSChooseNo();
            else if (scn.LSDecisionAvailable("battle destiny?"))
                scn.LSChooseYes();
            else
                scn.PassResponses();
        }
    System.out.println("\nDBG "+scn.GetCurrentPhase()+" DS:"+scn.DescribeDecision(scn.DS)+scn.DSGetADParamAsList("actionText")+scn.DSGetADParamAsList("results")+" LS:"+scn.DescribeDecision(scn.LS)+scn.LSGetADParamAsList("actionText")+scn.LSGetADParamAsList("results")+scn.DSGetADParamAsList("cardId")+scn.DSGetADParamAsList("blueprintId")+objective.getCardId());
        scn.DSUseCardAction(objective, "Cancel battle destiny");
        scn.DSChooseCard(scn.GetDSCard("rep2"));
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSTotalDestiny());
        assertTrue(scn.IsStackedOn(objective, scn.GetDSCard("rep2")));
        assertInHand(scn.GetDSCard("rep3"));
    }

    @Test
    public void FearlessAndInventiveRetrievesNonUniqueAlienOfRepsSpeciesOncePerControlPhase() {
        var scn = GetStartedScenario(false);
        var objective = scn.GetDSCard("objective");
        var rodian = scn.GetDSCard("rodian");
        scn.MoveCardsToLocation(scn.GetDSCard("heart"), scn.GetDSCard("boba"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSFiller(1));
        scn.MoveCardsToTopOfOwnLostPile(rodian, scn.GetDSCard("gamorrean"), scn.GetDSCard("rep2"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(objective, "Retrieve");
        scn.PassAllResponses();
        if (scn.DSDecisionAvailable("Choose")) {
            assertTrue(DSMayChoose(scn, rodian));
            assertEquals(1, scn.DSGetSelectableCount());
            scn.DSChooseCard(rodian);
        }
        scn.PassAllResponses();
        assertEquals(2, scn.GetDSLostPileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, rodian);

        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(objective, "Retrieve"));
    }

    /** Both players draw every battle destiny they can, and no optional response is taken. Ends when the draws are over. */
    private void DrawAllBattleDestinies(VirtualTableScenario scn) {
        scn.PassWeaponsSegmentActions();
        while (!scn.IsAttritionCalculated() && scn.GetCurrentDecision() != null) {
            if (scn.DSDecisionAvailable("battle destiny?"))
                scn.DSChooseYes();
            else if (scn.LSDecisionAvailable("battle destiny?"))
                scn.LSChooseYes();
            else
                scn.PassResponses();
        }
    }

    private int GetBattleDestiny(boolean jabba, boolean bib) {
        var scn = GetFlippedScenario();
        var site = scn.GetDSCard("heart");
        if (jabba)
            scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSCard("jabba"));
        if (bib)
            scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSCard("bib"));
        scn.MoveCardsToLocation(site, scn.GetDSFiller(2), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PrepareDSDestiny(3);
        scn.PrepareLSDestiny(3);
        scn.PassAllResponses();
        DrawAllBattleDestinies(scn);
        assertEquals(3, scn.GetLSTotalDestiny());
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void FearlessAndInventiveAddsTwoToYourBattleDestinyOnlyWithJabbaAndBibOnTable() {
        assertEquals(3 + 2, GetBattleDestiny(true, true));
        assertEquals(3, GetBattleDestiny(true, false));
        assertEquals(3, GetBattleDestiny(false, true));
    }

    @Test
    public void FearlessAndInventiveAddsThreeToWoundedWookieeDestiny() {
        // prints destiny 2
        var front = GetStartedScenario(false);
        assertEquals(2, front.GetDestiny(front.GetDSCard("wounded")));
        var back = GetFlippedScenario();
        assertEquals(2 + 3, back.GetDestiny(back.GetDSCard("wounded")));
    }

    @Test
    public void FearlessAndInventiveAddsTwoToForfeitOfYourAliensUnlessNonTatooineLocationOnTable() {
        var scn = GetFlippedScenario();
        var gamorrean = scn.GetDSCard("gamorrean");
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), gamorrean, scn.GetDSFiller(3));
        assertEquals(1 + 2, scn.GetForfeit(gamorrean));
        assertEquals(2, scn.GetForfeit(scn.GetDSFiller(3)));

        scn.MoveLocationToTable(scn.GetDSCard("walkway"));
        assertEquals(1, scn.GetForfeit(gamorrean));
    }

    @Test
    public void FearlessAndInventiveFlipsBackWhenYouDoNotOccupyTwoBattlegroundSites() {
        var scn = GetFlippedScenario();
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSCard("rodian"));
        scn.MoveCardsToDSHand(scn.GetDSCard("boba"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.GetDSCard("objective").isFlipped());

        scn.MoveCardsToDSHand(scn.GetDSCard("rodian"));
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.GetDSCard("objective").isFlipped());
    }
}
