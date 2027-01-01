package com.gempukku.swccgo.cards.set222.light;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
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
import static org.junit.Assert.assertTrue;

public class Card_222_019_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("delta", "222_19");
                    put("speeder", "3_69");
                    put("speeder2", "3_69");
                    put("speeder3", "3_69");
                    put("perimeter", "3_56");
                    put("ridge", "3_62");
                    put("trench", "3_63");
                    put("floater", "1_151");
                    put("driver", "1_28");
                    put("rebel", "1_28");
                }},
                new HashMap<>()
                {{
                    put("crash", "3_120");
                    put("tactics", "8_145");
                    put("walker", "3_155");
                    put("barrier", "1_249");
                    put("trooper", "1_194");
                    put("car", "5_178");
                    put("vader", "1_168");
                }},
                10,
                10,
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
    public void AttackPatternDeltaStatsAndKeywordsAreCorrect() {
        /**
         * Title: Attack Pattern Delta
         * Side: Light
         * Type: Interrupt
         * Subtype: Used or Lost Interrupt
         * Uniqueness: Unrestricted
         * Destiny: 3
         * Lore: Snowspeeder attack plan devised by Commander Skywalker and Rebel tactician Beryl Chifonage. Single-file formation protects the squadron as the leader draws fire.
         * Game Text: USED: Cancel Crash Landing or High-speed Tactics. LOST: Target a T-47. For remainder of turn,
         *              target is maneuver +1 and immune to attrition. OR If you occupy three Hoth battlegrounds with
         *              T-47s, cancel a non-[Immune to Sense] Interrupt just played.
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("delta").getBlueprint();

        assertEquals("Attack Pattern Delta", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.INTERRUPT, card.getCardCategory());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_22);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void AttackPatternDeltaLostMakesSnowspeederManeuverPlusOneAndImmuneToAttrition() {
        var scn = GetScenario();

        var delta = scn.GetLSCard("delta");
        var speeder = scn.GetLSCard("speeder");
        var speeder2 = scn.GetLSCard("speeder2");
        var floater = scn.GetLSCard("floater");
        var perimeter = scn.GetLSCard("perimeter");

        scn.StartGame();

        scn.MoveLocationToTable(perimeter);
        scn.MoveCardsToLocation(perimeter, speeder, speeder2, floater);
        scn.MoveCardsToLSHand(delta);
        scn.SkipToLSTurn(Phase.CONTROL);
        int maneuver = scn.GetManeuver(speeder);
        scn.LSPlayCard(delta, "T-47");
        assertTrue(scn.LSHasCardChoicesAvailable(speeder, speeder2));
        assertFalse(scn.LSHasCardChoiceAvailable(floater));
        scn.LSChooseCard(speeder);
        scn.PassAllResponses();
        assertEquals(maneuver + 1, scn.GetManeuver(speeder));
        assertEquals(Float.MAX_VALUE, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), speeder), scn.epsilon);
        assertEquals(maneuver, scn.GetManeuver(speeder2));
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), speeder2), scn.epsilon);
        assertInZone(Zone.LOST_PILE, delta);
        scn.SkipToDSTurn();
        assertEquals(maneuver, scn.GetManeuver(speeder));
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), speeder), scn.epsilon);
    }

    @Test
    public void AttackPatternDeltaLostCancelsInterruptWhileOccupyingThreeHothBattlegroundsWithSnowspeeders() {
        var scn = GetScenario();

        var delta = scn.GetLSCard("delta");
        var speeder = scn.GetLSCard("speeder");
        var speeder2 = scn.GetLSCard("speeder2");
        var speeder3 = scn.GetLSCard("speeder3");
        var perimeter = scn.GetLSCard("perimeter");
        var ridge = scn.GetLSCard("ridge");
        var trench = scn.GetLSCard("trench");
        var rebel = scn.GetLSCard("rebel");
        var barrier = scn.GetDSCard("barrier");

        scn.StartGame();

        scn.MoveLocationToTable(perimeter);
        scn.MoveLocationToTable(ridge);
        scn.MoveLocationToTable(trench);
        scn.MoveCardsToLocation(perimeter, speeder);
        scn.MoveCardsToLocation(ridge, speeder2);
        scn.MoveCardsToLocation(trench, speeder3);
        scn.MoveCardsToLSHand(delta, rebel);
        scn.MoveCardsToDSHand(barrier);
        scn.LSActivateForceCheat(4);
        scn.DSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(rebel);
        scn.LSChooseCard(scn.GetLSCard("starting-location"));
        scn.PassForceUseResponses();
        scn.PassResponses("Deploying");
        scn.DSPlayCard(barrier);
        scn.PassForceUseResponses();
        scn.LSPlayCard(delta);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, barrier, delta);
    }

    @Test
    public void AttackPatternDeltaDoesNotCancelInterruptWithTwoSnowspeederBattlegrounds() {
        var scn = GetScenario();

        var delta = scn.GetLSCard("delta");
        var speeder = scn.GetLSCard("speeder");
        var speeder2 = scn.GetLSCard("speeder2");
        var perimeter = scn.GetLSCard("perimeter");
        var ridge = scn.GetLSCard("ridge");
        var trench = scn.GetLSCard("trench");
        var rebel = scn.GetLSCard("rebel");
        var driver = scn.GetLSCard("driver");
        var barrier = scn.GetDSCard("barrier");

        scn.StartGame();

        scn.MoveLocationToTable(perimeter);
        scn.MoveLocationToTable(ridge);
        scn.MoveLocationToTable(trench);
        scn.MoveCardsToLocation(perimeter, speeder);
        scn.MoveCardsToLocation(ridge, speeder2);
        scn.MoveCardsToLocation(trench, driver);
        scn.MoveCardsToLSHand(delta, rebel);
        scn.MoveCardsToDSHand(barrier);
        scn.LSActivateForceCheat(4);
        scn.DSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(rebel);
        scn.LSChooseCard(scn.GetLSCard("starting-location"));
        scn.PassForceUseResponses();
        scn.PassResponses("Deploying");
        scn.DSPlayCard(barrier);
        PassAllResponsesNeverOffering(scn, delta);
        assertInHand(delta);
        assertInZone(Zone.USED_PILE, barrier);
    }

    @Test
    public void AttackPatternDeltaUsedCancelsHighSpeedTactics() {
        var scn = GetScenario();

        var delta = scn.GetLSCard("delta");
        var speeder = scn.GetLSCard("speeder");
        var perimeter = scn.GetLSCard("perimeter");
        var tactics = scn.GetDSCard("tactics");
        var car = scn.GetDSCard("car");

        scn.StartGame();

        scn.MoveLocationToTable(perimeter);
        scn.MoveCardsToLocation(perimeter, speeder, car);
        scn.MoveCardsToLSHand(delta);
        scn.MoveCardsToDSHand(tactics);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(tactics);
        scn.DSChooseCard(car);
        scn.DSChooseCard(speeder);
        scn.LSPlayCard(delta);
        scn.PassAllResponses();
        assertAtLocation(perimeter, speeder);
        assertInZone(Zone.USED_PILE, delta);
        assertInZone(Zone.LOST_PILE, tactics);
    }

    @Test
    public void AttackPatternDeltaUsedCancelsCrashLanding() {
        var scn = GetScenario();

        var delta = scn.GetLSCard("delta");
        var speeder = scn.GetLSCard("speeder");
        var perimeter = scn.GetLSCard("perimeter");
        var crash = scn.GetDSCard("crash");
        var walker = scn.GetDSCard("walker");

        scn.StartGame();

        scn.MoveLocationToTable(perimeter);
        scn.MoveCardsToLocation(perimeter, speeder, walker);
        scn.MoveCardsToLSHand(delta);
        scn.MoveCardsToDSHand(crash);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(crash);
        scn.DSChooseCard(walker);
        scn.DSChooseCard(speeder);
        scn.PassForceUseResponses();
        scn.LSPlayCard(delta);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, crash);
        assertInZone(Zone.USED_PILE, delta);
    }

    /** Passes every optional response and checks that none of them offered the given card. */
    private void PassAllResponsesNeverOffering(VirtualTableScenario scn, PhysicalCardImpl card) {
        while (scn.GetCurrentDecision().getText().toLowerCase().contains("optional response")) {
            var offered = scn.GetADParamAsList(scn.GetDecidingPlayer(), "cardId");
            assertFalse(offered != null && offered.contains(String.valueOf(card.getCardId())));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }
}
