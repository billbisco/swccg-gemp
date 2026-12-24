package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Fighters Coming In */
public class Card_9_094_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("gold1", "1_141"); // Gold 1
                    put("frigate", "9_80"); // Nebulon-B Frigate
                    put("wedge", "2_23"); // Wedge Antilles
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("order", "9_94"); // Fighters Coming In
                    put("black2", "1_299"); // Black 2
                    put("tie", "1_304"); // TIE Fighter
                    put("fett", "109_8"); // Boba Fett In Slave I
                    put("slave", "5_177"); // Slave I
                    put("boba", "5_91"); // Boba Fett
                    put("tatooine", "1_289"); // Tatooine
                    put("bay", "1_291"); // Tatooine: Docking Bay 94
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void FightersComingInStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("order").getBlueprint();

        assertEquals("Fighters Coming In", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ADMIRALS_ORDER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ADMIRALS_ORDER);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetTatooineScenario(boolean order) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        if (order)
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("order"));
        return scn;
    }

    private float GetImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void FightersComingInMakesUniqueStarfightersWithoutPermanentPilotImmune() {
        var scn = GetTatooineScenario(true);
        var tatooine = scn.GetDSCard("tatooine");
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("black2"), scn.GetDSCard("tie"), scn.GetLSCard("gold1"), scn.GetLSCard("frigate"));
        assertEquals(4, GetImmunity(scn, scn.GetDSCard("black2")), scn.epsilon);
        assertEquals(4, GetImmunity(scn, scn.GetLSCard("gold1")), scn.epsilon); // the opponent's too
        assertEquals(0, GetImmunity(scn, scn.GetDSCard("tie")), scn.epsilon); // not unique, permanent pilot
        assertEquals(0, GetImmunity(scn, scn.GetLSCard("frigate")), scn.epsilon); // capital starship
    }

    @Test
    public void FightersComingInAddsTwoToImmunityOnlyWithoutPermanentPilot() {
        var scn = GetTatooineScenario(false);
        var tatooine = scn.GetDSCard("tatooine");
        var slave = scn.GetDSCard("slave");
        var fett = scn.GetDSCard("fett");
        scn.MoveCardsToLocation(tatooine, slave, fett);
        scn.BoardAsPilot(slave, scn.GetDSCard("boba"));
        float before = GetImmunity(scn, slave);
        // Boba Fett In Slave I is immune to attrition < 5 and has a permanent pilot
        assertEquals(5, GetImmunity(scn, fett), scn.epsilon);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("order"));
        assertEquals(before > 0 ? before + 2 : 4, GetImmunity(scn, slave), scn.epsilon);
        assertEquals(5, GetImmunity(scn, fett), scn.epsilon);
    }

    @Test
    public void FightersComingInReducesPowerOfStarshipsWithoutPilotCharacter() {
        var scn = GetTatooineScenario(false);
        var tatooine = scn.GetDSCard("tatooine");
        var frigate = scn.GetLSCard("frigate");
        var xwing = scn.GetLSCard("xwing");
        scn.MoveCardsToLocation(tatooine, frigate, xwing);
        int frigatePower = scn.GetPower(frigate);
        int xwingPower = scn.GetPower(xwing);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("order"));
        assertEquals(frigatePower - 2, scn.GetPower(frigate));
        assertEquals(xwingPower - 2, scn.GetPower(xwing));

        // Wedge adds 3 to power of anything he pilots
        scn.BoardAsPilot(frigate, scn.GetLSCard("wedge"));
        assertEquals(frigatePower + 3, scn.GetPower(frigate));
    }

    @Test
    public void FightersComingInAddsOneToYourForceDrainsAtDockingBaysRelatedToSystemsYouOccupy() {
        for (boolean occupied : new boolean[]{false, true}) {
            var scn = GetTatooineScenario(true);
            if (occupied)
                scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("tie"));
            scn.MoveCardsToLocation(scn.GetDSCard("bay"), scn.GetDSFiller(1));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSFiller(2));
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSForceDrainAt(scn.GetDSCard("bay"));
            scn.PassForceDrainStartResponses();
            assertEquals(occupied ? 2 : 1, scn.GetForceDrainTotal());
            scn.LSPayRemainingForceLossFromReserveDeck();
            scn.PassAllResponses();

            // a related site that is no docking bay
            scn.LSPass();
            scn.DSForceDrainAt(scn.GetDSStartingLocation());
            scn.PassForceDrainStartResponses();
            assertEquals(1, scn.GetForceDrainTotal());
        }
    }

    /** Loses the starfighters from the system one after the other in Dark's control phase. */
    private void Lose(VirtualTableScenario scn, PhysicalCardImpl starship) {
        var action = new TopLevelGameTextAction(scn.GetDSCard("order"), scn.DS, scn.GetDSCard("order").getCardId());
        action.appendEffect(new LoseCardFromTableEffect(action, starship));
        scn.carryOutEffectInPhaseActionByPlayer(scn.DS, action);
    }

    @Test
    public void FightersComingInRelocatesJustLostStarfighterToRelatedDockingBayOncePerTurn() {
        var scn = GetTatooineScenario(true);
        var order = scn.GetDSCard("order");
        var black2 = scn.GetDSCard("black2");
        var tie = scn.GetDSCard("tie");
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), black2, tie);
        scn.SkipToPhase(Phase.DEPLOY);
        Lose(scn, black2);
        while (!(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(order, "Relocate")))
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(order, "Relocate");
        scn.DSChooseCard(scn.GetDSCard("bay"));
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose card from Lost Pile");
        scn.DSChooseCard(black2);
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("bay"), black2);

        scn.LSPass();
        Lose(scn, tie);
        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(order, "Relocate"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, tie);
    }

    @Test
    public void FightersComingInMayDeclineToRelocateAndDoesNotRelocateOpponentsStarfighter() {
        var scn = GetTatooineScenario(true);
        var order = scn.GetDSCard("order");
        var black2 = scn.GetDSCard("black2");
        var xwing = scn.GetLSCard("xwing");
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), black2, xwing);
        scn.SkipToPhase(Phase.DEPLOY);
        Lose(scn, xwing);
        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(order, "Relocate"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, xwing);

        scn.LSPass();
        Lose(scn, black2);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, black2);
    }
}
