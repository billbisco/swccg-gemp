package com.gempukku.swccgo.cards.set218.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_218_029_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sagwa", "218_29"); // Sagwa
                    put("homestead", "216_46"); // Wookiee Homestead
                    put("kachirho", "215_14"); // Kashyyyk: Kachirho
                    put("chewie", "10_3"); // Chewbacca, Protector
                    put("wookiee", "7_50"); // Wookiee
                    put("lost1", "7_50"); // Wookiee
                    put("lost2", "7_50"); // Wookiee
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("st1", "1_194");
                    put("st2", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void SagwaStatsAreCorrect() {
        /**
         * Title: Sagwa
         * Side: Light
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 3
         * Power: 4
         * Ability: 2
         * Forfeit: 4
         * Icons: Alien, Warrior, Virtual Set 18
         * Keywords: Slave
         * Species: Wookiee
         * Set: Virtual Set 18
         * Lore: Wookiee slave.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("sagwa").getBlueprint();

        assertEquals("Sagwa", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Wookiee slave.", card.getLore());
        assertEquals(Species.WOOKIEE, card.getSpecies());
        assertEquals(ExpansionSet.SET_18, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_18);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SLAVE);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    /** You win a battle at this site; stops when the retrieval is offered or the battle phase goes on. */
    private boolean WinBattle(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.LSInitiateBattle(site);
        for (int i = 0; i < 80 && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("sagwa"), "Retrieve a Wookiee"); i++) {
            if (scn.AwaitingDSBattlePhaseActions() && !scn.IsActiveBattle()) return false;
            Step(scn);
        }
        return true;
    }

    @Test
    public void SagwaWithWookieeHomesteadHereMayRetrieveWookieeOnlyOncePerTurn() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("kachirho"));
        scn.MoveCardsToLocation(scn.GetLSCard("kachirho"), scn.GetLSCard("sagwa"));
        scn.AttachCardsTo(scn.GetLSCard("kachirho"), scn.GetLSCard("homestead"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("chewie"), scn.GetLSCard("ben"), scn.GetDSCard("st1"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("wookiee"), scn.GetLSCard("luke"), scn.GetDSCard("st2"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("lost1"), scn.GetLSCard("lost2"));
        scn.SkipToLSTurn();
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(WinBattle(scn, scn.GetDSStartingLocation()));
        scn.LSUseCardAction(scn.GetLSCard("sagwa"), "Retrieve a Wookiee");
        for (int i = 0; i < 80 && !(scn.AwaitingDSBattlePhaseActions() && !scn.IsActiveBattle()); i++) {
            if (LSMayChoose(scn, "lost1")) scn.LSChooseCard(scn.GetLSCard("lost1"));
            else Step(scn);
        }
        scn.DSPass();
        assertFalse(WinBattle(scn, scn.GetLSStartingLocation()));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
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
        else if (prompt.startsWith("Choose card to p")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
