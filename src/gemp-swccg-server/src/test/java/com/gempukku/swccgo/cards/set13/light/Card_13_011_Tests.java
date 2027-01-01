package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.cards.ResponseSteps;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Colo Claw Fish */
public class Card_13_011_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("opee", "13_36"); // Opee Sea Killer
                    put("six", "6_49"); // Arc Welder
                    put("six2", "6_49"); // Arc Welder
                    put("card", "13_11"); // Colo Claw Fish
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("opee", "13_80"); // Opee Sea Killer
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ColoClawFishStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Colo Claw Fish", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
            add(Icon.REFLECTIONS_III);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    private VirtualTableScenario GetStarted() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        return scn;
    }

    @Test
    public void ColoClawFishHoldsOneCardFromHand() {
        var scn = GetStarted();
        scn.MoveCardsToLSHand(scn.GetLSCard("six"), scn.GetLSCard("six2"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("six"));
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("card"), scn.GetLSCard("six")));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    /** The battle destiny of 1 is exchanged for the Arc Welder (6) here; the drawn card takes its place, once per draw. */
    @Test
    public void ColoClawFishExchangesABattleDestinyOncePerDraw() {
        var scn = GetStarted();
        var site = scn.GetDSStartingLocation();
        scn.StackCardsOn(scn.GetLSCard("card"), scn.GetLSCard("six"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("obi"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PrepareLSDestiny(1);
        var drawn = scn.GetTopOfLSReserveDeck();
        scn.PassAllResponses();
        scn.LSChooseYes();
        ResponseSteps.passUntilOffered(scn, scn.GetLSCard("card"));
        scn.LSUseCardAction(scn.GetLSCard("card"));
        assertFalse(ResponseSteps.isOfferedInResponses(scn, scn.GetLSCard("card")));
        assertTrue(scn.IsStackedOn(scn.GetLSCard("card"), (PhysicalCardImpl) drawn));
        assertEquals(6, Math.round(scn.GetLSTotalDestiny()));
    }

    @Test
    public void ColoClawFishCancelsOpeeSeaKiller() {
        var scn = GetStarted();
        scn.MoveCardsToDSHand(scn.GetDSCard("opee"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("opee"));
        scn.PassAllResponses();
        assertFalse(scn.GetDSCard("opee").getZone().isInPlay());
        assertTrue(scn.GetLSCard("card").getZone().isInPlay());
    }
}
