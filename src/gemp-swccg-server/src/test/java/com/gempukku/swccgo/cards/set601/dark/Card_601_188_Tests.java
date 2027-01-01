package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_188_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17"); // Leia Organa (spy)
                    put("han", "1_11");
                    put("trooper", "1_28");
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                }},
                new HashMap<>() {{
                    put("vigo", "601_188");
                    put("xizor", "10_45"); // Prince Xizor
                    put("square", "7_278"); // Coruscant: Imperial Square
                    put("coruscant", "12_165"); // Coruscant
                    put("kessel", "1_288"); // Kessel
                    put("warRoom", "1_287"); // Death Star: War Room
                    put("echo", "3_145"); // Hoth: Echo Command Center (War Room)
                    put("jundland", "1_293");
                    put("plains", "3_148"); // Hoth: Ice Plains (no Light Side Force icon)
                    put("marketplace", "12_176"); // Tatooine: Marketplace (already on table)
                    put("bay", "1_285"); // Death Star: Docking Bay 327
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void VigoStatsAreCorrect() {
        /**
         * Title: Vigo
         * Side: Dark
         * Type: Alien
         * Uniqueness: RESTRICTED_3
         * Destiny: 3
         * Deploy: 3
         * Power: 3
         * Ability: 2
         * Forfeit: 4
         * Icons: Alien, Reflections Ii, Legacy Block 8
         * Keywords: Black Sun Agent, Gangster
         * Set: Virtual Block 8
         * Lore: One of Xizor's hand-picked lieutenants. Ascended as Black Sun agent from gangster to manager. Earned title of Vigo, from old Tionese for 'nephew.'
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("vigo").getBlueprint();

        assertEquals("Vigo", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("One of Xizor's hand-picked lieutenants. Ascended as Black Sun agent from gangster to manager. Earned title of Vigo, from old Tionese for 'nephew.'", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.REFLECTIONS_II);
            add(Icon.LEGACY_BLOCK_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLACK_SUN_AGENT);
            add(Keyword.GANGSTER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        return scn;
    }

    private int DeployCostTo(String site) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("square"));
        scn.MoveCardsToDSHand(scn.GetDSCard("vigo"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSActivateForceCheat(5);
        int before = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("vigo"));
        scn.DSChooseCard(scn.GetDSCard(site));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard(site), scn.GetDSCard("vigo"));
        return before - scn.GetDSForcePileCount();
    }

    @Test
    public void VigoDeploysMinusOneToCoruscant() {
        assertEquals(2, DeployCostTo("square"));
        assertEquals(3, DeployCostTo("plains"));
    }

    @Test
    public void VigoIsForfeitPlusTwoWhilePresentWithXizor() {
        var scn = Start();
        var plains = scn.GetDSCard("plains");
        scn.MoveCardsToLocation(plains, scn.GetDSCard("vigo"));
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetDSCard("xizor"));
        assertEquals(4, scn.GetForfeit(scn.GetDSCard("vigo")));
        scn.MoveCardsToLocation(plains, scn.GetDSCard("xizor"));
        assertEquals(6, scn.GetForfeit(scn.GetDSCard("vigo")));
    }

    private boolean MayDeploy(String card, boolean xizor, boolean battleground) {
        var scn = Start();
        var site = battleground ? scn.GetLSCard("dunes") : scn.GetDSCard("plains");
        scn.MoveCardsToLocation(site, scn.GetDSCard("vigo"), scn.GetLSCard("trooper"));
        if (xizor) scn.MoveCardsToLocation(site, scn.GetDSCard("xizor"));
        scn.MoveCardsToLSHand(scn.GetLSCard(card));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard(card));
        return scn.LSHasCardChoiceAvailable(site);
    }

    @Test
    public void VigoWithXizorStopsOpponentsSpiesFromDeployingToNonBattlegroundSite() {
        //test1: a spy to the same non-battleground site; test2: not without Xizor; test3: not at a battleground; test4: not other characters
        assertFalse(MayDeploy("leia", true, false)); //test1
        assertTrue(MayDeploy("leia", false, false)); //test2
        assertTrue(MayDeploy("leia", true, true)); //test3
        assertTrue(MayDeploy("han", true, false)); //test4
    }

    @Test
    public void VigoDeploysBattlegroundPlanetLocationOncePerGame() {
        //test1: battleground planet sites and systems; test2: not a war room, a non-battleground, or a site already on table
        //test3: costs 1 Force; test4: once per game
        var scn = Start();
        var vigo = scn.GetDSCard("vigo");
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), vigo);
        scn.SkipToPhase(Phase.DEPLOY);
        int before = scn.GetDSForcePileCount();
        scn.DSUseCardAction(vigo, "Deploy location from Reserve Deck");
        scn.PassAllResponses();
        for (String card : List.of("coruscant", "kessel", "jundland"))
            assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))); //test1
        for (String card : List.of("warRoom", "echo", "bay", "marketplace"))
            assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))); //test2
        scn.DSChooseCard(scn.GetDSCard("kessel"));
        for (int i = 0; i < 12 && !scn.AwaitingLSDeployPhaseActions(); i++) Step(scn);
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("kessel"));
        assertEquals(before - 1, scn.GetDSForcePileCount()); //test3
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(vigo, "Deploy")); //test4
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
