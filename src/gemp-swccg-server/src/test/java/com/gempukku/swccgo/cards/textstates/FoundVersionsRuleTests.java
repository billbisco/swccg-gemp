package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.cards.effects.PeekAtTopCardOfReserveDeckEffect;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.state.WhileInPlayData;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.FlipCardEffect;
import com.gempukku.swccgo.logic.modifiers.AddsBattleDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.ForceDrainsMayNotBeCanceledModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotMoveModifier;
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;
import com.gempukku.swccgo.logic.modifiers.NoBattleDamageModifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import org.junit.Test;

import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.FoundVersionsGameplayTests.offered;
import static com.gempukku.swccgo.cards.textstates.FoundVersionsGameplayTests.passUntilOffered;
import static com.gempukku.swccgo.cards.textstates.FoundVersionsGameplayTests.scenario;
import static com.gempukku.swccgo.cards.textstates.FoundVersionsOriginalVirtualGameplayTests.objective;
import static com.gempukku.swccgo.cards.textstates.FoundVersionsOriginalVirtualGameplayTests.withObjective;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/**
 * Played tests of the Original Virtual slips that need a rule of their own (switched off unless such a slip is on
 * table), each against the current card, which must play as before.
 */
public class FoundVersionsRuleTests {
    private static final String LS = VirtualTableScenario.LS;
    private static final String DS = VirtualTableScenario.DS;

    private static ModifiersQuerying query(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying();
    }

    private static boolean flag(VirtualTableScenario scn, ModifierFlag flag, String player) {
        return query(scn).hasFlagActive(scn.gameState(), flag, player);
    }

    private static void pass(VirtualTableScenario scn) {
        if (scn.DSAnyDecisionsAvailable()) scn.DSPass(); else if (scn.LSAnyDecisionsAvailable()) scn.LSPass();
    }

    // ---- Shoo! Shoo! (V)

    @Test
    public void ShooShooFirstSlipLetsCharacterWeaponsBeUsedDuringAttacksThisTurn() {
        for (String id : new String[]{"1105_20", "1105_20o"}) {
            var scn = scenario(Map.of("shoo", id), Map.of());
            var shoo = scn.GetLSCard("shoo");
            scn.StartGame();
            scn.MoveCardsToLSHand(shoo);
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(id, id.endsWith("o"), offered(scn, shoo, "character weapons"));
            ModifierFlag weapons = ModifierFlag.CHARACTERS_MAY_FIRE_CHARACTER_WEAPONS_DURING_ATTACK_AT_SAME_SITE;
            assertFalse(flag(scn, weapons, LS));
            if (id.endsWith("o")) {
                scn.LSPlayCard(shoo, "character weapons");
                scn.PassAllResponses();
                assertTrue(flag(scn, weapons, LS));
                assertFalse(flag(scn, weapons, DS));
                scn.SkipToDSTurn(Phase.CONTROL);
                assertFalse(flag(scn, weapons, LS));
            }
        }
    }

    // ---- Rebel Planners (V)

    @Test
    public void RebelPlannersFirstSlipLetsAProtectedForceDrainBeCanceled() {
        for (String id : new String[]{"1106_18", "1106_18o"}) {
            var scn = scenario(Map.of("planners", id, "objective", "7_136", "indicator", "1_126", "tatooine", "1_127", "falcon", "1_143", "luke", "1_19"),
                    Map.of("vader", "1_168"));
            var planners = scn.GetLSCard("planners");
            var objective = scn.GetLSCard("objective");
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.SkipToLSTurn(Phase.CONTROL); // an Objective that did not start the game is out of play by now
            objective.setObjectiveDeploymentComplete(true);
            scn.MoveCardsToLSSideOfTable(planners, objective);
            scn.StackCardsFaceDownOn(objective, scn.GetLSCard("indicator"));
            var flip = new TopLevelGameTextAction(objective, objective.getCardId());
            flip.appendEffect(new FlipCardEffect(flip, objective));
            scn.carryOutEffectInPhaseActionByPlayer(LS, flip);
            scn.PassAllResponses();
            assertEquals("Systems Will Slip Through Your Fingers", objective.getBlueprint().getTitle());

            scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("falcon"));
            scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("luke"));
            scn.ApplyAdHocModifier(new ForceDrainsMayNotBeCanceledModifier(scn.GetDSCard("vader"), Filters.any, DS));
            scn.SkipToDSTurn(Phase.CONTROL);
            assertTrue(query(scn).controlsLocation(scn.gameState(), scn.GetLSCard("tatooine"), LS));
            scn.DSForceDrainAt(site);
            assertFalse(id, offered(scn, objective, "Cancel Force drain"));
            for (int i = 0; i < 10 && !offered(scn, planners, "Disregard") && !scn.AwaitingLSForceLossPayment(); ++i)
                pass(scn);
            assertEquals(id, id.endsWith("o"), offered(scn, planners, "Disregard"));
            if (id.endsWith("o")) {
                scn.LSUseCardAction(planners, "Disregard");
                assertTrue(passUntilOffered(scn, objective, "Cancel Force drain"));
                int life = scn.GetLSLifeForceRemaining();
                scn.LSUseCardAction(objective, "Cancel Force drain");
                scn.PassAllResponses();
                assertEquals(life, scn.GetLSLifeForceRemaining());
                assertFalse(flag(scn, ModifierFlag.LEGACY__MAY_CANCEL_FORCE_DRAINS_REGARDLESS_OF_GAME_TEXT, LS));
            }
        }
    }

    // ---- Blizzard 2 (V)

    @Test
    public void BlizzardTwoFirstSlipFiresAWalkerBarrageWithoutAWeaponAndNeverHitsAJedi() {
        for (String id : new String[]{"1104_29", "1104_29o"}) {
            var scn = scenario(Map.of("luke", "1_19", "obiwan", "1_21"), Map.of("atat", id, "barrage", "3_140"));
            var barrage = scn.GetDSCard("barrage");
            var luke = scn.GetLSCard("luke");
            var obiwan = scn.GetLSCard("obiwan");
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetDSCard("atat"), obiwan);
            scn.MoveCardsToDSHand(barrage);
            scn.SkipToDSTurn(Phase.CONTROL);
            assertFalse(id + " only a Jedi there", scn.DSCardPlayAvailable(barrage));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.MoveCardsToLocation(site, luke);
            scn.SkipToDSTurn(Phase.CONTROL);
            assertEquals(id, id.endsWith("o"), scn.DSCardPlayAvailable(barrage));
            if (id.endsWith("o")) {
                scn.PrepareDSDestiny(4);
                scn.DSPlayCard(barrage);
                if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("atat"))) scn.DSChooseCard(scn.GetDSCard("atat"));
                scn.PassAllResponses(); // 4 + 1 + 2 > 6
                assertInZone(Zone.TOP_OF_LOST_PILE, luke);
                assertAtLocation(site, obiwan);
            }
        }
    }

    // ---- All Wrapped Up (V)

    @Test
    public void AllWrappedUpFirstSlipTakesAnyBountyEffectAndPutsBountyOnCaptives() {
        for (String id : new String[]{"1108_26", "1108_26o"}) {
            var scn = scenario(Map.of("luke", "1_19"), Map.of("wrapped", id, "bounty", "5_113", "tarkins", "7_243", "boba", "5_91"));
            var wrapped = scn.GetDSCard("wrapped");
            var bounty = scn.GetDSCard("bounty");
            var luke = scn.GetLSCard("luke");
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(wrapped);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("boba"), luke);
            scn.CaptureCardWith(scn.GetDSCard("boba"), luke);
            scn.MoveCardsToDSHand(bounty);
            scn.SkipToDSTurn(Phase.DEPLOY);
            assertEquals(id, id.endsWith("o"), scn.DSDeployAvailable(bounty));
            scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("tarkins"));
            scn.DSUseCardAction(wrapped, "into hand");
            String[] shown = scn.GetADParam(DS, "blueprintId");
            String[] selectable = scn.GetADParam(DS, "selectable");
            boolean tarkins = false;
            for (int i = 0; i < shown.length; ++i)
                tarkins |= shown[i].equals("7_243") && Boolean.parseBoolean(selectable[i]);
            assertEquals(id, id.endsWith("o"), tarkins);
        }
    }

    /** "Whenever you collect a bounty, may place that Effect out of play to take a retrieved card into hand." */
    @Test
    public void AllWrappedUpPlacesTheBountyOutOfPlayForARetrievedCard() {
        for (String id : new String[]{"1108_26", "1108_26o", "1230_22"}) {
            var scn = scenario(Map.of("luke", "1_19"), Map.of("wrapped", id, "bounty", "5_113", "boba", "5_91", "tower", "5_172"));
            var wrapped = scn.GetDSCard("wrapped");
            var bounty = scn.GetDSCard("bounty");
            var boba = scn.GetDSCard("boba");
            var luke = scn.GetLSCard("luke");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("tower"));
            scn.MoveCardsToDSSideOfTable(wrapped);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), boba, luke);
            scn.CaptureCardWith(boba, luke);
            if (id.equals("1108_26o")) {
                scn.MoveCardsToDSHand(bounty);
                scn.SkipToDSTurn(Phase.DEPLOY);
                scn.DSDeployCard(bounty);
                if (scn.DSHasCardChoiceAvailable(luke)) scn.DSChooseCard(luke);
                scn.PassAllResponses();
                assertTrue(scn.IsAttachedTo(luke, bounty));
            }
            else {
                scn.AttachCardsTo(luke, bounty);
                bounty.setWhileInPlayData(new WhileInPlayData()); // captured by a bounty hunter
                scn.SkipToDSTurn(Phase.DEPLOY);
            }
            scn.MoveCardsToTopOfDSLostPile(scn.GetDSFillerRange(5).toArray(new PhysicalCardImpl[0]));
            scn.MoveCardsToLocation(scn.GetDSCard("tower"), boba);
            scn.SkipToPhase(Phase.MOVE);
            scn.DSUseCardAction(boba, "Deliver captive");
            assertTrue(id, passUntilOffered(scn, wrapped, "into hand"));
            int hand = scn.GetDSHandCount();
            scn.DSUseCardAction(wrapped, "into hand");
            scn.PassAllResponses();
            assertInZone(Zone.OUT_OF_PLAY, bounty);
            assertTrue(id, wrapped.getZone().isInPlay());
            assertEquals(id, hand + 1, scn.GetDSHandCount());
            assertEquals(id, 0, scn.GetDSLostPileCount());
        }
    }

    // ---- Luke Skywalker, Rebel Scout (V)

    @Test
    public void LukeRebelScoutFirstSlipDrawsImperialsToHimRegardlessOfGameText() {
        for (String id : new String[]{"1109_13", "1109_13o"}) {
            var scn = scenario(Map.of("luke", id, "forest", "8_74", "dense", "8_72"),
                    Map.of("scout", "8_92", "barich", "8_111", "trail", "8_161", "rifle", "1_312"));
            var luke = scn.GetLSCard("luke");
            var forest = scn.GetLSCard("forest");
            var dense = scn.GetLSCard("dense");
            var dark = scn.GetDSCard("trail");
            var scout = scn.GetDSCard("scout");
            var barich = scn.GetDSCard("barich");
            boolean first = id.endsWith("o");
            scn.StartGame();
            scn.MoveLocationToTable(forest);
            scn.MoveLocationToTable(dense);
            scn.MoveLocationToTable(dark);
            scn.MoveCardsToLocation(forest, luke);
            assertEquals(id, first ? 6 : 5, query(scn).getImmunityToAttritionLessThan(scn.gameState(), luke), 0);
            // both one site away or more, and one of them may not move
            var neighbor = scn.IsAdjacentTo(forest, dense) ? dense : dark;
            scn.MoveCardsToLocation(neighbor, scout, barich);
            scn.ApplyAdHocModifier(new MayNotMoveModifier(barich, Filters.sameCardId(scout)));
            scn.SkipToDSTurn(Phase.MOVE);
            assertFalse(id, scn.DSMoveAvailable(scout));
            scn.DrainDSForcePileTo(0);
            scn.SkipToPhase(Phase.DRAW);
            for (var imperial : new PhysicalCardImpl[]{scout, barich})
                assertEquals(id + " " + imperial.getBlueprint().getTitle() + " from " + neighbor.getBlueprint().getTitle(),
                        (first ? forest : neighbor).getBlueprint().getTitle(), imperial.getAtLocation() == null ? "nowhere" : imperial.getAtLocation().getBlueprint().getTitle());
            // the prohibition itself still holds
            assertTrue(id, query(scn).mayNotMove(scn.gameState(), scout));

            scn.MoveCardsToLocation(neighbor, luke);
            scn.MoveCardsToLocation(neighbor, scout);
            scn.AttachCardsTo(scout, scn.GetDSCard("rifle"));
            assertEquals(id, first ? 2 : 1, query(scn).getExtraForceRequiredToFireWeapon(scn.gameState(), scn.GetDSCard("rifle")));
        }
    }

    // ---- Watch Your Step (V)

    private static VirtualTableScenario watchYourStep(Map<String, String> cards) {
        return withObjective(true, objective(true, "1109_24o", "2_61", "1_143", "1_11", "7_56", "1107_6"), cards);
    }

    @Test
    public void WatchYourStepFirstSlipSetsUpAndForbidsPeekingOnlyToYouOnTheFrontSide() {
        var scn = watchYourStep(Map.of("questions", "10_14"));
        scn.StartGame();
        var objective = scn.GetLSCard("objective");
        assertEquals("1109_24o", objective.getBlueprintId(false));
        for (String start : new String[]{"2_61", "1_143", "1_11", "7_56", "1107_6"})
            assertTrue(start, scn.GetLSCard("start-" + start).getZone().isInPlay());
        assertTrue(scn.IsAboard(scn.GetLSCard("start-1_143"), scn.GetLSCard("start-1_11")));
        assertTrue(flag(scn, ModifierFlag.LEGACY__MAY_NOT_PEEK, LS));
        assertFalse(flag(scn, ModifierFlag.LEGACY__MAY_NOT_PEEK, DS));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("questions"));
        scn.LSUseCardAction(objective, "No Questions Asked");
        scn.LSChooseCard(scn.GetLSCard("questions"));
        scn.PassAllResponses();
        assertInZone(Zone.HAND, scn.GetLSCard("questions"));
    }

    @Test
    public void PeekingStopsOnlyWhileAPlayerMayNotPeek() {
        for (String id : new String[]{"1109_24", "1109_24o"}) {
            var scn = scenario(Map.of("objective", id), Map.of());
            var objective = scn.GetLSCard("objective");
            scn.StartGame();
            scn.SkipToLSTurn(Phase.CONTROL);
            objective.setObjectiveDeploymentComplete(true);
            scn.MoveCardsToLSSideOfTable(objective);
            assertEquals(id, id.endsWith("o"), flag(scn, ModifierFlag.LEGACY__MAY_NOT_PEEK, LS));
            var peek = new TopLevelGameTextAction(objective, objective.getCardId());
            peek.appendEffect(new PeekAtTopCardOfReserveDeckEffect(peek, LS));
            scn.carryOutEffectInPhaseActionByPlayer(LS, peek);
            assertEquals(id, !id.endsWith("o"), scn.LSDecisionAvailable("Top card of"));
        }
    }

    @Test
    public void ThisPlaceCanBeALittleRoughFirstSlipDrawsRetrievesAndForfeitsACorellian() {
        var scn = watchYourStep(Map.of("luke", "1_19", "trooper", "1_28", "blaster", "1_153", "eisley", "1_133"));
        var objective = scn.GetLSCard("objective");
        var han = scn.GetLSCard("start-1_11");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.SkipToLSTurn(Phase.CONTROL);
        var flip = new TopLevelGameTextAction(objective, objective.getCardId());
        flip.appendEffect(new FlipCardEffect(flip, objective));
        // two battlegrounds, so it stays on this side
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        scn.MoveLocationToTable(scn.GetLSCard("eisley"));
        scn.MoveCardsToLocation(scn.GetLSCard("eisley"), scn.GetLSCard("trooper"));
        scn.carryOutEffectInPhaseActionByPlayer(LS, flip);
        scn.PassAllResponses();
        assertEquals("This Place Can Be A Little Rough", objective.getBlueprint().getTitle());
        assertFalse(flag(scn, ModifierFlag.LEGACY__MAY_NOT_PEEK, LS));
        scn.MoveCardsToLocation(site, han);
        assertTrue(query(scn).isSatisfyAllBattleDamageWhenForfeited(scn.gameState(), han));
        assertTrue(query(scn).isSatisfyAllAttritionWhenForfeited(scn.gameState(), han));
        assertFalse(query(scn).isSatisfyAllAttritionWhenForfeited(scn.gameState(), scn.GetLSCard("luke")));

        scn.MoveCardsToLSHand(scn.GetLSCard("blaster"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int reserve = scn.GetLSReserveDeckCount();
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(objective, "Force Pile");
        if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("blaster"))) scn.LSChooseCard(scn.GetLSCard("blaster"));
        scn.PassAllResponses();
        assertEquals(reserve - 1, scn.GetLSReserveDeckCount());
        assertEquals(force + 1, scn.GetLSForcePileCount());
    }

    // ---- Pinned Down (V)

    @Test
    public void PinnedDownFirstSlipCancelsBattleDestinyAndStopsEffectsFromIgnoringBattleDamage() {
        for (String id : new String[]{"1109_45", "1109_45o"}) {
            var scn = scenario(Map.of("trooper", "1_28", "effect", "12_50"), Map.of("vader", "1_168", "pinned", id));
            var effect = scn.GetLSCard("effect");
            var trooper = scn.GetLSCard("trooper");
            var site = scn.GetDSStartingLocation();
            boolean first = id.endsWith("o");
            scn.StartGame();
            scn.MoveCardsToLocation(site, trooper, scn.GetDSCard("vader"));
            scn.MoveCardsToLSSideOfTable(effect);
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("pinned"));
            scn.ApplyAdHocModifier(new AddsBattleDestinyModifier(trooper, 1));
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.DSActivateForceCheat(2);
            scn.PrepareLSDestiny(1);
            scn.PrepareDSDestiny(0);
            scn.DSInitiateBattle(site);
            scn.SkipToDamageSegment(true);
            assertEquals(id, first ? 0 : 1, scn.GetLSTotalDestiny());
            int damage = scn.GetUnpaidLSBattleDamage();
            assertTrue(damage > 2);

            for (int i = 0; i < 6 && !scn.AwaitingLSBattleDamagePayment(); ++i)
                pass(scn);
            scn.LSChooseCard(trooper); // forfeit 2
            scn.PassResponses("FORFEITED");
            for (int i = 0; i < 8 && !offered(scn, effect, null); ++i) pass(scn);
            scn.LSUseCardAction(effect);
            for (int i = 0; i < 10 && effect.getZone() != Zone.OUT_OF_PLAY; ++i)
                pass(scn);
            for (int i = 0; i < 4 && scn.IsActiveBattle() && !scn.AwaitingLSBattleDamagePayment(); ++i)
                pass(scn);
            assertEquals(id, first, scn.IsActiveBattle() && scn.GetUnpaidLSBattleDamage() == damage - 2);
        }
    }

    @Test
    public void PinnedDownFirstSlipOnlyStopsOpponentsEffectsFromPreventingBattleDamage() {
        for (String id : new String[]{"1109_45", "1109_45o"}) {
            var scn = scenario(Map.of("trooper", "1_28", "effect", "12_50"), Map.of("vader", "1_168", "pinned", id));
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetLSCard("trooper"), scn.GetDSCard("vader"));
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("effect"));
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("pinned"));
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.DSActivateForceCheat(2);
            scn.DSInitiateBattle(site);
            assertFalse(query(scn).isTakesNoBattleDamage(scn.gameState(), LS));
            scn.ApplyAdHocModifier(new NoBattleDamageModifier(scn.GetLSCard("effect"), Filters.any, LS));
            assertEquals(id, !id.endsWith("o"), query(scn).isTakesNoBattleDamage(scn.gameState(), LS));
            scn.ApplyAdHocModifier(new NoBattleDamageModifier(scn.GetDSCard("pinned"), Filters.any, DS));
            assertTrue(id, query(scn).isTakesNoBattleDamage(scn.gameState(), DS));
            scn.ApplyAdHocModifier(new NoBattleDamageModifier(scn.GetLSCard("trooper"), Filters.any, LS)); // not an Effect
            assertTrue(id, query(scn).isTakesNoBattleDamage(scn.gameState(), LS));
        }
    }

    // ---- Green Squadron 1 (V), Sim Aloo (V): 2 Force to take or deploy from Reserve Deck

    @Test
    public void GreenSquadronOneFirstSlipMakesOpponentUseTwoForceToSearchAndMayTakeExecutorDown() {
        for (String id : new String[]{"1111_5", "1111_5o"}) {
            var scn = scenario(Map.of("ship", id, "leader", "9_16", "tatooine", "1_127"), Map.of("wrapped", "1108_26", "bounty", "5_113"));
            var wrapped = scn.GetDSCard("wrapped");
            boolean first = id.endsWith("o");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("ship"));
            scn.BoardAsPilot(scn.GetLSCard("ship"), scn.GetLSCard("leader"));
            scn.MoveCardsToDSSideOfTable(wrapped);
            assertFalse(flag(scn, ModifierFlag.LEGACY__RESERVE_DECK_SEARCHES_COST_TWO_FORCE, LS));
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.DrainDSForcePileTo(1);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(id, !first, offered(scn, wrapped, "Take Bounty"));
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(id, !first, offered(scn, scn.GetLSCard("ship"), "Diversionary"));
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.EnsureDSForcePile(3);
            scn.SkipToPhase(Phase.DEPLOY);
            scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("bounty"));
            int force = scn.GetDSForcePileCount();
            scn.DSUseCardAction(wrapped, "Take Bounty");
            for (int i = 0; i < 12 && scn.GetDSCard("bounty").getZone() != Zone.HAND; ++i) {
                if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("bounty"))) scn.DSChooseCard(scn.GetDSCard("bounty")); else pass(scn);
            }
            assertInZone(Zone.HAND, scn.GetDSCard("bounty"));
            assertEquals(id, force - (first ? 2 : 0), scn.GetDSForcePileCount());
        }
    }

    @Test
    public void GreenSquadronOneFirstSlipIsLostAfterABattleEvenWithoutExecutor() {
        for (String id : new String[]{"1111_5", "1111_5o"}) {
            var scn = scenario(Map.of("ship", id, "leader", "9_16", "tatooine", "1_127"), Map.of("tie", "4_172", "vader", "1_168"));
            var ship = scn.GetLSCard("ship");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), ship, scn.GetDSCard("tie"));
            scn.BoardAsPilot(ship, scn.GetLSCard("leader"));
            scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("vader"));
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSActivateForceCheat(2);
            scn.LSInitiateBattle(scn.GetLSCard("tatooine"));
            scn.SkipToDamageSegment(false);
            boolean draw = false;
            for (int i = 0; i < 30 && !draw && scn.GetCurrentPhase() == Phase.BATTLE; ++i) {
                draw = offered(scn, ship, "Draw destiny");
                if (!draw) {
                    if (scn.AwaitingDSBattleDamagePayment()) scn.DSPayRemainingBattleDamageFromReserveDeck();
                    else if (scn.AwaitingLSBattleDamagePayment()) scn.LSPayRemainingBattleDamageFromReserveDeck();
                    else pass(scn);
                }
            }
            assertEquals(id, id.endsWith("o"), draw);
            if (draw) {
                scn.PrepareLSDestiny(6);
                scn.LSUseCardAction(ship, "Draw destiny");
                scn.PassAllResponses();
                assertFalse(ship.getZone().isInPlay());
            }
        }
    }

    @Test
    public void SimAlooFirstSlipPlaysUsedInterruptsForFreeAndMakesOpponentPayToSearch() {
        for (String id : new String[]{"1111_29", "1111_29o"}) {
            var scn = scenario(Map.of("obiwan", "1111_11"), Map.of("sim", id, "glance", "1_266", "monnok", "2_135"));
            var glance = scn.GetDSCard("glance");
            var monnok = scn.GetDSCard("monnok");
            boolean first = id.endsWith("o");
            scn.StartGame();
            assertEquals(id, first ? 0 : 3, scn.GetDSCard("sim").getBlueprint().getInfluence(), 0);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("sim"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"));
            scn.MoveCardsToDSHand(glance, monnok);
            scn.MoveCardsToLSHand(scn.GetLSFiller(1), scn.GetLSFiller(2));
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.DrainDSForcePileTo(0);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(id, first, scn.DSCardPlayAvailable(glance));
            assertFalse(id + " Lost Interrupt", scn.DSCardPlayAvailable(monnok));
            if (first) {
                scn.DSPlayCard(glance);
                scn.PassAllResponsesUntil("hand");
                assertNotEquals(Zone.HAND, glance.getZone());
            }
            else {
                scn.SkipToLSTurn(Phase.CONTROL);
                scn.DrainLSForcePileTo(1);
                scn.SkipToPhase(Phase.DEPLOY);
                assertTrue(offered(scn, scn.GetLSCard("obiwan"), "Take Disarmed"));
            }
        }
        var scn = scenario(Map.of("obiwan", "1111_11"), Map.of("sim", "1111_29o"));
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("sim"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(1);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(offered(scn, scn.GetLSCard("obiwan"), "Take Disarmed"));
    }

    // ---- Obi-Wan Kenobi, Jedi Knight (V)

    @Test
    public void ObiWanFirstSlipDisarmsDuringAMovePhaseAndCancelsADestinyForFree() {
        for (String id : new String[]{"1111_11", "1111_11o"}) {
            var scn = scenario(Map.of("obiwan", id, "saber", "1_155", "disarmed", "1_48"), Map.of("vader", "1_168", "darksaber", "1_314"));
            var obiwan = scn.GetLSCard("obiwan");
            var disarmed = scn.GetLSCard("disarmed");
            var site = scn.GetLSStartingLocation();
            boolean first = id.endsWith("o");
            scn.StartGame();
            assertEquals(id, first ? 6 : 7, obiwan.getBlueprint().getDeployCost(), 0);
            scn.MoveCardsToLocation(site, obiwan, scn.GetDSCard("vader"));
            scn.AttachCardsTo(obiwan, scn.GetLSCard("saber"));
            scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("darksaber"));
            scn.MoveCardsToLSHand(disarmed);
            scn.SkipToLSTurn(Phase.CONTROL);
            assertTrue(id, scn.LSDeployAvailable(disarmed));
            scn.SkipToPhase(Phase.MOVE);
            assertEquals(id, first, scn.LSDeployAvailable(disarmed));

            scn.SkipToDSTurn(Phase.BATTLE);
            scn.DrainLSForcePileTo(0);
            scn.DSActivateForceCheat(2);
            scn.PrepareDSDestiny(5);
            scn.DSInitiateBattle(site);
            scn.SkipToPowerSegment();
            boolean canceled = passUntilOffered(scn, obiwan, "Cancel");
            assertEquals(id, first, canceled); // the bare card needs 1 Force
        }
    }

    // ---- Tusken Breath Mask (V), older slips: ignoring battle damage

    @Test
    public void TuskenBreathMaskOlderSlipsIgnoreBattleDamageDuringTheDamageSegment() {
        for (String id : new String[]{"1108_22o", "1108_22o1"}) {
            var scn = scenario(Map.of("mask", id, "objective", "7_136", "indicator", "1_126", "alien", "1_14"), Map.of("vader", "1_168"));
            var mask = scn.GetLSCard("mask");
            var objective = scn.GetLSCard("objective");
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            objective.setObjectiveDeploymentComplete(true);
            scn.MoveCardsToLSSideOfTable(objective);
            scn.StackCardsFaceDownOn(objective, scn.GetLSCard("indicator"));
            scn.gameState().setObjectivePlayed(LS, objective);
            scn.SkipToLSTurn(Phase.CONTROL);
            var flip = new TopLevelGameTextAction(objective, objective.getCardId());
            flip.appendEffect(new FlipCardEffect(flip, objective));
            scn.carryOutEffectInPhaseActionByPlayer(LS, flip);
            scn.PassAllResponses();
            if (id.endsWith("o")) scn.AttachCardsTo(site, mask); else scn.MoveCardsToLSSideOfTable(mask);
            scn.MoveCardsToLocation(site, scn.GetLSCard("alien"), scn.GetDSCard("vader"));
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.DSActivateForceCheat(2);
            scn.DSInitiateBattle(site);
            assertFalse(id, offered(scn, mask, "Ignore"));
            scn.SkipToDamageSegment(false);
            int damage = scn.GetUnpaidLSBattleDamage();
            assertTrue(id, damage > 0);
            assertTrue(id, passUntilOffered(scn, mask, "Ignore"));
            scn.LSUseCardAction(mask, "Ignore");
            for (int i = 0; i < 6 && scn.IsActiveBattle() && scn.GetUnpaidLSBattleDamage() == damage; ++i)
                pass(scn);
            assertTrue(id, !scn.IsActiveBattle() || scn.GetUnpaidLSBattleDamage() == Math.max(0, damage - 7));
        }
    }

    // ---- Uniqueness as printed on the slips

    @Test
    public void CaneAdissAndQuickDrawAreUnique() {
        var scn = scenario(Map.of("draw", "1109_17", "draw1", "1109_17o"), Map.of("cane", "1108_29", "cane1", "1108_29o"));
        for (var card : new PhysicalCardImpl[]{scn.GetLSCard("draw"), scn.GetLSCard("draw1"), scn.GetDSCard("cane"), scn.GetDSCard("cane1")})
            assertEquals(Uniqueness.UNIQUE, card.getBlueprint().getUniqueness());
    }
}
