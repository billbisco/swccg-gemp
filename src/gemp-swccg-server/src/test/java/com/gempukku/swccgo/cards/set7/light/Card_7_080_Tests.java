package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Weapons Display */
public class Card_7_080_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("weaponsDisplay", "7_80");
                    put("corvette", "1_140"); // Corellian Corvette
                    put("xwing", "1_146"); // X-wing
                    put("yavin", "1_135"); // Yavin 4
                    put("torpedoes", "1_158"); // Proton Torpedoes
                    put("torpedoes2", "1_158"); // Proton Torpedoes
                    put("quad", "1_159"); // Quad Laser Cannon
                    put("atgar", "3_72"); // Atgar Laser Cannon
                    put("dual", "3_74"); // Dual Laser Cannon
                    put("rifle", "1_152"); // Blaster
                    put("speeder", "104_3"); // Rebel Snowspeeder
                    put("plains", "12_79"); // Battle Plains
                    put("t47", "3_67"); // Rogue 2
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("turbo", "1_323"); // Turbolaser Battery
                    put("turbo2", "1_323"); // Turbolaser Battery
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
    public void WeaponsDisplayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("weaponsDisplay").getBlueprint();
        
        assertEquals("Weapons Display", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void WeaponsDisplayYourStarshipsWithTwoOrMoreStarshipWeaponsArePowerPlusTwo() {
        var scn = GetScenario();
        //test1: one weapon
        //test2: two weapons
        //test3: not opponent's
        var weaponsDisplay = scn.GetLSCard("weaponsDisplay");
        var xwing = scn.GetLSCard("xwing");
        var yavin = scn.GetLSCard("yavin");
        var torpedoes = scn.GetLSCard("torpedoes");
        var torpedoes2 = scn.GetLSCard("torpedoes2");
        var destroyer = scn.GetDSCard("destroyer");
        var turbo = scn.GetDSCard("turbo");
        var turbo2 = scn.GetDSCard("turbo2");
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, xwing, destroyer);
        int power = scn.GetPower(xwing);
        int opponents = scn.GetPower(destroyer);
        scn.MoveCardsToLSSideOfTable(weaponsDisplay);
        scn.AttachCardsTo(xwing, torpedoes);
        assertEquals(power, scn.GetPower(xwing)); //test1
        scn.AttachCardsTo(xwing, torpedoes2);
        assertEquals(power + 2, scn.GetPower(xwing)); //test2
        scn.AttachCardsTo(destroyer, turbo, turbo2);
        assertEquals(opponents, scn.GetPower(destroyer)); //test3
    }

    @Test
    public void WeaponsDisplayDeploysAStarshipVehicleOrArtilleryWeaponFromLostPileOncePerDeployPhaseForTwoForce() {
        var scn = GetScenario();
        //test1: not a character weapon
        //test2: 2 Force, the weapon itself free
        //test3: once per deploy phase
        var weaponsDisplay = scn.GetLSCard("weaponsDisplay");
        var xwing = scn.GetLSCard("xwing");
        var yavin = scn.GetLSCard("yavin");
        var torpedoes = scn.GetLSCard("torpedoes");
        var atgar = scn.GetLSCard("atgar");
        var dual = scn.GetLSCard("dual");
        var rifle = scn.GetLSCard("rifle");
        var t47 = scn.GetLSCard("t47");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, xwing);
        scn.MoveCardsToLocation(dstart, t47);
        scn.MoveCardsToLSSideOfTable(weaponsDisplay);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.MoveCardsToTopOfLSLostPile(torpedoes, dual, atgar, rifle);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(weaponsDisplay);
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoicesAvailable(torpedoes, dual, atgar));
        assertEquals(3, scn.LSGetSelectableCount()); //test1
        scn.LSChooseCard(dual);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(t47, dual));
        assertEquals(force - 2, scn.GetLSForcePileCount()); //test2
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(weaponsDisplay)); //test3
    }
}
