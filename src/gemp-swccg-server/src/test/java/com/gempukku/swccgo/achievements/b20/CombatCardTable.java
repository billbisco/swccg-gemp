package com.gempukku.swccgo.achievements.b20;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Combat cards in lightsaber combat. Inner Strength (13_24, Light Epic Event) and Deep Hatred (13_65, Dark): "During any
 * deploy phase, you may place one card face-down under one of your [Dark] Jedi. (These are that character's combat
 * cards.) ... Instead of drawing lightsaber combat destiny or duel destiny, your participating character may use one of
 * his combat cards."
 * <p>
 * The lightsaber combat is the one on the back of We'll Handle This / Duel Of The Fates (13_46) or Let Them Make The
 * First Move / At Last We Will Have Revenge (13_73): "your [Dark] Jedi may initiate lightsaber combat against an
 * opponent's [Jedi / Dark Jedi] present: Each player draws 2 destiny. Loser (lowest total) loses 2 Force." Obi-Wan
 * Kenobi (13_33) and Darth Maul (11_54) stand at Naboo: Theed Palace Hallway (14_51), an interior Naboo battleground,
 * so the objective stays on its back side (the same table as the duels package's LightsaberHarness). The combat card is
 * a destiny card of a known value taken into hand.
 */
final class CombatCardTable {
    private CombatCardTable() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "13_33");
                    put("hallway", "14_51");
                    put("inner", "13_24");
                }},
                new HashMap<>() {{
                    put("maul", "11_54");
                    put("hatred", "13_65");
                }},
                40, 40,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    /**
     * Obi-Wan and Maul at the hallway, Light's Duel Of The Fates side up and Inner Strength on table. In Light's deploy
     * phase Inner Strength places Light's destiny {@code combatValue} card under Obi-Wan. Ends in Light's move phase.
     */
    static PhysicalCardImpl lightReady(VirtualTableScenario scn, int combatValue) {
        var obi = scn.GetLSCard("obi");
        var inner = scn.GetLSCard("inner");
        var combatCard = scn.GetLSDestiny(combatValue);
        var objective = inHand(scn, scn.LS, "13_46", obi, scn.GetDSCard("maul"));
        scn.MoveCardsToLSSideOfTable(objective);
        flip(scn, objective);
        scn.MoveCardsToLSSideOfTable(inner);
        scn.MoveCardsToLSHand(combatCard);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(inner, "Place combat card under your Jedi");
        scn.LSChooseCard(obi);
        scn.LSChooseCard(combatCard);
        scn.PassAllResponses();
        assertEquals(Zone.STACKED_FACE_DOWN, combatCard.getZone());
        scn.SkipToPhase(Phase.MOVE);
        return objective;
    }

    /** The same for Dark: Deep Hatred places Dark's destiny {@code combatValue} card under Maul. Ends in Dark's move phase. */
    static PhysicalCardImpl darkReady(VirtualTableScenario scn, int combatValue) {
        var maul = scn.GetDSCard("maul");
        var hatred = scn.GetDSCard("hatred");
        var combatCard = scn.GetDSDestiny(combatValue);
        var objective = inHand(scn, scn.DS, "13_73", scn.GetLSCard("obi"), maul);
        scn.MoveCardsToDSSideOfTable(objective);
        flip(scn, objective);
        scn.MoveCardsToDSSideOfTable(hatred);
        scn.MoveCardsToDSHand(combatCard);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSUseCardAction(hatred, "Place combat card under your Dark Jedi");
        scn.DSChooseCard(maul);
        scn.DSChooseCard(combatCard);
        scn.PassAllResponses();
        assertEquals(Zone.STACKED_FACE_DOWN, combatCard.getZone());
        scn.SkipToPhase(Phase.MOVE);
        return objective;
    }

    /** {@code darkFirst} and {@code lightFirst} are the first destiny each side draws. */
    static void stack(VirtualTableScenario scn, int darkFirst, int darkSecond, int lightFirst, int lightSecond) {
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSDestiny(darkSecond), scn.GetDSDestiny(darkFirst));
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSDestiny(lightSecond), scn.GetLSDestiny(lightFirst));
    }

    static void lightStarts(VirtualTableScenario scn, PhysicalCardImpl objective) {
        scn.LSUseCardAction(objective, "Initiate lightsaber combat");
        scn.LSExpectDecision("Choose Jedi");
        scn.LSChooseCard(scn.GetLSCard("obi"));
        scn.LSExpectDecision("Choose Dark Jedi");
        scn.LSChooseCard(scn.GetDSCard("maul"));
    }

    static void darkStarts(VirtualTableScenario scn, PhysicalCardImpl objective) {
        scn.DSUseCardAction(objective, "Initiate lightsaber combat");
        scn.DSExpectDecision("Choose Dark Jedi");
        scn.DSChooseCard(scn.GetDSCard("maul"));
        scn.DSExpectDecision("Choose Jedi");
        scn.DSChooseCard(scn.GetLSCard("obi"));
    }

    /** The hallway on table with both characters there, and {@code blueprintId} in {@code player}'s hand. */
    private static PhysicalCardImpl inHand(VirtualTableScenario scn, String player, String blueprintId, PhysicalCardImpl... present) {
        var hall = scn.GetLSCard("hallway");
        scn.MoveLocationToTable(hall);
        scn.MoveCardsToLocation(hall, present);
        var objective = (PhysicalCardImpl) scn.gameState().createPhysicalCard(player, VirtualTableScenario._cardLibrary, blueprintId);
        scn.gameState().addCardToZone(objective, Zone.HAND, player, true, false, false);
        return objective;
    }

    /** The objective on table turns to its back side. */
    private static void flip(VirtualTableScenario scn, PhysicalCardImpl objective) {
        objective.setObjectiveDeploymentComplete(true);
        scn.gameState().flipCard(scn.game(), objective, true);
        assertTrue(objective.isFlipped());
    }

    /**
     * After the lightsaber combat starts: Light draws its two destinies first. At its first draw Light uses the combat card
     * under Obi-Wan instead; its second destiny is drawn from the Reserve Deck. Then Dark draws two.
     */
    static void lightUsesCombatCard(VirtualTableScenario scn, PhysicalCardImpl combatCard) {
        scn.PassResponses("LIGHTSABER_COMBAT_INITIATED");
        scn.PassResponses("LIGHTSABER_COMBAT_ADD_MODIFY_LIGHTSABER_COMBAT_DESTINIES_STEP");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        scn.LSExpectDecision("About to draw lightsaber combat destiny");
        scn.LSUseCardAction(scn.GetLSCard("inner"), "Use combat card");
        scn.LSChooseCard(combatCard);
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(Zone.USED_PILE, combatCard.getZone());
    }

    /** The same with Dark starting: Dark draws first and uses the combat card under Maul at its first draw. */
    static void darkUsesCombatCard(VirtualTableScenario scn, PhysicalCardImpl combatCard) {
        scn.PassResponses("LIGHTSABER_COMBAT_INITIATED");
        scn.PassResponses("LIGHTSABER_COMBAT_ADD_MODIFY_LIGHTSABER_COMBAT_DESTINIES_STEP");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.LSPass();
        scn.DSExpectDecision("About to draw lightsaber combat destiny");
        scn.DSUseCardAction(scn.GetDSCard("hatred"), "Use combat card");
        scn.DSChooseCard(combatCard);
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(Zone.USED_PILE, combatCard.getZone());
    }
}
