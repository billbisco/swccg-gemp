package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_102_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("chewie", "2_3");
                }},
                new HashMap<>() {{
                    put("lieutenantGrond", "8_102");
                    put("devastator", "1_301");
                    put("swoop", "7_314");
                    put("biker1", "8_92");
                    put("biker2", "8_92");
                    put("trooper1", "1_194");
                    put("trooper2", "1_194");
                    put("trooper3", "1_194");
                    put("system", "1_289");
                    put("bunker", "8_160");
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
    public void LieutenantGrondStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("lieutenantGrond").getBlueprint();

        assertEquals("Lieutenant Grond", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.ENDOR);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
    }

    /** Battles with battle destiny 3 and checks what is added to it for the attrition against opponent. */
    private void AssertAttritionAdded(VirtualTableScenario scn, PhysicalCardImpl site, int added, PhysicalCardImpl... others) {
        if (site == scn.GetDSStartingLocation()) {
            scn.StartGame();
        }
        scn.MoveCardsToLocation(site, scn.GetDSCard("lieutenantGrond"), scn.GetLSCard("luke"), scn.GetLSCard("chewie"));
        scn.MoveCardsToLocation(site, others);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(3);
        scn.SkipToDamageSegment(true);
        assertEquals(3 + added, scn.GetUnpaidLSAttrition());
    }

    @Test
    public void LieutenantGrondAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var system = scn.GetDSCard("system");
        var devastator = scn.GetDSCard("devastator");
        var lieutenantGrond = scn.GetDSCard("lieutenantGrond");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, devastator);
        int power = scn.GetPower(devastator);
        scn.BoardAsPilot(devastator, lieutenantGrond);
        assertEquals(power + 2, scn.GetPower(devastator));
    }

    @Test
    public void LieutenantGrondAddsTwoToPowerOfASwoopHeDrives() {
        //test1: 2 more than when a stormtrooper drives
        var scn = GetScenario();
        var swoop = scn.GetDSCard("swoop");
        var trooper1 = scn.GetDSCard("trooper1");
        var lieutenantGrond = scn.GetDSCard("lieutenantGrond");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), swoop);
        scn.BoardAsPilot(swoop, trooper1);
        int power = scn.GetPower(swoop);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper1);
        scn.BoardAsPilot(swoop, lieutenantGrond);
        assertEquals(power + 2, scn.GetPower(swoop)); //test1
    }

    @Test
    public void LieutenantGrondAddsTwoToAttritionForEachBikerScoutAndTrooperPairPresent() {
        //test1: two biker scouts and three stormtroopers are two pairs
        var scn = GetScenario();
        var biker1 = scn.GetDSCard("biker1");
        var biker2 = scn.GetDSCard("biker2");
        var trooper1 = scn.GetDSCard("trooper1");
        var trooper2 = scn.GetDSCard("trooper2");
        var trooper3 = scn.GetDSCard("trooper3");

        AssertAttritionAdded(scn, scn.GetDSStartingLocation(), 4, biker1, biker2, trooper1, trooper2, trooper3); //test1
    }

    @Test
    public void LieutenantGrondAddsNothingToAttritionWithoutABikerScout() {
        var scn = GetScenario();
        var trooper1 = scn.GetDSCard("trooper1");
        var trooper2 = scn.GetDSCard("trooper2");
        var trooper3 = scn.GetDSCard("trooper3");

        AssertAttritionAdded(scn, scn.GetDSStartingLocation(), 0, trooper1, trooper2, trooper3);
    }

    @Test
    public void LieutenantGrondAddsNothingToAttritionAtAnInteriorSite() {
        var scn = GetScenario();
        var bunker = scn.GetDSCard("bunker");
        var biker1 = scn.GetDSCard("biker1");
        var biker2 = scn.GetDSCard("biker2");
        var trooper1 = scn.GetDSCard("trooper1");
        var trooper2 = scn.GetDSCard("trooper2");

        scn.StartGame();
        scn.MoveLocationToTable(bunker);
        AssertAttritionAdded(scn, bunker, 0, biker1, biker2, trooper1, trooper2);
    }
}
