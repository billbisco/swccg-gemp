package com.gempukku.swccgo.cards.set217.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_217_018_Tests {
    private static final StartingSetup LS_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("republic", "200_29"); // The Republic No Longer Functions
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alter", "12_54"); // Alter
                    put("obiwan", "1_21");
                    put("trooper1", "1_28");
                    put("trooper2", "1_28");
                }},
                new HashMap<>() {{
                    put("passel", "217_18");
                    put("senate", "12_167"); // Coruscant: Galactic Senate
                    put("control", "12_127"); // Accepting Trade Federation Control
                    put("blockade", "12_138"); // Our Blockade Is Perfectly Legal
                    put("outrageous", "12_142"); // This Is Outrageous!
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                LS_OUTSIDE_DECK, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void PasselArgenteStatsAreCorrect() {
        /**
         * Title: Passel Argente
         * Side: Dark
         * Type: Republic
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 3
         * Power: 1
         * Ability: 2
         * Forfeit: 3
         * Icons: Republic, Coruscant, Episode I, Virtual Set 17
         * Keywords: Senator
         * Set: Virtual Set 17
         * Lore: A senator known for his ability to deflect blame. It is rumored that Argente receives kickbacks from a few corporations to thwart other companies' developments.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("passel").getBlueprint();

        assertEquals("Passel Argente", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("A senator known for his ability to deflect blame. It is rumored that Argente receives kickbacks from a few corporations to thwart other companies' developments.", card.getLore());
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SENATOR);
        }});
    }

    private VirtualTableScenario Start(String... effects) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("senate"));
        for (String effect : effects) scn.MoveCardsToDSSideOfTable(scn.GetDSCard(effect));
        return scn;
    }

    private float Politics(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().getPolitics(scn.gameState(), scn.GetDSCard("passel"));
    }

    @Test
    public void PasselArgenteIsPoliticsPlusOneForEachOpponentsCharacterHere() {
        //test1: alone, printed 2; test2: opponent's characters here; test3: not elsewhere, not your own
        var scn = Start();
        var senate = scn.GetDSCard("senate");
        scn.MoveCardsToLocation(senate, scn.GetDSCard("passel"));
        assertEquals(2, Politics(scn), scn.epsilon); //test1
        scn.MoveCardsToLocation(senate, scn.GetLSCard("trooper1"), scn.GetLSCard("trooper2"));
        assertEquals(4, Politics(scn), scn.epsilon); //test2
        scn.MoveCardsToLocation(senate, scn.GetDSCard("st1"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
        assertEquals(4, Politics(scn), scn.epsilon); //test3
    }

    @Test
    public void PasselArgenteHasAmbitionAndTaxationAgendas() {
        var scn = Start();
        var passel = scn.GetDSCard("passel");
        scn.MoveCardsToLocation(scn.GetDSCard("senate"), passel);
        assertTrue(Filters.ambition_agenda.accepts(scn.game(), passel));
        assertTrue(Filters.taxation_agenda.accepts(scn.game(), passel));
        assertFalse(Filters.trade_agenda.accepts(scn.game(), passel));
        assertFalse(Filters.justice_agenda.accepts(scn.game(), passel));
    }

    private boolean MayCancel(VirtualTableScenario scn, String effect) {
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        boolean offered = scn.LSCardPlayAvailable(scn.GetLSCard("alter"));
        if (!offered) return false;
        scn.LSPlayCard(scn.GetLSCard("alter"));
        return scn.LSHasCardChoiceAvailable(scn.GetDSCard(effect));
    }

    private boolean MaySuspend(VirtualTableScenario scn, String effect) {
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("republic"));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        if (!scn.LSCardActionAvailable(scn.GetLSCard("republic"), "Suspend")) return false;
        scn.LSUseCardAction(scn.GetLSCard("republic"), "Suspend");
        return scn.LSHasCardChoiceAvailable(scn.GetDSCard(effect));
    }

    private VirtualTableScenario WithMajority(String... effects) {
        var scn = Start(effects);
        scn.MoveCardsToLocation(scn.GetDSCard("senate"), scn.GetDSCard("passel"));
        return scn;
    }

    @Test
    public void PasselArgenteProtectsYourOnlyPoliticalEffectWithSenateMajority() {
        assertFalse(MayCancel(WithMajority("control"), "control"));
        assertFalse(MaySuspend(WithMajority("control"), "control"));
    }

    @Test
    public void PasselArgenteDoesNotProtectPoliticalEffectWithoutMajorityOrWithTwo() {
        //test1: Argente not at the senate; test2: two Political Effects; test3: This Is Outrageous!
        var scn = Start("control");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("passel"));
        assertTrue(MayCancel(scn, "control")); //test1
        scn = Start("control");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("passel"));
        assertTrue(MaySuspend(scn, "control"));
        assertTrue(MayCancel(WithMajority("control", "blockade"), "control")); //test2
        assertTrue(MaySuspend(WithMajority("control", "blockade"), "control"));
        assertTrue(MayCancel(WithMajority("outrageous"), "outrageous")); //test3
        assertTrue(MaySuspend(WithMajority("outrageous"), "outrageous"));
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
