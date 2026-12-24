package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_14_068_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("landed", "1_147");
                    put("corvette", "1_140");
                    put("bike", "8_83");
                    put("parked", "8_83");
                    put("farXwing", "1_146");
                }},
                new HashMap<>() {{
                    put("order", "14_68");
                    put("droid", "12_181");
                    put("dfs", "14_115");
                    put("tie", "1_304");
                    put("bay", "1_291");
                    put("devastator", "1_302");
                    put("walker", "8_171");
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
    public void TheDeflectorShieldIsTooStrongStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("order").getBlueprint();

        assertEquals("The Deflector Shield Is Too Strong", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ADMIRALS_ORDER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ADMIRALS_ORDER);
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private static final String TARGET = "Target droid starfighter";

    @Test
    public void TheDeflectorShieldIsTooStrongMakesLandedStarfightersAndVehiclesAboardStarshipsForfeitZero() {
        var scn = GetScenario();
        var bay = scn.GetDSCard("bay");
        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, scn.GetLSCard("landed"), scn.GetLSCard("parked"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("xwing"), scn.GetLSCard("corvette"), scn.GetDSCard("devastator"));
        scn.BoardAsVehicle(scn.GetDSCard("devastator"), scn.GetDSCard("walker"));
        assertEquals(2, scn.GetForfeit(scn.GetLSCard("landed")));
        assertEquals(4, scn.GetForfeit(scn.GetDSCard("walker")));

        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("order"));
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("landed")));
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("walker")));
        //not a starfighter in space, a capital starship, or a vehicle that is not aboard a starship
        assertEquals(4, scn.GetForfeit(scn.GetLSCard("xwing")));
        assertEquals(8, scn.GetForfeit(scn.GetLSCard("corvette")));
        assertEquals(3, scn.GetForfeit(scn.GetLSCard("parked")));
    }

    private VirtualTableScenario starfightersAtSystem() {
        var scn = GetScenario();
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("order"));
        scn.MoveCardsToLocation(system, scn.GetDSCard("dfs"), scn.GetDSCard("tie"), scn.GetLSCard("xwing"), scn.GetLSCard("corvette"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("farXwing"));
        return scn;
    }

    private VirtualTableScenario targetXwing(int darkDestiny, int lightDestiny) {
        var scn = starfightersAtSystem();
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("order"), TARGET);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("dfs")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("tie")));
        scn.DSChooseCard(scn.GetDSCard("dfs"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("xwing")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetLSCard("corvette"), scn.GetLSCard("farXwing")));
        scn.PrepareDSDestiny(darkDestiny);
        scn.PrepareLSDestiny(lightDestiny);
        scn.DSChooseCard(scn.GetLSCard("xwing"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void TheDeflectorShieldIsTooStrongStarfighterWithLowestTotalIsLost() {
        //DFS Squadron Starfighter: power 2 + maneuver 2; X-wing: power 3
        var opponentLoses = targetXwing(3, 3);
        assertInZone(Zone.TOP_OF_LOST_PILE, opponentLoses.GetLSCard("xwing"));
        assertAtLocation(opponentLoses.GetDSStartingLocation(), opponentLoses.GetDSCard("dfs"));

        var youLose = targetXwing(1, 3);
        assertInZone(Zone.TOP_OF_LOST_PILE, youLose.GetDSCard("dfs"));
        assertAtLocation(youLose.GetDSStartingLocation(), youLose.GetLSCard("xwing"));

        var tie = targetXwing(2, 3);
        assertAtLocation(tie.GetDSStartingLocation(), tie.GetLSCard("xwing"), tie.GetDSCard("dfs"));
    }

    @Test
    public void TheDeflectorShieldIsTooStrongTargetsOnlyOnceDuringYourControlPhase() {
        var scn = targetXwing(2, 3);
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("order"), TARGET));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("order"), TARGET));
    }

    @Test
    public void TheDeflectorShieldIsTooStrongMayNotTargetDuringOpponentsControlPhase() {
        var scn = starfightersAtSystem();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("order"), TARGET));
    }
}
