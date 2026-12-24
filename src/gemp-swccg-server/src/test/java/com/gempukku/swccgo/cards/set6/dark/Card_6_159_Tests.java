package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import com.gempukku.swccgo.common.*;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Trap Door */
public class Card_6_159_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11"); // Han Solo
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("card", "6_159"); // Trap Door
                    put("pit", "6_166"); // Jabba's Palace: Rancor Pit
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("6_162"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TrapDoorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Trap Door", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** It is the end of the deploy phase; these cards are in the Audience Chamber and the Rancor Pit is on table. */
    private VirtualTableScenario GetEndOfDeployScenario(boolean darkTurn, boolean pitGuarded, boolean captive, int destiny) {
        var scn = GetScenario();
        var chamber = scn.GetDSStartingLocation();
        var pit = scn.GetDSCard("pit");
        scn.StartGame();
        scn.MoveLocationToTable(pit);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("han"), scn.GetDSCard("tarkin"));
        if (captive)
            scn.CaptureCardWith(scn.GetDSCard("tarkin"), scn.GetLSCard("han"));
        if (pitGuarded)
            scn.MoveCardsToLocation(pit, scn.GetDSFiller(1));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        if (darkTurn)
            scn.SkipToDSTurn(Phase.DEPLOY);
        else
            scn.SkipToLSTurn(Phase.DEPLOY);
        if (destiny >= 0)
            scn.PrepareDSDestiny(destiny);
        else
            scn.DSActivateForceCheat(scn.GetDSReserveDeckCount());
        assertFalse(scn.AwaitingDSDeployPhaseActions() && scn.DSCardPlayAvailable(scn.GetDSCard("card")));
        scn.PassDeployActions();
        return scn;
    }

    private void OpenTrapDoorUnder(VirtualTableScenario scn, PhysicalCardImpl target) {
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.DSChooseCard(target);
        scn.PassAllResponses();
    }

    @Test
    public void TrapDoorRelocatesTargetToRancorPitWhenDestinyPlusTwoExceedsAbility() {
        var scn = GetEndOfDeployScenario(true, false, false, 2); // 2 + 2 > 3
        OpenTrapDoorUnder(scn, scn.GetLSCard("han"));
        assertAtLocation(scn.GetDSCard("pit"), scn.GetLSCard("han"));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void TrapDoorTargetStaysWhenDestinyPlusTwoEqualsAbility() {
        var scn = GetEndOfDeployScenario(true, false, false, 1); // 1 + 2 = 3
        OpenTrapDoorUnder(scn, scn.GetLSCard("han"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"));
    }

    @Test
    public void TrapDoorTargetStaysWhenTheDestinyDrawFails() {
        var scn = GetScenario();
        var chamber = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("pit"));
        scn.MoveCardsToLocation(chamber, scn.GetLSFiller(1)); // ability 1
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSActivateForceCheat(scn.GetDSReserveDeckCount());
        scn.PassDeployActions();
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetLSFiller(1));
        scn.PassAllResponses();
        assertAtLocation(chamber, scn.GetLSFiller(1));
    }

    @Test
    public void TrapDoorReleasesCaptiveToTheLightSideOfRancorPitWithoutAChoiceToEscape() {
        var scn = GetEndOfDeployScenario(true, false, true, 2);
        OpenTrapDoorUnder(scn, scn.GetLSCard("han"));
        assertAtLocation(scn.GetDSCard("pit"), scn.GetLSCard("han"));
        assertFalse(scn.GetLSCard("han").isCaptive());
        assertTrue(scn.IsCardActive(scn.GetLSCard("han")));
    }

    @Test
    public void TrapDoorMayNotBePlayedWithYourCharacterAtRancorPit() {
        var scn = GetEndOfDeployScenario(true, true, false, 2);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void TrapDoorMayNotBePlayedAtTheEndOfOpponentsDeployPhase() {
        var scn = GetEndOfDeployScenario(false, false, false, 2);
        assertEquals(Phase.BATTLE, scn.GetCurrentPhase()); // no response to the end of the phase was offered
        assertInHand(scn.GetDSCard("card"));
    }

    @Test
    public void TrapDoorMayTargetYourOwnCharacter() {
        var scn = GetEndOfDeployScenario(true, false, false, 2);
        OpenTrapDoorUnder(scn, scn.GetDSCard("tarkin"));
        assertAtLocation(scn.GetDSCard("pit"), scn.GetDSCard("tarkin"));
    }

    protected VirtualTableScenario GetScenarioWithOtherCards() {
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
    public void TrapDoorCaptiveStaysWhenDestinyPlusTwoEqualsAbility() {
        var scn = GetScenarioWithOtherCards();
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
        var scn = GetScenarioWithOtherCards();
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
}
