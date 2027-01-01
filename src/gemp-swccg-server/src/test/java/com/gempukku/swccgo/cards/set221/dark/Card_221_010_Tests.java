package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_221_010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("stardust", "209_18");
                    put("tapes", "203_14"); // Stolen Data Tapes
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("trench", "3_63"); // Hoth: Snow Trench (2nd Marker)
                    put("perimeter", "3_56"); // Hoth: Defensive Perimeter (3rd Marker)
                }},
                new HashMap<>() {{
                    put("terrik", "221_10");
                    put("st1", "1_194");
                    put("st2", "1_194");
                    put("st3", "1_194");
                    put("motti", "1_164");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CaptainModTerrikStatsAreCorrect() {
        /**
         * Title: Captain Mod Terrik
         * Side: Dark
         * Type: Imperial
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Armor: 4
         * Forfeit: 4
         * Icons: Imperial, Warrior, Virtual Set 21
         * Keywords: Sandtrooper, Leader, Captain
         * Set: Virtual Set 21
         * Lore: Captain Mod Terrik, a typical officer of the Desert Sands sandtrooper unit. Fearless and highly motivated. Willing to sacrifice as many troops as necessary. Leader.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("terrik").getBlueprint();

        assertEquals("Captain Mod Terrik", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Captain Mod Terrik, a typical officer of the Desert Sands sandtrooper unit. Fearless and highly motivated. Willing to sacrifice as many troops as necessary. Leader.", card.getLore());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SANDTROOPER);
            add(Keyword.LEADER);
            add(Keyword.CAPTAIN);
        }});
    }

    private VirtualTableScenario Start(String... withTerrik) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("trench"));
        scn.MoveLocationToTable(scn.GetLSCard("perimeter"));
        scn.MoveCardsToLocation(scn.GetLSCard("trench"), scn.GetDSCard("terrik"));
        for (String card : withTerrik) scn.MoveCardsToLocation(scn.GetLSCard("trench"), scn.GetDSCard(card));
        return scn;
    }

    @Test
    public void CaptainModTerrikIsPowerPlusOneIfStardustOrStolenDataTapesOnTable() {
        for (String effect : new String[]{"stardust", "tapes"}) {
            var scn = Start();
            assertEquals(2, scn.GetPower(scn.GetDSCard("terrik")), scn.epsilon);
            scn.AttachCardsTo(scn.GetLSStartingLocation(), scn.GetLSCard(effect));
            assertEquals(3, scn.GetPower(scn.GetDSCard("terrik")), scn.epsilon);
        }
    }

    private int AttritionAgainstOpponent(String... withTerrik) {
        var scn = Start(withTerrik);
        scn.MoveCardsToLocation(scn.GetLSCard("trench"), scn.GetLSCard("luke"), scn.GetLSCard("leia"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("trench"));
        for (int i = 0; i < 60 && !scn.IsReachedDamageSegment(); i++) {
            if (scn.GetDecidingPlayer().equals(VirtualTableScenario.DS)) scn.PrepareDSDestiny(3);
            Step(scn);
        }
        return scn.GetUnpaidLSAttrition();
    }

    @Test
    public void CaptainModTerrikAddsOneToAttritionWhileWithAnotherTrooper() {
        //ability 4 both times; Motti is no trooper
        assertEquals(4, AttritionAgainstOpponent("st1", "st2"));
        assertEquals(3, AttritionAgainstOpponent("motti"));
    }

    private VirtualTableScenario MoveTerrik(String... withTerrik) {
        var scn = Start(withTerrik);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSMoveCard(scn.GetDSCard("terrik"), scn.GetLSCard("perimeter"));
        return scn;
    }

    @Test
    public void CaptainModTerrikMovesWithSquadOfUpToTwoStormtroopersForOneForce() {
        var scn = MoveTerrik("st1", "st2", "st3", "motti");
        int force = scn.GetDSForcePileCount();
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("terrik"), "squad");
        scn.DSUseCardAction(scn.GetDSCard("terrik"), "squad");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("st1"), scn.GetDSCard("st2"), scn.GetDSCard("st3")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("motti")));
        assertEquals(2, scn.DSGetChoiceMax());
        scn.DSChooseCards(scn.GetDSCard("st1"), scn.GetDSCard("st2"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("perimeter"), scn.GetDSCard("terrik"), scn.GetDSCard("st1"), scn.GetDSCard("st2"));
        assertAtLocation(scn.GetLSCard("trench"), scn.GetDSCard("st3"), scn.GetDSCard("motti"));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void CaptainModTerrikMayMoveAlone() {
        var scn = MoveTerrik("st1");
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("terrik"), "squad");
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("perimeter"), scn.GetDSCard("terrik"));
        assertAtLocation(scn.GetLSCard("trench"), scn.GetDSCard("st1"));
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
