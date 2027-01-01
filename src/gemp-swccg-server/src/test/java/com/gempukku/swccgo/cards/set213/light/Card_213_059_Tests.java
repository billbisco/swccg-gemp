package com.gempukku.swccgo.cards.set213.light;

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

public class Card_213_059_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rock", "213_59");
                    put("han", "1_11"); // Han Solo (Corellian warrior)
                    put("luke", "1_19"); // Luke Skywalker (warrior)
                    put("wicket", "8_32"); // Wicket (Ewok, no warrior)
                    put("threepio", "1_5");
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                }},
                new HashMap<>() {{
                    put("proxima", "211_3"); // Lady Proxima
                    put("vader", "1_168");
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void RockStatsAreCorrect() {
        /**
         * Title: Rock
         * Side: Light
         * Type: Weapon
         * Subtype: CHARACTER
         * Uniqueness: UNRESTRICTED
         * Destiny: 5
         * Icons: Weapon, Virtual Set 13
         * Keywords: Ewok Weapon
         * Set: Virtual Set 13
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("rock").getBlueprint();

        assertEquals("Rock", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.VIRTUAL_SET_13);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.EWOK_WEAPON);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        return scn;
    }

    @Test
    public void RockDeploysOnYourWarriorOrEwok() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("wicket"), scn.GetLSCard("threepio"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("rock"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("rock"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("luke"), scn.GetLSCard("wicket")));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("threepio"), scn.GetDSCard("vader")));
        scn.LSChooseCard(scn.GetLSCard("wicket"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("wicket"), scn.GetLSCard("rock")));
    }

    private VirtualTableScenario Battle(String bearer, String target) {
        var scn = Start();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard(bearer), scn.GetDSCard(target), scn.GetDSCard("st1"));
        scn.AttachCardsTo(scn.GetLSCard(bearer), scn.GetLSCard("rock"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        return scn;
    }

    private boolean ThrowOfferedAtStart(VirtualTableScenario scn) {
        for (int i = 0; i < 20 && !scn.AwaitingDSWeaponsSegmentActions(); i++) {
            if (Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("rock"), "Throw")) return true;
            Step(scn);
        }
        return false;
    }

    @Test
    public void RockThrownInWeaponsSegmentMakesTargetPowerMinusThreeForRemainderOfTurn() {
        //test1: power -3; test2: Rock goes to the Used Pile; test3: until end of turn
        for (String bearer : List.of("luke", "wicket")) {
            var scn = Battle(bearer, "vader");
            var vader = scn.GetDSCard("vader");
            var rock = scn.GetLSCard("rock");
            PassUntil(scn, VirtualTableScenario.LS, rock, "Fire");
            scn.LSUseCardAction(rock, "Fire");
            scn.LSChooseCard(vader);
            for (int i = 0; i < 12 && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
            assertEquals(3, scn.GetPower(vader)); //test1
            assertInZone(Zone.USED_PILE, rock); //test2
            assertTrue(scn.IsParticipatingInBattle(vader));
            scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetDSCard("vader"));
            StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
            if (vader.getZone().isInPlay()) assertEquals(6, scn.GetPower(vader)); //test3
        }
    }

    @Test
    public void RockMayBeThrownByCorellianWhenBattleJustInitiated() {
        //test1: Han may, before the weapons segment; test2: Luke may not
        assertTrue(ThrowOfferedAtStart(Battle("han", "vader"))); //test1
        assertFalse(ThrowOfferedAtStart(Battle("luke", "vader"))); //test2
    }

    @Test
    public void RockIsNotThrownWhenBattleInitiatedAtAnotherSite() {
        var scn = Start();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("han"), scn.GetDSCard("st1"));
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("rock"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        assertFalse(ThrowOfferedAtStart(scn));
    }

    @Test
    public void RockKeepsProximaOutOfBattle() {
        //test1: thrown as the battle starts, she leaves it; test2: she cannot battle for remainder of turn
        var scn = Battle("han", "proxima");
        var proxima = scn.GetDSCard("proxima");
        assertTrue(ThrowOfferedAtStart(scn));
        scn.LSUseCardAction(scn.GetLSCard("rock"), "Throw");
        scn.LSChooseCard(proxima);
        for (int i = 0; i < 20 && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
        assertFalse(scn.IsParticipatingInBattle(proxima)); //test1
        assertTrue(scn.game().getModifiersQuerying().isProhibitedFromParticipatingInBattle(scn.gameState(), proxima, VirtualTableScenario.DS)); //test2
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("st1")));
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
        if (prompt.contains("battle destiny?") || prompt.contains("still want to forfeit")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (MustChooseCard(scn, decider)) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionParameters().containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean MustChooseCard(VirtualTableScenario scn, String decider) {
        var parameters = scn.GetAwaitingDecision(decider).getDecisionParameters();
        return parameters.containsKey("cardId") && parameters.containsKey("min") && !parameters.get("min")[0].equals("0");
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
