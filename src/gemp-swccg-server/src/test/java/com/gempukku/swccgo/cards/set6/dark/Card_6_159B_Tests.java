package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_159B_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("door", "6_159");
                    put("chamber", "6_162");
                    put("pit", "6_166");
                    put("vader", "1_168");
                    put("stormtrooper", "1_194");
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
    public void TrapDoorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("door").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Dark Side holds the card at the end of its deploy phase. */
    private void DeployPhaseEnds(VirtualTableScenario scn) {
        var door = scn.GetDSCard("door");
        scn.MoveCardsToDSHand(door);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPass();
        scn.LSPass();
    }

    private void Locations(VirtualTableScenario scn) {
        var chamber = scn.GetDSCard("chamber");
        var pit = scn.GetDSCard("pit");
        scn.MoveLocationToTable(chamber);
        scn.MoveLocationToTable(pit);
    }

    /** Dark Side targets Luke (ability 4) and draws this destiny. */
    private void DropsLuke(VirtualTableScenario scn, int destiny) {
        var luke = scn.GetLSCard("luke");
        var door = scn.GetDSCard("door");
        DeployPhaseEnds(scn);
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(door);
        scn.DSChooseCard(luke);
        scn.PassAllResponsesUntil("");
        assertInZone(Zone.USED_PILE, door);
    }

    @Test
    public void TrapDoorRelocatesCharacterToRancorPitWhenDestinyPlusTwoExceedsAbility() {
        var scn = GetScenario();
        //test1: 3 + 2 against 4
        var luke = scn.GetLSCard("luke");
        var chamber = scn.GetDSCard("chamber");
        var pit = scn.GetDSCard("pit");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        Locations(scn);
        scn.MoveCardsToLocation(chamber, luke, vader);
        DropsLuke(scn, 3);
        assertAtLocation(pit, luke); //test1
        assertAtLocation(chamber, vader);
    }

    @Test
    public void TrapDoorDoesNothingWhenDestinyPlusTwoEqualsAbility() {
        var scn = GetScenario();
        //test1: 2 + 2 against 4
        var luke = scn.GetLSCard("luke");
        var chamber = scn.GetDSCard("chamber");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        Locations(scn);
        scn.MoveCardsToLocation(chamber, luke, vader);
        DropsLuke(scn, 2);
        assertAtLocation(chamber, luke); //test1
    }

    private void LukeIsCaptive(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var chamber = scn.GetDSCard("chamber");
        var vader = scn.GetDSCard("vader");
        Locations(scn);
        scn.MoveCardsToLocation(chamber, luke, vader);
        scn.CaptureCardWith(vader, luke);
        assertTrue(luke.isCaptive());
    }

    @Test
    public void TrapDoorReleasesCaptiveToLightSideOfRancorPit() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var pit = scn.GetDSCard("pit");

        scn.StartGame();
        LukeIsCaptive(scn);
        DropsLuke(scn, 3);
        assertAtLocation(pit, luke);
        assertFalse(luke.isCaptive());
    }

    @Test
    public void TrapDoorCaptiveStaysWhenDestinyPlusTwoEqualsAbility() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        LukeIsCaptive(scn);
        DropsLuke(scn, 2);
        assertTrue(luke.isCaptive());
        assertTrue(scn.IsAttachedTo(vader, luke));
    }

    @Test
    public void TrapDoorTargetsAnyCharacterAtAudienceChamberOnly() {
        var scn = GetScenario();
        //test1: your own as well
        //test2: opponent's character at Rancor Pit does not matter
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var door = scn.GetDSCard("door");
        var chamber = scn.GetDSCard("chamber");
        var pit = scn.GetDSCard("pit");
        var vader = scn.GetDSCard("vader");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        Locations(scn);
        scn.MoveCardsToLocation(chamber, luke, vader);
        scn.MoveCardsToLocation(site, stormtrooper);
        scn.MoveCardsToLocation(pit, trooper); //test2
        DeployPhaseEnds(scn);
        scn.DSPlayCard(door);
        assertTrue(scn.DSHasCardChoicesAvailable(luke, vader)); //test1
        assertTrue(scn.DSHasCardChoicesNotAvailable(stormtrooper, trooper));
    }

    @Test
    public void TrapDoorCannotBePlayedWithYourCharacterAtRancorPit() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var door = scn.GetDSCard("door");
        var chamber = scn.GetDSCard("chamber");
        var pit = scn.GetDSCard("pit");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        Locations(scn);
        scn.MoveCardsToLocation(chamber, luke);
        scn.MoveCardsToLocation(pit, stormtrooper);
        DeployPhaseEnds(scn);
        assertFalse(scn.DSCardPlayAvailable(door));
    }

    @Test
    public void TrapDoorCannotBePlayedAtEndOfOpponentsDeployPhase() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var door = scn.GetDSCard("door");
        var chamber = scn.GetDSCard("chamber");

        scn.StartGame();
        Locations(scn);
        scn.MoveCardsToLocation(chamber, luke);
        scn.MoveCardsToDSHand(door);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPass();
        assertFalse(scn.DSCardPlayAvailable(door));
        scn.DSPass();
        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(door));
    }
}
