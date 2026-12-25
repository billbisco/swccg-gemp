package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Squadron Assignments */
public class Card_9_039_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "9_39"); // Squadron Assignments
                    put("red1", "1_144"); // Red 1
                    put("leader", "1_29"); // Red Leader
                    put("red5", "2_71"); // Red 5
                    put("luke", "1_19"); // Luke Skywalker
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void SquadronAssignmentsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Squadron Assignments", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void SquadronAssignmentsTakesMatchingPilotFromReserveDeckForStarfighterInHand() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var red1 = scn.GetLSCard("red1");
        var leader = scn.GetLSCard("leader");
        var luke = scn.GetLSCard("luke");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(card);
        scn.MoveCardsToLSHand(red1);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(8);
        scn.MoveCardsToTopOfOwnReserveDeck(leader, luke);
        scn.LSUseCardAction(card);
        scn.LSChooseCard(red1);
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(leader);
        scn.PassAllResponses();
        assertAtLocation(lsSite, red1);
        assertTrue(scn.IsAboardAsPilot(red1, leader));
    }

    @Test
    public void SquadronAssignmentsTakesMatchingStarfighterFromReserveDeckForPilotInHandOncePerDeployPhase() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var red1 = scn.GetLSCard("red1");
        var leader = scn.GetLSCard("leader");
        var red5 = scn.GetLSCard("red5");
        var luke = scn.GetLSCard("luke");
        var xwing = scn.GetLSCard("xwing");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(card);
        scn.MoveCardsToLSHand(luke, leader);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(8);
        scn.MoveCardsToTopOfOwnReserveDeck(red1, red5, xwing);
        scn.LSUseCardAction(card);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(red5);
        scn.PassAllResponses();
        assertAtLocation(lsSite, red5);
        assertTrue(scn.IsAboardAsPilot(red5, luke));
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(card));
    }
}
