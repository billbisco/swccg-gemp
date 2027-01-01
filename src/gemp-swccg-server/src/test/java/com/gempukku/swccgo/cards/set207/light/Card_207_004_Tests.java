package com.gempukku.swccgo.cards.set207.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_207_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dice", "207_4");
                    put("forest", "8_74"); // Endor: Great Forest
                    put("palace", "6_82"); // Jabba's Palace: Entrance Cavern
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("back", "3_126"); // He Hasn't Come Back Yet
                    put("storm", "1_194");
                    put("vader", "1_168");
                    put("cantina", "1_290");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void DiceIbegonStatsAreCorrect() {
        /**
         * Title: Dice Ibegon
         * Side: Light
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 3
         * Power: 2
         * Ability: 3
         * Forfeit: 5
         * Icons: Alien, Virtual Set 7
         * Keywords: Female
         * Species: Florn Lamproid
         * Set: Virtual Set 7
         * Lore: Female companion of Lak Sivrak. A Florn lamproid. Dangerous predator with a poison stinger. Rumored to have mysterious time-shifting attunement to the Force.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("dice").getBlueprint();

        assertEquals("Dice Ibegon", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Female companion of Lak Sivrak. A Florn lamproid. Dangerous predator with a poison stinger. Rumored to have mysterious time-shifting attunement to the Force.", card.getLore());
        assertEquals(Species.FLORN_LAMPROID, card.getSpecies());
        assertEquals(ExpansionSet.SET_7, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.VIRTUAL_SET_7);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void DiceIbegonIsPowerPlusTwoAtJabbasPalaceOrEndorSite() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        scn.MoveLocationToTable(scn.GetLSCard("palace"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("dice"));
        assertEquals(2, scn.GetPower(scn.GetLSCard("dice")));
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSCard("dice"));
        assertEquals(4, scn.GetPower(scn.GetLSCard("dice")));
        scn.MoveCardsToLocation(scn.GetLSCard("palace"), scn.GetLSCard("dice"));
        assertEquals(4, scn.GetPower(scn.GetLSCard("dice")));
    }

    @Test
    public void DiceIbegonIsPlacedInUsedPileIfJustLost() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("dice"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        for (int i = 0; i < 60 && !scn.LSDecisionAvailable("Choose Force to lose or a card from battle"); i++) Step(scn);
        scn.LSChooseCard(scn.GetLSCard("dice"));
        for (int i = 0; i < 20 && scn.IsActiveBattle(); i++) Step(scn);
        assertInZone(Zone.USED_PILE, scn.GetLSCard("dice"));
    }

    private VirtualTableScenario TargetedByInterrupt(String card) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(card));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), card.equals("dice") ? scn.GetLSCard("luke") : scn.GetLSCard("dice"));
        scn.MoveCardsToDSHand(scn.GetDSCard("back"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("back"));
        for (int i = 0; i < 20 && !scn.LSDecisionAvailable("ABOUT_TO_DRAW_DESTINY") && !scn.DSDecisionAvailable("ABOUT_TO_DRAW_DESTINY"); i++) {
            if (mayChoose(scn, VirtualTableScenario.DS, scn.GetLSCard(card))) scn.DSChooseCard(scn.GetLSCard(card));
            else Step(scn);
        }
        return scn;
    }

    private boolean Shuffled(VirtualTableScenario scn) {
        return scn.gameState().getLastMessages().stream().anyMatch(m -> m.contains("shuffle"));
    }

    @Test
    public void DiceIbegonMakesOpponentLoseOneForceThenShuffleBeforeDestinyForInterruptTargetingYourCharacterHere() {
        //test1: the opponent has no choice and neither do you; test2: 1 Force, then the shuffle
        var scn = TargetedByInterrupt("dice");
        for (int i = 0; i < 20 && !scn.DSDecisionAvailable("DESTINY_DRAWN") && !scn.LSDecisionAvailable("DESTINY_DRAWN"); i++) Step(scn);
        assertEquals(1, scn.GetDSLostPileCount()); //test1, test2
        assertTrue(Shuffled(scn));
    }

    @Test
    public void DiceIbegonDoesNothingForInterruptTargetingCharacterElsewhere() {
        var scn = TargetedByInterrupt("luke");
        for (int i = 0; i < 20 && !scn.DSDecisionAvailable("DESTINY_DRAWN") && !scn.LSDecisionAvailable("DESTINY_DRAWN"); i++) Step(scn);
        assertEquals(0, scn.GetDSLostPileCount());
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
