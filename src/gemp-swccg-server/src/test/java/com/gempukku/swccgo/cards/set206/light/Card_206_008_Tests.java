package com.gempukku.swccgo.cards.set206.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_206_008_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "206_8");
                    put("rey", "204_9"); // Rey
                    put("solo", "204_11"); // Solo ([Episode VII] Han)
                    put("chewie", "204_4"); // Chewie With Bowcaster ([Episode VII])
                    put("han", "102_2"); // Han (no [Episode VII] icon)
                    put("chewbacca", "104_1"); // Chewie (no [Episode VII] icon)
                    put("tibrin", "6_87"); // (parsec 2)
                    put("hoth", "3_55"); // (parsec 5)
                    put("yavin", "1_135"); // (parsec 4)
                }},
                new HashMap<>() {{
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void TheFalconStatsAreCorrect() {
        /**
         * Title: The Falcon
         * Side: Light
         * Type: Starship
         * Subtype: STARFIGHTER
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 3
         * Power: 3
         * Maneuver: 4
         * Hyperspeed: 6
         * Forfeit: 7
         * Icons: Starship, Episode Vii, Nav Computer, Resistance, Scomp Link, Virtual Set 6
         * Persona: Falcon
         * Set: Virtual Set 6
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("falcon").getBlueprint();

        assertEquals("The Falcon", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(6, card.getHyperspeed(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertTrue(card.hasPersona(Persona.FALCON));
        assertEquals(ExpansionSet.SET_6, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.EPISODE_VII);
            add(Icon.NAV_COMPUTER);
            add(Icon.RESISTANCE);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_6);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.HEAVILY_MODIFIED_LIGHT_FREIGHTER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Piloted(String... pilots) {
        var scn = Start();
        for (String system : List.of("tibrin", "hoth", "yavin")) scn.MoveLocationToTable(scn.GetLSCard(system));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("falcon"));
        for (String pilot : pilots) scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard(pilot));
        return scn;
    }

    @Test
    public void TheFalconCarriesTwoPilotsAndTwoPassengers() {
        var scn = Start();
        assertEquals(2, scn.GetLSCard("falcon").getBlueprint().getPilotCapacity());
        assertEquals(2, scn.GetLSCard("falcon").getBlueprint().getPassengerCapacity());
    }

    @Test
    public void TheFalconHasManeuverSixAndImmunityToAttritionWhileEpisodeVIIChewieHanOrReyPiloting() {
        for (String pilot : List.of("rey", "solo", "chewie", "han", "chewbacca")) {
            var scn = Piloted(pilot);
            boolean named = List.of("rey", "solo", "chewie").contains(pilot);
            assertEquals(named ? 6 : 4, scn.GetManeuver(scn.GetLSCard("falcon")));
            assertEquals(named ? 5 : 0, AttritionImmunity(scn, scn.GetLSCard("falcon")), scn.epsilon);
        }
    }

    @Test
    public void TheFalconNeedsReyPilotingNotPassenger() {
        var scn = Piloted("han");
        scn.BoardAsPassenger(scn.GetLSCard("falcon"), scn.GetLSCard("rey"));
        assertEquals(4, scn.GetManeuver(scn.GetLSCard("falcon")));
    }

    private void Move(VirtualTableScenario scn, String text, PhysicalCardImpl to) {
        scn.LSUseCardAction(scn.GetLSCard("falcon"), text);
        for (int i = 0; i < 20 && !scn.CardsAtLocation(to, scn.GetLSCard("falcon")); i++) {
            if (mayChoose(scn, VirtualTableScenario.LS, to)) scn.LSChooseCard(to);
            else Step(scn);
        }
        Settle(scn);
        assertAtLocation(to, scn.GetLSCard("falcon"));
        scn.DSPass();
    }

    @Test
    public void TheFalconMayMakeAdditionalMoveDuringYourMovePhaseOncePerGame() {
        //test1: a second move in one move phase; test2: once per game
        var scn = Piloted("han");
        StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
        scn.LSActivateForceCheat(6);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("falcon"), "additional move"));
        StepTo(scn, VirtualTableScenario.LS, Phase.MOVE);
        Move(scn, "Move using hyperspeed", scn.GetLSCard("hoth"));
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("falcon"), "Move using hyperspeed"));
        Move(scn, "additional move", scn.GetLSCard("yavin")); //test1
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("falcon"), "additional move"));
        StepTo(scn, VirtualTableScenario.DS, Phase.MOVE);
        StepTo(scn, VirtualTableScenario.LS, Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(scn.GetLSCard("falcon")));
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("falcon"), "additional move")); //test2
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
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
