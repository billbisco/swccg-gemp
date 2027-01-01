package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_042_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ackbar", "203_1"); // Admiral Ackbar
                    put("home", "9_74"); // Home One
                    put("luke", "208_8"); // Luke Skywalker, The Rebellion's Hope
                    put("red5", "2_71"); // Red 5
                }},
                new HashMap<>() {{
                    put("hunter", "221_42");
                    put("zuckuss", "220_5");
                    put("lom", "4_91");
                    put("tie", "1_304");
                    put("ponda", "1_190");
                    put("dantooine", "1_282");
                    put("boba", "206_9"); // Boba Fett
                    put("slave", "5_177"); // Slave I
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ZuckussAnd4LOMInMistHunterStatsAreCorrect() {
        /**
         * Title: Zuckuss And 4-LOM In Mist Hunter
         * Side: Dark
         * Type: Starship
         * Subtype: STARFIGHTER
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 5
         * Power: 5
         * Maneuver: 5
         * Hyperspeed: 5
         * Forfeit: 7
         * Icons: Starship, Pilot, Pilot, Independent, Nav Computer, Scomp Link, Virtual Set 21
         * Persona: Mist Hunter
         * Set: Virtual Set 21
         * Lore: Commissioned by a group of Gand venture capitalists headed by Zuckuss. Manufactured by Byblos Drive Yards. Uses repulsorlift technology developed for combat cloud cars.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("hunter").getBlueprint();

        assertEquals("Zuckuss And 4-LOM In Mist Hunter", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals("Commissioned by a group of Gand venture capitalists headed by Zuckuss. Manufactured by Byblos Drive Yards. Uses repulsorlift technology developed for combat cloud cars.", card.getLore());
        assertTrue(card.hasPersona(Persona.MIST_HUNTER));
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.PILOT);
            add(Icon.INDEPENDENT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.BYBLOS_G1A_TRANSPORT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void ZuckussAnd4LOMInMistHunterShowsPrintedGameText() {
        assertEquals("May add 1 pilot. Permanent pilots are •Zuckuss, who provides ability of 4, and •4-LOM. Players may not add power destinies or draw more than one battle destiny here. Immune to attrition < 5.", GetScenario().GetDSCard("hunter").getBlueprint().getGameText());
        assertEquals(1, GetScenario().GetDSCard("hunter").getBlueprint().getPilotCapacity());
    }

    @Test
    public void ZuckussAnd4LOMInMistHunterHasPermanentPilotsZuckussAnd4LOM() {
        //test1: ability of 4; test2: neither may deploy while they are aboard
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("hunter"));
        assertEquals(4, scn.GetDSAbilityAtLocation(scn.GetDSCard("dantooine"))); //test1
        scn.MoveCardsToDSHand(scn.GetDSCard("zuckuss"), scn.GetDSCard("lom"), scn.GetDSCard("ponda"));
        DSReady(scn, 10);
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("ponda")));
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("zuckuss"))); //test2
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("lom")));
    }

    private VirtualTableScenario Battle(String darkShip) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard(darkShip), scn.GetDSCard("slave"), scn.GetLSCard("home"), scn.GetLSCard("red5"));
        scn.BoardAsPilot(scn.GetLSCard("home"), scn.GetLSCard("ackbar"));
        scn.BoardAsPilot(scn.GetLSCard("red5"), scn.GetLSCard("luke"));
        scn.BoardAsPilot(scn.GetDSCard("slave"), scn.GetDSCard("boba"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("dantooine"));
        return scn;
    }

    @Test
    public void ZuckussAnd4LOMInMistHunterLimitsEachPlayerToOneBattleDestinyHere() {
        //test1: without it each draws two; test2: one each
        for (String ship : List.of("tie", "hunter")) {
            var scn = Battle(ship);
            for (String player : List.of(VirtualTableScenario.LS, VirtualTableScenario.DS))
                assertEquals(ship.equals("tie") ? 2 : 1, Math.min(scn.GetBattleDestinyCount(player), scn.GetBattleDestinyLimit(player))); //test1, test2
        }
    }

    @Test
    public void ZuckussAnd4LOMInMistHunterStopsPlayersFromAddingPowerDestinies() {
        //test1: to total power; test2: still to attrition
        var scn = Battle("tie");
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("luke"), "destiny to total power"));
        scn = Battle("hunter");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("luke"), "destiny to total power")); //test1
        scn = Battle("hunter");
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("luke"), "destiny to attrition")); //test2
    }

    @Test
    public void ZuckussAnd4LOMInMistHunterImmuneToAttritionLessThanFive() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("hunter"));
        assertEquals(5, AttritionImmunity(scn, scn.GetDSCard("hunter")), scn.epsilon);
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }
}
