package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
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

public class Card_2_125_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("mines", "2_125");
                    put("kessel", "1_288");
                    put("dantooine", "1_282");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("destroyer", "1_302");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void SpiceMinesOfKesselStatsAreCorrect() {
        /**
         * Title: Spice Mines Of Kessel
         * Side: Dark
         * Type: Effect
         * Subtype: UTINNI
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, A New Hope
         * Keywords: Utinni Effect That Retrieves Force
         * Set: A New Hope
         * Lore: Captives sent to the Kessel spice mines spend the rest of their lives digging for glitterstim, a spice sold throughout the galaxy by smugglers and crime lords.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("mines").getBlueprint();

        assertEquals("Spice Mines Of Kessel", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.UTINNI, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("Captives sent to the Kessel spice mines spend the rest of their lives digging for glitterstim, a spice sold throughout the galaxy by smugglers and crime lords.", card.getLore());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.UTINNI_EFFECT_THAT_RETRIEVES_FORCE);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario MinesTargetLukeAndTrooper() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.CaptureCardWith(scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("mines"));
        DSReady(scn, 6);
        scn.DSDeployCard(scn.GetDSCard("mines"));
        scn.DSChooseCard(scn.GetDSCard("kessel"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        Settle(scn);
        assertEquals(scn.GetDSCard("kessel"), scn.GetDSCard("mines").getAttachedTo());
        assertEquals(scn.GetLSCard("luke"), scn.GetDSCard("mines").getTargetedCard(scn.gameState(), TargetId.UTINNI_EFFECT_TARGET_1));
        assertEquals(scn.GetDSCard("trooper"), scn.GetDSCard("mines").getTargetedCard(scn.gameState(), TargetId.UTINNI_EFFECT_TARGET_2));
        return scn;
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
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

    @Test
    public void SpiceMinesOfKesselReleasesCaptiveWhenTrooperIsLost() {
        var scn = MinesTargetLukeAndTrooper();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.GetLSCard("luke").isCaptive());
        scn.LSInitiateBattle(scn.GetLSStartingLocation());
        for (int i = 0; i < 40 && scn.GetDSCard("trooper").getZone() == Zone.AT_LOCATION; i++) {
            if (DSMayChoose(scn, "trooper")) scn.DSChooseCard(scn.GetDSCard("trooper"));
            else Step(scn);
        }
        for (int i = 0; i < 10 && scn.GetLSCard("luke").isCaptive(); i++) Step(scn);
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("trooper")));
        assertFalse(scn.GetLSCard("luke").isCaptive());
    }

    @Test
    public void SpiceMinesOfKesselRetrievesCaptivesForfeitWhenCaptiveAndTrooperReachKessel() {
        //test1: only the captive is there; test2: both are: Force is retrieved, captive and Effect are lost
        var scn = MinesTargetLukeAndTrooper();
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFillerRange(12).toArray(new PhysicalCardImpl[0]));
        scn.MoveCardsToLocation(scn.GetDSCard("kessel"), scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("vader"));
        StepTo(scn, VirtualTableScenario.DS, Phase.MOVE);
        assertInZone(Zone.ATTACHED, scn.GetDSCard("mines")); //test1
        int lost = scn.GetDSLostPileCount();
        int forfeit = scn.GetForfeit(scn.GetLSCard("luke"));
        scn.BoardAsPassenger(scn.GetDSCard("destroyer"), scn.GetDSCard("trooper"));
        scn.DSPass();
        scn.LSPass();
        Settle(scn);
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("mines"))); //test2
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("luke")));
        assertEquals(lost + 1 - forfeit, scn.GetDSLostPileCount());
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("destroyer"), scn.GetDSCard("trooper")));
    }
}
