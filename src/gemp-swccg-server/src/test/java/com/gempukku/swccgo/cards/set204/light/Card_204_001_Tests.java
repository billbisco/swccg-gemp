package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_204_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bb8", "204_1");
                    put("tekka", "204_7"); // Lor San Tekka (Resistance leader)
                    put("threepio", "1_5"); // C-3PO
                    put("finn", "204_6"); // Finn (not a leader)
                    put("leia", "1_17"); // Leia Organa (leader, not Resistance)
                    put("throne", "1_138"); // Yavin 4: Massassi Throne Room (not a battleground)
                }},
                new HashMap<>() {{
                    put("garindan", "1_177"); // Garindan (spy)
                    put("sisters", "1_195"); // Tonnika Sisters (spies)
                    put("vader", "1_168");
                    put("elis", "1_243"); // Elis Helrot
                    put("spy", "3_90"); // Probe Droid (spy)
                    put("bolt", "1_205"); // Restraining Bolt
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void BB8BeebeeAteStatsAreCorrect() {
        /**
         * Title: BB-8 (Beebee-Ate)
         * Side: Light
         * Type: Droid
         * Uniqueness: UNIQUE
         * Destiny: Math.PI
         * Deploy: 2
         * Power: 1
         * Forfeit: 4
         * Icons: Droid, Episode Vii, Nav Computer, Virtual Set 4
         * Persona: Bb8
         * Set: Virtual Set 4
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("bb8").getBlueprint();

        assertEquals("BB-8 (Beebee-Ate)", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Math.PI, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertTrue(card.hasPersona(Persona.BB8));
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.EPISODE_VII);
            add(Icon.NAV_COMPUTER);
            add(Icon.VIRTUAL_SET_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void Bb8HasAlternateDestiny() {
        var scn = Start();
        assertEquals(2 * Math.PI, scn.GetLSCard("bb8").getBlueprint().getAlternateDestiny(), 0.001);
    }

    private int Drain(String companion, boolean battleground) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("throne"));
        var site = battleground ? scn.GetDSStartingLocation() : scn.GetLSCard("throne");
        scn.MoveCardsToLocation(site, scn.GetLSCard("bb8"), scn.GetLSCard(companion));
        scn.SkipToLSTurn(Phase.CONTROL);
        return LSDrain(scn, site);
    }

    @Test
    public void Bb8WithResistanceLeaderAtBattlegroundSiteAddsOneToForceDrain() {
        assertEquals(2, Drain("tekka", true));
        assertEquals(1, Drain("finn", true));
        assertEquals(1, Drain("leia", true));
        assertEquals(0, Drain("tekka", false));
    }

    private VirtualTableScenario MovePhase() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("bb8"), scn.GetDSCard("garindan"), scn.GetDSCard("sisters"));
        scn.MakeCardGoUndercover(scn.GetDSCard("garindan"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("spy"));
        scn.MakeCardGoUndercover(scn.GetDSCard("spy"));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("bb8"), "Used Pile"));
        StepTo(scn, VirtualTableScenario.LS, Phase.MOVE);
        return scn;
    }

    @Test
    public void Bb8DuringYourMovePhaseMayGoToUsedPileToBreakCoverOfUndercoverSpiesHere() {
        var scn = MovePhase();
        scn.LSUseCardAction(scn.GetLSCard("bb8"), "Used Pile");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("bb8"));
        assertFalse(scn.GetDSCard("garindan").isUndercover());
        assertTrue(scn.GetDSCard("spy").isUndercover());
    }

    @Test
    public void Bb8MayGoToUsedPileWithoutUndercoverSpyHere() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("bb8"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(scn.GetLSCard("bb8"), "Used Pile");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("bb8"));
    }

    private boolean ElisMayTransport(boolean fromHere, boolean bb8) {
        var scn = Start();
        scn.MoveCardsToLocation(fromHere ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        if (bb8) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("bb8"));
        scn.MoveCardsToDSHand(scn.GetDSCard("elis"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        return scn.DSCardPlayAvailable(scn.GetDSCard("elis")); //there is only one other site
    }

    @Test
    public void Bb8StopsElisHelrotTransportingToOrFromHere() {
        for (boolean fromHere : new boolean[]{true, false}) {
            assertTrue(ElisMayTransport(fromHere, false));
            assertFalse(ElisMayTransport(fromHere, true));
        }
    }

    @Test
    public void Bb8IsImmuneToRestrainingBolt() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("bb8"), scn.GetLSCard("threepio"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("bolt"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("bolt"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("threepio")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("bb8")));
    }

    private int LSDrain(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.LSForceDrainAt(location);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        int amount = scn.GetForceDrainTotal();
        scn.PassAllResponses();
        while (scn.AwaitingDSForceLossPayment()) {
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return amount;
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
        else if (prompt.startsWith("Choose card to p")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }
}
