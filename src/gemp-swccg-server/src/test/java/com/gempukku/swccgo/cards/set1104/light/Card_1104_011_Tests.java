package com.gempukku.swccgo.cards.set1104.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.BlowAwayEffect;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1104_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("uprising", "1104_11");
                    put("sentry", "7_64");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }},
                10, 10,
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
    public void LocalUprisingStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("uprising").getBlueprint();

        assertEquals("Local Uprising", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.OBJECTIVE);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void LocalUprisingMayNotDeployHothSentry() {
        var scn = GetScenario();
        var uprising = scn.GetLSCard("uprising");
        var sentry = scn.GetLSCard("sentry");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(uprising);
        scn.MoveCardsToLSHand(sentry);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(sentry) || scn.LSDeployAvailable(sentry));
    }

    private VirtualTableScenario FormationScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("uprising", "1104_11");
                    put("formation", "7_107");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("garrison", "104_7");
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private void PlayFormationToCancelWalkerGarrison(VirtualTableScenario scn, boolean uprisingOnTable) {
        var formation = scn.GetLSCard("formation");
        var garrison = scn.GetDSCard("garrison");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(garrison);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(formation);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        // Without Main Power Generators on table, Local Uprising would leave play during the turn: put it there now
        // (its while-in-play modifiers are registered when it enters play, so mark its deployment complete first)
        if (uprisingOnTable) {
            scn.GetLSCard("uprising").setObjectiveDeploymentComplete(true);
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("uprising"));
        }
        assertEquals(uprisingOnTable ? CardSubtype.OUT_OF_PLAY : CardSubtype.LOST,
                scn.game().getModifiersQuerying().getInterruptType(scn.gameState(), formation));
        assertTrue(scn.LSCardPlayAvailable(formation, "Cancel Walker Garrison"));
        scn.LSPlayCard(formation, "Cancel Walker Garrison");
        scn.LSChooseCard(garrison);
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(garrison));
    }

    @Test
    public void LocalUprisingMakesT47BattleFormationAnOutOfPlayInterrupt() {
        // "T-47 Battle Formation is an Out Of Play Interrupt": placed out of play when completed, not lost.
        var scn = FormationScenario();
        var formation = scn.GetLSCard("formation");
        PlayFormationToCancelWalkerGarrison(scn, true);
        assertEquals(Zone.OUT_OF_PLAY, formation.getZone());
    }

    @Test
    public void WithoutLocalUprisingT47BattleFormationIsLost() {
        var scn = FormationScenario();
        var formation = scn.GetLSCard("formation");
        PlayFormationToCancelWalkerGarrison(scn, false);
        assertTrue(scn.GetLSLostPile().contains(formation));
    }

    private VirtualTableScenario startingScenario(boolean chooseOptional) {
        return startingScenario(chooseOptional, chooseOptional);
    }

    private VirtualTableScenario startingScenario(boolean chooseGarrison, boolean chooseFlaps) {
        var ls = new HashMap<>(Map.ofEntries(
                Map.entry("trench", "3_63"),
                Map.entry("perimeter", "3_56"), Map.entry("ridge", "3_62"),
                Map.entry("echo", "3_57"), Map.entry("sentry", "7_64"),
                Map.entry("outside", "5_79"), Map.entry("rendezvous", "7_123"),
                Map.entry("rebel", "3_6"), Map.entry("secondRebel", "3_6"),
                Map.entry("thirdRebel", "3_6"), Map.entry("unique", "1_17"),
                Map.entry("speeder", "3_69"), Map.entry("secondSpeeder", "3_69"),
                Map.entry("take", "2_18")));
        ls.put("nonBattleground", "1_134");
        var ds = new HashMap<>(Map.of("vader", "1_168", "cantina", "1_290"));
        return new VirtualTableScenario(ls, ds, 40, 40, new StartingSetup() {
            @Override public HashMap<String, String> Cards() {
                return new HashMap<>(Map.of("objective", "1104_11", "hoth", "3_55",
                        "generators", "3_61", "garrison", "111_3", "flaps", "7_69"));
            }

            @Override public void Setup(VirtualTableScenario scn) {
                var trace = new ArrayList<String>();
                for (int i = 0; i < 20 && scn.GetCurrentDecision() != null; i++) {
                    var prompt = scn.GetCurrentDecision().getText();
                    trace.add(prompt);
                    if (prompt.startsWith("On which side of")) {
                        scn.LSChooseOption("Left");
                    } else if (prompt.startsWith("Verify ")) {
                        scn.PlayerPass(scn.GetDecidingPlayer());
                    } else if (prompt.contains("Choose Hoth system to deploy")) {
                        scn.LSChooseCard(scn.GetLSCard("hoth"));
                    } else if (prompt.contains("Choose Main Power Generators to deploy")) {
                        scn.LSChooseCard(scn.GetLSCard("generators"));
                    } else if (prompt.equals("Deploy Echo Base Garrison?")) {
                        if (chooseGarrison) scn.LSChooseYes(); else scn.LSChooseNo();
                    } else if (prompt.equals("Deploy Maneuvering Flaps?")) {
                        if (chooseFlaps) scn.LSChooseYes(); else scn.LSChooseNo();
                    } else if (prompt.contains("Choose Echo Base Garrison to deploy")) {
                        if (chooseGarrison) scn.LSChooseCard(scn.GetLSCard("garrison")); else scn.LSPass();
                    } else if (prompt.contains("Choose Maneuvering Flaps to deploy")) {
                        if (chooseFlaps) scn.LSChooseCard(scn.GetLSCard("flaps")); else scn.LSPass();
                    } else if (prompt.toLowerCase().contains("optional response")) {
                        scn.PlayerPass(scn.GetDecidingPlayer());
                    } else {
                        break;
                    }
                }
                assertEquals(trace.toString(), Zone.LOCATIONS, scn.GetLSCard("hoth").getZone());
                assertEquals(trace.toString(), Zone.LOCATIONS, scn.GetLSCard("generators").getZone());
            }
        }, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    private VirtualTableScenario start() {
        var scn = startingScenario(false);
        scn.StartGame();
        assertTrue(scn.IsCardActive(scn.GetLSCard("objective")));
        return scn;
    }


    @Test
    public void LocalUprisingSetupDeploysHothAndGeneratorsAndAllowsBothEffects() {
        var scn = startingScenario(true);
        scn.StartGame();
        for (String name : List.of("objective", "hoth", "generators", "garrison", "flaps")) {
            assertTrue(name, scn.IsCardActive(scn.GetLSCard(name)));
        }
    }

    @Test
    public void LocalUprisingSetupMayTakeOnlyGarrisonAndDeclineFlaps() {
        var scn = startingScenario(true, false); scn.StartGame();
        assertTrue(scn.IsCardActive(scn.GetLSCard("garrison")));
        assertFalse(scn.IsCardActive(scn.GetLSCard("flaps")));
    }

    @Test
    public void LocalUprisingSetupMayDeclineGarrisonAndTakeOnlyFlaps() {
        var scn = startingScenario(false, true); scn.StartGame();
        assertFalse(scn.IsCardActive(scn.GetLSCard("garrison")));
        assertTrue(scn.IsCardActive(scn.GetLSCard("flaps")));
    }

    @Test
    public void LocalUprisingSetupMayDeclineBothEffects() {
        var scn = start();
        assertTrue(scn.IsCardActive(scn.GetLSCard("hoth")));
        assertTrue(scn.IsCardActive(scn.GetLSCard("generators")));
        assertFalse(scn.IsCardActive(scn.GetLSCard("garrison")));
        assertFalse(scn.IsCardActive(scn.GetLSCard("flaps")));
    }

    @Test
    public void LocalUprisingSetupRestrictionsSurviveTheObjectiveLeavingPlayAndAllowRendezvousPoint() {
        var scn = start();
        var hoth = scn.GetLSCard("generators");
        var sentry = scn.GetLSCard("sentry"); var outside = scn.GetLSCard("outside");
        var rendezvous = scn.GetLSCard("rendezvous"); var trench = scn.GetLSCard("trench");
        scn.MoveCardsToLocation(hoth, scn.GetLSCard("rebel"));
        scn.MoveOutOfPlay(scn.GetLSCard("objective"));
        scn.MoveCardsToLSHand(sentry, outside, rendezvous, trench);
        scn.SkipToLSTurn(Phase.DEPLOY); scn.EnsureLSForcePile(10);
        assertFalse(scn.LSCardPlayAvailable(sentry));
        assertFalse(scn.LSCardPlayAvailable(outside));
        assertTrue(scn.LSCardPlayAvailable(rendezvous));
        assertTrue(scn.LSCardPlayAvailable(trench));
    }

    @Test
    public void LocalUprisingTwoDeployChoicesShareOneUseAndSiteSearchIsExteriorHothOnly() {
        var scn = start(); var objective = scn.GetLSCard("objective");
        var trench = scn.GetLSCard("trench"); var echo = scn.GetLSCard("echo"); var outside = scn.GetLSCard("outside");
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(trench, echo, outside);
        assertTrue(scn.LSCardActionAvailable(objective, "Deploy a non-unique Rebel"));
        scn.LSUseCardAction(objective, "Deploy an exterior Hoth site");
        assertTrue(selectable(scn, trench.getBlueprintId(true)));
        assertFalse(selectable(scn, echo.getBlueprintId(true)));
        assertFalse(selectable(scn, outside.getBlueprintId(true)));
        scn.LSChooseCard(trench);
        scn.PassAllResponses();
        assertTrue(scn.IsCardActive(trench));
        scn.DSPass();
        assertFalse(scn.GetLSAvailableActions().stream().anyMatch(x -> x.contains("Deploy a non-unique Rebel")));
    }

    private boolean selectable(VirtualTableScenario scn, String blueprint) {
        int index = scn.LSGetBPChoices().indexOf(blueprint);
        return index >= 0 && Boolean.parseBoolean(scn.LSGetADParamAsList("selectable").get(index));
    }

    @Test
    public void LocalUprisingMoveFlipNeedsThreeExteriorSitesWithQualifyingCards() {
        var scn = start();
        var objective = scn.GetLSCard("objective"); var trench = scn.GetLSCard("trench");
        var perimeter = scn.GetLSCard("perimeter"); var generators = scn.GetLSCard("generators");
        scn.MoveLocationToTable(trench); scn.MoveLocationToTable(perimeter);
        scn.MoveCardsToLocation(generators, scn.GetLSCard("rebel"));
        scn.MoveCardsToLocation(trench, scn.GetLSCard("secondRebel"));
        scn.MoveCardsToLocation(perimeter, scn.GetLSCard("unique"));
        scn.SkipToLSTurn(Phase.MOVE);
        assertFalse(scn.GetLSAvailableActions().stream().anyMatch(x -> x.contains("Flip")));
        scn.MoveCardsToLocation(perimeter, scn.GetLSCard("speeder"));
        scn.SkipToPhase(Phase.DRAW);
        assertEquals(Title.Liberation, objective.getBlueprint().getTitle());
    }



    private VirtualTableScenario liberationWithTwoControlledSites(boolean pair) {
        var scn = start();
        var trench = scn.GetLSCard("trench"); var generators = scn.GetLSCard("generators");
        scn.MoveLocationToTable(trench);
        scn.MoveCardsToLocation(generators, scn.GetLSCard("rebel"), scn.GetLSCard("speeder"));
        scn.MoveCardsToLocation(trench, scn.GetLSCard("secondRebel"));
        if (pair) scn.MoveCardsToLocation(trench, scn.GetLSCard("secondSpeeder"));
        scn.gameState().flipCard(scn.game(), scn.GetLSCard("objective"), true);
        return scn;
    }

    @Test
    public void LiberationCountsOnlyMarkersPastTheFirstWithBothCards() {
        var scn = liberationWithTwoControlledSites(true); var objective = scn.GetLSCard("objective");
        scn.SkipToLSTurn(Phase.CONTROL);
        int before = scn.GetDSLostPileCount();
        assertTrue(scn.LSCardActionAvailable(objective, "Make opponent lose 1 Force"));
        assertFalse(scn.LSCardActionAvailable(objective, "Make opponent lose 2 Force"));
        scn.LSUseCardAction(objective, "Make opponent lose 1 Force");
        scn.PassAllResponses(); scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSPass();
        assertEquals(before + 1, scn.GetDSLostPileCount());
        assertFalse(scn.GetLSAvailableActions().stream().anyMatch(x -> x.contains("Make opponent lose")));
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(before + 1, scn.GetDSLostPileCount());

        var noPair = liberationWithTwoControlledSites(false);
        noPair.SkipToLSTurn(Phase.CONTROL);
        assertFalse(noPair.GetLSAvailableActions().stream().anyMatch(x -> x.contains("Make opponent lose")));
    }

    @Test
    public void LiberationPaysTwoForAnyCardAndReshuffles() {
        var scn = liberationWithTwoControlledSites(false); var objective = scn.GetLSCard("objective");
        var take = scn.GetLSCard("take"); var wrongForFront = scn.GetLSCard("outside");
        scn.SkipToLSTurn(Phase.CONTROL); scn.EnsureLSForcePile(5);
        scn.MoveCardsToTopOfLSReserveDeck(take, wrongForFront);
        scn.gameState().markCardsRevealedFromPile(List.of(wrongForFront));
        int before = scn.GetLSForcePileCount();
        scn.LSUseCardAction(objective, "Take any card");
        scn.PassForceUseResponses(); scn.PassAllResponses();
        assertTrue(selectable(scn, wrongForFront.getBlueprintId(true)));
        scn.LSChooseCard(take); scn.PassAllResponses();
        assertTrue(scn.GetLSHand().contains(take));
        assertEquals(before - 2, scn.GetLSForcePileCount());
        assertFalse(scn.gameState().isCardRevealedFromPile(wrongForFront));
        scn.DSPass();
        assertFalse(scn.GetLSAvailableActions().stream().anyMatch(x -> x.contains("Take any card")));
    }

    @Test
    public void LocalUprisingBlownAwayMakesLightLoseEightAndPlacesTheObjectiveOutOfPlay() {
        var scn = start(); var objective = scn.GetLSCard("objective");
        var generators = scn.GetLSCard("generators"); var source = scn.GetDSStartingLocation();
        scn.SkipToDSTurn(Phase.CONTROL);
        int before = scn.GetPlayerLifeForceRemaining(scn.LS);
        var action = new TopLevelGameTextAction(source, scn.DS, source.getCardId());
        action.appendEffect(new BlowAwayEffect(action, generators));
        scn.carryOutEffectInPhaseActionByPlayer(scn.DS, action);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(before - 8, scn.GetPlayerLifeForceRemaining(scn.LS));
        assertEquals(Zone.OUT_OF_PLAY, objective.getZone());
    }
    @Test
    public void LiberationForcesMarkerLossAtEndOfControlIfNotTakenEarlier() {
        var scn = liberationWithTwoControlledSites(true);
        scn.SkipToLSTurn(Phase.CONTROL);
        int before = scn.GetDSLostPileCount();
        for (int i = 0; i < 12 && !scn.DSDecisionAvailable("Choose Force to lose"); i++) {
            var prompt = scn.GetCurrentDecision().getText().toLowerCase();
            if (!prompt.contains("pass") && !prompt.contains("optional response")) break;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(scn.GetCurrentDecision().getText(), scn.DSDecisionAvailable("Choose Force to lose"));
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(before + 1, scn.GetDSLostPileCount());
    }

    @Test
    public void LiberationFlipsWhenLosingControlOfTheSecondExteriorSite() {
        var scn = liberationWithTwoControlledSites(false);
        var objective = scn.GetLSCard("objective");
        var lost = scn.GetLSCard("secondRebel");
        var source = scn.GetDSStartingLocation();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertEquals(Title.Liberation, objective.getBlueprint().getTitle());
        var action = new TopLevelGameTextAction(source, scn.DS, source.getCardId());
        action.appendEffect(new LoseCardFromTableEffect(action, lost));
        scn.carryOutEffectInPhaseActionByPlayer(scn.DS, action);
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(lost));
        assertEquals(Title.Local_Uprising, objective.getBlueprint().getTitle());
    }

    private void resolveForceLoss(boolean fromOwnCard, int amount, int remaining) {
        var scn = liberationWithTwoControlledSites(false);
        var player = fromOwnCard ? scn.LS : scn.DS;
        var source = fromOwnCard ? scn.GetLSCard("rebel") : scn.GetDSStartingLocation();
        if (fromOwnCard) scn.SkipToLSTurn(Phase.CONTROL); else scn.SkipToDSTurn(Phase.CONTROL);
        int before = scn.GetLSLostPileCount();
        var action = new TopLevelGameTextAction(source, player, source.getCardId());
        action.appendEffect(new LoseForceEffect(action, scn.LS, amount));
        scn.carryOutEffectInPhaseActionByPlayer(player, action);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(remaining, scn.GetLSLostPileCount() - before);
    }

    @Test
    public void LiberationReducesOtherForceLossByTwoOccupiedHothLocations() { resolveForceLoss(false, 5, 3); }
    @Test
    public void LiberationCannotReduceOtherForceLossBelowOne() { resolveForceLoss(false, 2, 1); }
    @Test
    public void LiberationDoesNotReduceForceLossFromOwnCard() { resolveForceLoss(true, 5, 5); }
    @Test
    public void LocalUprisingRebelDownloadPaysNormalCostAndRequiresNonUniqueRebelAtHoth() {
        var scn = start();
        var objective = scn.GetLSCard("objective"); var rebel = scn.GetLSCard("rebel");
        var unique = scn.GetLSCard("unique"); var generator = scn.GetLSCard("generators");
        var outside = scn.GetDSStartingLocation();
        scn.LSActivateForceCheat(8); scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(rebel, unique);
        scn.gameState().markCardsRevealedFromPile(List.of(unique));
        int before = scn.GetLSForcePileCount();
        scn.LSUseCardAction(objective, "Deploy a non-unique Rebel");
        assertFalse(selectable(scn, unique.getBlueprintId(true)));
        scn.LSChooseCard(rebel);
        scn.PassAllResponses();
        assertFalse(scn.LSHasCardChoiceAvailable(outside));
        scn.LSChooseCard(generator);
        scn.PassForceUseResponses(); scn.PassAllResponses();
        assertEquals(generator, rebel.getAtLocation());
        assertEquals(rebel.getBlueprint().getDeployCost().intValue(), before - scn.GetLSForcePileCount());
        assertFalse(scn.gameState().isCardRevealedFromPile(unique));
    }

    private void actualDrain(boolean battleground) {
        var scn = liberationWithTwoControlledSites(false);
        var drainAt = battleground ? scn.GetDSCard("cantina") : scn.GetLSCard("nonBattleground");
        scn.MoveLocationToTable(drainAt);
        scn.MoveCardsToLocation(drainAt, scn.GetDSCard("vader"));
        assertEquals(battleground, Filters.battleground.accepts(scn.game(), drainAt));
        scn.SkipToDSTurn(Phase.CONTROL);
        int before = scn.GetLSLostPileCount();
        scn.DSForceDrainAt(drainAt); scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck(); scn.PassAllResponses();
        assertEquals(battleground ? 2 : 1, scn.GetLSLostPileCount() - before);
    }

    @Test
    public void LiberationBattlegroundDrainIsNotReduced() { actualDrain(true); }
    @Test
    public void LiberationNonBattlegroundDrainIsReduced() { actualDrain(false); }

    @Test
    public void LiberationBattleDamageIsNotReduced() {
        var scn = liberationWithTwoControlledSites(false);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("unique"));
        scn.DSActivateForceCheat(8); scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        scn.PassDamageSegmentActions();
        int amount = scn.GetUnpaidLSBattleDamage(); assertTrue(amount > 1);
        int before = scn.GetLSLostPileCount();
        scn.LSPayRemainingBattleDamageFromReserveDeck(); scn.PassAllResponses();
        assertEquals(amount, scn.GetLSLostPileCount() - before);
    }
}
