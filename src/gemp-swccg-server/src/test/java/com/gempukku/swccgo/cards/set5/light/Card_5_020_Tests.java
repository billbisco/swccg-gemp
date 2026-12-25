package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_5_020_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("disorder", "5_20");
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("motti", "1_164");
                    put("droid", "2_99");
                    put("fett", "5_91");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CivilDisorderStatsAreCorrect() {
        /**
         * Title: Civil Disorder
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Icons: Effect, Cloud City
         * Set: Cloud City
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("disorder").getBlueprint();

        assertEquals("Civil Disorder", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    /** Light Side has three cards with ability on table, Dark Side two: one more does not end the Effect. */
    private VirtualTableScenario OpponentsDeployPhase(String card) {
        var scn = Start();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("disorder"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetLSCard("obiwan"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("motti"), scn.GetDSCard("fett"));
        if (card != null) scn.MoveCardsToDSHand(scn.GetDSCard(card));
        DSReady(scn, 8);
        if (card != null) {
            scn.DSDeployCard(scn.GetDSCard(card));
            scn.DSChooseCard(scn.GetDSStartingLocation());
            scn.PassAllResponses();
        }
        return scn;
    }

    private int ForceLost(String card) {
        var scn = OpponentsDeployPhase(card);
        int lost = scn.GetDSLostPileCount();
        StepTo(scn, VirtualTableScenario.DS, Phase.BATTLE);
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("disorder"));
        return scn.GetDSLostPileCount() - lost;
    }

    @Test
    public void CivilDisorderMakesOpponentLoseTwoForceUnlessTheyDeployedCardWithAbility() {
        //test1: nothing deployed; test2: a droid has no ability; test3: a character with ability
        assertEquals(2, ForceLost(null)); //test1
        assertEquals(2, ForceLost("droid")); //test2
        assertEquals(0, ForceLost("trooper")); //test3
    }

    @Test
    public void CivilDisorderIsLostWhenOpponentHasMoreCardsWithAbility() {
        //test1: as many; test2: one more
        var scn = OpponentsDeployPhase("trooper");
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("disorder")); //test1
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
        StepTo(scn, VirtualTableScenario.DS, Phase.BATTLE);
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("disorder"))); //test2
    }

    @Test
    public void CivilDisorderDeploysOnOpponentsSideOfTableAndIsImmuneToAlter() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("disorder"));
        LSReady(scn, 2);
        scn.LSDeployCard(scn.GetLSCard("disorder"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("disorder"));
        assertEquals(VirtualTableScenario.DS, scn.GetLSCard("disorder").getZoneOwner());
        assertTrue(ImmuneTo(scn, scn.GetLSCard("disorder"), Title.Alter));
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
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
