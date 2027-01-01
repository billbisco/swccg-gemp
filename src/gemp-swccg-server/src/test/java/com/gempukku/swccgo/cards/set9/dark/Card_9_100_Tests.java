package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_100_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                    put("claw", "4_11");
                    put("claw2", "4_11");
                }},
                new HashMap<>() {{
                    put("godherdt", "9_100");
                    put("devastator", "1_301");
                    put("dreadnaught", "106_13");
                    put("black3", "1_300");
                    put("stalker", "3_152");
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
    public void CaptainGodherdtStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("godherdt").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CAPTAIN);
        }});
    }

    @Test
    public void CaptainGodherdtAddsThreeToPowerOfCapitalStarshipHePilots() {
        var scn = GetScenario();
        //test1: a Star Destroyer
        //test2: any other capital starship, without its armor or hyperspeed going up
        //test3: nothing for a starfighter
        var godherdt = scn.GetDSCard("godherdt");
        var devastator = scn.GetDSCard("devastator");
        var dreadnaught = scn.GetDSCard("dreadnaught");
        var black3 = scn.GetDSCard("black3");
        scn.StartGame();
        var system = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(system, devastator, dreadnaught, black3);
        scn.BoardAsPilot(devastator, godherdt);
        assertEquals(9 + 3, scn.GetPower(devastator)); //test1
        int power = scn.GetPower(dreadnaught);
        int armor = scn.GetArmor(dreadnaught);
        int hyperspeed = scn.GetHyperspeed(dreadnaught);
        scn.MoveCardsToDSHand(godherdt);
        scn.BoardAsPilot(dreadnaught, godherdt);
        assertEquals(9, scn.GetPower(devastator));
        assertEquals(power + 3, scn.GetPower(dreadnaught)); //test2
        assertEquals(armor, scn.GetArmor(dreadnaught));
        assertEquals(hyperspeed, scn.GetHyperspeed(dreadnaught));
        scn.MoveCardsToDSHand(godherdt);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), black3);
        scn.BoardAsPilot(black3, godherdt);
        assertEquals(1, scn.GetPower(black3)); //test3
    }

    @Test
    public void CaptainGodherdtAddsOneToArmorAndHyperspeedWhileAboardStarDestroyer() {
        var scn = GetScenario();
        //test1: as pilot
        //test2: as passenger too, without the power
        var godherdt = scn.GetDSCard("godherdt");
        var devastator = scn.GetDSCard("devastator");
        var stalker = scn.GetDSCard("stalker");
        scn.StartGame();
        var system = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(system, devastator, stalker);
        scn.BoardAsPilot(devastator, godherdt);
        assertEquals(6 + 1, scn.GetArmor(devastator)); //test1
        assertEquals(3 + 1, scn.GetHyperspeed(devastator));
        assertEquals(7, scn.GetArmor(stalker));
        scn.MoveCardsToDSHand(godherdt);
        scn.BoardAsPassenger(devastator, godherdt);
        assertEquals(6 + 1, scn.GetArmor(devastator)); //test2
        assertEquals(3 + 1, scn.GetHyperspeed(devastator));
        assertEquals(9, scn.GetPower(devastator));
    }

    /** Godherdt is on the Devastator at Dantooine; an X-wing with a Landing Claw is at the system. */
    private void ClawAt(VirtualTableScenario scn, PhysicalCardImpl system) {
        var xwing = scn.GetLSCard("xwing");
        var claw = scn.GetLSCard("claw");
        var godherdt = scn.GetDSCard("godherdt");
        var devastator = scn.GetDSCard("devastator");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), devastator);
        scn.BoardAsPassenger(devastator, godherdt);
        scn.MoveCardsToLocation(system, xwing);
        scn.AttachCardsTo(xwing, claw);
    }

    @Test
    public void CaptainGodherdtMayCancelOneLandingClawAtSameSystemDuringEachOfYourMovePhases() {
        var scn = GetScenario();
        //test1: not before your move phase
        //test2: one Landing Claw is canceled
        //test3: not a second one this move phase
        var xwing2 = scn.GetLSCard("xwing2");
        var claw = scn.GetLSCard("claw");
        var claw2 = scn.GetLSCard("claw2");
        var godherdt = scn.GetDSCard("godherdt");
        scn.StartGame();
        ClawAt(scn, scn.GetDSStartingLocation());
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), xwing2);
        scn.AttachCardsTo(xwing2, claw2);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(godherdt, "Cancel")); //test1
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(godherdt, "Cancel");
        assertTrue(scn.DSHasCardChoicesAvailable(claw, claw2));
        scn.DSChooseCard(claw);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, claw); //test2
        assertInZone(Zone.ATTACHED, claw2);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(godherdt, "Cancel")); //test3
    }

    @Test
    public void CaptainGodherdtMayCancelLandingClawThatHoldsYourStarDestroyer() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var claw = scn.GetLSCard("claw");
        var godherdt = scn.GetDSCard("godherdt");
        var devastator = scn.GetDSCard("devastator");
        scn.StartGame();
        ClawAt(scn, scn.GetDSStartingLocation());
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.LSUseCardAction(claw);
        scn.LSChooseCard(devastator);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(devastator, xwing));
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(godherdt, "Cancel");
        scn.DSChooseCard(claw);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, claw);
    }

    @Test
    public void CaptainGodherdtCannotCancelLandingClawInOpponentsMovePhase() {
        var scn = GetScenario();
        var godherdt = scn.GetDSCard("godherdt");
        scn.StartGame();
        ClawAt(scn, scn.GetDSStartingLocation());
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSPass();
        assertTrue(scn.DSAnyDecisionsAvailable());
        assertFalse(scn.DSCardActionAvailable(godherdt, "Cancel"));
    }

    @Test
    public void CaptainGodherdtCannotCancelLandingClawAtAnotherSystem() {
        var scn = GetScenario();
        var godherdt = scn.GetDSCard("godherdt");
        scn.StartGame();
        ClawAt(scn, scn.GetLSStartingLocation());
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(godherdt, "Cancel"));
    }

    @Test
    public void CaptainGodherdtCannotCancelLandingClawFromOtherCapitalStarship() {
        var scn = GetScenario();
        var godherdt = scn.GetDSCard("godherdt");
        var dreadnaught = scn.GetDSCard("dreadnaught");
        scn.StartGame();
        ClawAt(scn, scn.GetDSStartingLocation());
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), dreadnaught);
        scn.MoveCardsToDSHand(godherdt);
        scn.BoardAsPilot(dreadnaught, godherdt);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(godherdt, "Cancel"));
    }
}
