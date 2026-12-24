package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.filters.Filters;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_9_176_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rendezvous", "7_123");
                    put("noicons", "2_60");
                    put("yavin", "1_135");
                }},
                new HashMap<>() {{
                    put("visage", "9_176");
                    put("tie1", "1_304");
                    put("tie2", "1_304");
                    put("tie3", "1_304");
                    put("tie4", "1_304");
                    put("tie5", "1_304");
                    put("vsd", "2_155");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void VisageStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("visage").getBlueprint();

        assertEquals("Visage", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(8, card.getDeployCost(), scn.epsilon);
        assertEquals(8, card.getPower(), scn.epsilon);
        assertEquals(7, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
        assertEquals(6, card.getPilotCapacity());
        assertEquals(8, card.getPassengerCapacity());
        assertEquals(2, card.getVehicleCapacity());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{ add(ModelType.IMPERIAL_CLASS_STAR_DESTROYER); }});
    }

    @Test
    public void VisageMayDeployWithoutPresenceOrForceIconsExceptToRendezvousPoint() {
        var scn = GetScenario();
        var rendezvous = scn.GetLSCard("rendezvous");
        var noicons = scn.GetLSCard("noicons");
        var visage = scn.GetDSCard("visage");
        var vsd = scn.GetDSCard("vsd");
        //test1: a system without Dark Side icons
        //test2: not Rendezvous Point
        //test3: another Star Destroyer may deploy to neither
        scn.StartGame();
        scn.MoveLocationToTable(noicons);
        scn.MoveLocationToTable(rendezvous);
        scn.MoveCardsToDSHand(visage, vsd);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(0, scn.GetDSIconsOnLocation(noicons));
        assertFalse(scn.DSDeployAvailable(vsd)); //test3
        scn.DSDeployCard(visage);
        assertTrue(scn.DSHasCardChoiceAvailable(noicons)); //test1
        assertFalse(scn.DSHasCardChoiceAvailable(rendezvous)); //test2
    }

    @Test
    public void VisagePermanentPilotProvidesAbilityOfOne() {
        var scn = GetScenario();
        var yavin = scn.GetLSCard("yavin");
        var visage = scn.GetDSCard("visage");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, visage);
        assertEquals(1, scn.GetDSAbilityAtLocation(yavin));
    }

    @Test
    public void VisageHoldsFourTIEs() {
        var scn = GetScenario();
        var yavin = scn.GetLSCard("yavin");
        var visage = scn.GetDSCard("visage");
        var tie4 = scn.GetDSCard("tie4");
        var tie5 = scn.GetDSCard("tie5");
        //test1: room for a fourth TIE
        //test2: not for a fifth
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, visage, tie5);
        for (String tie : new String[]{"tie1", "tie2", "tie3"}) {
            scn.RemoveCardZone(scn.GetDSCard(tie));
            scn.gameState().attachCardInStarfighterOrTIECapacitySlot(scn.GetDSCard(tie), visage);
        }
        assertTrue(Filters.hasAvailableStarfighterOrTIECapacity(tie5).accepts(scn.game(), visage)); //test1
        scn.RemoveCardZone(tie4);
        scn.gameState().attachCardInStarfighterOrTIECapacitySlot(tie4, visage);
        assertFalse(Filters.hasAvailableStarfighterOrTIECapacity(tie5).accepts(scn.game(), visage)); //test2
    }
}
