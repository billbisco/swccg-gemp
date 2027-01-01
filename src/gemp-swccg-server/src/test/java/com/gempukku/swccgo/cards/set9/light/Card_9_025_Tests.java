package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_025_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("cruiser", "9_79");
                    put("falcon", "1_143");
                    put("xwing", "1_146");
                    put("kessel", "1_126");
                    put("corvette", "1_140");
                    put("haashn", "9_25");
                }},
                new HashMap<>() {{
                    put("damage", "1_222");
                    put("star", "1_302");
                }},
                30, 30,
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
    public void MajorHaashnStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var bp = scn.GetLSCard("haashn").getBlueprint();

        assertEquals("Major Haash'n", bp.getTitle());
        assertEquals(Side.LIGHT, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(3, bp.getDestiny(), scn.epsilon);
        assertEquals(2, bp.getPower(), scn.epsilon);
        assertEquals(2, bp.getAbility(), scn.epsilon);
        assertEquals(2, bp.getDeployCost(), scn.epsilon);
        assertEquals(3, bp.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<>());
        assertEquals(Species.MON_CALAMARI, bp.getSpecies());
    }

    @Test
    public void MajorHaashnDeploysForTwoLessToStarCruiserOnly() {
        var scn = GetScenario();
        var cruiser = scn.GetLSCard("cruiser");
        var kessel = scn.GetLSCard("kessel");
        var haashn = scn.GetLSCard("haashn");

        scn.StartGame();
        //test1: deploy cost 0 aboard a Star Cruiser; test2: 2 elsewhere
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, cruiser);
        scn.MoveCardsToLSHand(haashn);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(haashn);
        scn.LSChooseCard(cruiser);
        scn.LSChoose("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(cruiser, haashn));
        assertEquals(force, scn.GetLSForcePileCount()); //test1
    }

    @Test
    public void MajorHaashnDeploysForTwoToASite() {
        var scn = GetScenario();
        var haashn = scn.GetLSCard("haashn");

        scn.StartGame();
        scn.MoveCardsToLSHand(haashn);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(haashn, scn.GetLSStartingLocation());
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void MajorHaashnAddsPowerHyperspeedAndArmorToStarCruiserHePilots() {
        var scn = GetScenario();
        var cruiser = scn.GetLSCard("cruiser");
        var kessel = scn.GetLSCard("kessel");
        var haashn = scn.GetLSCard("haashn");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, cruiser);
        scn.BoardAsPilot(cruiser, haashn);
        assertEquals(9, scn.GetPower(cruiser));
        assertEquals(4, scn.GetHyperspeed(cruiser));
        assertEquals(6, scn.GetArmor(cruiser));
    }

    @Test
    public void MajorHaashnAddsOnlyPowerToOtherCapitalStarshipHePilots() {
        var scn = GetScenario();
        var kessel = scn.GetLSCard("kessel");
        var corvette = scn.GetLSCard("corvette");
        var haashn = scn.GetLSCard("haashn");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, corvette);
        int power = scn.GetPower(corvette);
        int armor = scn.GetArmor(corvette);
        int speed = scn.GetHyperspeed(corvette);
        scn.BoardAsPilot(corvette, haashn);
        assertEquals(power + 2, scn.GetPower(corvette));
        assertEquals(armor, scn.GetArmor(corvette));
        assertEquals(speed, scn.GetHyperspeed(corvette));
    }

    @Test
    public void MajorHaashnDoesNotAddPowerToStarfighterHePilots() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var kessel = scn.GetLSCard("kessel");
        var haashn = scn.GetLSCard("haashn");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, xwing);
        scn.BoardAsPilot(xwing, haashn);
        assertEquals(3, scn.GetPower(xwing));
    }

    private void PlayLateralDamageOn(VirtualTableScenario scn, PhysicalCardImpl damage, PhysicalCardImpl system, PhysicalCardImpl target) {
        scn.MoveCardsToDSHand(damage);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(damage);
        scn.DSChooseCard(system);
        scn.DSChooseCard(target);
        scn.PassAllResponses();
    }

    @Test
    public void MajorHaashnCancelsLateralDamageTargetingStarshipAtSameSystem() {
        var scn = GetScenario();
        var cruiser = scn.GetLSCard("cruiser");
        var xwing = scn.GetLSCard("xwing");
        var kessel = scn.GetLSCard("kessel");
        var haashn = scn.GetLSCard("haashn");
        var damage = scn.GetDSCard("damage");

        scn.StartGame();
        //test1: another starship at his system is protected
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, cruiser, xwing);
        scn.BoardAsPilot(cruiser, haashn);
        PlayLateralDamageOn(scn, damage, kessel, xwing);
        assertInZone(Zone.LOST_PILE, damage); //test1
        assertEquals(3, scn.GetPower(xwing));
    }

    @Test
    public void MajorHaashnDoesNotCancelLateralDamageUnlessPilotingStarCruiser() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var kessel = scn.GetLSCard("kessel");
        var corvette = scn.GetLSCard("corvette");
        var haashn = scn.GetLSCard("haashn");
        var damage = scn.GetDSCard("damage");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, corvette, xwing);
        scn.BoardAsPilot(corvette, haashn);
        PlayLateralDamageOn(scn, damage, kessel, xwing);
        assertTrue(scn.IsAttachedTo(kessel, damage));
        assertEquals(0, scn.GetPower(xwing));
    }
}
