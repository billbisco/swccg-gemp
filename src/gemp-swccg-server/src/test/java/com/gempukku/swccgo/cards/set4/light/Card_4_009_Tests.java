package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.CardType;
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

/** Droid Sensorscope */
public class Card_4_009_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "4_9"); // Droid Sensorscope
                    put("droid", "1_24"); // R2-X2 (Artoo-Extoo)
                    put("mining", "1_18"); // LIN-V8K (Elleyein-Veeatekay)
                    put("hut", "4_89"); // Yodas Hut
                    put("clearing", "4_85"); // Dagobah Bog Clearing
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DroidSensorscopeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Droid Sensorscope", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
            add(Keyword.DEVICE_THAT_DEPLOYS_ON_DROIDS);
        }});
    }

    @Test
    public void DroidSensorscopeDeploysOnlyOnRUnitDroid() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("droid"), scn.GetLSCard("mining"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("droid")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("mining")));
        scn.LSChooseCard(scn.GetLSCard("droid"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("droid"), scn.GetLSCard("card")));
    }

    @Test
    public void DroidSensorscopeUsesOneForceToPeekAtTopCardOfOpponentsReserveDeckDuringEitherControlPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("droid"));
        scn.AttachCardsTo(scn.GetLSCard("droid"), scn.GetLSCard("card"));
        scn.LSActivateForceCheat(2);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("trooper"));
        scn.DSPass();
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertEquals(1, scn.LSGetCardChoiceCount());
        assertEquals(scn.GetDSCard("trooper"), scn.GetTopOfDSReserveDeck());
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    private int GetForceUsedToMove(boolean sensorscope) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("hut"));
        scn.MoveLocationToTable(scn.GetLSCard("clearing"));
        scn.MoveCardsToLocation(scn.GetLSCard("hut"), scn.GetLSCard("droid"));
        if (sensorscope)
            scn.AttachCardsTo(scn.GetLSCard("droid"), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(scn.GetLSCard("droid"), scn.GetLSCard("clearing"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("clearing"), scn.GetLSCard("droid"));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void DroidSensorscopeLetsDroidMoveForFreeOnDagobah() {
        assertEquals(1, GetForceUsedToMove(false));
        assertEquals(0, GetForceUsedToMove(true));
    }
}
