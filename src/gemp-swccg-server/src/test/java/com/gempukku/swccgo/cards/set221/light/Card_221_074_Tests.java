package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_074_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("route", "221_74");
                    put("cody", "200_6"); // Commander Cody (clone)
                    put("obiwan", "1_21");
                    put("anakin", "200_2"); // Anakin Skywalker, Padawan Learner
                    put("trooper", "1_28");
                    put("skiff", "6_88"); // Skiff
                    put("center", "221_54"); // Clone Command Center
                    put("badlands", "221_63"); // Geonosis: Badlands Of N'g'zi
                }},
                new HashMap<>() {{
                    put("skiff", "6_173"); // Skiff
                    put("storm", "1_194");
                    put("ponda", "1_190");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void SupplyRouteStatsAreCorrect() {
        /**
         * Title: Supply Route
         * Side: Light
         * Type: Location
         * Subtype: SITE
         * Uniqueness: DIAMOND_1
         * Destiny: 0
         * Icons: Exterior Site, Planet, Episode I, Clone Army, Virtual Set 21, Light Force, Dark Force
         * Set: Virtual Set 21
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("route").getBlueprint();

        assertEquals("Supply Route", card.getTitle());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.EPISODE_I);
            add(Icon.CLONE_ARMY);
            add(Icon.VIRTUAL_SET_21);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
        }});
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("route"), Icon.LIGHT_FORCE));
        assertEquals(1, scn.GetIconCount(scn.GetLSCard("route"), Icon.DARK_FORCE));
        assertEquals("Once during opponent's turn, if your clone here with a Jedi or Padawan, may activate 1 Force.", card.getLocationLightSideGameText());
        assertEquals("Deploys only to same planet as Clone Command Center. Your vehicles are power +1 here.", card.getLocationDarkSideGameText());
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Route() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("badlands"));
        scn.GetLSCard("center").setPartOfSystem("Geonosis");
        scn.MoveLocationToTable(scn.GetLSCard("center"));
        scn.GetLSCard("route").setPartOfSystem("Geonosis");
        scn.MoveLocationToTable(scn.GetLSCard("route"));
        return scn;
    }

    private boolean MayActivate(boolean companionHere, String... characters) {
        var scn = Route();
        for (String character : characters) scn.MoveCardsToLocation(character.equals("cody") || companionHere ? scn.GetLSCard("route") : scn.GetLSStartingLocation(), scn.GetLSCard(character));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        return scn.LSCardActionAvailable(scn.GetLSCard("route"), "Activate 1 Force");
    }

    @Test
    public void SupplyRouteLetsYouActivateOnlyIfYourCloneHereWithJediOrPadawan() {
        //test1: a Jedi, a Padawan; test2: another character, no clone, alone, or the Jedi elsewhere
        assertTrue(MayActivate(true, "cody", "obiwan")); //test1
        assertTrue(MayActivate(true, "cody", "anakin"));
        assertFalse(MayActivate(true, "cody", "trooper")); //test2
        assertFalse(MayActivate(true, "trooper", "obiwan"));
        assertFalse(MayActivate(true, "cody"));
        assertFalse(MayActivate(false, "cody", "obiwan"));
    }

    @Test
    public void SupplyRouteActivatesOneForceOnceDuringOpponentsTurn() {
        //test1: 1 Force; test2: once; test3: not during your turn
        var scn = Route();
        scn.MoveCardsToLocation(scn.GetLSCard("route"), scn.GetLSCard("cody"), scn.GetLSCard("obiwan"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("route"), "Activate 1 Force");
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSForcePileCount() - force); //test1
        StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("route"), "Activate 1 Force")); //test2
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("route"), "Activate 1 Force")); //test3
    }

    @Test
    public void SupplyRouteAddsOneToPowerOfDarkSideVehiclesHere() {
        //test1: here; test2: not elsewhere; test3: not the Light Side's vehicle; test4: not a character
        var scn = Route();
        scn.MoveCardsToLocation(scn.GetLSCard("route"), scn.GetDSCard("skiff"), scn.GetLSCard("skiff"), scn.GetDSCard("storm"));
        scn.BoardAsPilot(scn.GetDSCard("skiff"), scn.GetDSCard("ponda"));
        scn.BoardAsPilot(scn.GetLSCard("skiff"), scn.GetLSCard("trooper"));
        assertEquals(3 + 1, scn.GetPower(scn.GetDSCard("skiff"))); //test1
        assertEquals(3, scn.GetPower(scn.GetLSCard("skiff"))); //test3
        assertEquals(1, scn.GetPower(scn.GetDSCard("storm"))); //test4
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("skiff"));
        assertEquals(3, scn.GetPower(scn.GetDSCard("skiff"))); //test2
    }

    @Test
    public void SupplyRouteDeploysOnlyToSamePlanetAsCloneCommandCenter() {
        //test1: not without Clone Command Center; test2: with it
        for (boolean center : new boolean[]{false, true}) {
            var scn = Start();
            scn.MoveLocationToTable(scn.GetLSCard("badlands"));
            if (center) {
                scn.GetLSCard("center").setPartOfSystem("Geonosis");
                scn.MoveLocationToTable(scn.GetLSCard("center"));
            }
            scn.MoveCardsToLSHand(scn.GetLSCard("route"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            assertEquals(center, scn.LSDeployAvailable(scn.GetLSCard("route"))); //test1, test2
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
