package com.gempukku.swccgo.cards.set211.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_211_061_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "1_21");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("sebulba", "211_61");
                    put("espa", "11_93"); // Tatooine: Mos Espa
                    put("junkyard", "12_178"); // Tatooine: Watto's Junkyard
                    put("tie", "1_304");
                    put("black3", "1_300"); // Black 3 (needs a pilot)
                    put("dantooine", "1_282");
                    put("vader", "1_168");
                    put("watto", "11_65"); // Watto
                    put("slave", "12_180"); // No Money, No Parts, No Deal! / You're A Slave?
                    put("storm", "1_194");
                    put("bast", "1_165");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void SebulbaStatsAreCorrect() {
        /**
         * Title: Sebulba
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 3
         * Power: 4
         * Ability: 2
         * Forfeit: 5
         * Icons: Alien, Episode I, Pilot, Tatooine, Virtual Set 11
         * Species: Dug
         * Set: Virtual Set 11
         * Lore: Bad tempered Dug from Pixelito. He was about to turn Jar Jar into orange goo, until Anakin intervened.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("sebulba").getBlueprint();

        assertEquals("Sebulba", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Bad tempered Dug from Pixelito. He was about to turn Jar Jar into orange goo, until Anakin intervened.", card.getLore());
        assertEquals(Species.DUG, card.getSpecies());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.EPISODE_I);
            add(Icon.PILOT);
            add(Icon.TATOOINE);
            add(Icon.VIRTUAL_SET_11);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Table() {
        var scn = GetScenario();
        scn.MoveOutOfPlay(scn.GetDSCard("slave"));
        scn.StartGame();
        return scn;
    }

    @Test
    public void SebulbaAddsTwoToPowerOfAnythingHePilots() {
        var scn = Table();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("black3"));
        scn.BoardAsPilot(scn.GetDSCard("black3"), scn.GetDSCard("sebulba"));
        assertEquals(1 + 2, scn.GetPower(scn.GetDSCard("black3")));
    }

    @Test
    public void SebulbaDeploysFreeToMosEspa() {
        for (boolean espa : new boolean[]{true, false}) {
            var scn = Table();
            scn.MoveLocationToTable(scn.GetDSCard("espa"));
            scn.MoveCardsToHand(scn.GetDSCard("sebulba"));
            DSReady(scn, 5);
            assertEquals(espa ? 0 : 3, DSPays(scn, "sebulba", espa ? scn.GetDSCard("espa") : scn.GetDSStartingLocation()));
        }
    }

    private int Attrition(boolean tatooine, boolean here) {
        var scn = Table();
        PhysicalCardImpl battle = tatooine ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(battle, scn.GetDSCard("vader"), scn.GetLSCard("obiwan"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(here ? battle : tatooine ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation(), scn.GetDSCard("sebulba"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(battle);
        scn.PrepareDSDestiny(3);
        int attrition = 0;
        for (int i = 0; i < 100 && scn.IsActiveBattle(); i++) {
            if (scn.IsAttritionCalculated()) attrition = Math.max(attrition, scn.GetUnpaidLSAttrition());
            Step(scn);
        }
        return attrition;
    }

    @Test
    public void SebulbaAddsOneToAttritionAgainstOpponentHereOnlyWhileOnTatooine() {
        int none = Attrition(true, false);
        assertEquals(none + 1, Attrition(true, true));
        assertEquals(none, Attrition(false, true));
    }

    @Test
    public void SebulbaAddsOneToYourForceGenerationWhileOnTatooine() {
        for (boolean tatooine : new boolean[]{true, false}) {
            var scn = Table();
            float dark = Generation(scn, VirtualTableScenario.DS);
            float light = Generation(scn, VirtualTableScenario.LS);
            scn.MoveCardsToLocation(tatooine ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("sebulba"));
            assertEquals(dark + (tatooine ? 1 : 0), Generation(scn, VirtualTableScenario.DS), scn.epsilon);
            assertEquals(light, Generation(scn, VirtualTableScenario.LS), scn.epsilon);
        }
    }

    private float Generation(VirtualTableScenario scn, String player) {
        return scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), player);
    }

    private VirtualTableScenario Slave(boolean sebulba) {
        var scn = Table();
        scn.MoveLocationToTable(scn.GetDSCard("junkyard"));
        scn.MoveLocationToTable(scn.GetDSCard("espa"));
        scn.MoveCardsToSideOfTable(scn.GetDSCard("slave"));
        scn.GetDSCard("slave").setObjectiveDeploymentComplete(true);
        scn.MoveCardsToLocation(scn.GetDSCard("junkyard"), scn.GetDSCard("watto"));
        scn.MoveCardsToLocation(scn.GetDSCard("espa"), scn.GetDSCard("storm"));
        if (sebulba) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("sebulba"));
        scn.MoveCardsToHand(scn.GetDSCard("bast"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.GetDSCard("slave").isFlipped());
        scn.DSUseCardAction(scn.GetDSCard("slave"), "Place card face down");
        for (int i = 0; i < 40 && !(scn.LSAnyDecisionsAvailable() && scn.GetAwaitingDecisionParams(VirtualTableScenario.LS).containsKey("results")); i++) {
            if (mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("bast"))) scn.DSChooseCard(scn.GetDSCard("bast"));
            else Step(scn);
        }
        scn.LSChooseOption(scn.LSGetMultipleChoices().stream().filter(x -> x.toLowerCase().contains("lose")).findFirst().orElseThrow());
        for (int i = 0; i < 40 && !scn.DSDecisionAvailable("Draw a card") && !scn.AwaitingLSDeployPhaseActions(); i++) Step(scn);
        return scn;
    }

    @Test
    public void SebulbaMayDrawTopCardOfReserveDeckWhenYoureASlavePlacesCardInUsedPile() {
        for (boolean draw : new boolean[]{true, false}) {
            var scn = Slave(true);
            assertInZone(Zone.USED_PILE, scn.GetDSCard("bast"));
            int hand = scn.GetDSHandCount();
            if (draw) scn.DSChooseYes();
            else scn.DSChooseNo();
            Settle(scn);
            assertEquals(hand + (draw ? 1 : 0), scn.GetDSHandCount());
        }
    }

    @Test
    public void SebulbaMustBeOnTableForDrawWithYoureASlave() {
        assertTrue(Slave(false).AwaitingLSDeployPhaseActions());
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

    private int DSPays(VirtualTableScenario scn, String card, PhysicalCardImpl target) {
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard(card));
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        return force - scn.GetDSForcePileCount();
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
