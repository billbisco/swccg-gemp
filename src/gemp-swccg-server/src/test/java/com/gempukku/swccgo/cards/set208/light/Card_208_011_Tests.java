package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_208_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("snap", "208_11");
                    put("red5", "2_71");
                }},
                new HashMap<>() {{
                    put("droid", "12_118");
                    put("officer", "14_73");
                    put("trooper", "1_194");
                    put("boba", "206_9");
                    put("ponda", "1_190");
                    put("cantina", "1_290");
                    put("dantooine", "1_282");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void TemminSnapWexleyStatsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("snap").getBlueprint();

        assertEquals("Temmin \"Snap\" Wexley", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertTrue(card.hasPersona(Persona.SNAP));
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.RESISTANCE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.RESISTANCE);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Table() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("snap"));
        return scn;
    }

    @Test
    public void TemminSnapWexleyAddsThreeToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetLSCard("red5"));
        scn.BoardAsPilot(scn.GetLSCard("red5"), scn.GetLSCard("snap"));
        assertEquals(3 + 3, scn.GetPower(scn.GetLSCard("red5")));
    }

    @Test
    public void TemminSnapWexleyMakesImperialsAndBountyHuntersDeployPlusOneHere() {
        //test1: an Imperial and a bounty hunter here; test2: another alien; test3: at another site
        var scn = Table();
        assertEquals(1 + 1, DSCost(scn, "trooper", scn.GetDSStartingLocation())); //test1
        scn = Table();
        assertEquals(4 + 1, DSCost(scn, "boba", scn.GetDSStartingLocation()));
        scn = Table();
        assertEquals(2, DSCost(scn, "ponda", scn.GetDSStartingLocation())); //test2
        scn = Table();
        assertEquals(1, DSCost(scn, "trooper", scn.GetDSCard("cantina"))); //test3
    }

    private void Lose(VirtualTableScenario scn, String card) {
        scn.ExecuteAdHocEffect(scn.GetDecidingPlayer(), scn.GetLSCard("snap"), new LoseCardFromTableEffect(new TopLevelGameTextAction(scn.GetLSCard("snap"), 1), scn.GetDSCard(card)));
        for (int i = 0; i < 20 && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("snap"), "Steal")
                && !scn.AwaitingDSDeployPhaseActions() && !scn.AwaitingLSDeployPhaseActions(); i++) Step(scn);
    }

    @Test
    public void TemminSnapWexleyMayStealBattleDroidJustLostFromSameLocationIntoHandOncePerGame() {
        //test1: the droid is in your hand and yours; test2: only once per game
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("droid"), scn.GetDSCard("officer"));
        scn.SkipToPhase(Phase.DEPLOY);
        Lose(scn, "droid");
        scn.LSUseCardAction(scn.GetLSCard("snap"), "Steal");
        Settle(scn);
        assertEquals(Zone.HAND, scn.GetDSCard("droid").getZone()); //test1
        assertEquals(VirtualTableScenario.LS, scn.GetDSCard("droid").getOwner());
        Lose(scn, "officer");
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("snap"), "Steal")); //test2
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("officer").getZone());
    }

    @Test
    public void TemminSnapWexleyMayDeclineToStealBattleDroidAndStealALaterOne() {
        //test1: declined, the droid stays in the Lost Pile; test2: the next one may still be stolen
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("droid"), scn.GetDSCard("officer"));
        scn.SkipToPhase(Phase.DEPLOY);
        Lose(scn, "droid");
        assertTrue(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("snap"), "Steal"));
        scn.LSPass();
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("droid").getZone()); //test1
        Settle(scn);
        Lose(scn, "officer");
        assertTrue(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("snap"), "Steal")); //test2
    }

    @Test
    public void TemminSnapWexleyMayNotStealOtherCharactersOrBattleDroidsLostElsewhere() {
        //test1: a stormtrooper from here; test2: a battle droid from another site
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.DEPLOY);
        Lose(scn, "trooper");
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("snap"), "Steal")); //test1
        scn = Table();
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSCard("droid"));
        scn.SkipToPhase(Phase.DEPLOY);
        Lose(scn, "droid");
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("snap"), "Steal")); //test2
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("droid").getZone());
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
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

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private int DSCost(VirtualTableScenario scn, String name, PhysicalCardImpl location) {
        scn.MoveCardsToDSHand(scn.GetDSCard(name));
        DSReady(scn, 10);
        int before = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard(name));
        scn.DSChooseCard(location);
        Settle(scn);
        assertTrue(scn.CardsAtLocation(location, scn.GetDSCard(name)));
        return before - scn.GetDSForcePileCount();
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }
}
