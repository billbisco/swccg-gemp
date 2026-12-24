package com.gempukku.swccgo.cards.set202.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_202_010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17"); // Leia Organa (spy, ability 3)
                    put("han", "1_11"); // Han Solo (no spy, ability 3)
                }},
                new HashMap<>() {{
                    put("nevar", "202_10");
                    put("walker", "104_5"); // Imperial Walker (permanent pilot, power 4)
                    put("blizzard2", "3_155"); // Blizzard 2
                    put("trample", "3_138"); // Trample
                    put("perimeter", "3_144"); // Hoth: Defensive Perimeter
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void GeneralNevarStatsAreCorrect() {
        /**
         * Title: General Nevar
         * Side: Dark
         * Type: Imperial
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 3
         * Power: 3
         * Ability: 2
         * Forfeit: 4
         * Icons: Imperial, Pilot, Warrior, Virtual Set 2
         * Keywords: General, Leader
         * Set: Virtual Set 2
         * Lore: ISB leader.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("nevar").getBlueprint();

        assertEquals("General Nevar", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("ISB leader.", card.getLore());
        assertEquals(ExpansionSet.SET_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_2);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GENERAL);
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void GeneralNevarAddsTwoToPowerOfWhatHePilotsOrThreeToBlizzardTwo() {
        for (String vehicle : List.of("walker", "blizzard2")) {
            var scn = Start();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(vehicle));
            int power = scn.GetPower(scn.GetDSCard(vehicle));
            scn.BoardAsPilot(scn.GetDSCard(vehicle), scn.GetDSCard("nevar"));
            assertEquals(power + (vehicle.equals("blizzard2") ? 3 : 2), scn.GetPower(scn.GetDSCard(vehicle)));
        }
        assertTrue(Start().IsMatchingPilot(Start().GetDSCard("blizzard2"), Start().GetDSCard("nevar")));
    }

    private int Cost(boolean hoth) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("perimeter"));
        scn.MoveCardsToDSHand(scn.GetDSCard("nevar"));
        DSReady(scn, 5);
        return DSPays(scn, "nevar", hoth ? scn.GetDSCard("perimeter") : scn.GetDSStartingLocation());
    }

    @Test
    public void GeneralNevarDeploysMinusOneToHoth() {
        assertEquals(2, Cost(true));
        assertEquals(3, Cost(false));
    }

    private VirtualTableScenario Deploy() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("nevar"));
        DSReady(scn, 5);
        scn.DSDeployCard(scn.GetDSCard("nevar"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("nevar"), "Peek");
        return scn;
    }

    @Test
    public void GeneralNevarPeeksAtTopCardOfAnyReserveDeckWhenDeployed() {
        //test1: either Reserve Deck; test2: one card, the top one
        var scn = Deploy();
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("han"));
        scn.DSUseCardAction(scn.GetDSCard("nevar"), "Peek");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetTopOfDSReserveDeck(), scn.GetTopOfLSReserveDeck())); //test1
        scn.DSChooseCard(scn.GetTopOfLSReserveDeck());
        scn.PassAllResponses();
        assertEquals(List.of(scn.GetLSCard("han").getBlueprintId(true)), scn.DSGetBPChoices()); //test2
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        assertEquals(scn.GetLSCard("han"), scn.GetTopOfLSReserveDeck());
    }

    @Test
    public void GeneralNevarMayDeclineToPeek() {
        var scn = Deploy();
        scn.DSPass();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
    }

    private boolean TrampledWithDestinyThree(String target, boolean nevarHere) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("walker"), scn.GetLSCard(target));
        scn.MoveCardsToLocation(nevarHere ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("nevar"));
        scn.MoveCardsToDSHand(scn.GetDSCard("trample"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("trample"));
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PrepareDSDestiny(3);
        for (int i = 0; i < 20 && !scn.AwaitingLSControlPhaseActions(); i++) Step(scn);
        assertInZone(Zone.USED_PILE, scn.GetDSCard("trample"));
        return scn.GetLSLostPile().contains(scn.GetLSCard(target));
    }

    @Test
    public void GeneralNevarAddsOneToTrampleDestinyAgainstSpyHere() {
        //test1: spy with Nevar here: 3 + 1 > 3; test2: Nevar elsewhere; test3: no spy
        assertTrue(TrampledWithDestinyThree("leia", true)); //test1
        assertFalse(TrampledWithDestinyThree("leia", false)); //test2
        assertFalse(TrampledWithDestinyThree("han", true)); //test3
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private int DSPays(VirtualTableScenario scn, String card, PhysicalCardImpl target) {
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard(card));
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        return force - scn.GetDSForcePileCount();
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
