package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_211_051_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("projection", "211_51");
                    put("jediLuke", "210_20"); // Luke Skywalker, The Last Jedi ([Episode VII])
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28");
                    put("han", "1_11");
                    put("leia", "1_17");
                    put("chewie", "2_3");
                }},
                new HashMap<>() {{
                    put("st1", "1_194");
                    put("vader", "1_168");
                    put("third", "1_293");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ForceProjectionStatsAreCorrect() {
        /**
         * Title: Force Projection
         * Side: Light
         * Type: Interrupt
         * Subtype: USED_OR_LOST
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Interrupt, Episode Vii, Virtual Set 11
         * Set: Virtual Set 11
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("projection").getBlueprint();

        assertEquals("Force Projection", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_11);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Setup(String luke) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("third"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard(luke), scn.GetLSCard("leia"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.GetLSCard("chewie"), scn.GetDSCard("st1"));
        scn.MoveCardsToLSHand(scn.GetLSCard("projection"));
        return scn;
    }

    @Test
    public void ForceProjectionMakesAllYourCharactersAtOneOtherSiteDefenseValueFiveThisTurn() {
        //test1: every character of yours there; test2: not opponent's, not those with Luke; test3: only this turn; test4: Used
        var scn = Setup("jediLuke");
        int leia = scn.GetDefense(scn.GetLSCard("leia"));
        int trooper = scn.GetDefense(scn.GetLSCard("trooper"));
        int st1 = scn.GetDefense(scn.GetDSCard("st1"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("projection"));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertEquals(5, scn.GetDefense(scn.GetLSCard("trooper"))); //test1
        assertEquals(5, scn.GetDefense(scn.GetLSCard("chewie")));
        assertEquals(st1, scn.GetDefense(scn.GetDSCard("st1"))); //test2
        assertEquals(leia, scn.GetDefense(scn.GetLSCard("leia")));
        assertEquals(Zone.TOP_OF_USED_PILE, scn.GetLSCard("projection").getZone()); //test4
        scn.SkipToDSTurn();
        assertEquals(trooper, scn.GetDefense(scn.GetLSCard("trooper"))); //test3
    }

    @Test
    public void ForceProjectionAffectsOnlyTheCharactersItTargeted() {
        //test1: a character that arrives later is not affected; test2: a target keeps defense value 5 after moving
        var scn = Setup("jediLuke");
        int han = scn.GetLSCard("han").getBlueprint().getAbility().intValue();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("projection"));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"));
        assertEquals(han, scn.GetDefense(scn.GetLSCard("han"))); //test1
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.MOVE);
        scn.LSMoveCard(scn.GetLSCard("trooper"), scn.GetDSCard("third"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("third"), scn.GetLSCard("trooper"));
        assertEquals(5, scn.GetDefense(scn.GetLSCard("trooper"))); //test2
    }

    @Test
    public void ForceProjectionNeedsEpisodeVIILukeAtSite() {
        var scn = Setup("luke");
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("projection")));
    }

    @Test
    public void ForceProjectionNeedsYourCharacterAtAnotherSite() {
        var scn = Setup("jediLuke");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("trooper"), scn.GetLSCard("chewie"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("projection")));
    }

    private VirtualTableScenario VaderBattles(boolean lukeOutOfPlay) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("trooper"), scn.GetLSCard("han"), scn.GetDSCard("vader"));
        if (lukeOutOfPlay) scn.MoveOutOfPlay(scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("projection"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        return scn;
    }

    private int DarkTotalBattleDestiny(boolean play) {
        var scn = VaderBattles(true);
        scn.PrepareDSDestiny(6);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("projection"), "Draw destiny");
        if (play) {
            scn.PrepareLSDestiny(4);
            scn.LSPlayCard(scn.GetLSCard("projection"), "Draw destiny");
            for (int i = 0; i < 20 && scn.GetLSCard("projection").getZone() != Zone.TOP_OF_LOST_PILE; i++) Step(scn);
        }
        for (int i = 0; i < 40 && !scn.AwaitingLSBattleDamagePayment(); i++) Step(scn);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void ForceProjectionSubtractsDrawnDestinyFromOpponentsTotalBattleDestinyIfLukeOutOfPlay() {
        assertEquals(DarkTotalBattleDestiny(false) - 4, DarkTotalBattleDestiny(true));
    }

    @Test
    public void ForceProjectionMayNotSubtractIfLukeNotOutOfPlay() {
        var scn = VaderBattles(false);
        for (int i = 0; i < 80 && scn.IsActiveBattle(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("projection"), "Draw destiny"));
            Step(scn);
        }
        assertFalse(scn.IsActiveBattle());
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
        else if (prompt.startsWith("Choose card to put on Lost Pile")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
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
