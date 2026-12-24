package com.gempukku.swccgo.cards.set201.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_201_027_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corvette", "1_140");
                    put("xwing", "1_146");
                    put("torpedoes", "1_158"); // Proton Torpedoes
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("wooof", "201_27");
                    put("cruiser", "7_304"); // Jabba's Space Cruiser ([Independent], a cruiser)
                    put("destroyer", "1_302");
                    put("dantooine", "1_282");
                    put("response", "9_121"); // Combat Response
                    put("piett", "3_85");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void WooofStatsAreCorrect() {
        /**
         * Title: Wooof
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Forfeit: 4
         * Icons: Alien, Jabbas Palace, Pilot, Virtual Set 1
         * Keywords: Smuggler
         * Species: Nikto
         * Set: Virtual Set 1
         * Lore: Kadas'sa'Nikto. One of Jabba's best pilots. Often pilots Jabba's space yacht. Smuggler. Prefers to be flying combat starfighters.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("wooof").getBlueprint();

        assertEquals("Wooof", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Kadas'sa'Nikto. One of Jabba's best pilots. Often pilots Jabba's space yacht. Smuggler. Prefers to be flying combat starfighters.", card.getLore());
        assertEquals(Species.NIKTO, card.getSpecies());
        assertEquals(ExpansionSet.SET_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.PILOT);
            add(Icon.VIRTUAL_SET_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Aboard(String ship) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard(ship), scn.GetLSCard("corvette"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetDSCard(ship), scn.GetDSCard("wooof"));
        scn.BoardAsPilot(scn.GetLSCard("corvette"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("xwing"), scn.GetLSCard("torpedoes"));
        return scn;
    }

    @Test
    public void WooofAddsThreeToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("destroyer"));
        int before = scn.GetPower(scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("wooof"));
        assertEquals(before + 3, scn.GetPower(scn.GetDSCard("destroyer")));
    }

    private int OpponentsDestiny(String ship) {
        var scn = Aboard(ship);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSCard("dantooine"));
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(3);
        return BattleDestinyTotal(scn, VirtualTableScenario.LS);
    }

    @Test
    public void WooofAboardPilotedIndependentStarshipSubtractsOneFromOpponentsBattleDestinyDrawsHere() {
        assertEquals(3 - 1, OpponentsDestiny("cruiser"));
        assertEquals(3, OpponentsDestiny("destroyer"));
    }

    private boolean Hit(String ship, int destiny) {
        var scn = Aboard(ship);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("dantooine"));
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("torpedoes"), "Fire");
        Pick(scn, VirtualTableScenario.LS, scn.GetDSCard(ship));
        Settle(scn);
        return scn.GetDSCard(ship).isHit();
    }

    @Test
    public void WooofAboardPilotedIndependentStarshipSubtractsOneFromOpponentsWeaponDestinyDrawsHere() {
        //test1: destiny 6 less 1 does not hit armor 5; test2: destiny 7 less 1 does; test3: no change aboard another starship
        assertFalse(Hit("cruiser", 6)); //test1
        assertTrue(Hit("cruiser", 7)); //test2
        assertTrue(Hit("destroyer", 7)); //test3
    }

    @Test
    public void WooofMayDeployWithAnyCruiserUsingCombatResponse() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("response"));
        scn.MoveCardsToDSHand(scn.GetDSCard("wooof"));
        DSReady(scn, 12);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("cruiser"), scn.GetDSCard("destroyer"));
        scn.DSUseCardAction(scn.GetDSCard("response"));
        for (int i = 0; i < 20 && scn.GetDSCard("cruiser").getZone() != Zone.AT_LOCATION; i++) {
            if (DSMayChoose(scn, "wooof")) scn.DSChooseCard(scn.GetDSCard("wooof"));
            else if (DSMayChoose(scn, "cruiser")) scn.DSChooseCard(scn.GetDSCard("cruiser"));
            else if (DSMayChoose(scn, "dantooine")) scn.DSChooseCard(scn.GetDSCard("dantooine"));
            else Step(scn);
        }
        assertAtLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("cruiser"));
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("cruiser"), scn.GetDSCard("wooof")));
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
    }

    private void Pick(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && !mayChoose(scn, player, card); i++) Step(scn);
        if (player.equals(VirtualTableScenario.LS)) scn.LSChooseCard(card);
        else scn.DSChooseCard(card);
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

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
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
