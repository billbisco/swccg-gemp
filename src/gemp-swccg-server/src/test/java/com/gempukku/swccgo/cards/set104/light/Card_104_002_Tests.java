package com.gempukku.swccgo.cards.set104.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_104_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rogue", "104_2");
                    put("pilot", "1_27");
                    put("speeder", "3_69");
                    put("speeder2", "104_3");
                    put("perimeter", "3_56");
                    put("corridor", "3_58");
                    put("trooper", "1_28");
                    put("landspeeder", "1_149");
                }},
                new HashMap<>() {{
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
    public void LoneRogueStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("rogue").getBlueprint();

        assertEquals("Lone Rogue", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.ESB_INTRO_TWO_PLAYER, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** A character is at the given site; it is Light Side's control phase with 2 Force or more. */
    private void Setup(VirtualTableScenario scn, PhysicalCardImpl character, PhysicalCardImpl site, int force) {
        scn.StartGame();
        if (site.getZone() != Zone.LOCATIONS) {
            scn.MoveLocationToTable(site);
        }
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("speeder"), scn.GetLSCard("landspeeder"));
        scn.MoveCardsToLocation(site, character);
        scn.MoveCardsToLSHand(scn.GetLSCard("rogue"));
        scn.EnsureLSForcePile(force);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(force);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
    }

    @Test
    public void LoneRogueTakesT47IntoHandForTwoForceWhenYourPilotIsAtExteriorHothSite() {
        var scn = GetScenario();
        //test1: a T-47, not another vehicle
        //test2: 2 Force used, Lost Interrupt
        var rogue = scn.GetLSCard("rogue");
        var pilot = scn.GetLSCard("pilot");
        var speeder = scn.GetLSCard("speeder");
        var perimeter = scn.GetLSCard("perimeter");

        Setup(scn, pilot, perimeter, 2);
        scn.LSPlayCard(rogue, "Take a T-47 into hand");
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoiceAvailable(speeder)); //test1
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(speeder);
        scn.PassAllResponses();
        assertInHand(speeder);
        assertEquals(0, scn.GetLSForcePileCount()); //test2
        assertInZone(Zone.TOP_OF_LOST_PILE, rogue);
    }

    @Test
    public void LoneRogueCannotTakeT47WithOneForce() {
        var scn = GetScenario();
        var rogue = scn.GetLSCard("rogue");
        var pilot = scn.GetLSCard("pilot");
        var perimeter = scn.GetLSCard("perimeter");

        Setup(scn, pilot, perimeter, 1);
        assertFalse(scn.LSCardPlayAvailable(rogue));
    }

    @Test
    public void LoneRogueCannotTakeT47WhenPilotIsAtInteriorHothSite() {
        var scn = GetScenario();
        var rogue = scn.GetLSCard("rogue");
        var pilot = scn.GetLSCard("pilot");
        var corridor = scn.GetLSCard("corridor");

        Setup(scn, pilot, corridor, 2);
        assertFalse(scn.LSCardPlayAvailable(rogue));
    }

    @Test
    public void LoneRogueCannotTakeT47WhenPilotIsAtExteriorSiteOnAnotherPlanet() {
        var scn = GetScenario();
        var rogue = scn.GetLSCard("rogue");
        var pilot = scn.GetLSCard("pilot");

        Setup(scn, pilot, scn.GetDSStartingLocation(), 2);
        assertFalse(scn.LSCardPlayAvailable(rogue));
    }

    @Test
    public void LoneRogueCannotTakeT47WhenOnlyNonPilotIsThere() {
        var scn = GetScenario();
        var rogue = scn.GetLSCard("rogue");
        var perimeter = scn.GetLSCard("perimeter");
        var trooper = scn.GetLSCard("trooper");

        Setup(scn, trooper, perimeter, 2);
        assertFalse(scn.LSCardPlayAvailable(rogue));
    }

    @Test
    public void LoneRogueAddsOneBattleDestinyWhenYourPilotedT47IsDefendingAloneAtSite() {
        var scn = GetScenario();
        var rogue = scn.GetLSCard("rogue");
        var speeder = scn.GetLSCard("speeder");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), speeder, vader);
        scn.MoveCardsToLSHand(rogue);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPass();
        scn.LSPlayCard(rogue, "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void LoneRogueDoesNotAddBattleDestinyWhenT47IsNotAlone() {
        var scn = GetScenario();
        var rogue = scn.GetLSCard("rogue");
        var speeder = scn.GetLSCard("speeder");
        var trooper = scn.GetLSCard("trooper");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), speeder, trooper, vader);
        scn.MoveCardsToLSHand(rogue);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(rogue));
    }

    @Test
    public void LoneRogueDoesNotAddBattleDestinyWhenT47IsAttacking() {
        var scn = GetScenario();
        var rogue = scn.GetLSCard("rogue");
        var speeder = scn.GetLSCard("speeder");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), speeder, vader);
        scn.MoveCardsToLSHand(rogue);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertFalse(scn.LSCardPlayAvailable(rogue));
    }
}
