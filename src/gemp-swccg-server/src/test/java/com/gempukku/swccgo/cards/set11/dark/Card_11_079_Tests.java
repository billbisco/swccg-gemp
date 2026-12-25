package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Boonta Eve Podrace */
public class Card_11_079_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("arena", "11_44"); // Tatooine: Podrace Arena
                    put("podracer", "11_47"); // Anakin's Podracer
                }},
                new HashMap<>() {{
                    put("dud", "11_96"); // Dud Bolt's Podracer
                    put("card", "11_79"); // Boonta Eve Podrace
                }},
                60, 60,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BoontaEvePodraceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Boonta Eve Podrace", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPIC_EVENT);
            add(Icon.EPISODE_I);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    private VirtualTableScenario AtTheArena() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("arena"));
        scn.AttachCardsTo(scn.GetLSCard("arena"), scn.GetDSCard("card"), scn.GetLSCard("podracer"), scn.GetDSCard("dud"));
        return scn;
    }

    private float RaceTotal(VirtualTableScenario scn, String player) {
        return scn.game().getModifiersQuerying().getHighestRaceTotal(scn.gameState(), player);
    }

    @Test
    public void BoontaEvePodraceDeploysOnPodraceArena() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("arena"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("arena")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        scn.DSChooseCard(scn.GetLSCard("arena"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("arena"), scn.GetDSCard("card")));
    }

    /** "Either player" may initiate, once per game; race destinies are drawn during the owner's control phase only. */
    @Test
    public void BoontaEvePodraceOpponentMayInitiateButBothDrawOnlyInDarkSidesControlPhase() {
        var scn = AtTheArena();
        var card = scn.GetDSCard("card");
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(card, "Initiate a Podrace");
        scn.PassAllResponses();
        assertTrue(scn.gameState().isDuringPodrace());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(card));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(7);
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(3);
        scn.DSUseCardAction(card, "Draw race destiny");
        scn.PassAllResponses();
        scn.DSChooseYes();
        scn.PassAllResponses();
        // Dud Bolt's Podracer adds 1
        assertEquals(7 + 1, RaceTotal(scn, scn.DS), VirtualTableScenario.epsilon);
        scn.LSUseCardAction(card, "Draw race destiny");
        scn.PassAllResponses();
        // Anakin's Podracer draws two
        scn.LSChooseYes();
        scn.PassAllResponses();
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertEquals(3 + 3, RaceTotal(scn, scn.LS), VirtualTableScenario.epsilon);
        assertFalse(scn.DSCardActionAvailable(card));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(card));
    }

    @Test
    public void BoontaEvePodraceWinnerOverTwentyFourRetrievesSixAndLoserLosesSix() {
        var scn = AtTheArena();
        var card = scn.GetDSCard("card");
        var dud = scn.GetDSCard("dud");
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(card, "Initiate a Podrace");
        scn.PassAllResponses();
        // 7 + 6 + 4 + 3, and 1 more for each: exactly 24 is not enough
        var cards = new ArrayList<PhysicalCardImpl>();
        for (int destiny : new int[] {7, 6, 4, 3}) {
            var stacked = scn.GetDSDestiny(destiny);
            scn.StackCardsOn(dud, stacked);
            stacked.setRaceDestinyForPlayer(scn.DS);
            cards.add(stacked);
        }
        assertEquals(24, RaceTotal(scn, scn.DS), VirtualTableScenario.epsilon);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.gameState().isDuringPodrace());
        scn.SkipToLSTurn(Phase.CONTROL);
        for (int i = 0; i < 8; i++)
            scn.MoveCardsToTopOfDSLostPile(scn.GetTopOfDSReserveDeck());
        var last = scn.GetDSDestiny(2);
        scn.StackCardsOn(dud, last);
        last.setRaceDestinyForPlayer(scn.DS);
        cards.add(last);
        int dark = scn.GetDSLostPileCount();
        int light = scn.GetLSLostPileCount();
        // "During any move phase"
        scn.SkipToPhase(Phase.MOVE);
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponsesUntil("Choose card to put on Used Pile");
        for (var stacked : cards.subList(0, cards.size() - 1)) {
            scn.DSChooseCard(stacked);
            scn.PassAllResponses();
        }
        assertFalse(scn.gameState().isDuringPodrace());
        // The Podracers go to the Lost Piles
        assertEquals(dark - 6 + 1, scn.GetDSLostPileCount());
        assertEquals(light + 6 + 1, scn.GetLSLostPileCount());
        for (var stacked : cards)
            assertInZone(Zone.USED_PILE, stacked);
        assertInZone(Zone.LOST_PILE, dud);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("podracer"));
    }
}
