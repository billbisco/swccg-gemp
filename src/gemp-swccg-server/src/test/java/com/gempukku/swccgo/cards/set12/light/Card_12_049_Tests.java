package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Thrown Back */
public class Card_12_049_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "12_49"); // Thrown Back
                }},
                new HashMap<>(),
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ThrownBackStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Thrown Back", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
            add(Icon.CORUSCANT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ThrownBackDeploysForThreeForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(4);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("card"));
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    private VirtualTableScenario GetPhase(int cardsInOpponentsHand, boolean yourTurn, Phase phase) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        if (yourTurn) scn.SkipToLSTurn();
        else scn.SkipToDSTurn();
        for (int i = scn.GetDSHandCount() + 1; i <= cardsInOpponentsHand; ++i) scn.MoveCardsToDSHand(scn.GetDSFiller(i));
        scn.MoveCardsToLSHand(scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3), scn.GetLSFiller(4));
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(phase);
        if (!yourTurn) scn.DSPass();
        return scn;
    }

    @Test
    public void ThrownBackPlacesAllButEightCardsOfOpponentsHandInUsedPileForFourForce() {
        var scn = GetPhase(13, true, Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        int used = scn.GetDSUsedPileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "opponent's hand");
        scn.PassAllResponses();
        assertEquals(8, scn.GetDSHandCount());
        assertEquals(used + 5, scn.GetDSUsedPileCount());
        assertEquals(force - 4, scn.GetLSForcePileCount());
    }

    @Test
    public void ThrownBackNeedsThirteenCardsInOpponentsHandDuringYourMovePhase() {
        assertFalse(GetPhase(12, true, Phase.MOVE).LSCardActionAvailable(GetPhase(12, true, Phase.MOVE).GetLSCard("card")));
        var scn = GetPhase(13, false, Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void ThrownBackPlacesUpToThreeCardsFromYourHandInUsedPileOnceDuringAnyControlPhase() {
        for (boolean yourTurn : new boolean[]{true, false}) {
            var scn = GetPhase(0, yourTurn, Phase.CONTROL);
            int used = scn.GetLSUsedPileCount();
            scn.LSUseCardAction(scn.GetLSCard("card"), "from hand");
            assertEquals(1, scn.LSGetChoiceMin());
            assertEquals(3, scn.LSGetChoiceMax());
            scn.LSChooseCards(scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
            scn.PassAllResponses();
            assertEquals(used + 3, scn.GetLSUsedPileCount());
            assertEquals(1, scn.GetLSHandCount());
            scn.DSPass();
            assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        }
    }
}
