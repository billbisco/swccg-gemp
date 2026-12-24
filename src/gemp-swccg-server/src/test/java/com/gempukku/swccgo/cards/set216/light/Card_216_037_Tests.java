package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_216_037_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quigon", "216_37");
                    put("communing", "216_24"); // Communing
                    put("avar", "224_18"); // Jedi Marshal Avar Kriss (Jedi, no Jedi Council member)
                    put("plo", "1116_35"); // Plo Koon (Jedi Council member)
                    put("trooper", "1_28"); // (Rebel)
                    put("figrin", "1_9"); // (alien)
                    put("kenobi", "216_36"); // Master Kenobi
                    put("momaw", "1_20");
                }},
                new HashMap<>() {{
                    put("storm", "1_194");
                    put("malgus", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void MasterQuiGonJinnAnOldFriendStatsAreCorrect() {
        /**
         * Title: Master Qui-Gon Jinn, An Old Friend
         * Side: Light
         * Type: Jedi Master
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 7
         * Power: 6
         * Ability: 7
         * Forfeit: 8
         * Icons: Jedi Master, Episode I, Warrior, Virtual Set 16
         * Persona: Quigon
         * Set: Virtual Set 16
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("quigon").getBlueprint();

        assertEquals("Master Qui-Gon Jinn, An Old Friend", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(7, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        assertTrue(card.hasPersona(Persona.QUIGON));
        assertEquals(ExpansionSet.SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JEDI_MASTER);
            add(Icon.EPISODE_I);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_16);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Table(boolean communing, String... others) {
        var scn = Start();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("communing"));
        if (communing) scn.StackCardsOn(scn.GetLSCard("communing"), scn.GetLSCard("quigon"));
        for (String other : others) scn.StackCardsOn(scn.GetLSCard("communing"), scn.GetLSCard(other));
        return scn;
    }

    @Test
    public void MasterQuiGonJinnAnOldFriendWhileCommuningStopsYouDeployingRebelsAndJediExceptJediCouncilMembers() {
        for (boolean communing : new boolean[]{true, false}) {
            var scn = Table(communing);
            scn.MoveCardsToHand(scn.GetLSCard("avar"), scn.GetLSCard("plo"), scn.GetLSCard("trooper"), scn.GetLSCard("figrin"));
            LSReady(scn, 10);
            assertTrue(scn.LSDeployAvailable(scn.GetLSCard("plo")));
            assertTrue(scn.LSDeployAvailable(scn.GetLSCard("figrin")));
            assertEquals(!communing, scn.LSDeployAvailable(scn.GetLSCard("avar")));
            assertEquals(!communing, scn.LSDeployAvailable(scn.GetLSCard("trooper")));
        }
    }

    @Test
    public void MasterQuiGonJinnAnOldFriendWhileCommuningAddsOneToDestinyOfJedi() {
        for (boolean communing : new boolean[]{true, false}) {
            var scn = Table(communing);
            assertEquals(communing ? 3 : 2, scn.GetDestiny(scn.GetLSCard("avar")));
            assertEquals(1, scn.GetDestiny(scn.GetLSCard("trooper")));
        }
    }

    private int TotalPower(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("figrin"), scn.GetDSCard("storm"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        assertEquals(1, scn.GetDSTotalPower());
        return scn.GetLSTotalPower();
    }

    @Test
    public void MasterQuiGonJinnAnOldFriendAddsOneToYourTotalPowerInBattlesForEachJediCommuning() {
        assertEquals(1, TotalPower(Table(false)));
        assertEquals(1 + 1, TotalPower(Table(true)));
        assertEquals(1 + 2, TotalPower(Table(true, "kenobi")));
    }

    @Test
    public void MasterQuiGonJinnAnOldFriendCountsOnlyJediForTotalPower() {
        assertEquals(1 + 1, TotalPower(Table(true, "momaw")));
    }

    @Test
    public void MasterQuiGonJinnAnOldFriendPlacesCardFromHandOnUsedPileToDrawTopCardOfForcePileOncePerTurn() {
        //test1: card placed; test2: top card of Force Pile drawn; test3: once per turn; test4: in opponent's turn too
        var scn = Table(true);
        scn.MoveCardsToHand(scn.GetLSCard("figrin"), scn.GetLSCard("trooper"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(2);
        scn.MoveCardsToTopOfLSForcePile(scn.GetLSCard("plo"));
        scn.LSUseCardAction(scn.GetLSCard("quigon"), "Place card from hand");
        scn.LSChooseCard(scn.GetLSCard("figrin"));
        Settle(scn);
        assertInZone(Zone.USED_PILE, scn.GetLSCard("figrin")); //test1
        assertInHand(scn.GetLSCard("plo")); //test2
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("quigon"), "Place card from hand")); //test3
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        scn.LSActivateForceCheat(1);
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("quigon"), "Place card from hand")); //test4
    }

    @Test
    public void MasterQuiGonJinnAnOldFriendNeedsCardInHandAndForcePileAndCommuning() {
        for (String missing : List.of("hand", "force", "communing")) {
            var scn = Table(!missing.equals("communing"));
            if (!missing.equals("hand")) scn.MoveCardsToHand(scn.GetLSCard("figrin"));
            StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
            if (missing.equals("hand")) for (PhysicalCard card : List.copyOf(scn.GetLSHand())) scn.MoveCardsToTopOfLSReserveDeck((PhysicalCardImpl) card);
            if (missing.equals("force")) scn.DrainLSForcePileTo(0);
            else scn.LSActivateForceCheat(2);
            scn.LSPass();
            scn.DSPass();
            StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
            assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("quigon"), "Place card from hand"));
        }
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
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
