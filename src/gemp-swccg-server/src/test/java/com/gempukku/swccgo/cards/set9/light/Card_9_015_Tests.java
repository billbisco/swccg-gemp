package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("pilot", "9_15");
                    put("gray2", "9_70");
                    put("red2", "2_70");
                    put("ion", "2_81");
                    put("torpedoes", "1_158");
                    put("speeder", "3_66");
                    put("marketplace", "12_85");
                    put("biggs", "1_3");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void GraySquadronYwingPilotStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("pilot").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.REBEL);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GRAY_SQUADRON);
        }});
    }

    @Test
    public void GraySquadronYwingPilotAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        //test1: a starship
        //test2: a vehicle
        var pilot = scn.GetLSCard("pilot");
        var red2 = scn.GetLSCard("red2");
        var speeder = scn.GetLSCard("speeder");
        var marketplace = scn.GetLSCard("marketplace");
        scn.StartGame();
        scn.MoveLocationToTable(marketplace);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), red2);
        scn.MoveCardsToLocation(marketplace, speeder);
        scn.BoardAsPilot(red2, pilot);
        assertEquals(3 + 2, scn.GetPower(red2)); //test1
        scn.MoveCardsToLSHand(pilot);
        scn.BoardAsPilot(speeder, pilot);
        assertEquals(3 + 2, scn.GetPower(speeder)); //test2
    }

    /** The starship battles a TIE at Tibrin. */
    private void LSBattlesTieWith(VirtualTableScenario scn, PhysicalCardImpl starship) {
        var tie = scn.GetDSCard("tie");
        var system = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(system, starship, tie);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(system);
        scn.PassAllResponses();
    }

    @Test
    public void GraySquadronYwingPilotDrawsOneBattleDestinyWhenPilotingAYwing() {
        var scn = GetScenario();
        var pilot = scn.GetLSCard("pilot");
        var gray2 = scn.GetLSCard("gray2");
        scn.StartGame();
        scn.BoardAsPilot(gray2, pilot);
        LSBattlesTieWith(scn, gray2);
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void GraySquadronYwingPilotDrawsNoBattleDestinyWhenPilotingAnXwing() {
        var scn = GetScenario();
        var pilot = scn.GetLSCard("pilot");
        var red2 = scn.GetLSCard("red2");
        scn.StartGame();
        scn.BoardAsPilot(red2, pilot);
        LSBattlesTieWith(scn, red2);
        assertEquals(0, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void GraySquadronYwingPilotDrawsNoBattleDestinyAsPassenger() {
        var scn = GetScenario();
        var pilot = scn.GetLSCard("pilot");
        var gray2 = scn.GetLSCard("gray2");
        var biggs = scn.GetLSCard("biggs");
        scn.StartGame();
        scn.BoardAsPilot(gray2, biggs);
        scn.BoardAsPassenger(gray2, pilot);
        LSBattlesTieWith(scn, gray2);
        assertEquals(0, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void GraySquadronYwingPilotDoesNotAddBattleDestinyWhenOneCanBeDrawnOtherwise() {
        var scn = GetScenario();
        var pilot = scn.GetLSCard("pilot");
        var gray2 = scn.GetLSCard("gray2");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.BoardAsPilot(gray2, pilot, luke);
        LSBattlesTieWith(scn, gray2);
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    /** The Y-wing fires the weapon at the TIE of maneuver 3 with a 2 and a 5 on top of the Reserve Deck. */
    private void YwingFiresAtTie(VirtualTableScenario scn, PhysicalCardImpl weapon) {
        var gray2 = scn.GetLSCard("gray2");
        var tie = scn.GetDSCard("tie");
        scn.AttachCardsTo(gray2, weapon);
        LSBattlesTieWith(scn, gray2);
        assertEquals(3, scn.GetManeuver(tie));
        scn.PrepareLSDestiny(5);
        scn.PrepareLSDestiny(2);
        scn.LSUseCardAction(weapon);
        scn.LSChooseCard(tie);
    }

    @Test
    public void GraySquadronYwingPilotMayDrawTwoWeaponDestinyAndChooseOneWhenHisStarshipFiresAnIonCannon() {
        var scn = GetScenario();
        //test1: the 5 is chosen and is more than maneuver 3
        var pilot = scn.GetLSCard("pilot");
        var gray2 = scn.GetLSCard("gray2");
        var ion = scn.GetLSCard("ion");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        scn.BoardAsPilot(gray2, pilot);
        YwingFiresAtTie(scn, ion);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(pilot, "Draw two and choose one"));
        scn.LSUseCardAction(pilot, "Draw two and choose one");
        PassResponsesUntil(scn, () -> !scn.GetCurrentDecision().getText().contains("esponses"));
        scn.LSChooseCard(scn.GetLSDestiny(5));
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertTrue(scn.IsIonized(tie)); //test1
        assertEquals(0, scn.GetManeuver(tie));
    }

    @Test
    public void GraySquadronYwingPilotMayDeclineToDrawTwoWeaponDestiny() {
        var scn = GetScenario();
        //test1: the 2 is not more than maneuver 3
        var pilot = scn.GetLSCard("pilot");
        var gray2 = scn.GetLSCard("gray2");
        var ion = scn.GetLSCard("ion");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        scn.BoardAsPilot(gray2, pilot);
        YwingFiresAtTie(scn, ion);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(pilot, "Draw two and choose one"));
        scn.LSPass();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.IsIonized(tie)); //test1
    }

    private void DrawTwoIsNeverOffered(VirtualTableScenario scn) {
        var pilot = scn.GetLSCard("pilot");
        PassResponsesUntil(scn, () -> {
            assertFalse(scn.LSDecisionAvailable("responses") && scn.LSCardActionAvailable(pilot));
            return scn.AwaitingDSWeaponsSegmentActions();
        });
    }

    @Test
    public void GraySquadronYwingPilotDrawsOneWeaponDestinyForOtherWeapons() {
        var scn = GetScenario();
        var pilot = scn.GetLSCard("pilot");
        var gray2 = scn.GetLSCard("gray2");
        var torpedoes = scn.GetLSCard("torpedoes");
        scn.StartGame();
        scn.BoardAsPilot(gray2, pilot);
        YwingFiresAtTie(scn, torpedoes);
        DrawTwoIsNeverOffered(scn);
    }

    @Test
    public void GraySquadronYwingPilotDoesNotHelpIonCannonOfStarshipHeDoesNotPilot() {
        var scn = GetScenario();
        var pilot = scn.GetLSCard("pilot");
        var gray2 = scn.GetLSCard("gray2");
        var ion = scn.GetLSCard("ion");
        var biggs = scn.GetLSCard("biggs");
        var red2 = scn.GetLSCard("red2");
        scn.StartGame();
        scn.BoardAsPilot(gray2, biggs);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), red2);
        scn.BoardAsPilot(red2, pilot);
        YwingFiresAtTie(scn, ion);
        DrawTwoIsNeverOffered(scn);
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }
}
