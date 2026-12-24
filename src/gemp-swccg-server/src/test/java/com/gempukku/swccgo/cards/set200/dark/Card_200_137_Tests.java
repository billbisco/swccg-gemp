package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_137_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17");
                    put("chewie", "10_3");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("stinger", "200_137");
                    put("guri", "1107_16"); // Guri (deploy cost 4)
                    put("ds613", "225_18"); // DS-61-3
                    put("dantooine", "1_282"); // Dantooine
                    put("top", "1_194");
                    put("force", "1_249");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void StingerStatsAreCorrect() {
        /**
         * Title: Stinger
         * Side: Dark
         * Type: Starship
         * Subtype: STARFIGHTER
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 2
         * Power: 3
         * Maneuver: 4
         * Hyperspeed: 5
         * Forfeit: 4
         * Icons: Starship, Reflections Ii, Independent, Nav Computer, Scomp Link, Virtual Set 0
         * Set: Virtual Set 0
         * Lore: Constructed by a secretive Surronian hive craftguild. Equipped with H2-1 hyperdrive system and emergency braking jets. Guri's personal starship. Gift from Prince Xizor.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("stinger").getBlueprint();

        assertEquals("Stinger", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Constructed by a secretive Surronian hive craftguild. Equipped with H2-1 hyperdrive system and emergency braking jets. Guri's personal starship. Gift from Prince Xizor.", card.getLore());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.REFLECTIONS_II);
            add(Icon.INDEPENDENT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.SURRONIAN_CONQUEROR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Space(String pilot) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("stinger"));
        if (pilot != null) scn.BoardAsPilot(scn.GetDSCard("stinger"), scn.GetDSCard(pilot));
        return scn;
    }

    private int Cost(String card, String ship) {
        var scn = Space(null);
        scn.MoveCardsToDSHand(scn.GetDSCard(card));
        DSReady(scn, 8);
        return DSPays(scn, card, ship == null ? scn.GetDSStartingLocation() : scn.GetDSCard(ship));
    }

    @Test
    public void StingerMakesGuriDeployMinusThreeAboard() {
        assertEquals(1, Cost("guri", "stinger"));
        assertEquals(4, Cost("guri", null));
        assertEquals(2, Cost("ds613", "stinger"));
    }

    @Test
    public void StingerDeploysSimultaneouslyWithGuriForThreeLess() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToDSHand(scn.GetDSCard("stinger"), scn.GetDSCard("guri"));
        DSReady(scn, 8);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("stinger"));
        for (int i = 0; i < 12 && !scn.AwaitingLSDeployPhaseActions(); i++) {
            if (scn.DSDecisionAvailable("Choose where") || scn.DSDecisionAvailable("Choose location")) scn.DSChooseCard(scn.GetDSCard("dantooine"));
            else if (scn.DSDecisionAvailable("Choose")) scn.DSChooseCard(scn.GetDSCard("guri"));
            else Step(scn);
        }
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("stinger"), scn.GetDSCard("guri")));
        assertEquals(2 + 1, force - scn.GetDSForcePileCount());
    }

    private VirtualTableScenario ControlPhase(String pilot, String light) {
        var scn = Space(pilot);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(light));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.MoveCardsToTopOfDSForcePile(scn.GetDSCard("force"));
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("top"));
        return scn;
    }

    @Test
    public void StingerDrawsTopCardOfReserveDeckOncePerControlPhaseWhileGuriPiloting() {
        //test1: top card of Reserve Deck; test2: once per control phase; test3: the opponent's control phase too; test4: no other phase
        var scn = ControlPhase("guri", "luke");
        scn.DSUseCardAction(scn.GetDSCard("stinger"), "Draw top card of Reserve Deck");
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("top")); //test1
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("stinger"), "Draw top card")); //test2
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("stinger"), "Draw top card")); //test4
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("stinger"), "Draw top card")); //test3
    }

    @Test
    public void StingerDrawsTopCardOfForcePileInsteadIfChewieOrLeiaOnTable() {
        for (String light : List.of("leia", "chewie")) {
            var scn = ControlPhase("guri", light);
            assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("stinger"), "Reserve Deck"));
            scn.DSUseCardAction(scn.GetDSCard("stinger"), "Draw top card of Force Pile");
            scn.PassAllResponses();
            assertInHand(scn.GetDSCard("force"));
        }
    }

    @Test
    public void StingerDrawsNothingWithoutGuriPiloting() {
        var scn = ControlPhase("ds613", "luke");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("stinger"), "Draw top card"));
    }

    @Test
    public void StingerImmuneToAttritionLessThanFiveWhileGuriPiloting() {
        assertEquals(5, Immunity("guri"), 0.001);
        assertEquals(0, Immunity("ds613"), 0.001);
    }

    private float Immunity(String pilot) {
        var scn = Space(pilot);
        return AttritionImmunity(scn, scn.GetDSCard("stinger"));
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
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
        else scn.PlayerPass(decider);
    }
}
