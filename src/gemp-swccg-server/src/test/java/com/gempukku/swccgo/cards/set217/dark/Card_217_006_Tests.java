package com.gempukku.swccgo.cards.set217.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_217_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "9_24");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("needa", "217_6");
                    put("avenger", "4_166"); // Avenger
                    put("destroyer", "1_302");
                    put("dantooine", "1_282");
                    put("apology", "4_137"); // Apology Accepted
                    put("piett", "3_85"); // Captain Piett (Imperial captain)
                    put("tarkin", "1_179");
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CaptainNeedaStatsAreCorrect() {
        /**
         * Title: Captain Needa
         * Side: Dark
         * Type: Imperial
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 3
         * Power: 3
         * Ability: 3
         * Forfeit: 5
         * Icons: Imperial, Dagobah, Pilot, Warrior, Virtual Set 17
         * Keywords: Leader, Captain
         * Set: Virtual Set 17
         * Lore: Able leader and captain of the Avenger. Was given his command by Admiral Ozzel. Treated with suspicion by Darth Vader and the Emperor, who distrust Ozzel's close advisors.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("needa").getBlueprint();

        assertEquals("Captain Needa", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Able leader and captain of the Avenger. Was given his command by Admiral Ozzel. Treated with suspicion by Darth Vader and the Emperor, who distrust Ozzel's close advisors.", card.getLore());
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.DAGOBAH);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.CAPTAIN);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private int PilotBonus(String ship) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard(ship));
        int before = scn.GetPower(scn.GetDSCard(ship));
        scn.BoardAsPilot(scn.GetDSCard(ship), scn.GetDSCard("needa"));
        return scn.GetPower(scn.GetDSCard(ship)) - before;
    }

    @Test
    public void CaptainNeedaAddsTwoToPowerOfAnythingHePilotsThreeIfAvenger() {
        assertEquals(2, PilotBonus("destroyer"));
        assertEquals(3, PilotBonus("avenger"));
    }

    @Test
    public void CaptainNeedaTakesApologyAcceptedIntoHandOncePerGame() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("needa"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("apology"), scn.GetDSCard("storm"));
        scn.DSUseCardAction(scn.GetDSCard("needa"), "Apology Accepted");
        for (int i = 0; i < 10 && !DSMayChoose(scn, "apology"); i++) Step(scn);
        assertTrue(DSOnlySees(scn, "storm"));
        scn.DSChooseCard(scn.GetDSCard("apology"));
        Settle(scn);
        assertInHand(scn.GetDSCard("apology"));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("needa"), "Apology Accepted"));
    }

    @Test
    public void CaptainNeedaIsPlacedOutOfPlayIfJustLost() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("needa"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        for (int i = 0; i < 60 && !scn.DSDecisionAvailable("Choose Force to lose or a card from battle"); i++) Step(scn);
        scn.DSChooseCard(scn.GetDSCard("needa"));
        for (int i = 0; i < 20 && scn.GetDSCard("needa").getZone() != Zone.OUT_OF_PLAY; i++) Step(scn);
        assertEquals(Zone.OUT_OF_PLAY, scn.GetDSCard("needa").getZone());
    }

    private int BattleDestiny(boolean outOfPlay, String character) {
        var scn = Start();
        if (outOfPlay) scn.MoveOutOfPlay(scn.GetDSCard("needa"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(character), scn.GetDSCard("storm"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), character.equals("piett") ? scn.GetDSCard("tarkin") : scn.GetDSCard("piett"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(3);
        return BattleDestinyTotal(scn, VirtualTableScenario.DS);
    }

    @Test
    public void CaptainNeedaWhileOutOfPlayAddsOneToYourTotalBattleDestinyWhereYouHaveImperialCaptain() {
        //test1: with an Imperial captain; test2: he is not out of play; test3: the captain is elsewhere
        assertEquals(3 + 1, BattleDestiny(true, "piett")); //test1
        assertEquals(3, BattleDestiny(false, "piett")); //test2
        assertEquals(3, BattleDestiny(true, "tarkin")); //test3
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private int BattleDestinyTotal(VirtualTableScenario scn, String player) {
        int best = 0;
        for (int i = 0; i < 60 && scn.IsActiveBattle() && !scn.IsReachedDamageSegment(); i++) {
            Step(scn);
            if (scn.IsActiveBattle()) best = Math.max(best, player.equals(VirtualTableScenario.LS) ? scn.GetLSTotalDestiny() : scn.GetDSTotalDestiny());
        }
        return best;
    }

    private void StepTo(VirtualTableScenario scn, String player, Phase phase) {
        for (int i = 0; i < 300 && !(scn.GetCurrentPlayer().equals(player) && scn.GetCurrentPhase() == phase
                && player.equals(scn.GetDecidingPlayer()) && scn.DecisionAvailable(player, " action or Pass")); i++) Step(scn);
        assertEquals(player, scn.GetCurrentPlayer());
        assertEquals(phase, scn.GetCurrentPhase());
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
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("cardId") && scn.GetAwaitingDecisionParams(decider).containsKey("min")
                && !scn.GetADParam(decider, "min")[0].equals("0")) {
            var selectable = scn.GetAwaitingDecisionParams(decider).get("selectable");
            int first = selectable == null ? 0 : List.of(selectable).indexOf("true");
            scn.PlayerDecided(decider, scn.GetADParam(decider, "cardId")[first]);
        } else scn.PlayerPass(decider);
    }
}
