package com.gempukku.swccgo.cards.set2261.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.CompleteJediTestEffect;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.gempukku.swccgo.cards.LegacyVersionAssertions.assertLegacyVersion;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static com.gempukku.swccgo.cards.LegacyVersionAssertions.assertLegacyVersion;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/** Pre-errata Strong Is Vader (Sep 2009 sheet), a version of 1261_87. */
public class Card_2261_087_Tests {
    private VirtualTableScenario fixture(int stack) {
        var ls = new HashMap<>(Map.of("hut", "4_89", "jungle", "4_86", "luke", "1_19", "yoda", "4_2", "han", "1_11",
                "loss", "2_18", "testOne", "4_77", "testFive", "4_78", "backpack", "4_12", "commander", "601_52"));
        ls.putAll(Map.of("trainingArea", "4_88", "anoat", "4_80", "asteroid", "4_81",
                "maintenance", "13_9", "permanentWeapon", "108_3", "otherYoda", "12_35", "lossTwo", "2_23", "lossThree", "2_27", "lossFour", "2_33", "lightAlter", "1_71"));
        ls.put("ordinaryEffect", "1_66");
        ls.put("hothOnlyLuke", "3_3");
        ls.put("hope", "4_44");
        ls.put("peace", "1262_22");
        ls.put("stockDaughter", "8_8");
        ls.put("ordinaryLeia", "1_17");
        return new VirtualTableScenario(ls, new HashMap<>(Map.of("cantina", "1_290", "vader", "1_168",
                "bad", "4_116", "darkAlter", "1_234", "sense", "1_267", "darkDagobah", "7_279")), 40, 40,
                new StartingSetup() {
                    @Override public HashMap<String, String> Cards() {
                        return new HashMap<>(Map.of("objective", "1261_108", "dagobah", "4_84", "strong", "2261_87"));
                    }
                    @Override public void Setup(VirtualTableScenario scn) {
                        var trace = new ArrayList<String>();
                        for (int i = 0; i < 20 && scn.GetCurrentDecision() != null; i++) {
                            var prompt = scn.GetCurrentDecision().getText();
                            trace.add(prompt);
                            if (prompt.contains("Choose Dagobah system to deploy")) {
                                scn.LSChooseCard(scn.GetLSCard("dagobah"));
                            } else if (prompt.contains("Choose Strong Is Vader to deploy")) {
                                scn.LSChooseCard(scn.GetLSCard("strong"));
                            } else if (prompt.contains("Choose up to six different Jedi Tests to stack")) {
                                assertEquals("0", scn.LSGetADParamAsList("min").getFirst());
                                assertEquals("6", scn.LSGetADParamAsList("max").getFirst());
                                if (stack < 0) return;
                                if (stack == 0) scn.LSPass();
                                else {
                                    PhysicalCardImpl[] chosen = new PhysicalCardImpl[stack];
                                    for (int index = 0; index < stack; index++) chosen[index] = scn.GetLSCard("outside" + index);
                                    scn.LSChooseCards(chosen);
                                }
                            } else if (prompt.startsWith("Verify ") || prompt.toLowerCase().contains("optional response")) {
                                scn.PlayerPass(scn.GetDecidingPlayer());
                            } else break;
                        }
                        assertTrue(trace.toString(), scn.IsCardActive(scn.GetLSCard("strong")));
                    }
                }, StartingSetup.DefaultDSGroundLocation, StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                new StartingSetup() {
                    @Override public HashMap<String, String> Cards() {
                        return new HashMap<>(Map.of("outside0", "4_77", "outside1", "4_75", "outside2", "4_76",
                                "outside3", "4_79", "outside4", "4_78", "outside5", "9_55", "outside6", "4_75",
                                "outsideOther", "1_66"));
                    }
                    @Override public void Setup(VirtualTableScenario scn) {}
                }, StartingSetup.NoDSShields, "legacy");
    }


    private void actualStack(int count) {
        var scn = fixture(count);
        var originalOutside = List.copyOf(scn.gameState().getOutsideOfDeck(scn.LS));
        scn.StartGame(); var strong = scn.GetLSCard("strong");
        var dagobah = scn.GetLSCard("dagobah");
        assertTrue(scn.IsCardActive(scn.GetLSCard("objective")));
        assertTrue(scn.IsCardActive(strong)); assertEquals(Zone.LOCATIONS, dagobah.getZone());
        assertTrue(scn.game().getModifiersQuerying().cannotBeConverted(scn.gameState(), dagobah));
        assertEquals(count, scn.gameState().getStackedCards(strong).size());
        for (var card : scn.gameState().getStackedCards(strong)) {
            assertTrue(originalOutside.contains(card));
            assertTrue(Filters.Jedi_Test.accepts(scn.game(), card));
            assertEquals(Zone.STACKED_FACE_DOWN, card.getZone());
            assertEquals(strong, card.getStackedOn());
        }
        assertFalse(scn.gameState().getStackedCards(strong).contains(scn.GetLSCard("outsideOther")));
    }

    @Test public void StrongIsVaderStrongRefusesTwoCopiesOfTheSameJediTest() {
        var scn = fixture(-1);
        scn.StartGame();
        scn.LSExpectDecision("Choose up to six different Jedi Tests to stack");
        assertThrows(RuntimeException.class, () -> scn.LSChooseCards(scn.GetLSCard("outside1"), scn.GetLSCard("outside6")));
        assertTrue(scn.gameState().getStackedCards(scn.GetLSCard("strong")).isEmpty());
        scn.LSExpectDecision("Choose up to six different Jedi Tests to stack");
        scn.LSChooseCards(scn.GetLSCard("outside1"), scn.GetLSCard("outside2"));
        assertEquals(2, scn.gameState().getStackedCards(scn.GetLSCard("strong")).size());
    }

    @Test public void StrongIsVaderObjectiveStartsStrongAndAllowsZeroTests() { actualStack(0); }
    @Test public void StrongIsVaderObjectiveStartsStrongAndAllowsASubsetOfTests() { actualStack(2); }
    @Test public void StrongIsVaderObjectiveStartsStrongAndAllowsSixTestsWithoutTakingTheSeventh() { actualStack(6); }

    private VirtualTableScenario completeTest(int available, boolean accept) {
                var scn = fixture(0); scn.StartGame();
        var hut = scn.GetLSCard("hut"); var strong = scn.GetLSCard("strong");
        var luke = scn.GetLSCard("luke"); var yoda = scn.GetLSCard("yoda");
        var test = scn.GetLSCard("testOne"); var loss = scn.GetLSCard("loss");
        scn.MoveLocationToTable(hut);
        scn.MoveCardsToLocation(hut, luke, yoda);
        scn.AttachCardsTo(hut, test);
        test.setTargetedCard(TargetId.JEDI_TEST_MENTOR, null, yoda, Filters.sameCardId(yoda));
        test.setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, luke, Filters.sameCardId(luke));
        if (available == 4) scn.MoveCardsToTopOfLSLostPile(loss, scn.GetLSCard("lossTwo"),
                scn.GetLSCard("lossThree"), scn.GetLSCard("lossFour"));
        else scn.MoveCardsToTopOfLSLostPile(loss);
        scn.SkipToLSTurn(Phase.DEPLOY);
        var action = new TopLevelGameTextAction(test, scn.LS, test.getCardId());
        action.appendEffect(new CompleteJediTestEffect(action, test));
        scn.carryOutEffectInPhaseActionByPlayer(scn.LS, action);
        var objective = scn.GetLSCard("objective");
        var trace = new ArrayList<String>();
        boolean offered = false;
        for (int i = 0; i < 18 && scn.GetCurrentDecision() != null; i++) {
            var prompt = scn.GetCurrentDecision().getText();
            trace.add(prompt + " actions=" + scn.GetLSAvailableActions());
            if (scn.GetLSAvailableActions().stream().anyMatch(x -> x.contains("Retrieve 3 Force"))) {
                offered = true;
                if (accept) scn.LSUseCardAction(strong, "Retrieve 3 Force"); else scn.LSPass();
            } else if (scn.GetLSAvailableActions().stream().anyMatch(x -> x.contains("Flip"))) {
                scn.LSChooseAction("Flip");
            } else if (scn.GetLSAvailableActions().stream().anyMatch(x -> x.contains("Reveal top two"))) {
                scn.LSChooseAction("Reveal top two");
            } else if (prompt.toLowerCase().contains("optional response")) {
                scn.PlayerPass(scn.GetDecidingPlayer());
            } else break;
        }
        assertEquals(trace.toString(), Title.Mind_What_You_Have_Learned,
                objective.getBlueprint().getTitle());
        assertEquals(Zone.SIDE_OF_TABLE, test.getZone());
        assertTrue(GameConditions.isJediTestCompleted(scn.game(), test));
        assertEquals(trace.toString(), true, offered);
        assertEquals(accept ? Math.max(0, available - 3) : available, scn.GetLSLostPileCount());
        if (available == 1 && accept) assertTrue(scn.GetLSUsedPile().contains(loss));
        return scn;
    }

    @Test public void StrongIsVaderFirstTestGoesOnTableAndRetrievesWithoutFlippingTheObjective() { completeTest(1, true); }


    private void trainingChoice(boolean chooseHigh) {
        var scn = fixture(0); scn.StartGame();
        var site = scn.GetLSCard("hut"); var luke = scn.GetLSCard("commander");
        var yoda = scn.GetLSCard("yoda"); var test = scn.GetLSCard("testOne");
        scn.MoveLocationToTable(site); scn.MoveCardsToLocation(site, luke, yoda);
        scn.AttachCardsTo(site, test);
        test.setTargetedCard(TargetId.JEDI_TEST_MENTOR, null, yoda, Filters.sameCardId(yoda));
        test.setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, luke, Filters.sameCardId(luke));
        scn.SkipToLSTurn(Phase.CONTROL);
        var low = scn.GetLSDestiny(0); var high = scn.GetLSDestiny(7);
        scn.MoveCardsToTopOfLSReserveDeck(low, high);
        scn.LSUseCardAction(test, "Attempt Jedi Test #1");
        scn.PassAllResponses();
        var trace = new ArrayList<String>();
        for (int i = 0; i < 30 && !scn.LSDecisionAvailable("Choose 1 destiny"); i++) {
            var d = scn.GetCurrentDecision();
            if (d == null) break;
            trace.add(d.getText());
            if (!d.getText().toLowerCase().contains("optional response")) break;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(trace.toString(), scn.LSDecisionAvailable("Choose 1 destiny"));
        var ids = scn.LSGetBPChoices();
        int lowIndex = ids.indexOf(low.getBlueprintId(true)); int highIndex = ids.indexOf(high.getBlueprintId(true));
        assertTrue(ids.toString(), lowIndex >= 0 && highIndex >= 0 && ids.size() == 2);
        scn.PlayerDecided(scn.LS, scn.LSGetCardChoices().get(chooseHigh ? highIndex : lowIndex));
        scn.PassAllResponses();
        assertEquals(chooseHigh, GameConditions.isJediTestCompleted(scn.game(), test));
    }

    @Test public void StrongIsVaderStrongOffersTwoActualTrainingCardsAndHighChoiceCompletesTheTest() { trainingChoice(true); }
    @Test public void StrongIsVaderChoosingTheLowTrainingCardDoesNotCompleteTheTest() { trainingChoice(false); }

    private void apprenticeLeavesTraining(boolean completed) {
        var scn = completed ? completeTest(1, true) : fixture(0);
        var site = scn.GetLSCard("hut"); var luke = scn.GetLSCard("luke"); var test = scn.GetLSCard("testOne");
        if (!completed) {
            scn.StartGame();
            scn.MoveLocationToTable(site); scn.MoveCardsToLocation(site, luke, scn.GetLSCard("yoda"));
            scn.AttachCardsTo(site, test);
            test.setTargetedCard(TargetId.JEDI_TEST_MENTOR, null, scn.GetLSCard("yoda"), Filters.sameCardId(scn.GetLSCard("yoda")));
            test.setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, luke, Filters.sameCardId(luke));
        }
        scn.SkipToDSTurn(Phase.CONTROL);
        var source = scn.GetDSStartingLocation();
        var action = new TopLevelGameTextAction(source, scn.DS, source.getCardId());
        action.appendEffect(new LoseCardFromTableEffect(action, luke));
        scn.carryOutEffectInPhaseActionByPlayer(scn.DS, action);
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(luke));
        if (completed) {
            assertEquals(Zone.SIDE_OF_TABLE, test.getZone());
            assertFalse(scn.IsCardActive(test));
            var returnSite = scn.GetDSCard("cantina");
            scn.MoveLocationToTable(returnSite);
            scn.MoveCardsToLSHand(luke);
            scn.LSActivateForceCheat(8); scn.SkipToLSTurn(Phase.DEPLOY);
            scn.LSDeployCard(luke);
            scn.PassAllResponses();
            scn.LSChooseCard(returnSite);
            scn.PassForceUseResponses(); scn.PassAllResponses();
            assertEquals(scn.GetCurrentDecision().getText(), returnSite, luke.getAtLocation());
            assertEquals(luke, test.getTargetedCard(scn.gameState(), TargetId.JEDI_TEST_APPRENTICE));
            assertTrue(scn.IsCardActive(test));
        } else assertTrue(scn.GetLSLostPile().contains(test));
    }

    @Test public void StrongIsVaderStrongSuspendsACompletedTestUntilTheApprenticeReturns() { apprenticeLeavesTraining(true); }
    @Test public void StrongIsVaderUnfinishedTestIsStillLostWhenTheApprenticeLeaves() { apprenticeLeavesTraining(false); }
    private void strongRestrictions(boolean strongOnTable) {
        var scn = fixture(0); scn.StartGame();
        var strong = scn.GetLSCard("strong"); var training = scn.GetLSCard("trainingArea");
        var cantina = scn.GetDSCard("cantina"); var anoat = scn.GetLSCard("anoat");
        scn.MoveLocationToTable(training); scn.MoveLocationToTable(cantina); scn.MoveLocationToTable(anoat);
        scn.MoveCardsToLocation(training, scn.GetLSCard("yoda"));
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("han"));
        if (!strongOnTable) scn.MoveOutOfPlay(strong);
        scn.MoveCardsToLSHand(scn.GetLSCard("asteroid"), scn.GetLSCard("maintenance"),
                scn.GetLSCard("permanentWeapon"), scn.GetLSCard("luke"));
        scn.LSActivateForceCheat(12); scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(!strongOnTable, scn.LSForceDrainAvailable(training));
        assertTrue(scn.LSForceDrainAvailable(cantina));
        scn.SkipToPhase(Phase.DEPLOY);
        for (String key : List.of("asteroid", "maintenance", "permanentWeapon")) {
            assertEquals(key + " " + scn.GetLSAvailableActions(), !strongOnTable, scn.LSDeployAvailable(scn.GetLSCard(key)));
        }
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("luke")));
    }

    @Test public void StrongIsVaderStrongBlocksDagobahDrainAndOnlyTheThreePrintedDeploymentKinds() { strongRestrictions(true); }
    @Test public void StrongIsVaderTheSameDrainAndCardDeploymentsAreLegalWithoutStrong() { strongRestrictions(false); }
    @Test public void StrongIsVaderCompletingATestRetrievesExactlyThreeEvenWithFourAvailable() { completeTest(4, true); }
    @Test public void StrongIsVaderThePlayerCanDeclineAllThreeAfterCompletingATest() { completeTest(4, false); }

    @Test public void strongIsVaderUsesTheExactLegacyEpicEventPrinting() {
        var scn = new VirtualTableScenario(new HashMap<>(Map.of("strong", "2261_87")), new HashMap<>(),
                40, 40, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "legacy");
        var b = scn.GetLSCard("strong").getBlueprint();
        assertEquals(Title.Strong_Is_Vader, b.getTitle()); assertEquals(0, b.getDestiny(), scn.epsilon);
        assertEquals(Uniqueness.UNIQUE, b.getUniqueness()); assertFalse(b.hasVirtualSuffix());
        assertEquals(Side.LIGHT, b.getSide()); assertEquals(Rarity.V, b.getRarity());
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_6_1, b.getExpansionSet());
        scn.BlueprintCardTypeCheck(b, new ArrayList<>(List.of(CardType.EPIC_EVENT)));
        scn.BlueprintIconCheck(b, new ArrayList<>(List.of(Icon.EPIC_EVENT, Icon.DEATH_STAR_II, Icon.LEGACY_BLOCK_6)));
        scn.BlueprintKeywordCheck(b, new ArrayList<>());
    }

    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(new HashMap<>(Map.of("strong", "2261_87", "current", "1261_87", "luke", "1_19")),
                new HashMap<>(), 40, 40, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void StrongIsVaderOriginalIdentity() {
        var scn = scenario();
        assertLegacyVersion(scn.GetLSCard("strong").getBlueprint(), scn.GetLSCard("current").getBlueprint(), "1261_87", "",
                LocalDate.of(2009, 9, 4), LocalDate.of(2009, 9, 21),
                "If [Virtual] Mind What You Have Learned on table, deploy on table with up to 6 different Jedi Tests under here from outside your deck. You may not Force drain at Dagobah locations or deploy asteroid sectors, [Maintenance] cards, or [Permanent Weapon] cards. Whenever you draw training destiny, draw two and choose one. You may retrieve 3 Force whenever you complete a Jedi Test (cannot be canceled while you occupy a battleground). Completed Jedi Tests are placed on table and are suspended (not lost) whenever character who completed them not on table.");
    }

    @Test
    public void StrongIsVaderOriginalRetrievalMayNotBeCanceledWhileYouOccupyABattleground() {
        for (boolean original : java.util.List.of(true, false)) {
            var scn = scenario();
            var strong = scn.GetLSCard(original ? "strong" : "current");
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(strong);
            var q = scn.game().getModifiersQuerying();
            assertFalse(q.isForceRetrievalFromCardMayNotBeCanceled(scn.gameState(), strong, scn.LS));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
            assertTrue(original == q.isForceRetrievalFromCardMayNotBeCanceled(scn.gameState(), strong, scn.LS));
        }
    }
}
