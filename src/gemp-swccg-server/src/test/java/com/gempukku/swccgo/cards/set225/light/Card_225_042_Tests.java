package com.gempukku.swccgo.cards.set225.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_225_042_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("courage", "225_42");
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("saber", "9_90"); // Luke's Lightsaber
                    put("blaster", "2_79"); // Luke's Hunting Rifle
                    put("bay", "1_129");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tarkin", "1_178");
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CourageOfASkywalkerStatsAreCorrect() {
        /**
         * Title: Courage Of A Skywalker
         * Side: Light
         * Type: Interrupt
         * Subtype: LOST
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Icons: Interrupt, Cloud City, Virtual Set 25
         * Set: Virtual Set 25
         * Lore: Despite being alone, trapped and desperately outmatched, Luke continued his battle with the Dark Lord of the Sith.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("courage").getBlueprint();

        assertEquals("Courage Of A Skywalker", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals("Despite being alone, trapped and desperately outmatched, Luke continued his battle with the Dark Lord of the Sith.", card.getLore());
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveCardsToLSHand(scn.GetLSCard("courage"));
        return scn;
    }

    private boolean MayAddDestiny(VirtualTableScenario scn, String dark, String... light) {
        var site = scn.GetLSStartingLocation();
        for (String card : light) scn.MoveCardsToLocation(site, scn.GetLSCard(card));
        scn.MoveCardsToLocation(site, scn.GetDSCard(dark));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        for (int i = 0; i < 30 && !scn.AwaitingLSWeaponsSegmentActions(); i++) Step(scn);
        return scn.LSCardPlayAvailable(scn.GetLSCard("courage"), "battle destiny");
    }

    @Test
    public void CourageOfASkywalkerAddsBattleDestinyForLoneSkywalker() {
        var scn = Start();
        assertTrue(MayAddDestiny(scn, "vader", "luke"));
        int before = scn.GetLSBattleDestinyCount();
        scn.LSPlayCard(scn.GetLSCard("courage"), "battle destiny");
        scn.PassAllResponses();
        assertEquals(before + 1, scn.GetLSBattleDestinyCount());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("courage"));
    }

    @Test
    public void CourageOfASkywalkerNeedsLoneSkywalkerAndGreaterAbility() {
        //test1: Luke not alone; test2: equal or lower ability; test3: Han is no Skywalker
        assertFalse(MayAddDestiny(Start(), "vader", "luke", "han")); //test1
        assertFalse(MayAddDestiny(Start(), "tarkin", "luke")); //test2
        assertFalse(MayAddDestiny(Start(), "st1", "luke"));
        assertFalse(MayAddDestiny(Start(), "vader", "han")); //test3
    }

    private VirtualTableScenario DeployLightsaberFrom(boolean lostPile, String character) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard(character));
        scn.SkipToLSTurn(Phase.CONTROL);
        if (lostPile) scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("saber"), scn.GetLSCard("blaster"));
        else scn.MoveCardsToTopOfLSForcePile(scn.GetLSCard("saber"), scn.GetLSCard("blaster"));
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void CourageOfASkywalkerDeploysLightsaberFromLostPile() {
        var scn = DeployLightsaberFrom(true, "luke");
        scn.LSPlayCard(scn.GetLSCard("courage"), "Lost Pile");
        scn.PassAllResponses();
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("saber")));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("blaster")));
        scn.LSChooseCard(scn.GetLSCard("saber"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetLSCard("saber")));
    }

    @Test
    public void CourageOfASkywalkerDeploysLightsaberFromForcePile() {
        var scn = DeployLightsaberFrom(false, "luke");
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("courage"), "Force Pile");
        scn.PassAllResponses();
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("saber")));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("blaster")));
        scn.LSChooseCard(scn.GetLSCard("saber"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetLSCard("saber")));
        assertTrue(force > scn.GetLSForcePileCount());
    }

    @Test
    public void CourageOfASkywalkerDeploysLightsaberOnlyOnSkywalker() {
        var scn = DeployLightsaberFrom(true, "han");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("courage"), "Lost Pile"));
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("courage"), "Force Pile"));
    }

    private VirtualTableScenario OpponentDrawsDestiny(String light) {
        var scn = Start();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard(light), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(6);
        scn.DSInitiateBattle(site);
        return scn;
    }

    @Test
    public void CourageOfASkywalkerMakesJustDrawnDestinyTwoInBattleOncePerGame() {
        //test1: opponent's destiny 6 becomes 2; test2: only once per game
        var scn = OpponentDrawsDestiny("luke");
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("courage"), "Set destiny to 2");
        scn.LSPlayCard(scn.GetLSCard("courage"), "Set destiny to 2");
        scn.PassAllResponses();
        for (int i = 0; i < 30 && !scn.AwaitingLSDamageSegmentActions() && !scn.AwaitingDSDamageSegmentActions() && scn.IsActiveBattle() && !scn.IsReachedDamageSegment(); i++) Step(scn);
        assertEquals(2, scn.GetDSTotalDestiny()); //test1
        scn.MoveCardsToLSHand(scn.GetLSCard("courage"));
        StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        StepTo(scn, VirtualTableScenario.DS, Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSStartingLocation());
        scn.PrepareDSDestiny(6);
        for (int i = 0; i < 40 && scn.IsActiveBattle(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("courage"), "Set destiny to 2")); //test2
            Step(scn);
        }
    }

    @Test
    public void CourageOfASkywalkerNeedsSkywalkerInBattleToSetDestiny() {
        var scn = OpponentDrawsDestiny("han");
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("luke"));
        for (int i = 0; i < 40 && scn.IsActiveBattle(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("courage"), "Set destiny to 2"));
            Step(scn);
        }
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
