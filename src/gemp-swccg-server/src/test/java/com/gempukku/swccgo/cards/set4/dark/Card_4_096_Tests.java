package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_096_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("gherant", "4_96");
                    put("executor", "4_167");
                    put("station", "4_160");
                    put("corridor", "4_162");
                    put("tatooine", "12_175");
                    put("canyon", "1_293");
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
    public void CommanderGherantStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("gherant").getBlueprint();

        assertEquals("Commander Gherant", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.DAGOBAH);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.COMMANDER);
        }});
    }

    private void TakeExecutorSite(VirtualTableScenario scn, int sitesInReserveDeck) {
        var gherant = scn.GetDSCard("gherant");
        var corridor = scn.GetDSCard("corridor");
        var canyon = scn.GetDSCard("canyon");
        scn.MoveCardsToBottomOfDSReserveDeck(corridor, canyon);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(gherant));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(gherant, "Take card into hand");
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        assertEquals(sitesInReserveDeck, scn.DSGetSelectableCount());
        scn.DSChooseCard(corridor);
        scn.PassAllResponses();
        assertInHand(corridor);
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(gherant));
    }

    @Test
    public void CommanderGherantTakesExecutorSiteIntoHandForTwoForceWhileAboardExecutor() {
        var scn = GetScenario();
        var gherant = scn.GetDSCard("gherant");
        var executor = scn.GetDSCard("executor");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, executor);
        scn.BoardAsPassenger(executor, gherant);
        TakeExecutorSite(scn, 2);
    }

    @Test
    public void CommanderGherantTakesExecutorSiteIntoHandWhileAtExecutorSite() {
        var scn = GetScenario();
        var gherant = scn.GetDSCard("gherant");
        var executor = scn.GetDSCard("executor");
        var station = scn.GetDSCard("station");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, executor);
        scn.MoveLocationToTable(station);
        scn.MoveCardsToLocation(station, gherant);
        TakeExecutorSite(scn, 1);
    }

    @Test
    public void CommanderGherantCannotTakeSiteWhileNotAboardExecutor() {
        var scn = GetScenario();
        var gherant = scn.GetDSCard("gherant");
        var executor = scn.GetDSCard("executor");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, executor);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), gherant);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(gherant));
    }
}
