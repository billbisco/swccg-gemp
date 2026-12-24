package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_262_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("harc", "601_262");
                    put("leader", "2_4"); // Commander Evram Lajaie (leader)
                    put("luke", "1_19");
                    put("falcon", "1_143");
                    put("tibrin", "6_87");
                    put("immediate", "12_38");
                    put("trooper", "1_28");
                    put("light", "1_125"); // Death Star: Trash Compactor (no Dark Side Force icon)
                }},
                new HashMap<>() {{
                    put("eriadu", "102_7"); // no Light Side Force icon
                    put("core", "1_283"); // Death Star: Central Core (no Light Side Force icon)
                    put("cantina", "1_290");
                    put("commander", "2_91"); // Imperial Commander (leader)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void HarcSeffStatsAreCorrect() {
        /**
         * Title: Harc Seff
         * Side: Light
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Armor: 3
         * Forfeit: 4
         * Icons: Alien, Pilot, Special Edition, Legacy Block 2
         * Keywords: Accountant
         * Species: Ishi Tib
         * Set: Virtual Block 2
         * Lore: Ishi Tib accountant. Experienced administrator. Freelance consultant. Worked for many planetary governors. Knows how to get the most out of any taxation scheme.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("harc").getBlueprint();

        assertEquals("Harc Seff", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Ishi Tib accountant. Experienced administrator. Freelance consultant. Worked for many planetary governors. Knows how to get the most out of any taxation scheme.", card.getLore());
        assertEquals(Species.ISHI_TIB, card.getSpecies());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.SPECIAL_EDITION);
            add(Icon.LEGACY_BLOCK_2);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ACCOUNTANT);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void HarcSeffAddsTwoToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("harc"));
        assertEquals(3 + 2, scn.GetPower(scn.GetLSCard("falcon")));
    }

    private float Generation(VirtualTableScenario scn, String player) {
        return scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), player);
    }

    private float HarcAdds(String player, String... locations) {
        float[] generation = new float[2];
        for (int harc = 0; harc < 2; harc++) {
            var scn = Start();
            for (String location : locations) scn.MoveLocationToTable(location.equals("light") ? scn.GetLSCard("light") : scn.GetDSCard(location));
            if (harc == 1) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("harc"));
            generation[harc] = Generation(scn, player);
        }
        return generation[1] - generation[0];
    }

    @Test
    public void HarcSeffAddsOneToYourForceGenerationForEachOfOpponentsNonBattlegroundLocations() {
        //test1: one for each; test2: not a battleground, not your own location; test3: only yours
        assertEquals(1, HarcAdds(VirtualTableScenario.LS, "eriadu"), 0); //test1
        assertEquals(2, HarcAdds(VirtualTableScenario.LS, "eriadu", "core"), 0);
        assertEquals(0, HarcAdds(VirtualTableScenario.LS, "cantina", "light"), 0); //test2
        assertEquals(0, HarcAdds(VirtualTableScenario.DS, "eriadu", "core"), 0); //test3
    }

    private int CostOf(String card, boolean harcHere) {
        var scn = Start();
        scn.MoveCardsToLocation(harcHere ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("harc"));
        scn.MoveCardsToLSHand(scn.GetLSCard(card));
        LSReady(scn, 6);
        return LSPays(scn, card, scn.GetDSStartingLocation());
    }

    @Test
    public void HarcSeffLetsYourLeadersDeployForTwoLessToSameSite() {
        //test1: a leader; test2: a leader to another site; test3: not a leader
        assertEquals(CostOf("leader", false) - 2, CostOf("leader", true)); //test1, test2
        assertEquals(3, CostOf("luke", true)); //test3
    }

    @Test
    public void HarcSeffDoesNotReduceDeployCostOfOpponentsLeaders() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("harc"));
        scn.MoveCardsToDSHand(scn.GetDSCard("commander"));
        DSReady(scn, 6);
        assertEquals(3, DSPays(scn, "commander", scn.GetDSStartingLocation()));
    }

    @Test
    public void HarcSeffTakesImmediateEffectIntoHandFromReserveDeckOncePerGame() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("harc"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("immediate"), scn.GetLSCard("trooper"));
        scn.LSUseCardAction(scn.GetLSCard("harc"), "Immediate Effect");
        for (int i = 0; i < 10 && !LSMayChoose(scn, "immediate"); i++) Step(scn);
        assertTrue(LSOnlySees(scn, "trooper"));
        scn.LSChooseCard(scn.GetLSCard("immediate"));
        Settle(scn);
        assertInHand(scn.GetLSCard("immediate"));
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("harc"), "Immediate Effect"));
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private int LSPays(VirtualTableScenario scn, String card, PhysicalCardImpl target) {
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(card));
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
    }

    private int DSPays(VirtualTableScenario scn, String card, PhysicalCardImpl target) {
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard(card));
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        return force - scn.GetDSForcePileCount();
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
