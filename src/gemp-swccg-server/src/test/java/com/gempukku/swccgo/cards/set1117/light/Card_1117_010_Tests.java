package com.gempukku.swccgo.cards.set1117.light;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.*;

public class Card_1117_010_Tests {
    private static StartingSetup councilStart(String chamberId) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>() {{ put("objective", "1117_10"); put("chamber", chamberId); }};
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
            }
        };
    }

    private VirtualTableScenario scenario(String chamberId) {
        return new VirtualTableScenario(new HashMap<>() {{
            put("yoda", "12_35"); put("depa", "12_4"); put("mace", "12_13"); put("plo", "12_21");
            put("senate", "12_75"); put("speak", "12_69"); put("affect", "1_43"); put("newrepublic", "601_46");
            put("luke", "1_19"); put("trooper", "1_26"); put("survivor", "1250_41"); put("home", "9_74"); put("tibrin", "6_87");
            put("test", "4_75"); put("other", "1_109"); put("another", "11_28");
            put("plains", "12_79"); put("cantina", "1_128");
            put("obi", "1_21"); put("saber", "1_157"); put("bunker", "8_70");
            put("warroom", "1_139"); put("dock", "1_136");
        }}, new HashMap<>() {{
            put("trooper", "1_194"); put("vader", "1_168"); put("djas", "1_171");
        }}, 40, 40, councilStart(chamberId), StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    private VirtualTableScenario start() {
        var scn = scenario("12_76"); scn.StartGame();
        var objective = scn.GetLSCard("objective");
        assertTrue(objective.isObjectiveDeploymentComplete());
        assertEquals(Zone.LOCATIONS, scn.GetLSCard("chamber").getZone());
        return scn;
    }

    private void verifyFace(VirtualTableScenario scn, com.gempukku.swccgo.game.SwccgCardBlueprint bp, String title, int destiny) {
        assertEquals(title, bp.getTitle()); assertEquals(destiny, bp.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_17, bp.getExpansionSet()); assertTrue(bp.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>(List.of(CardType.OBJECTIVE)));
        scn.BlueprintIconCheck(bp, new ArrayList<>(List.of(Icon.OBJECTIVE, Icon.REFLECTIONS_III, Icon.EPISODE_I)));
        scn.BlueprintKeywordCheck(bp, new ArrayList<>());
    }

    @Test
    public void WellHandleThisStatsAndIconsAreCorrectOnBothSidesAndDeploysJediCouncilChamber() {
        var scn = start(); var objective = scn.GetLSCard("objective");
        assertFalse(objective.isFlipped());
        verifyFace(scn, objective.getBlueprint(), Title.Well_Handle_This, 0);
        verifyFace(scn, objective.getOtherSideBlueprint(), Title.Duel_Of_The_Fates, 7);
    }

    private void fund(VirtualTableScenario scn, int amount) {
        if (scn.GetLSForcePileCount() < amount) scn.LSActivateForceCheat(amount - scn.GetLSForcePileCount());
    }

    private void deployAt(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl site) {
        waitForLightDeploy(scn);
        assertTrue(scn.LSDeployAvailable(card)); scn.LSDeployCard(card);
        scn.LSChooseCard(site);
        scn.PassAllResponses(); assertEquals(site, card.getAtLocation());
    }

    private void waitForLightDeploy(VirtualTableScenario scn) {
        scn.PassAllResponses();
        if (scn.AwaitingDSDeployPhaseActions()) scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
    }

    private void stageFlip(VirtualTableScenario scn, boolean twoOtherJedi) {
        var chamber = scn.GetLSCard("chamber");
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("depa"));
        if (twoOtherJedi) scn.MoveCardsToLocation(chamber, scn.GetLSCard("mace"));
        scn.MoveCardsToHand(scn.GetLSCard("yoda"));
    }

    @Test
    public void WellHandleThisYodaDeploysForThreeLessAndFlipsWithTwoOtherJediThere() {
        var scn = start(); stageFlip(scn, true); scn.SkipToLSTurn(Phase.DEPLOY); fund(scn, 5);
        int force = scn.GetLSForcePileCount();
        deployAt(scn, scn.GetLSCard("yoda"), scn.GetLSCard("chamber"));
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertTrue(scn.GetLSCard("objective").isFlipped());
    }

    @Test
    public void WellHandleThisDoesNotFlipWithYodaAndOnlyOneOtherJediThere() {
        var scn = start(); stageFlip(scn, false); scn.MoveLocationToTable(scn.GetLSCard("plains"));
        scn.MoveCardsToLocation(scn.GetLSCard("plains"), scn.GetLSCard("mace"));
        scn.SkipToLSTurn(Phase.DEPLOY); fund(scn, 5);
        deployAt(scn, scn.GetLSCard("yoda"), scn.GetLSCard("chamber"));
        assertFalse(scn.GetLSCard("objective").isFlipped());
    }

    @Test
    public void WellHandleThisDeploymentRestrictionsLastForRemainderOfGame() {
        var scn = start(); stageFlip(scn, true); scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        var affect = scn.GetLSCard("affect"); var senate = scn.GetLSCard("senate"); var luke = scn.GetLSCard("luke");
        var newRepublic = scn.GetLSCard("newrepublic"); var home = scn.GetLSCard("home");
        scn.MoveCardsToHand(affect, senate, luke, newRepublic, home, scn.GetLSCard("speak"), scn.GetLSCard("plo"));
        fund(scn, 14); scn.SkipToLSTurn(Phase.DEPLOY);
        for (var blocked : List.of(affect, senate, luke, home)) {
            assertFalse(scn.LSDeployAvailable(blocked));
        }
        assertTrue(scn.LSDeployAvailable(newRepublic));
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("plo")));
        deployAt(scn, scn.GetLSCard("yoda"), scn.GetLSCard("chamber"));
        assertTrue(scn.GetLSCard("objective").isFlipped());
        waitForLightDeploy(scn);
        for (var blocked : List.of(affect, senate, luke, home)) {
            assertFalse(scn.LSDeployAvailable(blocked));
        }
        assertTrue(scn.LSDeployAvailable(newRepublic));
        assertEquals(CardSubtype.USED, scn.game().getModifiersQuerying().getInterruptType(scn.gameState(), scn.GetLSCard("speak")));
    }

    @Test
    public void WellHandleThisMakesSpeakWithTheJediCouncilAUsedInterrupt() {
        var scn = start(); var speak = scn.GetLSCard("speak"); var depa = scn.GetLSCard("depa");
        scn.MoveCardsToHand(speak); fund(scn, 9); scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(depa, scn.GetLSCard("mace"));
        assertTrue(scn.LSCardPlayAvailable(speak, "Deploy a Jedi Council member"));
        scn.LSPlayCard(speak, "Deploy a Jedi Council member"); scn.PassAllResponses();
        scn.LSChooseCard(depa); scn.PassAllResponses();
        scn.PassAllResponses();
        assertEquals(scn.GetLSCard("chamber"), depa.getAtLocation());
        assertTrue(scn.GetLSUsedPile().contains(speak)); assertFalse(scn.GetLSLostPile().contains(speak));
    }

    @Test
    public void DuelOfTheFatesJediIgnoreLocationDeploymentRestrictionsInTheirGameText() {
        var scn = start(); stageFlip(scn, true); var away = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(away, scn.GetLSCard("trooper")); scn.MoveCardsToHand(scn.GetLSCard("plo"));
        fund(scn, 14); scn.SkipToLSTurn(Phase.DEPLOY);
        deployAt(scn, scn.GetLSCard("yoda"), scn.GetLSCard("chamber"));
        assertTrue(scn.GetLSCard("objective").isFlipped());
        deployAt(scn, scn.GetLSCard("plo"), away);
    }

    private boolean retrieveOffered(VirtualTableScenario scn) {
        return scn.GetADParam(scn.LS, "cardId") != null && scn.GetADParam(scn.LS, "actionText") != null
                && scn.LSCardActionAvailable(scn.GetLSCard("objective"), "Retrieve 2 Force");
    }

    private VirtualTableScenario initiateBattle(boolean jedi) {
        var scn = start(); stageFlip(scn, true); var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetLSCard(jedi ? "plo" : "trooper"));
        scn.SkipToLSTurn(Phase.DEPLOY); fund(scn, 8); deployAt(scn, scn.GetLSCard("yoda"), scn.GetLSCard("chamber"));
        assertTrue(scn.GetLSCard("objective").isFlipped());
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("other"), scn.GetLSCard("another"));
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.LSCanInitiateBattle(site)); scn.LSInitiateBattle(site);
        for (int i = 0; i < 12 && !retrieveOffered(scn)
                && scn.GetCurrentDecision().getText().contains("Optional responses"); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return scn;
    }

    @Test
    public void DuelOfTheFatesMayRetrieveTwoForceWhenYouInitiateBattleWithAJedi() {
        var scn = initiateBattle(true);
        assertTrue(retrieveOffered(scn));
        scn.LSUseCardAction(scn.GetLSCard("objective"), "Retrieve 2 Force"); scn.PassAllResponses();
        assertTrue(scn.GetLSUsedPile().containsAll(List.of(scn.GetLSCard("other"), scn.GetLSCard("another"))));
        assertEquals(0, scn.GetLSLostPileCount());
    }

    @Test
    public void DuelOfTheFatesDoesNotRetrieveWhenYourJediAreNotInTheBattle() {
        var scn = initiateBattle(false);
        assertFalse(retrieveOffered(scn)); assertEquals(2, scn.GetLSLostPileCount());
    }

    @Test
    public void WellHandleThisYourForceDrainsAreMinusOne() {
        var scn = start(); var cantina = scn.GetLSCard("cantina"); scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("trooper"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.GetLSCard("objective").isFlipped()); scn.LSForceDrainAt(cantina);
        scn.PassAllResponses();
        assertEquals(1, scn.GetForceDrainTotal());
        assertTrue(scn.AwaitingDSForceLossPayment());
        int before = scn.GetDSLostPileCount(); scn.DSPayForceLossFromReserveDeck(); scn.PassAllResponses();
        assertEquals(before + 1, scn.GetDSLostPileCount());
    }

    @Test
    public void DuelOfTheFatesStaysWithOnlyYodaThereThenFlipsAndPlacesJediTestsInUsedPileWhenHeLeaves() {
        var scn = start(); stageFlip(scn, true); var chamber = scn.GetLSCard("chamber");
        var objective = scn.GetLSCard("objective"); var away = scn.GetDSStartingLocation();
        var test = scn.GetLSCard("test"); var plains = scn.GetLSCard("plains"); var cantina = scn.GetLSCard("cantina");
        scn.MoveCardsToHand(plains, cantina); fund(scn, 8); scn.SkipToLSTurn(Phase.DEPLOY);
        deployAt(scn, scn.GetLSCard("yoda"), chamber); assertTrue(objective.isFlipped());
        scn.MoveCardsToLocation(away, scn.GetLSCard("depa"), scn.GetLSCard("mace"));
        waitForLightDeploy(scn);
        scn.LSDeployLocation(plains); scn.PassAllResponses();
        assertTrue(objective.isFlipped());

        var apprentice = scn.GetLSCard("depa");
        test.setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, apprentice, Filters.sameCardId(apprentice));
        test.setJediTestStatus(JediTestStatus.COMPLETED);
        scn.AttachCardsTo(apprentice, test);
        scn.MoveCardsToLocation(away, scn.GetLSCard("yoda"));
        waitForLightDeploy(scn);
        scn.LSDeployLocation(cantina); scn.PassAllResponses();
        assertFalse(objective.isFlipped()); assertTrue(scn.GetLSUsedPile().contains(test));
    }

    @Test
    public void DuelOfTheFatesYouMayNotForceDrainAtJediCouncilChamberOnly() {
        var scn = scenario("1116_29"); scn.StartGame(); stageFlip(scn, true);
        var chamber = scn.GetLSCard("chamber"); var cantina = scn.GetLSCard("cantina");
        scn.MoveLocationToTable(cantina); scn.MoveCardsToLocation(cantina, scn.GetLSCard("trooper"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSForceDrainAvailable(chamber));
        scn.SkipToPhase(Phase.DEPLOY); fund(scn, 8); deployAt(scn, scn.GetLSCard("yoda"), chamber);
        assertTrue(scn.GetLSCard("objective").isFlipped());
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSForceDrainAvailable(chamber)); assertTrue(scn.LSForceDrainAvailable(cantina));
        scn.LSForceDrainAt(cantina); scn.PassAllResponses();
        assertEquals(2, scn.GetForceDrainTotal());
    }

    @Test
    public void DuelOfTheFatesOnlyJediAreImmuneToAttritionLessThanFive() {
        var scn = start(); stageFlip(scn, true);
        var site = scn.GetDSStartingLocation(); var jedi = scn.GetLSCard("plo"); var trooper = scn.GetLSCard("trooper");
        scn.MoveCardsToLocation(site, jedi, trooper);
        var modifiers = scn.game().getModifiersQuerying();
        assertTrue(modifiers.getImmunityToAttritionLessThan(scn.gameState(), jedi) < 5);
        scn.SkipToLSTurn(Phase.DEPLOY); fund(scn, 8); deployAt(scn, scn.GetLSCard("yoda"), scn.GetLSCard("chamber"));
        assertTrue(scn.GetLSCard("objective").isFlipped());
        assertEquals(5, modifiers.getImmunityToAttritionLessThan(scn.gameState(), jedi), scn.epsilon);
        assertEquals(0, modifiers.getImmunityToAttritionLessThan(scn.gameState(), trooper), scn.epsilon);
    }

    @Test
    public void WellHandleThisYouLoseNoForceToVengeanceOfTheDarkPrince() {
        var scn = start(); stageFlip(scn, true);
        var site = scn.GetDSStartingLocation();
        var vengeance = createDarkCard(scn, "10_29");
        var xizor = createDarkCard(scn, "10_45");
        scn.MoveCardsToDSSideOfTable(vengeance); vengeance.setObjectiveDeploymentComplete(true);
        scn.gameState().flipCard(scn.game(), vengeance, true);
        scn.MoveCardsToLocation(site, xizor);
        scn.SkipToLSTurn(Phase.DEPLOY); fund(scn, 8); deployAt(scn, scn.GetLSCard("yoda"), scn.GetLSCard("chamber"));
        assertTrue(scn.GetLSCard("objective").isFlipped());
        scn.SkipToDSTurn(Phase.CONTROL);
        String action = "Make " + scn.LS + " lose 1 Force";
        assertTrue(scn.DSCardActionAvailable(vengeance, action));
        int lost = scn.GetLSLostPileCount();
        scn.DSUseCardAction(vengeance, action); scn.PassAllResponses();
        assertFalse(scn.AwaitingLSForceLossPayment()); assertEquals(lost, scn.GetLSLostPileCount());
    }

    private PhysicalCardImpl createDarkCard(VirtualTableScenario scn, String id) {
        var card = (PhysicalCardImpl) scn.gameState().createPhysicalCard(scn.DS, VirtualTableScenario._cardLibrary, id);
        scn.gameState().addCardToZone(card, Zone.HAND, scn.DS, true, false, false);
        return card;
    }

    private int drainWithSaberAndDecree(boolean withDecree, boolean withSaber) {
        var scn = start(); stageFlip(scn, true);
        var bunker = scn.GetLSCard("bunker"); var warroom = scn.GetLSCard("warroom"); var dock = scn.GetLSCard("dock");
        var obi = scn.GetLSCard("obi"); var saber = scn.GetLSCard("saber");
        scn.MoveLocationToTable(bunker); scn.MoveLocationToTable(warroom); scn.MoveLocationToTable(dock);
        scn.MoveCardsToLocation(warroom, scn.GetDSCard("trooper")); scn.MoveCardsToLocation(dock, scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(bunker, obi);
        if (withSaber) scn.AttachCardsTo(obi, saber);
        if (withDecree) scn.MoveCardsToDSSideOfTable(createDarkCard(scn, "5_120"));
        scn.SkipToLSTurn(Phase.DEPLOY); fund(scn, 8); deployAt(scn, scn.GetLSCard("yoda"), scn.GetLSCard("chamber"));
        assertTrue(scn.GetLSCard("objective").isFlipped());
        scn.SkipToLSTurn(Phase.CONTROL); scn.LSForceDrainAt(bunker);
        if (withSaber) {
            String add = "Add 1 to Force drain";
            for (int i = 0; i < 30 && !scn.AwaitingDSForceLossPayment(); i++) {
                if (scn.GetADParam(scn.LS, "cardId") != null && scn.GetADParam(scn.LS, "actionText") != null
                        && scn.LSCardActionAvailable(saber, add)) {
                    scn.LSUseCardAction(saber, add);
                    break;
                }
                if (!scn.GetCurrentDecision().getText().contains("Optional responses")) break;
                scn.PlayerPass(scn.GetDecidingPlayer());
            }
        }
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
        return scn.GetForceDrainTotal();
    }

    @Test
    public void DuelOfTheFatesYourLightsaberForceDrainBonusMayNotBeCanceled() {
        assertEquals(3, drainWithSaberAndDecree(false, true));
        assertEquals(2, drainWithSaberAndDecree(true, true));
        assertEquals(1, drainWithSaberAndDecree(true, false));
    }

    @Test
    public void WellHandleThisYouLoseNoForceToYourDestiny() {
        var scn = start(); stageFlip(scn, true);
        var bhbm = createDarkCard(scn, "9_151"); var destiny = createDarkCard(scn, "9_134");
        scn.MoveCardsToDSSideOfTable(bhbm); bhbm.setObjectiveDeploymentComplete(true);
        scn.AttachCardsTo(bhbm, destiny);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.DEPLOY); fund(scn, 8); deployAt(scn, scn.GetLSCard("yoda"), scn.GetLSCard("chamber"));
        assertTrue(scn.GetLSCard("objective").isFlipped());
        int lost = scn.GetLSLostPileCount();
        scn.SkipToDSTurn();
        assertTrue(scn.GetCurrentDecision().getText().contains("FORCE_LOSS_INITIATED"));
        scn.PassAllResponses();
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertTrue(scn.AwaitingDSActivatePhaseActions());
        assertEquals(lost, scn.GetLSLostPileCount());
    }

    @Test
    public void DuelOfTheFatesDoesNotRetrieveWhenOpponentInitiatesBattle() {
        var scn = start(); stageFlip(scn, true); var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetLSCard("plo"));
        scn.SkipToLSTurn(Phase.DEPLOY); fund(scn, 8); deployAt(scn, scn.GetLSCard("yoda"), scn.GetLSCard("chamber"));
        assertTrue(scn.GetLSCard("objective").isFlipped());
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("other"), scn.GetLSCard("another"));
        scn.DSActivateForceCheat(4); scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        for (int i = 0; i < 18 && !retrieveOffered(scn)
                && scn.GetCurrentDecision().getText().contains("Optional responses"); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertFalse(retrieveOffered(scn)); assertEquals(2, scn.GetLSLostPileCount());
    }

    /** Flips to Duel Of The Fates (Yoda, Depa and Mace at the Chamber) with Jedi Test #2 in hand. */
    private VirtualTableScenario duelSideWithJediTestInHand() {
        var scn = start(); stageFlip(scn, true); var test = scn.GetLSCard("test");
        scn.MoveCardsToHand(test); scn.MoveLocationToTable(scn.GetLSCard("plains"));
        scn.SkipToLSTurn(Phase.DEPLOY); fund(scn, 10);
        deployAt(scn, scn.GetLSCard("yoda"), scn.GetLSCard("chamber"));
        assertTrue(scn.GetLSCard("objective").isFlipped());
        waitForLightDeploy(scn);
        return scn;
    }

    @Test
    public void WellHandleThisJediTestTwoMayNotDeployOnAJedi() {
        var scn = start(); stageFlip(scn, true); var test = scn.GetLSCard("test");
        scn.MoveCardsToHand(test); scn.SkipToLSTurn(Phase.DEPLOY); fund(scn, 5); waitForLightDeploy(scn);
        assertFalse(scn.GetLSCard("objective").isFlipped());
        assertFalse(scn.LSDeployAvailable(test));
    }

    @Test
    public void DuelOfTheFatesJediTestTwoDeploysOnAJediAsIfCompleted() {
        var scn = duelSideWithJediTestInHand(); var test = scn.GetLSCard("test"); var mace = scn.GetLSCard("mace");
        assertTrue(scn.LSDeployAvailable(test));
        scn.LSDeployCard(test);
        assertTrue(scn.LSHasCardChoiceAvailable(mace));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("chamber")));
        scn.LSChooseCard(mace);
        // The Jedi is then targeted as the Jedi Test's apprentice (no mentor)
        assertTrue(scn.LSDecisionAvailable("Choose Jedi"));
        assertTrue(scn.LSHasCardChoiceAvailable(mace));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("depa")));
        scn.LSChooseCard(mace);
        scn.PassAllResponses();
        assertEquals(mace, test.getAttachedTo());
        assertEquals(JediTestStatus.COMPLETED, test.getJediTestStatus());
        assertTrue(Filters.and(Filters.completed_Jedi_Test, Filters.Jedi_Test_2).accepts(scn.game(), test));
        assertTrue(Filters.apprenticeTargetedByJediTest(test).accepts(scn.game(), mace));
        assertFalse(test.isSuspended());
    }

    private int darkBattleDestiniesAfterJediTestOnMace(boolean battleAtMacesSite) {
        var scn = duelSideWithJediTestInHand(); var test = scn.GetLSCard("test"); var mace = scn.GetLSCard("mace");
        var chamber = scn.GetLSCard("chamber"); var plains = scn.GetLSCard("plains");
        scn.LSDeployCard(test); scn.LSChooseCard(mace); scn.LSChooseCard(mace); scn.PassAllResponses();
        assertEquals(JediTestStatus.COMPLETED, test.getJediTestStatus());
        var site = battleAtMacesSite ? chamber : plains;
        scn.MoveCardsToLocation(site, scn.GetDSCard("djas"));
        if (!battleAtMacesSite) scn.MoveCardsToLocation(plains, scn.GetLSCard("plo"));
        fund(scn, 3); scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site); scn.PassAllResponses();
        assertTrue(scn.IsBattleStarted());
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void DuelOfTheFatesJediTestTwoOnAJediAppliesAtThatSite() {
        // Djas Puhr has ability 4: he needs total ability 6 to draw battle destiny at Mace's site...
        assertEquals(0, darkBattleDestiniesAfterJediTestOnMace(true));
    }

    @Test
    public void DuelOfTheFatesJediTestTwoOnAJediDoesNotApplyAtOtherSites() {
        // ...but draws normally at any other site
        assertEquals(1, darkBattleDestiniesAfterJediTestOnMace(false));
    }

    @Test
    public void WellHandleThisCancelsJediSurvivorsMaintenanceIcon() {
        var scn = start();
        var survivor = scn.GetLSCard("survivor");
        scn.MoveCardsToLocation(scn.GetLSCard("chamber"), survivor);
        scn.SkipToLSTurn(Phase.DRAW);
        int force = scn.GetLSForcePileCount();
        assertTrue(force > 0);
        scn.LSPass();
        scn.DSPass();
        assertFalse(scn.LSDecisionAvailable("aintenance"));
        scn.PassAllResponses();
        assertEquals(scn.DS, scn.GetCurrentPlayer());
        assertAtLocation(scn.GetLSCard("chamber"), survivor);
        assertEquals(force, scn.GetLSForcePileCount());
    }
}
