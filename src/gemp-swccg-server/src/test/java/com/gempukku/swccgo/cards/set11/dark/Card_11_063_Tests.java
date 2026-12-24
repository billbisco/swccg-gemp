package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_11_063_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jarjar", "11_4");
                    put("han", "1_11");
                    put("trooper", "1_28");
                    put("leia", "1_17");
                    put("wedge", "2_23");
                }},
                new HashMap<>() {{
                    put("sebulba", "11_63");
                    put("vader", "1_168");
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
    public void SebulbaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("sebulba").getBlueprint();

        assertEquals("Sebulba", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(Species.DUG, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void PresentWithJarJar(VirtualTableScenario scn, int force) {
        var jarjar = scn.GetLSCard("jarjar");
        var sebulba = scn.GetDSCard("sebulba");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), sebulba, jarjar);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.DrainDSForcePileTo(force);
        scn.DSPass();
        scn.LSPass();
    }

    @Test
    public void SebulbaTargetIsPowerMinusThreeForRemainderOfTurnOncePerBattle() {
        var scn = GetScenario();
        //test1: only the opponent's characters of ability less than 3
        //test2: 1 Force, power -3
        //test3: once per battle
        var han = scn.GetLSCard("han");
        var trooper = scn.GetLSCard("trooper");
        var wedge = scn.GetLSCard("wedge");
        var sebulba = scn.GetDSCard("sebulba");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), sebulba, vader, han, wedge, trooper);
        scn.DSActivateForceCheat(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        int force = scn.GetDSForcePileCount();
        int power = scn.GetPower(wedge);
        scn.DSUseCardAction(sebulba, "Reduce");
        assertTrue(scn.DSHasCardChoicesAvailable(wedge, trooper)); //test1
        assertTrue(scn.DSHasCardChoicesNotAvailable(han, vader));
        scn.DSChooseCard(wedge);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test2
        assertEquals(Math.max(0, power - 3), scn.GetPower(wedge));
        scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(sebulba)); //test3
    }

    @Test
    public void SebulbaCannotReducePowerOutsideBattle() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var sebulba = scn.GetDSCard("sebulba");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), sebulba, trooper);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(sebulba));
    }

    @Test
    public void SebulbaPlacesJarJarOutOfPlayForThreeForceDuringYourControlPhase() {
        var scn = GetScenario();
        var jarjar = scn.GetLSCard("jarjar");
        var trooper = scn.GetLSCard("trooper");
        var sebulba = scn.GetDSCard("sebulba");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), sebulba, jarjar, trooper);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(sebulba, "Place Jar Jar out of play");
        scn.DSChooseCard(jarjar);
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, jarjar);
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    @Test
    public void SebulbaCannotPlaceJarJarOutOfPlayInAnotherPhaseOrWhenNotPresentWithHim() {
        var scn = GetScenario();
        var jarjar = scn.GetLSCard("jarjar");
        var sebulba = scn.GetDSCard("sebulba");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), sebulba);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), jarjar);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(sebulba));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), jarjar);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(sebulba));
    }
}
