package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_601_142_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "601_142");
                    put("chewie", "2_3"); // Chewbacca
                    put("han", "1_11"); // Han Solo
                    put("luke", "1_19");
                    put("tibrin", "6_87");
                    put("yavin4", "1_135");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void MillenniumFalconStatsAreCorrect() {
        /**
         * Title: Millennium Falcon
         * Side: Light
         * Type: Starship
         * Subtype: STARFIGHTER
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 3
         * Power: 3
         * Maneuver: 5
         * Hyperspeed: 6
         * Forfeit: 7
         * Icons: Starship, Nav Computer, Scomp Link, Legacy Block 1
         * Persona: Falcon
         * Set: Virtual Block 1
         * Lore: Modified YT-1300 freighter. Owned by Lando Calrissian until won by Han in a sabacc game. 26.7 meters long. 'She may not look like much, but she's got it where it counts.'
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("falcon").getBlueprint();

        assertEquals("Millennium Falcon", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(6, card.getHyperspeed(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals("Modified YT-1300 freighter. Owned by Lando Calrissian until won by Han in a sabacc game. 26.7 meters long. 'She may not look like much, but she's got it where it counts.'", card.getLore());
        assertTrue(card.hasPersona(Persona.FALCON));
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.LEGACY_BLOCK_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void MillenniumFalconMayAddTwoPilots() {
        var scn = GetScenario();
        assertEquals(2, scn.GetLSCard("falcon").getBlueprint().getPilotCapacity());
        assertEquals(0, scn.GetLSCard("falcon").getBlueprint().getPassengerCapacity());
        scn.BlueprintModelTypeCheck(scn.GetLSCard("falcon").getBlueprint(), new ArrayList<>() {{
            add(ModelType.MODIFIED_LIGHT_FREIGHTER);
        }});
    }

    private int CostAboard(String pilot) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("falcon"));
        scn.MoveCardsToLSHand(scn.GetLSCard(pilot));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(pilot));
        scn.LSChooseCard(scn.GetLSCard("falcon"));
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard(pilot)));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void MillenniumFalconChewieDeploysMinusThreeAboard() {
        assertEquals(4 - 3, CostAboard("chewie"));
        assertEquals(3, CostAboard("luke"));
    }

    private VirtualTableScenario MoveWithDestiny(int destiny) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveLocationToTable(scn.GetLSCard("yavin4"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.PrepareLSDestiny(destiny);
        scn.LSMoveCard(scn.GetLSCard("falcon"), scn.GetLSCard("yavin4"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void MillenniumFalconDrawingLessThanThreeHasHyperspeedZeroThisTurn() {
        //test1: destiny 2: stays; test2: hyperspeed 0 only this turn
        var scn = MoveWithDestiny(2);
        assertAtLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("falcon")); //test1
        assertEquals(0, scn.GetHyperspeed(scn.GetLSCard("falcon"))); //test2
        scn.SkipToDSTurn();
        assertEquals(6, scn.GetHyperspeed(scn.GetLSCard("falcon")));
    }

    @Test
    public void MillenniumFalconDrawingThreeMoves() {
        var scn = MoveWithDestiny(3);
        assertAtLocation(scn.GetLSCard("yavin4"), scn.GetLSCard("falcon"));
        assertEquals(6, scn.GetHyperspeed(scn.GetLSCard("falcon")));
    }

    private float ImmunityPilotedBy(String... pilots) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("falcon"));
        for (String pilot : pilots) scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard(pilot));
        return AttritionImmunity(scn, scn.GetLSCard("falcon"));
    }

    @Test
    public void MillenniumFalconIsImmuneToAttritionIfHanOrChewiePiloting() {
        assertEquals(4, ImmunityPilotedBy("han"), 0.01);
        assertEquals(4, ImmunityPilotedBy("chewie"), 0.01);
        assertEquals(9, ImmunityPilotedBy("han", "chewie"), 0.01);
        assertEquals(0, ImmunityPilotedBy("luke"), 0.01);
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }
}
