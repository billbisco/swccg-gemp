package com.gempukku.swccgo.cards.set206.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_206_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("boba", "206_9");
                    put("slave", "5_177"); // Slave I
                    put("destroyer", "1_302");
                    put("vader", "1_168");
                    put("ponda", "1_190");
                    put("storm", "1_194");
                    put("dantooine", "1_282");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void BobaFettStatsAreCorrect() {
        /**
         * Title: Boba Fett
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 4
         * Power: 4
         * Ability: 3
         * Armor: 5
         * Forfeit: 6
         * Icons: Alien, Cloud City, Pilot, Warrior, Virtual Set 6
         * Keywords: Bounty Hunter
         * Persona: Boba Fett
         * Set: Virtual Set 6
         * Lore: Feared bounty hunter. Collected bounties on Solo from both the Empire and Jabba the Hutt. Took exquisite pleasure in using Solo's friend to capture him.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("boba").getBlueprint();

        assertEquals("Boba Fett", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals("Feared bounty hunter. Collected bounties on Solo from both the Empire and Jabba the Hutt. Took exquisite pleasure in using Solo's friend to capture him.", card.getLore());
        assertTrue(card.hasPersona(Persona.BOBA_FETT));
        assertEquals(ExpansionSet.SET_6, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.CLOUD_CITY);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private int DeployCostAboard(String ship) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard(ship));
        scn.MoveCardsToDSHand(scn.GetDSCard("boba"));
        DSReady(scn, 6);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("boba"));
        scn.DSChooseCard(scn.GetDSCard(ship));
        Settle(scn);
        assertTrue(scn.IsAboard(scn.GetDSCard(ship), scn.GetDSCard("boba")));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void BobaFettDeploysForOneLessAboardSlaveI() {
        assertEquals(4 - 1, DeployCostAboard("slave"));
        assertEquals(4, DeployCostAboard("destroyer"));
    }

    @Test
    public void BobaFettAddsThreeToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("slave"));
        scn.BoardAsPilot(scn.GetDSCard("slave"), scn.GetDSCard("boba"));
        assertEquals(4 + 3, scn.GetPower(scn.GetDSCard("slave")));
    }

    private int BattleDestinies(String with, String ship) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        var at = ship == null ? scn.GetDSStartingLocation() : scn.GetDSCard("dantooine");
        if (ship == null) scn.MoveCardsToLocation(at, scn.GetDSCard("boba"), scn.GetLSCard("luke"));
        else {
            scn.MoveCardsToLocation(at, scn.GetDSCard(ship), scn.GetLSCard("xwing"));
            scn.BoardAsPilot(scn.GetDSCard(ship), scn.GetDSCard("boba"));
        }
        scn.MoveCardsToLocation(at.equals(scn.GetDSStartingLocation()) ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard(with));
        if (ship != null) scn.MoveCardsToLocation(at, scn.GetDSCard(ship.equals("slave") ? "destroyer" : "slave"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(at);
        return scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), VirtualTableScenario.DS, false, false);
    }

    @Test
    public void BobaFettAddsOneBattleDestinyWithVaderOrWhilePilotingSlaveI() {
        //test1: with Vader; test2: with another character; test3: piloting Slave I; test4: piloting another starship
        assertEquals(2, BattleDestinies("vader", null)); //test1
        assertEquals(1, BattleDestinies("ponda", null)); //test2
        assertEquals(2, BattleDestinies("ponda", "slave")); //test3
        assertEquals(1, BattleDestinies("ponda", "destroyer")); //test4
    }

    private VirtualTableScenario Battle(boolean here) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("ponda"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(here ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("boba"));
        scn.MoveCardsToDSHand(scn.GetDSCard("storm"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("vader"));
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void BobaFettExchangesCardInHandWithCardInReserveDeckOncePerGameWhenBattleInitiatedHere() {
        //test1: exchanged; test2: not in the next battle
        var scn = Battle(true);
        int hand = scn.GetDSHandCount();
        scn.DSUseCardAction(scn.GetDSCard("boba"), "Exchange");
        for (int i = 0; i < 10 && scn.GetDSCard("vader").getZone() != Zone.HAND; i++) {
            if (DSMayChoose(scn, "vader")) scn.DSChooseCard(scn.GetDSCard("vader"));
            else if (DSMayChoose(scn, "storm")) scn.DSChooseCard(scn.GetDSCard("storm"));
            else Step(scn);
        }
        assertInHand(scn.GetDSCard("vader")); //test1
        assertInZone(Zone.RESERVE_DECK, scn.GetDSCard("storm"));
        assertEquals(hand, scn.GetDSHandCount());
        for (int i = 0; i < 100 && scn.IsActiveBattle(); i++) Step(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("boba"), scn.GetLSCard("luke"));
        StepTo(scn, VirtualTableScenario.LS, Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        assertFalse(OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("boba"), "Exchange", () -> scn.AwaitingLSWeaponsSegmentActions() || scn.AwaitingDSWeaponsSegmentActions())); //test2
    }

    @Test
    public void BobaFettDoesNotExchangeWhenBattleInitiatedElsewhere() {
        var scn = Battle(false);
        assertFalse(OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("boba"), "Exchange", () -> scn.AwaitingLSWeaponsSegmentActions() || scn.AwaitingDSWeaponsSegmentActions()));
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 100 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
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

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
