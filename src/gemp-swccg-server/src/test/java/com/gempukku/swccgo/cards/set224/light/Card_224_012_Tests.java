package com.gempukku.swccgo.cards.set224.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_224_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("gauntlet", "224_12");
                    put("bo", "217_30");
                    put("luke", "1_19");
                    put("din", "214_18");
                    put("sabine", "207_9");
                }},
                new HashMap<>() {{
                    put("barrier", "1_249");
                    put("dantooine", "1_282");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void BoKatansGauntletStarfighterStatsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("gauntlet").getBlueprint();

        assertEquals("Bo-Katan's Gauntlet Starfighter", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_24, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(6, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(2, card.getPilotCapacity(), scn.epsilon);
        assertEquals(4, card.getPassengerCapacity(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.INDEPENDENT);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_24);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.KOMRK_CLASS_FIGHTER_TRANSPORT);
        }});
    }

    private VirtualTableScenario Table(boolean deployed) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        if (deployed) scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetLSCard("gauntlet"));
        return scn;
    }

    @Test
    public void BoKatansGauntletStarfighterPermanentPilotProvidesAbilityOfTwo() {
        var scn = Table(true);
        assertEquals(2, scn.GetLSAbilityAtLocation(scn.GetDSCard("dantooine")));
    }

    @Test
    public void BoKatansGauntletStarfighterIsPowerPlusThreeWhileBoKatanPiloting() {
        //test1: no other pilot; test2: Bo-Katan as a passenger; test3: Bo-Katan piloting
        var scn = Table(true);
        assertEquals(4, scn.GetPower(scn.GetLSCard("gauntlet"))); //test1
        scn.BoardAsPassenger(scn.GetLSCard("gauntlet"), scn.GetLSCard("bo"));
        assertEquals(4, scn.GetPower(scn.GetLSCard("gauntlet"))); //test2
        scn = Table(true);
        scn.BoardAsPilot(scn.GetLSCard("gauntlet"), scn.GetLSCard("bo"));
        assertEquals(4 + 3, scn.GetPower(scn.GetLSCard("gauntlet"))); //test3
    }

    @Test
    public void BoKatansGauntletStarfighterIsImmuneToAttritionLessThanFour() {
        var scn = Table(true);
        assertEquals(4, AttritionImmunity(scn, scn.GetLSCard("gauntlet")), scn.epsilon);
    }

    private boolean BarrierWorksOnLuke(boolean boKatan) {
        var scn = Table(true);
        if (boKatan) scn.BoardAsPilot(scn.GetLSCard("gauntlet"), scn.GetLSCard("bo"));
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("barrier"));
        scn.EnsureDSForcePile(3);
        scn.SkipToLSTurn();
        LSReady(scn, 6);
        scn.LSDeployCard(scn.GetLSCard("luke"));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("barrier"), "Prevent");
        scn.DSUseCardAction(scn.GetDSCard("barrier"), "Prevent");
        Settle(scn);
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("barrier")) || scn.GetDSUsedPile().contains(scn.GetDSCard("barrier")));
        return scn.game().getModifiersQuerying().mayNotMove(scn.gameState(), scn.GetLSCard("luke"));
    }

    @Test
    public void BoKatansGauntletStarfighterCancelsImperialBarrierWhileBoKatanPiloting() {
        assertTrue(BarrierWorksOnLuke(false));
        assertFalse(BarrierWorksOnLuke(true));
    }

    @Test
    public void BoKatansGauntletStarfighterDeploysAMandalorianAboardFromReserveDeckOncePerGame() {
        //test1: Mandalorians only; test2: aboard; test3: once per game
        var scn = Table(true);
        scn.SkipToLSTurn();
        LSReady(scn, 8);
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("luke"), scn.GetLSCard("din"), scn.GetLSCard("sabine"));
        scn.LSUseCardAction(scn.GetLSCard("gauntlet"), "Deploy a Mandalorian");
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("sabine"))); //test1
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("luke")));
        scn.LSChooseCard(scn.GetLSCard("din"));
        for (int i = 0; i < 10 && scn.LSAnyDecisionsAvailable() && scn.LSDecisionAvailable("capacity"); i++) scn.LSChooseOption("Pilot");
        Settle(scn);
        assertTrue(scn.IsAboard(scn.GetLSCard("gauntlet"), scn.GetLSCard("din"))); //test2
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("gauntlet"), "Deploy a Mandalorian")); //test3
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 100 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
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

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
