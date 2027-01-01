package com.gempukku.swccgo.cards.set11.dark;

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

public class Card_11_097_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("podracer", "11_97");
                    put("arena", "11_94");
                    put("race", "11_79");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void SebulbasPodracerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("podracer").getBlueprint();

        assertEquals("Sebulba's Podracer", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.PODRACER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.PODRACER);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void SebulbasPodracerDeploysOnPodraceArena() {
        var scn = GetScenario();
        var podracer = scn.GetDSCard("podracer");
        var arena = scn.GetDSCard("arena");
        scn.StartGame();
        scn.MoveCardsToDSHand(podracer);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(podracer));
        scn.MoveLocationToTable(arena);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPlayCard(podracer);
        scn.DSChooseCard(arena);
        scn.PassAllResponses();
        assertAtLocation(arena, podracer);
    }

    /** Sebulba's Podracer is in a Podrace; Dark Side draws 1 for race destiny, Light Side draws 4. */
    private VirtualTableScenario Podrace() {
        var scn = GetScenario();
        var podracer = scn.GetDSCard("podracer");
        var arena = scn.GetDSCard("arena");
        var race = scn.GetDSCard("race");
        scn.StartGame();
        scn.MoveLocationToTable(arena);
        scn.AttachCardsTo(arena, race, podracer);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(race, "Initiate a Podrace");
        scn.PassAllResponses();
        scn.LSPass();
        scn.PrepareDSDestiny(1);
        scn.DSUseCardAction(race, "Draw race destiny");
        scn.PassAllResponses();
        scn.DSChooseYes();
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void SebulbasPodracerAddsThreeToRaceDestinyHere() {
        var scn = Podrace();
        assertEquals(4, scn.game().getModifiersQuerying().getHighestRaceTotal(scn.gameState(), VirtualTableScenario.DS), scn.epsilon);
    }

    @Test
    public void SebulbasPodracerMakesOpponentDrawNoRaceDestinyForTwoForceWhenRaceTotalsAreEqual() {
        var scn = Podrace();
        var podracer = scn.GetDSCard("podracer");
        var race = scn.GetDSCard("race");
        scn.PrepareLSDestiny(4);
        scn.LSUseCardAction(race, "Draw race destiny");
        scn.PassAllResponses();
        scn.LSChooseYes();
        scn.PassAllResponses();
        scn.SkipToDSTurn(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(podracer, "Make opponent draw no race destiny");
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        assertFalse(scn.LSCardActionAvailable(race, "Draw race destiny"));

        // only once for this race total
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(podracer));
    }

    @Test
    public void SebulbasPodracerMayNotStopOpponentWhenRaceTotalsDiffer() {
        var scn = Podrace();
        var podracer = scn.GetDSCard("podracer");
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(podracer));
    }
}
