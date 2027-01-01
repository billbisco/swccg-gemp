package com.gempukku.swccgo.cards.set204.light;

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

public class Card_204_027_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("niima", "204_27");
                    put("ravager", "204_28");
                    put("jakku", "204_26");
                    put("red5", "2_71");
                    put("luke", "1_19");
                    put("rey", "204_9");
                }},
                new HashMap<>() {{
                    put("vigo", "10_53");
                    put("dathcha", "205_11");
                    put("ponda", "1_190");
                    put("tie", "1_304");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void JakkuNiimaOutpostShipyardStatsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("niima").getBlueprint();

        assertEquals("Jakku: Niima Outpost Shipyard", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals("Your starfighters take off and land here for free.", card.getLocationLightSideGameText());
        assertEquals("Your gangsters and scavengers deploy -1 here.", card.getLocationDarkSideGameText());
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("niima"), Icon.LIGHT_FORCE));
        assertEquals(1, scn.GetIconCount(scn.GetLSCard("niima"), Icon.DARK_FORCE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.EPISODE_VII);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Table() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("jakku"));
        scn.MoveLocationToTable(scn.GetLSCard("niima"));
        scn.MoveLocationToTable(scn.GetLSCard("ravager"));
        return scn;
    }

    @Test
    public void JakkuNiimaOutpostShipyardMakesDarkSideGangstersAndScavengersDeployMinusOneHere() {
        //test1: a gangster and a scavenger; test2: not another alien; test3: not at another site
        var scn = Table();
        assertEquals(3 - 1, DSCost(scn, "vigo", scn.GetLSCard("niima"))); //test1
        scn = Table();
        assertEquals(2 - 1, DSCost(scn, "dathcha", scn.GetLSCard("niima")));
        scn = Table();
        assertEquals(2, DSCost(scn, "ponda", scn.GetLSCard("niima"))); //test2
        scn = Table();
        assertEquals(3, DSCost(scn, "vigo", scn.GetLSCard("ravager"))); //test3
    }

    @Test
    public void JakkuNiimaOutpostShipyardDoesNotReduceLightSideScavengers() {
        var scn = Table();
        assertEquals(4, LSCost(scn, "rey", scn.GetLSCard("niima")));
    }

    private VirtualTableScenario LSMovePhase(String from, int force) {
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetLSCard(from), scn.GetLSCard("red5"));
        scn.BoardAsPilot(scn.GetLSCard("red5"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(force);
        scn.DrainLSForcePileTo(force);
        scn.SkipToPhase(Phase.MOVE);
        return scn;
    }

    @Test
    public void JakkuNiimaOutpostShipyardLetsYourStarfightersTakeOffForFree() {
        //test1: with no Force; test2: from another site only with 1 Force
        assertTrue(LSMovePhase("niima", 0).LSActionAvailable("Take off")); //test1
        assertFalse(LSMovePhase("ravager", 0).LSActionAvailable("Take off")); //test2
        assertTrue(LSMovePhase("ravager", 1).LSActionAvailable("Take off"));
    }

    @Test
    public void JakkuNiimaOutpostShipyardLetsYourStarfightersLandForFree() {
        //test1: with no Force, only here; test2: with 1 Force at another site too
        var scn = LSMovePhase("jakku", 0);
        scn.LSUseCardAction(scn.GetLSCard("red5"), "Land");
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("niima"))); //test1
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("ravager")));
        scn = LSMovePhase("jakku", 1);
        scn.LSUseCardAction(scn.GetLSCard("red5"), "Land");
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("ravager"))); //test2
    }

    @Test
    public void JakkuNiimaOutpostShipyardDoesNotLetOpponentsStarfightersTakeOffForFree() {
        for (int force = 0; force <= 1; force++) {
            var scn = Table();
            scn.MoveCardsToLocation(scn.GetLSCard("niima"), scn.GetDSCard("tie"));
            scn.SkipToPhase(Phase.BATTLE);
            scn.EnsureDSForcePile(force);
            scn.DrainDSForcePileTo(force);
            scn.SkipToPhase(Phase.MOVE);
            assertEquals(force == 1, scn.DSActionAvailable("Take off"));
        }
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

    private int LSCost(VirtualTableScenario scn, String name, PhysicalCardImpl location) {
        scn.MoveCardsToLSHand(scn.GetLSCard(name));
        scn.SkipToLSTurn();
        LSReady(scn, 10);
        int before = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(name));
        scn.LSChooseCard(location);
        Settle(scn);
        assertTrue(scn.CardsAtLocation(location, scn.GetLSCard(name)));
        return before - scn.GetLSForcePileCount();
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

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }
}
