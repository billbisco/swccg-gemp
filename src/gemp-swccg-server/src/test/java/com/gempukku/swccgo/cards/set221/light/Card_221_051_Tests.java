package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.common.*;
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

public class Card_221_051_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("battle", "221_51");
                    put("badlands", "221_63"); // Geonosis: Badlands Of N'g'zi
                    put("clone1", "210_9"); // Clone Trooper
                    put("clone2", "210_9");
                    put("padawan", "11_6"); // Obi-Wan Kenobi, Padawan Learner
                    put("jedi", "13_33"); // Obi-Wan Kenobi, Jedi Knight
                    put("yoda", "13_48"); // Yoda, Master Of The Force
                    put("han", "1_11");
                    put("quarters", "5_80"); // Cloud City: Guest Quarters
                    put("trooper1", "1_28");
                    put("trooper2", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("alter", "1_234");
                }},
                30, 30, StartingSetup.LSStartingLocation("5_79"), StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void BattleOfGeonosisStatsAreCorrect() {
        /**
         * Title: Battle Of Geonosis
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, Episode I, Clone Army, Virtual Set 21
         * Set: Virtual Set 21
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("battle").getBlueprint();

        assertEquals("Battle Of Geonosis", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
            add(Icon.CLONE_ARMY);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario StartWithEffect() {
        var scn = Start();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("battle"));
        scn.MoveLocationToTable(scn.GetLSCard("quarters"));
        return scn;
    }

    @Test
    public void BattleOfGeonosisRequiresGeonosisLocation() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("battle"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("battle")));
        scn.MoveLocationToTable(scn.GetLSCard("badlands"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("battle"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("battle"));
    }

    private VirtualTableScenario OpponentInitiatesBattle(String defender) {
        var scn = StartWithEffect();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard(defender), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetLSCard("quarters"), scn.GetLSCard("clone1"), scn.GetLSCard("trooper1"));
        scn.MoveCardsToLSHand(scn.GetLSCard("clone2"), scn.GetLSCard("han"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(8);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSStartingLocation());
        return scn;
    }

    @Test
    public void BattleOfGeonosisMayDeployCloneAsReactOncePerBattle() {
        //test1: a clone, not another character, deploys to the battle with your Padawan; test2: only one 'react' per battle
        var scn = OpponentInitiatesBattle("padawan");
        var battle = scn.GetLSCard("battle");
        PassUntil(scn, VirtualTableScenario.LS, battle, "Deploy a clone");
        assertTrue(scn.LSCardActionAvailable(battle, "Move a clone"));
        scn.LSUseCardAction(battle, "Deploy a clone");
        for (int i = 0; i < 20 && !scn.AwaitingDSWeaponsSegmentActions(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, battle, "clone")); //test2
            Step(scn);
        }
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("clone2")); //test1
        assertInHand(scn.GetLSCard("han"));
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("clone2")));
    }

    @Test
    public void BattleOfGeonosisMayMoveCloneAsReactOncePerBattle() {
        var scn = OpponentInitiatesBattle("jedi");
        var battle = scn.GetLSCard("battle");
        PassUntil(scn, VirtualTableScenario.LS, battle, "Move a clone");
        scn.LSUseCardAction(battle, "Move a clone");
        scn.LSChooseCard(scn.GetLSCard("clone1"));
        for (int i = 0; i < 20 && !scn.AwaitingDSWeaponsSegmentActions(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, battle, "clone"));
            Step(scn);
        }
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("clone1"));
    }

    @Test
    public void BattleOfGeonosisReactNeedsYourJediOrPadawanThere() {
        var scn = OpponentInitiatesBattle("trooper2");
        for (int i = 0; i < 20 && !scn.AwaitingDSWeaponsSegmentActions(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("battle"), "clone"));
            Step(scn);
        }
        assertTrue(scn.IsActiveBattle());
    }

    private float OpponentsTotalBattleDestiny(String... cards) {
        var scn = StartWithEffect();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        for (String card : cards) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard(card));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        scn.PrepareDSDestiny(4);
        for (int i = 0; i < 60 && !scn.IsReachedDamageSegment(); i++) Step(scn);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void BattleOfGeonosisReducesOpponentsTotalBattleDestiny() {
        //opponent's destiny is 4 + 1 (Vader)
        assertEquals(5, OpponentsTotalBattleDestiny("clone1", "han"), 0.001);
        assertEquals(5, OpponentsTotalBattleDestiny("jedi", "han"), 0.001);
        assertEquals(4, OpponentsTotalBattleDestiny("clone1", "padawan"), 0.001);
        assertEquals(3, OpponentsTotalBattleDestiny("clone1", "yoda"), 0.001);
    }

    @Test
    public void BattleOfGeonosisIsImmuneToAlter() {
        var scn = StartWithEffect();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("alter")));
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
