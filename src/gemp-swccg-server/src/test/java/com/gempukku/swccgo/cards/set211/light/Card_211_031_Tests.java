package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_211_031_Tests {
    /** Quiet Mining Colony with Bespin and a Cloud City battleground site. */
    private static final StartingSetup QUIET_MINING_COLONY = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("colony", "109_4"); // Quiet Mining Colony
                put("bespin", "5_76"); // Bespin
                put("walkway", "5_79"); // Cloud City: Chasm Walkway
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            for (int i = 0; i < 10 && !scn.AwaitingDSActivatePhaseActions(); ++i) {
                if (scn.LSDecisionAvailable("On which side"))
                    scn.LSChoose("Left");
                else
                    scn.PassResponses();
            }
        }
    };

    private VirtualTableScenario GetScenario(StartingSetup lightSideStart) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("eye", "211_31"); // Beldon's Eye & All My Urchins
                    put("outrider", "10_17"); // Outrider
                    put("dash", "10_6"); // Dash Rendar, matching pilot
                    put("karrde", "10_24"); // Talon Karrde
                    put("wildKarrde", "203_21"); // Wild Karrde, a capital starship
                    put("falcon", "1_143"); // Millennium Falcon, not [Independent]
                    put("solo", "15_14"); // Solo
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("executor", "4_167"); // Executor
                    put("tie", "1_304"); // TIE Fighter
                }},
                25, 25,
                lightSideStart, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    private VirtualTableScenario GetScenario() {
        return GetScenario(QUIET_MINING_COLONY);
    }

    @Test
    public void BeldonsEyeAndAllMyUrchinsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("eye").getBlueprint();
        assertEquals("Beldon's Eye & All My Urchins", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle("Alter"));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_11);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** May the pending Light Side choice from a card pile be made with this card? */
    private boolean LSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.LSGetADParamAsList("blueprintId");
        var selectable = scn.LSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    private float DeployCost(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), card);
    }

    private void PlaceEye(VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("eye"));
    }

    @Test
    public void BeldonsEyeAndAllMyUrchinsTakesIndependentStarfighterAndMatchingPilotFromReserveDeck() {
        var scn = GetScenario();
        //test1: only an [Independent] starfighter with a matching pilot, or such a pilot
        //test2: both are taken into hand
        //test3: each is deploy -1 this turn only
        //test4: once per game
        var eye = scn.GetLSCard("eye");
        var outrider = scn.GetLSCard("outrider");
        var dash = scn.GetLSCard("dash");
        PlaceEye(scn);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.MoveCardsToBottomOfLSReserveDeck(outrider, dash, scn.GetLSCard("karrde"), scn.GetLSCard("wildKarrde"), scn.GetLSCard("falcon"), scn.GetLSCard("solo"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSUseCardAction(eye);
        assertTrue(LSMayChoose(scn, outrider)); //test1
        assertTrue(LSMayChoose(scn, dash)); //test1
        assertFalse(LSMayChoose(scn, scn.GetLSCard("falcon"))); //test1
        assertFalse(LSMayChoose(scn, scn.GetLSCard("solo"))); //test1
        assertFalse(LSMayChoose(scn, scn.GetLSCard("karrde"))); //test1
        assertFalse(LSMayChoose(scn, scn.GetLSCard("wildKarrde"))); //test1
        scn.LSChooseCard(outrider);
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(dash))
            scn.LSChooseCard(dash);
        scn.PassAllResponses();
        assertInHand(outrider, dash); //test2
        assertEquals(1, DeployCost(scn, outrider), scn.epsilon); //test3
        assertEquals(2, DeployCost(scn, dash), scn.epsilon); //test3
        scn.SkipToPhase(Phase.DEPLOY);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(2, DeployCost(scn, outrider), scn.epsilon); //test3
        assertEquals(3, DeployCost(scn, dash), scn.epsilon); //test3
        assertFalse(scn.LSCardActionAvailable(eye)); //test4
    }

    @Test
    public void BeldonsEyeAndAllMyUrchinsRevealsPairFromHandWithoutSearchingReserveDeck() {
        var scn = GetScenario();
        var eye = scn.GetLSCard("eye");
        var outrider = scn.GetLSCard("outrider");
        var dash = scn.GetLSCard("dash");
        PlaceEye(scn);
        scn.MoveCardsToLSHand(outrider, dash);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(eye);
        scn.LSExpectDecision("Do you want to search Reserve Deck as well?");
        scn.LSChooseNo();
        scn.LSChooseCard(outrider);
        scn.LSChooseCard(dash);
        scn.PassAllResponses();
        assertInHand(outrider, dash);
        assertEquals(1, DeployCost(scn, outrider), scn.epsilon);
        assertEquals(2, DeployCost(scn, dash), scn.epsilon);
    }

    @Test
    public void BeldonsEyeAndAllMyUrchinsTakesStarfighterFromReserveDeckForPilotInHand() {
        var scn = GetScenario();
        var outrider = scn.GetLSCard("outrider");
        var dash = scn.GetLSCard("dash");
        PlaceEye(scn);
        scn.MoveCardsToLSHand(dash);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.MoveCardsToBottomOfLSReserveDeck(outrider);
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("eye"));
        scn.LSChooseCard(outrider);
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(dash))
            scn.LSChooseCard(dash);
        scn.PassAllResponses();
        assertInHand(outrider, dash);
        assertEquals(1, DeployCost(scn, outrider), scn.epsilon);
        assertEquals(2, DeployCost(scn, dash), scn.epsilon);
    }

    @Test
    public void BeldonsEyeAndAllMyUrchinsNeedsQuietMiningColonyForStarfighter() {
        var scn = GetScenario(StartingSetup.DefaultLSGroundLocation);
        PlaceEye(scn);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("eye")));
    }

    /** The given player initiates a battle at Bespin between Light Side's X-wing and this Dark Side starship. */
    private void InitiateBattleAtBespin(VirtualTableScenario scn, String player, String starship) {
        var bespin = scn.GetLSCard("bespin");
        PlaceEye(scn);
        scn.MoveCardsToLocation(bespin, scn.GetDSCard(starship), scn.GetLSCard("xwing"));
        if (player.equals(scn.LS))
            scn.SkipToLSTurn(Phase.CONTROL);
        else
            scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureForcePile(player, 3);
        scn.SkipToPhase(Phase.BATTLE);
    }

    private boolean MayCancelBattle(VirtualTableScenario scn, String player) {
        var bespin = scn.GetLSCard("bespin");
        if (player.equals(scn.LS))
            scn.LSUseCardAction(bespin, "Initiate battle");
        else
            scn.DSUseCardAction(bespin, "Initiate battle");
        scn.PassForceUseResponses();
        if (scn.DSAnyDecisionsAvailable())
            scn.DSPass();
        scn.LSExpectDecision("Optional responses");
        return scn.LSCardActionAvailable(scn.GetLSCard("eye"));
    }

    @Test
    public void BeldonsEyeAndAllMyUrchinsCancelsOpponentsBattleAtBespinWithExecutorOncePerGame() {
        var scn = GetScenario();
        InitiateBattleAtBespin(scn, scn.DS, "executor");
        assertTrue(MayCancelBattle(scn, scn.DS));
        scn.LSUseCardAction(scn.GetLSCard("eye"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(MayCancelBattle(scn, scn.LS));
    }

    @Test
    public void BeldonsEyeAndAllMyUrchinsCancelsYourOwnBattleAtBespinWithExecutor() {
        var scn = GetScenario();
        InitiateBattleAtBespin(scn, scn.LS, "executor");
        assertTrue(MayCancelBattle(scn, scn.LS));
        scn.LSUseCardAction(scn.GetLSCard("eye"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void BeldonsEyeAndAllMyUrchinsDoesNotCancelBattleAtBespinWithoutExecutor() {
        var scn = GetScenario();
        InitiateBattleAtBespin(scn, scn.DS, "tie");
        assertFalse(MayCancelBattle(scn, scn.DS));
    }

    @Test
    public void BeldonsEyeAndAllMyUrchinsLetsOpponentUseFifteenForceToKeepBattle() {
        var scn = GetScenario();
        InitiateBattleAtBespin(scn, scn.DS, "executor");
        scn.EnsureDSForcePile(16);
        assertTrue(MayCancelBattle(scn, scn.DS));
        int force = scn.GetDSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("eye"));
        scn.PassAllResponsesUntil("15");
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(force - 15, scn.GetDSForcePileCount());
        assertTrue(scn.IsActiveBattle());
    }

    @Test
    public void BeldonsEyeAndAllMyUrchinsCancelsBattleWhenOpponentDeclinesToUseFifteenForce() {
        var scn = GetScenario();
        InitiateBattleAtBespin(scn, scn.DS, "executor");
        scn.EnsureDSForcePile(16);
        assertTrue(MayCancelBattle(scn, scn.DS));
        int force = scn.GetDSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("eye"));
        scn.PassAllResponsesUntil("15");
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        assertFalse(scn.IsActiveBattle());
    }
}
