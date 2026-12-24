package com.gempukku.swccgo.cards.set204.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_204_055_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("shuttle", "204_55");
                    put("kylo", "204_43");
                    put("tie", "1_304");
                    put("dantooine", "1_282");
                    put("tatooine", "1_289");
                    put("diningroom", "5_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void KyloRensCommandShuttleStatsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("shuttle").getBlueprint();

        assertEquals("Kylo Ren's Command Shuttle", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(1, card.getPilotCapacity(), scn.epsilon);
        assertEquals(3, card.getPassengerCapacity(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.FIRST_ORDER);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.UPSILON_CLASS_SHUTTLE);
        }});
    }

    private VirtualTableScenario Table() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("diningroom"));
        return scn;
    }

    @Test
    public void KyloRensCommandShuttlePermanentPilotProvidesAbilityOfTwo() {
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("shuttle"));
        assertEquals(2, scn.GetDSAbilityAtLocation(scn.GetDSCard("tatooine")));
    }

    @Test
    public void KyloRensCommandShuttleMayDeployToExteriorSites() {
        //test1: a system and an exterior site; test2: no interior site; test3: another starfighter only to the system
        var scn = Table();
        scn.MoveCardsToDSHand(scn.GetDSCard("shuttle"));
        DSReady(scn, 10);
        scn.DSDeployCard(scn.GetDSCard("shuttle"));
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("tatooine"))); //test1
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSStartingLocation()));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("diningroom"))); //test2
        scn = Table();
        scn.MoveCardsToDSHand(scn.GetDSCard("tie"));
        DSReady(scn, 10);
        scn.DSDeployCard(scn.GetDSCard("tie"));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSStartingLocation())); //test3
    }

    private VirtualTableScenario Deployed(int force) {
        var scn = Table();
        scn.MoveCardsToDSHand(scn.GetDSCard("shuttle"));
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("kylo"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(force);
        scn.DrainDSForcePileTo(force);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("shuttle"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("shuttle"), "Deploy Kylo");
        return scn;
    }

    @Test
    public void KyloRensCommandShuttleMayDeployKyloAboardFromReserveDeckForTwoLessWhenDeployed() {
        //test1: 4 for the shuttle and 5 - 2 for Kylo; test2: only Kylo may be chosen
        var scn = Deployed(4 + 3);
        scn.DSUseCardAction(scn.GetDSCard("shuttle"), "Deploy Kylo");
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("tie"))); //test2
        scn.DSChooseCard(scn.GetDSCard("kylo"));
        Settle(scn);
        assertTrue(scn.IsAboard(scn.GetDSCard("shuttle"), scn.GetDSCard("kylo"))); //test1
        assertEquals(0, scn.GetDSForcePileCount());
    }

    @Test
    public void KyloRensCommandShuttleMayDeclineToDeployKylo() {
        //test1: he stays in the Reserve Deck; test2: there is no second chance
        var scn = Deployed(4 + 3);
        scn.DSPass();
        Settle(scn);
        assertEquals(Zone.RESERVE_DECK, scn.GetDSCard("kylo").getZone()); //test1
        scn.LSPass();
        assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("shuttle"), "Deploy Kylo")); //test2
    }

    private VirtualTableScenario MovePhase(String ship, boolean landed) {
        var scn = Table();
        scn.MoveCardsToLocation(landed ? scn.GetDSStartingLocation() : scn.GetDSCard("tatooine"), scn.GetDSCard(ship));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DrainDSForcePileTo(0);
        scn.SkipToPhase(Phase.MOVE);
        return scn;
    }

    @Test
    public void KyloRensCommandShuttleTakesOffAndLandsForFree() {
        //test1: with no Force; test2: another starfighter does not
        assertTrue(MovePhase("shuttle", true).DSActionAvailable("Take off")); //test1
        assertTrue(MovePhase("shuttle", false).DSActionAvailable("Land"));
        assertFalse(MovePhase("tie", true).DSActionAvailable("Take off")); //test2
        assertFalse(MovePhase("tie", false).DSActionAvailable("Land"));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 100 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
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
}
