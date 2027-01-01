package com.gempukku.swccgo.cards.set205.dark;

import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.stepUntil;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Luke Skywalker, The Emperor's Prize (Virtual Set 5): 205_14o, the first printing (23 November 2016 to 16 August 2023).
 */
public class Card_205_014_TextStates_Tests {
    private static final String FRONT = "Luke Skywalker, The Emperor's Prize is a Dark Side card and does not count toward your deck limit. Reveal to opponent when deploying your Starting Effect. Deploys to Death Star II: Throne Room only at start of game as a frozen captive if Bring Him Before Me on table and Your Destiny is suspended; otherwise place out of play. For remainder of game, may not be placed in Reserve Deck. Luke Skywalker, The Emperor's Prize is a persona of Luke only while on table. While this side up, Bring Him Before Me may not flip. May not be escorted. Flip this card if Vader present and not escorting a captive. Place out of play if released or about to leave table.";

    /** The Light Side objective The Hyperdrive Generator's Gone (12_89), which suspends Your Destiny. */
    private static final StartingSetup HYPERDRIVE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>(Map.of("hyperdrive", "12_89", "junkyard", "12_87", "outskirts", "11_42", "credits", "12_42"));
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            for (int i = 0; i < 20; i++) {
                if (scn.LSDecisionAvailable("On which side"))
                    scn.LSChoose("Left");
                else if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetLSCard("junkyard")))
                    scn.LSChooseCard(scn.GetLSCard("junkyard"));
                else if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetLSCard("outskirts")))
                    scn.LSChooseCard(scn.GetLSCard("outskirts"));
                else if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetLSCard("credits")))
                    scn.LSChooseCard(scn.GetLSCard("credits"));
                else if (scn.DSDecisionAvailable("On which side"))
                    scn.DSChoose("Left");
                else
                    return;
            }
        }
    };

    private static VirtualTableScenario game(StartingSetup light) {
        StartingSetup lukeOutsideDeck = new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>(Map.of("luke", "205_14o"));
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
            }
        };
        var scn = new VirtualTableScenario(new HashMap<>(), new HashMap<>(Map.of("effect", "200_110", "vader", "1_168")), 40, 40,
                light, StartingSetup.BHBMObjective, StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, lukeOutsideDeck, "anything_goes");
        scn.StartGame();
        return scn;
    }

    @Test
    public void LukeSkywalkerTheEmperorsPrizePrintedText() {
        var front = assertTextState("205_14o", FRONT, "Printed", "2016-11-23", "2023-08-16");
        var back = assertTextState("205_14o_BACK", "Immediately 'thaw' Luke (Luke is a non-frozen captive escorted by Vader). While this side up, subtracts 3 from attempts to cross Luke over (even while a captive). Place out of play if released or about to leave table.",
                "Printed", "2016-11-23", "2023-08-16");
        assertTrue(front.isDoesNotCountTowardDeckLimit());
        assertTrue(front.isMayNotBePlacedInReserveDeck());
        assertTrue(back.isMayNotBePlacedInReserveDeck());
    }

    @Test
    public void LukeSkywalkerTheEmperorsPrizePrintedDeploysWithoutAskingIfYourDestinyIsSuspended() {
        var scn = game(HYPERDRIVE);
        var luke = scn.GetDSCard("luke");
        assertTrue(Filters.frozenCaptive.accepts(scn.game(), luke));
        assertAtLocation(scn.GetDSCard("throne"), luke);
        assertFalse(luke.isFlipped());
        //flips when Vader is present and not escorting a captive
        scn.MoveCardsToLocation(scn.GetDSCard("throne"), scn.GetDSCard("vader"));
        stepUntil(scn, luke::isFlipped);
        stepUntil(scn, () -> !Filters.frozenCaptive.accepts(scn.game(), luke));
        assertEquals(scn.GetDSCard("vader"), luke.getEscort());
    }

    @Test
    public void LukeSkywalkerTheEmperorsPrizePrintedIsOtherwisePlacedOutOfPlay() {
        //the current card would be placed under the Starting Effect
        var scn = game(StartingSetup.DefaultLSGroundLocation);
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("luke"));
    }
}
