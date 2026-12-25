package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

/** Teemto Pagalies' Podracer */
public class Card_11_098_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("boonta", "11_24"); // Boonta Eve Podrace
                }},
                new HashMap<>() {{
                    put("card", "11_98"); // Teemto Pagalies' Podracer
                    put("arena", "11_94"); // Tatooine: Podrace Arena
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TeemtoPagaliesPodracerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Teemto Pagalies' Podracer", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.PODRACER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PODRACER);
            add(Icon.EPISODE_I);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TeemtoPagaliesPodracerDeploysOnPodraceArenaOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("arena"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertEquals(1, scn.DSGetCardChoiceCount());
        scn.DSChooseCard(scn.GetDSCard("arena"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("arena"), scn.GetDSCard("card"));
    }

    private VirtualTableScenario GetRace(boolean podrace, boolean yourTurn) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("arena"));
        scn.AttachCardsTo(scn.GetDSCard("arena"), scn.GetDSCard("card"), scn.GetLSCard("boonta"));
        if (podrace) scn.gameState().setPodraceStarted(scn.GetLSCard("boonta"));
        var raceDestiny = scn.GetDSFiller(1);
        scn.StackCardsOn(scn.GetDSCard("card"), raceDestiny);
        raceDestiny.setRaceDestinyForPlayer(scn.DS);
        if (!yourTurn) scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void TeemtoPagaliesPodracerReplacesRaceDestinyForOneForceOncePerTurn() {
        var scn = GetRace(true, true);
        int force = scn.GetDSForcePileCount();
        int used = scn.GetDSUsedPileCount();
        scn.PrepareDSDestiny(5);
        var drawn = scn.GetTopOfDSReserveDeck();
        scn.DSUseCardAction(scn.GetDSCard("card"), "race destiny");
        scn.PassAllResponses();
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertEquals(used + 2, scn.GetDSUsedPileCount());
        assertEquals(1, scn.GetStackedCards(scn.GetDSCard("card")).size());
        assertTrue(scn.IsStackedOn(scn.GetDSCard("card"), drawn));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void TeemtoPagaliesPodracerAddsTwoToEachRaceDestinyHere() {
        var scn = GetRace(true, true);
        scn.PrepareDSDestiny(5);
        var drawn = scn.GetTopOfDSReserveDeck();
        scn.DSUseCardAction(scn.GetDSCard("card"), "race destiny");
        scn.PassAllResponses();
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(5 + 2, scn.game().getModifiersQuerying().getPodracerRaceTotal(scn.gameState(), scn.GetDSCard("card")), scn.epsilon);
    }

    @Test
    public void TeemtoPagaliesPodracerMayNotReplaceRaceDestinyOutsidePodraceOrDuringOpponentsTurn() {
        var scn = GetRace(false, true);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        scn = GetRace(true, false);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
