package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_11_062_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jarjar", "11_4");
                    put("obiwan", "1_20");
                    put("rebel", "1_28");
                    put("luke", "1_19");
                    put("chewie", "2_3");
                }},
                new HashMap<>() {{
                    put("sebulba", "11_62");
                    put("trooper", "1_194");
                }},
                20,
                20,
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
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(Species.DUG, card.getSpecies());
    }

    @Test
    public void SebulbaReducesPowerOfOpponentsCharacterOfAbilityLessThanThreeForRemainderOfTurn() {
        var scn = GetScenario();
        var jarjar = scn.GetLSCard("jarjar");
        var obiwan = scn.GetLSCard("obiwan");
        var rebel = scn.GetLSCard("rebel");
        var luke = scn.GetLSCard("luke");
        var chewie = scn.GetLSCard("chewie");
        var sebulba = scn.GetDSCard("sebulba");
        var trooper = scn.GetDSCard("trooper");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        //test1: only opponent's characters of ability less than 3 may be targeted; test2: power -3
        //test3: uses 1 Force; test4: once per battle; test5: until end of the turn
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, sebulba, trooper, luke, obiwan, jarjar, rebel, chewie);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(sebulba, "Reduce a character's power");
        assertTrue(scn.DSHasCardChoicesAvailable(rebel, chewie)); //test1
        assertTrue(scn.DSHasCardChoicesNotAvailable(luke, obiwan, jarjar, trooper, sebulba)); //test1
        scn.DSChooseCard(chewie);
        scn.PassAllResponses();
        assertEquals(6 - 3, scn.GetPower(chewie)); //test2
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test3
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(sebulba, "Reduce")); //test4
        scn.MoveCardsToLocation(lsSite, luke, obiwan, jarjar, rebel, chewie);
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.MOVE);
        assertEquals(6 - 3, scn.GetPower(chewie)); //test5
        scn.SkipToLSTurn();
        assertEquals(6, scn.GetPower(chewie)); //test5
    }

    @Test
    public void SebulbaMayNotTargetCharacterAtAnotherSite() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var chewie = scn.GetLSCard("chewie");
        var sebulba = scn.GetDSCard("sebulba");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, sebulba, luke);
        scn.MoveCardsToLocation(lsSite, chewie);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.DSExpectDecision("weapons");
        assertFalse(scn.DSCardActionAvailable(sebulba, "Reduce"));
    }

    @Test
    public void SebulbaPlacesJarJarOutOfPlayForThreeForce() {
        var scn = GetScenario();
        var jarjar = scn.GetLSCard("jarjar");
        var sebulba = scn.GetDSCard("sebulba");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, sebulba, jarjar);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(sebulba, "Place Jar Jar out of play");
        scn.DSChooseCard(jarjar);
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, jarjar);
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    @Test
    public void SebulbaMayNotPlaceJarJarOutOfPlayWithOnlyTwoForce() {
        var scn = GetScenario();
        var jarjar = scn.GetLSCard("jarjar");
        var sebulba = scn.GetDSCard("sebulba");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, sebulba, jarjar);
        scn.DSChooseAction("Activate Force");
        scn.DSDecided(2);
        scn.LSDecided(2);
        scn.PassActivateActions();
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(2, scn.GetDSForcePileCount());
        assertFalse(scn.DSCardActionAvailable(sebulba, "Jar Jar"));
    }
}
