package com.gempukku.swccgo.cards.set223.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_223_048_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("route", "223_48");
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                    put("desert", "6_85"); // Tatooine: Desert
                    put("wolfman", "1_30"); // Shistavanen Wolfman (alien)
                    put("wolfman2", "1_30");
                    put("trooper", "1_28");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("djas", "1_171"); // Djas Puhr (alien)
                    put("djas2", "1_176"); // Feltipern Trevagg (alien)
                    put("st1", "1_194");
                    put("st2", "1_194");
                    put("tagge", "1_178");
                    put("sandwhirl", "6_148"); // Sandwhirl
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void HuttTradeRouteStatsAreCorrect() {
        /**
         * Title: Tatooine: Hutt Trade Route (Desert)
         * Side: Light
         * Type: Location
         * Subtype: Site
         * Uniqueness: UNIQUE
         * Destiny: 0
         * Icons: Dark Force, Light Force x2, Exterior Site, Planet, Virtual Set 23
         * Keywords: Desert
         * Set: Virtual Set 23
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("route").getBlueprint();
        assertEquals("Tatooine: Hutt Trade Route (Desert)", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_23, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_23);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DESERT);
        }});
    }

    private VirtualTableScenario Start(String player) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("route"));
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveCardsToLSHand(scn.GetLSCard("wolfman"), scn.GetLSCard("wolfman2"), scn.GetLSCard("han"));
        scn.MoveCardsToDSHand(scn.GetDSCard("djas"), scn.GetDSCard("djas2"), scn.GetDSCard("st1"), scn.GetDSCard("st2"), scn.GetDSCard("tagge"));
        if (player.equals(VirtualTableScenario.LS)) scn.SkipToLSTurn();
        scn.ActivateForceCheat(player, 14);
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    private int Cost(VirtualTableScenario scn, PhysicalCardImpl card, String site) {
        boolean light = card.getOwner().equals(VirtualTableScenario.LS);
        int before = light ? scn.GetLSForcePileCount() : scn.GetDSForcePileCount();
        if (light) {
            scn.LSDeployCard(card);
            scn.LSChooseCard(scn.GetLSCard(site));
        } else {
            scn.DSDeployCard(card);
            scn.DSChooseCard(scn.GetLSCard(site));
        }
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard(site), card);
        int cost = before - (light ? scn.GetLSForcePileCount() : scn.GetDSForcePileCount());
        if (light) scn.DSPass();
        else scn.LSPass();
        return cost;
    }

    @Test
    public void HuttTradeRouteFirstAlienYouDeployHereEachTurnIsMinusOne() {
        //test1: not elsewhere, and that does not use it up; test2: not a non-alien; test3: the first alien; test4: not the second
        var scn = Start(VirtualTableScenario.LS);
        int printed = (int) scn.GetLSCard("wolfman").getBlueprint().getDeployCost().floatValue();
        assertEquals(printed, Cost(scn, scn.GetLSCard("wolfman"), "dunes")); //test1
        assertEquals(3, Cost(scn, scn.GetLSCard("han"), "route")); //test2
        assertEquals(printed - 1, Cost(scn, scn.GetLSCard("wolfman2"), "route")); //test3
        scn.MoveCardsToLSHand(scn.GetLSCard("wolfman"));
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
        assertEquals(printed - 1, Cost(scn, scn.GetLSCard("wolfman"), "route"));
            }

    @Test
    public void HuttTradeRouteSecondAlienPaysFullCost() {
        var scn = Start(VirtualTableScenario.LS);
        int printed = (int) scn.GetLSCard("wolfman").getBlueprint().getDeployCost().floatValue();
        assertEquals(printed - 1, Cost(scn, scn.GetLSCard("wolfman"), "route"));
        assertEquals(printed, Cost(scn, scn.GetLSCard("wolfman2"), "route"));
    }

    @Test
    public void HuttTradeRouteOpponentPaysOneMoreForNonAliensUnlessOccupying() {
        //test1: a non-alien character; test2: free of it once opponent occupies; test3: elsewhere; test4: an alien
        var scn = Start(VirtualTableScenario.DS);
        assertEquals(2, Cost(scn, scn.GetDSCard("st1"), "route")); //test1
        assertEquals(1, Cost(scn, scn.GetDSCard("st2"), "route")); //test2
        scn = Start(VirtualTableScenario.DS);
        assertEquals(3, Cost(scn, scn.GetDSCard("tagge"), "dunes")); //test3
        assertEquals(4, Cost(scn, scn.GetDSCard("djas"), "route")); //test4
    }

    @Test
    public void HuttTradeRouteCharactersHereAreImmuneToSandwhirl() {
        for (String site : List.of("route", "desert")) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("route"));
            scn.MoveLocationToTable(scn.GetLSCard("desert"));
            scn.MoveCardsToLocation(scn.GetLSCard(site), scn.GetLSCard("trooper"), scn.GetDSCard("st1"));
            scn.MoveCardsToDSHand(scn.GetDSCard("sandwhirl"));
            scn.SkipToPhase(Phase.DEPLOY);
            scn.DSDeployCard(scn.GetDSCard("sandwhirl"));
            ChooseWhenAsked(scn, VirtualTableScenario.DS, scn.GetLSCard(site));
            for (int i = 0; i < 16 && !scn.AwaitingLSDeployPhaseActions(); i++) Step(scn);
            assertTrue(scn.AwaitingLSDeployPhaseActions());
            assertEquals(site.equals("desert"), scn.GetLSCard("trooper").isMissing());
            assertEquals(site.equals("desert"), scn.GetDSCard("st1").isMissing());
        }
    }

    private void ChooseWhenAsked(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && !scn.HasCardChoiceAvailable(player, card); i++) Step(scn);
        scn.ChooseCards(player, card);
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
}
