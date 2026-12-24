package com.gempukku.swccgo.cards.set217.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_217_036_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("grak", "217_36");
                    put("falls", "216_32"); // Kashyyyk: Sacred Falls (Forest)
                    put("depths", "215_13"); // Kashyyyk: Forest Depths
                    put("kachirho", "215_14"); // Kashyyyk: Kachirho
                    put("wookiee", "7_50"); // Wookiee
                    put("wookiee2", "7_50");
                    put("han", "1_11");
                    put("bowcaster", "2_77"); // Bowcaster
                    put("bowcaster2", "2_77");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void GrakchawwaaStatsAreCorrect() {
        /**
         * Title: Grakchawwaa
         * Side: Light
         * Type: Alien, Republic
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 4
         * Power: 5
         * Ability: 2
         * Forfeit: 6
         * Icons: Alien, Republic, Warrior, Episode I, Virtual Set 17
         * Keywords: Leader
         * Species: Wookiee
         * Set: Virtual Set 17
         * Lore: Wookiee leader.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("grak").getBlueprint();

        assertEquals("Grakchawwaa", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals("Wookiee leader.", card.getLore());
        assertEquals(Species.WOOKIEE, card.getSpecies());
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.REPUBLIC);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        for (String site : List.of("falls", "depths", "kachirho")) scn.MoveLocationToTable(scn.GetLSCard(site));
        return scn;
    }

    @Test
    public void GrakchawwaaRoarIsFour() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("falls"), scn.GetLSCard("grak"));
        assertEquals(4, scn.GetDefense(scn.GetLSCard("grak")));
    }

    @Test
    public void GrakchawwaaDeploysBowcasterOnYourWookieeAtSameOrAdjacentSiteOncePerTurn() {
        //test1: only a bowcaster; test2: himself, or a Wookiee at an adjacent site; not Han, not a Wookiee elsewhere; test3: once per turn
        var scn = Start();
        var grak = scn.GetLSCard("grak");
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("falls"), scn.GetLSCard("depths")));
        scn.MoveCardsToLocation(scn.GetLSCard("falls"), grak, scn.GetLSCard("han"));
        scn.MoveCardsToLocation(scn.GetLSCard("depths"), scn.GetLSCard("wookiee"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("wookiee2"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("bowcaster"), scn.GetLSCard("blaster"));
        scn.LSUseCardAction(grak, "Deploy bowcaster");
        scn.PassAllResponses();
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("bowcaster")));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("blaster"))); //test1
        scn.LSChooseCard(scn.GetLSCard("bowcaster"));
        for (int i = 0; i < 6 && !scn.LSHasCardChoiceAvailable(grak); i++) scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoicesAvailable(grak, scn.GetLSCard("wookiee"))); //test2
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("han"), scn.GetLSCard("wookiee2")));
        scn.LSChooseCard(scn.GetLSCard("wookiee"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("wookiee"), scn.GetLSCard("bowcaster")));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(grak, "Deploy bowcaster")); //test3
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
        assertTrue(scn.LSCardActionAvailable(grak, "Deploy bowcaster"));
    }

    private int DarkForceLost(String site, String weapon, boolean useAction) {
        var scn = Start();
        var grak = scn.GetLSCard("grak");
        scn.MoveCardsToLocation(site == null ? scn.GetLSStartingLocation() : scn.GetLSCard(site), grak);
        if (weapon != null) scn.AttachCardsTo(grak, scn.GetLSCard(weapon));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        int before = scn.GetDSLifeForceRemaining();
        if (useAction) {
            scn.LSUseCardAction(grak, "Make opponent lose 1 Force");
            for (int i = 0; i < 10 && !scn.AwaitingDSControlPhaseActions(); i++) Step(scn);
            scn.DSPass();
            assertFalse(scn.LSCardActionAvailable(grak, "Make opponent lose 1 Force"));
        }
        for (int i = 0; i < 20 && !scn.AwaitingLSDeployPhaseActions(); i++) Step(scn);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        return before - scn.GetDSLifeForceRemaining();
    }

    @Test
    public void GrakchawwaaMakesOpponentLoseForceInYourControlPhase() {
        //test1: armed with a bowcaster at a Kashyyyk battleground site, once; test2: without using the action; test3: another weapon; test4: unarmed; test5: elsewhere
        assertEquals(1, DarkForceLost("falls", "bowcaster", true)); //test1
        assertEquals(1, DarkForceLost("falls", "bowcaster", false)); //test2
        assertEquals(0, DarkForceLost("falls", "blaster", false)); //test3
        assertEquals(0, DarkForceLost("falls", null, false)); //test4
        assertEquals(0, DarkForceLost(null, "bowcaster", false)); //test5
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
