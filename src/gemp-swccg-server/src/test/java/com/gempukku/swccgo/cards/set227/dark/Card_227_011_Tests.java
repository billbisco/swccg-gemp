package com.gempukku.swccgo.cards.set227.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_227_011_Tests {
    private static final StartingSetup DS_START = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "227_11");
                put("geonosis", "227_9"); // Geonosis ([Separatist])
                put("arena", "227_10"); // Geonosis: Petranaki Arena
                put("utapau", "227_15"); // Utapau ([Clone Army])
                put("racks", "14_96"); // Droid Racks
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.DSChooseCards(scn.GetDSCard("clanker1"), scn.GetDSCard("clanker2"), scn.GetDSCard("clanker3"),
                    scn.GetDSCard("clanker4"), scn.GetDSCard("vulture1"), scn.GetDSCard("vulture2"));
        }
    };

    private static final StartingSetup DS_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("clanker1", "227_7"); // B1 Clanker
                put("clanker2", "227_7");
                put("clanker3", "227_7");
                put("clanker4", "227_7");
                put("vulture1", "227_14"); // Swarming Vulture Droid
                put("vulture2", "227_14");
                put("vulture3", "227_14");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("geonosisLS", "221_62"); // Geonosis ([Clone Army])
                    put("yavin4LS", "1_135"); // Yavin 4
                    put("luke", "1_19");
                    put("obiwan", "1_21");
                    put("han", "1_11");
                    put("chewie", "2_3");
                    put("tibrin", "6_87");
                }},
                new HashMap<>() {{
                    put("pau", "227_16"); // Utapau: Pau City
                    put("bridge", "211_20"); // Invisible Hand: Bridge
                    put("hallway", "211_22"); // Invisible Hand: Hallway 328
                    put("yavin4", "1_296"); // Yavin 4
                    put("dantooine", "1_282");
                    put("maul", "11_54");
                    put("vader", "1_168");
                    put("tie", "1_304"); // TIE Fighter
                    put("tie2", "1_304");
                    put("tie3", "1_304");
                    put("tie4", "1_304");
                    put("power", "1_175"); // EG-6
                    put("guard", "12_100"); // Coruscant Guard
                    put("guard2", "12_100");
                    put("dofine", "12_103"); // Daultay Dofine
                    put("taa", "12_113"); // Orn Free Taa
                    put("lost1", "1_194");
                    put("lost2", "1_194");
                    put("lost3", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, DS_START,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, DS_OUTSIDE_DECK, VirtualTableScenario.Open);
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private void FlipToGalaxyTornApart(VirtualTableScenario scn) {
        scn.MoveOutOfPlay(scn.GetDSCard("utapau"));
        while (!scn.GetDSCard("objective").isFlipped()) {
            scn.SkipToPhase(Phase.DRAW);
            scn.PassDrawActions();
        }
    }

    private void FlipToGalaxyTornApartAndPass(VirtualTableScenario scn) {
        FlipToGalaxyTornApart(scn);
        scn.PassAllResponses();
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
    }

    @Test
    public void MoreSystemsWillRallyToOurCauseStatsAreCorrect() {
        /**
         * Title: More Systems Will Rally To Our Cause / The Galaxy Torn Apart
         * Side: Dark
         * Type: Objective
         * Destiny: 0 / 7
         * Icons: Episode I, Virtual Set 27
         * Set: Virtual Set 27
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("objective").getBlueprint();
        assertEquals("More Systems Will Rally To Our Cause", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_27, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_27);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void MoreSystemsWillRallyToOurCauseDeploysItsCardsAndStacksSixFromOutsideTheDeck() {
        var scn = Start();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("geonosis"), scn.GetDSCard("arena"), scn.GetDSCard("utapau"));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("racks"));
        assertEquals(6, scn.GetStackedCards(scn.GetDSCard("objective")).size());
        assertTrue(scn.IsStackedOn(scn.GetDSCard("objective"), scn.GetDSCard("clanker1")));
        assertTrue(scn.IsStackedOn(scn.GetDSCard("objective"), scn.GetDSCard("vulture1")));
    }

    @Test
    public void MoreSystemsWillRallyToOurCauseLimitsYourCardsWithAbilityToEpisodeI() {
        //test1: non-[Episode I] character and non-[Episode I] starfighter with a permanent pilot may not deploy
        //test2: [Episode I] character and a non-[Episode I] droid without ability may deploy
        //test3: opponent is not limited
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("vader"), scn.GetDSCard("tie"), scn.GetDSCard("maul"), scn.GetDSCard("power"));
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
        scn.DSActivateForceCheat(10);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("vader"))); //test1
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("tie")));
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("maul"))); //test2
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("power")));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("luke"))); //test3
    }

    @Test
    public void MoreSystemsWillRallyToOurCauseRaisesConvertedEpisodeISystemOnly() {
        //test1: your [Episode I] system comes back to the top
        //test2: your other system stays converted
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("yavin4"));
        scn.MoveCardsToLSHand(scn.GetLSCard("geonosisLS"), scn.GetLSCard("yavin4LS"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployLocation(scn.GetLSCard("geonosisLS"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("geonosis")); //test1
        assertInZone(Zone.CONVERTED_LOCATIONS, scn.GetLSCard("geonosisLS"));
        scn.DSPass();
        scn.LSDeployLocation(scn.GetLSCard("yavin4LS"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("yavin4LS")); //test2
        assertInZone(Zone.CONVERTED_LOCATIONS, scn.GetDSCard("yavin4"));
    }

    @Test
    public void MoreSystemsWillRallyToOurCauseDeploysSixDotCardsStackedOnDroidRacksOnly() {
        //test1: a card stacked on Droid Racks deploys as if from hand
        //test2: a card stacked on the objective does not (this side up)
        var scn = Start();
        scn.StackCardsOn(scn.GetDSCard("racks"), scn.GetDSCard("clanker1"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("clanker2"))); //test2
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("objective"), "Deploy a card stacked here"));
        scn.DSDeployCard(scn.GetDSCard("clanker1"));
        scn.DSChooseCard(scn.GetDSCard("arena"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("arena"), scn.GetDSCard("clanker1")); //test1
    }

    @Test
    public void MoreSystemsWillRallyToOurCauseDeploysBridgeOrSeparatistLocationOncePerTurn() {
        //test1: not outside your deploy phase
        //test2: Invisible Hand: Bridge and a [Separatist] location, but no other site and no [Separatist] non-location
        //test3: once per turn
        var scn = Start();
        var objective = scn.GetDSCard("objective");
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(objective, "Deploy location")); //test1
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("bridge"), scn.GetDSCard("pau"), scn.GetDSCard("hallway"), scn.GetDSCard("vulture3"));
        scn.DSUseCardAction(objective, "Deploy location");
        assertTrue(DSMayChoose(scn, "bridge")); //test2
        assertTrue(DSMayChoose(scn, "pau"));
        assertFalse(DSMayChoose(scn, "hallway"));
        assertFalse(DSMayChoose(scn, "vulture3"));
        scn.DSChooseCard(scn.GetDSCard("pau"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("pau"));
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(objective, "Deploy location")); //test3
    }

    @Test
    public void MoreSystemsWillRallyToOurCauseFlipsAtEndOfTurnWithoutYourCloneArmySystem() {
        //test1: not flipped while your [Clone Army] system is on table, although opponent has none
        //test2: conquering Utapau takes the [Clone Army] icon away; the flip waits for the end of the turn
        var scn = Start();
        var objective = scn.GetDSCard("objective");
        scn.SkipToLSTurn();
        assertFalse(objective.isFlipped()); //test1
        scn.MoveLocationToTable(scn.GetDSCard("pau"));
        scn.MoveCardsToLocation(scn.GetDSCard("pau"), scn.GetDSCard("maul"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSCard("pau"));
        scn.PassAllResponses();
        while (scn.AwaitingLSForceLossPayment()) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        assertTrue(scn.GetDSCard("utapau").isFlipped());
        assertFalse(objective.isFlipped()); //test2
        scn.SkipToPhase(Phase.DRAW);
        assertFalse(objective.isFlipped());
        scn.PassDrawActions();
        assertTrue(objective.isFlipped());
    }

    @Test
    public void TheGalaxyTornApartMayRetrieveUpToTwoForceWhenFlipped() {
        //test1: you choose 1 or 2; test2: choosing 1 retrieves 1
        var scn = Start();
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("lost1"), scn.GetDSCard("lost2"), scn.GetDSCard("lost3"));
        FlipToGalaxyTornApart(scn);
        assertEquals(1, scn.GetDSAvailableActions().size());
        scn.DSUseCardAction(scn.GetDSCard("objective"), "Retrieve up to 2 Force");
        assertEquals(1, scn.DSGetChoiceMin()); //test1
        assertEquals(2, scn.DSGetChoiceMax());
        scn.DSDecided(1);
        scn.PassAllResponses();
        assertEquals(2, scn.GetDSLostPileCount()); //test2
    }

    @Test
    public void TheGalaxyTornApartMayDeclineToRetrieve() {
        var scn = Start();
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("lost1"), scn.GetDSCard("lost2"), scn.GetDSCard("lost3"));
        FlipToGalaxyTornApart(scn);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("objective"), "Retrieve up to 2 Force"));
        scn.PassAllResponses();
        assertEquals(3, scn.GetDSLostPileCount());
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(3, scn.GetDSLostPileCount());
    }

    private int LSLossFromControlledSystems(int systems) {
        var scn = Start();
        FlipToGalaxyTornApartAndPass(scn);
        String[] names = {"geonosis", "yavin4", "dantooine"};
        for (int i = 0; i < systems; i++) {
            if (i > 0) scn.MoveLocationToTable(scn.GetDSCard(names[i]));
            scn.MoveCardsToLocation(scn.GetDSCard(names[i]), scn.GetDSCard("tie" + (i == 0 ? "" : i + 1)));
        }
        scn.SkipToDSTurn(Phase.CONTROL);
        int before = scn.GetLSLostPileCount();
        if (scn.DSCardActionAvailable(scn.GetDSCard("objective"), "Make opponent lose")) {
            scn.DSUseCardAction(scn.GetDSCard("objective"), "Make opponent lose");
            scn.PassAllResponses();
            while (scn.AwaitingLSForceLossPayment()) {
                scn.LSPayForceLossFromReserveDeck();
                scn.PassAllResponses();
            }
            scn.LSPass();
            assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("objective"), "Make opponent lose"));
        }
        scn.SkipToPhase(Phase.DEPLOY);
        return scn.GetLSLostPileCount() - before;
    }

    @Test
    public void TheGalaxyTornApartMakesOpponentLoseForceForSystemsYouControl() {
        assertEquals(0, LSLossFromControlledSystems(0));
        assertEquals(1, LSLossFromControlledSystems(1));
        assertEquals(3, LSLossFromControlledSystems(3));
    }

    @Test
    public void TheGalaxyTornApartForceLossIsLimitedToThree() {
        var scn = Start();
        FlipToGalaxyTornApartAndPass(scn);
        scn.MoveLocationToTable(scn.GetDSCard("yavin4"));
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetDSCard("geonosis"), scn.GetDSCard("tie"));
        scn.MoveCardsToLocation(scn.GetDSCard("yavin4"), scn.GetDSCard("tie2"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("tie3"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetDSCard("tie4"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("objective"), "Make opponent lose 3 Force"));
    }

    @Test
    public void TheGalaxyTornApartDeploysOneCardStackedHereEachTurn() {
        //test1: a (six-dot) card stacked here deploys as if from hand
        //test2: only once per turn
        var scn = Start();
        var objective = scn.GetDSCard("objective");
        FlipToGalaxyTornApartAndPass(scn);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSUseCardAction(objective, "Deploy a card stacked here");
        scn.DSChooseCard(scn.GetDSCard("clanker1"));
        scn.DSChooseCard(scn.GetDSCard("arena"));
        scn.PassAllResponses();
        assertEquals(1, scn.GetCardsAtLocation(scn.GetDSCard("arena")).size()); //test1
        assertEquals(5, scn.GetStackedCards(objective).size());
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(objective, "Deploy a card stacked here")); //test2
    }

    private int LSLossAfterBattle(String darkCard, String lightCard) {
        var scn = Start();
        FlipToGalaxyTornApartAndPass(scn);
        scn.MoveCardsToLocation(scn.GetDSCard("arena"), scn.GetDSCard(darkCard), scn.GetLSCard(lightCard));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSCard("arena"));
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        int before = scn.GetLSLostPileCount();
        for (int i = 0; i < 30 && scn.IsActiveBattle(); i++) Step(scn);
        assertFalse(scn.IsActiveBattle());
        return scn.GetLSLostPileCount() - before;
    }

    @Test
    public void TheGalaxyTornApartMakesOpponentLoseForceWhenYouLoseBattleWithSixDotCard() {
        //test1: lost with a (six-dot) card; test2: lost without one
        assertEquals(1, LSLossAfterBattle("clanker1", "luke")); //test1
        assertEquals(0, LSLossAfterBattle("guard", "luke")); //test2
    }

    @Test
    public void TheGalaxyTornApartTakesUniqueCharacterWhenYourUniqueCharacterIsLostOncePerTurn() {
        //test1: a lost non-unique character gives nothing
        //test2: a lost unique character lets you take a unique character, not a non-unique one
        //test3: once per turn
        var scn = Start();
        var objective = scn.GetDSCard("objective");
        FlipToGalaxyTornApartAndPass(scn);
        scn.MoveCardsToLocation(scn.GetDSCard("arena"), scn.GetDSCard("dofine"), scn.GetDSCard("guard"), scn.GetDSCard("taa"),
                scn.GetLSCard("luke"), scn.GetLSCard("obiwan"), scn.GetLSCard("han"), scn.GetLSCard("chewie"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSCard("arena"));
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        for (int i = 0; i < 20 && !scn.AwaitingDSBattleDamagePayment(); i++) Step(scn);
        scn.DSChooseCard(scn.GetDSCard("guard"));
        while (scn.LSDecisionAvailable("optional")) scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(objective, "Take a unique")); //test1
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("dofine"));
        if (scn.LSDecisionAvailable("optional")) scn.LSPass();
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("maul"), scn.GetDSCard("guard2"));
        scn.DSUseCardAction(objective, "Take a unique");
        scn.PassAllResponses();
        assertTrue(DSMayChoose(scn, "maul")); //test2
        assertFalse(DSMayChoose(scn, "guard2"));
        scn.DSChooseCard(scn.GetDSCard("maul"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("maul"));
        scn.DSChooseCard(scn.GetDSCard("taa"));
        while (scn.LSDecisionAvailable("optional")) scn.LSPass();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("taa"));
        assertFalse(scn.DSCardActionAvailable(objective, "Take a unique")); //test3
    }

    @Test
    public void TheGalaxyTornApartFlipsAtEndOfTurnWithYourCloneArmySystem() {
        var scn = Start();
        var objective = scn.GetDSCard("objective");
        FlipToGalaxyTornApartAndPass(scn);
        scn.MoveLocationToTable(scn.GetDSCard("utapau"));
        scn.SkipToPhase(Phase.DRAW);
        assertTrue(objective.isFlipped());
        scn.PassDrawActions();
        assertFalse(objective.isFlipped());
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else scn.PlayerPass(decider);
    }
}
