package com.gempukku.swccgo.cards.set2.dark;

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

public class Card_2_133_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("deathstar", "7_117");
                    put("trench", "2_62");
                    put("attackrun", "2_42");
                    put("red2", "2_70");
                    put("biggs", "1_3");
                    put("torpedoes", "1_158");
                    put("xwing", "1_146");
                    put("cannon", "7_162");
                }},
                new HashMap<>() {{
                    put("leader", "2_133");
                    put("tie", "1_304");
                    put("tie2", "1_304");
                    put("tie3", "1_304");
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
    public void ImOnTheLeaderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("leader").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Red 2 and Biggs make an Attack Run; Dark Side follows with the TIEs, plays the Interrupt and draws the destiny. In the Trench Red 2 is maneuver 2. */
    private void AttackRunFollowedBy(VirtualTableScenario scn, int destiny, PhysicalCardImpl... ties) {
        var trench = scn.GetLSCard("trench");
        var attackrun = scn.GetLSCard("attackrun");
        var red2 = scn.GetLSCard("red2");
        var biggs = scn.GetLSCard("biggs");
        var torpedoes = scn.GetLSCard("torpedoes");
        var leader = scn.GetDSCard("leader");
        var deathStar = scn.GetLSCard("deathstar");
        scn.MoveLocationToTable(deathStar);
        scn.MoveCardsToDSHand(leader);
        scn.MoveLocationToTable(trench);
        scn.AttachCardsTo(trench, attackrun);
        scn.MoveCardsToLocation(deathStar, red2);
        scn.MoveCardsToLocation(deathStar, ties);
        scn.BoardAsPilot(red2, biggs);
        scn.AttachCardsTo(red2, torpedoes);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.PrepareDSDestiny(destiny);
        scn.LSChooseAction("Attempt to 'blow away' Death Star");
        PassResponsesUntil(scn, () -> !scn.GetCurrentDecision().getText().contains("esponses"));
        for (var tie : ties) {
            scn.DSChooseCard(tie);
            PassResponsesUntil(scn, () -> !scn.GetCurrentDecision().getText().contains("esponses"));
        }

        scn.LSPass();
        scn.DSPlayCard(leader, "Target starfighter making Attack Run");
        scn.DSChooseCard(red2);
        assertEquals(4 - 2, scn.GetManeuver(red2));
        PassResponsesUntil(scn, () -> !scn.GetCurrentDecision().getText().contains("esponses"));
    }

    private void LSPutsLostCardsInLostPile(VirtualTableScenario scn) {
        while (scn.LSDecisionAvailable("Choose card to put on Lost Pile")) {
            scn.LSDecided(scn.LSGetCardChoices().getFirst());
            scn.PassAllResponses();
        }
    }

    @Test
    public void ImOnTheLeaderMakesAttackingStarfighterLostIfDestinyPlusYourTiesInTrenchIsMoreThanManeuver() {
        var scn = GetScenario();
        //test1: 1 + 2 TIEs is more than maneuver 2
        var red2 = scn.GetLSCard("red2");
        var tie = scn.GetDSCard("tie");
        var tie2 = scn.GetDSCard("tie2");
        scn.StartGame();
        AttackRunFollowedBy(scn, 1, tie, tie2);
        LSPutsLostCardsInLostPile(scn);
        assertInZone(Zone.LOST_PILE, red2, scn.GetDSCard("leader")); //test1
    }

    @Test
    public void ImOnTheLeaderDoesNotMakeStarfighterLostIfTotalIsEqualToManeuver() {
        var scn = GetScenario();
        //test1: 0 + 2 TIEs; the TIE at the Dantooine system does not count
        var red2 = scn.GetLSCard("red2");
        var trench = scn.GetLSCard("trench");
        var tie = scn.GetDSCard("tie");
        var tie2 = scn.GetDSCard("tie2");
        var tie3 = scn.GetDSCard("tie3");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tie3);
        AttackRunFollowedBy(scn, 0, tie, tie2);
        assertAtLocation(trench, red2); //test1
    }

    @Test
    public void ImOnTheLeaderCannotTargetStarfighterThatIsNotMakingAnAttackRun() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var leader = scn.GetDSCard("leader");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        scn.MoveCardsToDSHand(leader);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), xwing, tie);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(leader, "weapon destiny"));
        assertFalse(scn.DSCardPlayAvailable(leader, "Attack Run"));
    }

    /** An X-wing fires its cannon for free at a TIE of maneuver 3 and draws the destiny. */
    private void LSFiresAtTie(VirtualTableScenario scn, int destiny) {
        var cannon = scn.GetLSCard("cannon");
        var tie = scn.GetDSCard("tie");
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(cannon);
        scn.LSChooseCard(tie);
        scn.LSDecided(0);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    private void DSPlaysLeaderOnXwing(VirtualTableScenario scn) {
        var xwing = scn.GetLSCard("xwing");
        var cannon = scn.GetLSCard("cannon");
        var leader = scn.GetDSCard("leader");
        var tie = scn.GetDSCard("tie");
        scn.MoveCardsToDSHand(leader);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), xwing, tie);
        scn.AttachCardsTo(xwing, cannon);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        scn.DSPlayCard(leader);
        assertTrue(scn.DSHasCardChoicesAvailable(xwing, tie));
        scn.DSChooseCard(xwing);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, leader);
    }

    @Test
    public void ImOnTheLeaderAddsOneToWeaponDestinyDrawsOfAnyStarfighterForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: Light Side's X-wing may be chosen too; 3 + 1 is more than maneuver 3
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        DSPlaysLeaderOnXwing(scn);
        scn.SkipToPhase(Phase.BATTLE);
        LSFiresAtTie(scn, 3);
        assertTrue(tie.isHit()); //test1
    }

    @Test
    public void ImOnTheLeaderAddsNoMoreThanOneToWeaponDestinyDraws() {
        var scn = GetScenario();
        //test1: 2 + 1 is not more than maneuver 3
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        DSPlaysLeaderOnXwing(scn);
        scn.SkipToPhase(Phase.BATTLE);
        LSFiresAtTie(scn, 2);
        assertFalse(tie.isHit()); //test1
    }

    @Test
    public void ImOnTheLeaderStopsAddingToWeaponDestinyDrawsAfterThatTurn() {
        var scn = GetScenario();
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        DSPlaysLeaderOnXwing(scn);
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.BATTLE);
        LSFiresAtTie(scn, 3);
        assertFalse(tie.isHit());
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
