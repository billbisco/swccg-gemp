package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** They Must Never Again Leave This City */
public class Card_13_091_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "109_2"); // Lando In Millennium Falcon
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("card", "13_91"); // They Must Never Again Leave This City
                    put("bespin", "5_164"); // Bespin
                    put("dantooine", "1_282"); // Dantooine
                    put("executor", "4_167"); // Executor
                    put("executor2", "1_302"); // Imperial-Class Star Destroyer
                    put("tie", "1_304"); // TIE Fighter
                    put("shuttle", "8_168"); // Lambda-Class Shuttle
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TheyMustNeverAgainLeaveThisCityStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("They Must Never Again Leave This City", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** The Bespin and Dantooine systems are on table, with the Effect or without it. */
    private VirtualTableScenario GetSystemsScenario(boolean withEffect) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bespin"));
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        if (withEffect)
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        return scn;
    }

    @Test
    public void TheyMustNeverAgainLeaveThisCityDeploysOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("card"));
    }

    /** The Force used to move this starship from one of these systems to the other. */
    private int GetMoveCost(boolean withEffect, boolean light, String from, String to) {
        var scn = GetSystemsScenario(withEffect);
        var ship = light ? scn.GetLSCard("xwing") : scn.GetDSCard("executor2");
        scn.MoveCardsToLocation(scn.GetDSCard(from), ship);
        if (light)
            scn.SkipToLSTurn(Phase.CONTROL);
        else
            scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.MOVE);
        int force = light ? scn.GetLSForcePileCount() : scn.GetDSForcePileCount();
        if (light)
            scn.LSMoveCard(ship, scn.GetDSCard(to));
        else
            scn.DSMoveCard(ship, scn.GetDSCard(to));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard(to), ship);
        return force - (light ? scn.GetLSForcePileCount() : scn.GetDSForcePileCount());
    }

    @Test
    public void TheyMustNeverAgainLeaveThisCityOpponentsMovementFromBespinToElsewhereRequiresPlusOneForce() {
        assertEquals(1, GetMoveCost(false, true, "bespin", "dantooine"));
        assertEquals(1 + 1, GetMoveCost(true, true, "bespin", "dantooine"));
        assertEquals(1, GetMoveCost(true, true, "dantooine", "bespin"));
        assertEquals(1, GetMoveCost(true, false, "bespin", "dantooine"));
    }

    @Test
    public void TheyMustNeverAgainLeaveThisCityExecutorDeploysForFreeToBespinOncePerGame() {
        var scn = GetSystemsScenario(true);
        var executor = scn.GetDSCard("executor");
        scn.MoveCardsToDSHand(executor);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        assertTrue(force < 15);
        scn.DSDeployCard(executor);
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("dantooine")));
        scn.DSChooseCard(scn.GetDSCard("bespin"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("bespin"), executor);
        assertEquals(force, scn.GetDSForcePileCount());

        scn.SkipToLSTurn();
        scn.MoveCardsToDSHand(executor);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.GetDSForcePileCount() < 15);
        assertFalse(scn.DSDeployAvailable(executor));
    }

    /** The TIE is forfeited in a battle at this system. */
    private VirtualTableScenario ForfeitTieAt(String system, String forfeited) {
        var scn = GetSystemsScenario(true);
        scn.MoveCardsToLocation(scn.GetDSCard(system), scn.GetDSCard("tie"), scn.GetDSCard("shuttle"), scn.GetLSCard("falcon"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSCard(system));
        scn.SkipToDamageSegment(false);
        scn.DSChooseCard(scn.GetDSCard(forfeited));
        for (int i = 0; i < 20 && !MayTakeIntoHand(scn) && scn.GetCurrentDecision().getText().contains("Optional responses"); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    private boolean MayTakeIntoHand(VirtualTableScenario scn) {
        return scn.DSDecisionAvailable("Optional responses") && scn.DSCardActionAvailable(scn.GetDSCard("card"));
    }

    @Test
    public void TheyMustNeverAgainLeaveThisCityTakesATieJustForfeitedFromABespinLocationIntoHand() {
        var scn = ForfeitTieAt("bespin", "tie");
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("tie"));
    }

    @Test
    public void TheyMustNeverAgainLeaveThisCityTakesOnlyATieForfeitedFromABespinLocation() {
        assertTrue(MayTakeIntoHand(ForfeitTieAt("bespin", "tie")));
        assertFalse(MayTakeIntoHand(ForfeitTieAt("dantooine", "tie")));
        assertFalse(MayTakeIntoHand(ForfeitTieAt("bespin", "shuttle")));
    }
}
