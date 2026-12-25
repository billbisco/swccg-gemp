package com.gempukku.swccgo.cards.set12.dark;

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

/** Drop! */
public class Card_12_132_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("card", "12_132"); // Drop!
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DropStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Drop!", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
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
    public void DropDeploysForThreeForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(4);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("card"));
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    private VirtualTableScenario GetPhase(int cardsInOpponentsHand, boolean yourTurn, Phase phase) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        if (yourTurn) scn.SkipToDSTurn();
        else scn.SkipToLSTurn();
        for (int i = scn.GetLSHandCount() + 1; i <= cardsInOpponentsHand; ++i) scn.MoveCardsToLSHand(scn.GetLSFiller(i));
        scn.MoveCardsToDSHand(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3), scn.GetDSFiller(4));
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(phase);
        if (!yourTurn) scn.LSPass();
        return scn;
    }

    @Test
    public void DropPlacesAllButEightCardsOfOpponentsHandInUsedPileForFourForce() {
        var scn = GetPhase(13, true, Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        int used = scn.GetLSUsedPileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "opponent's hand");
        scn.PassAllResponses();
        assertEquals(8, scn.GetLSHandCount());
        assertEquals(used + 5, scn.GetLSUsedPileCount());
        assertEquals(force - 4, scn.GetDSForcePileCount());
    }

    @Test
    public void DropNeedsThirteenCardsInOpponentsHandDuringYourMovePhase() {
        assertFalse(GetPhase(12, true, Phase.MOVE).DSCardActionAvailable(GetPhase(12, true, Phase.MOVE).GetDSCard("card")));
        var scn = GetPhase(13, false, Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void DropPlacesUpToThreeCardsFromYourHandInUsedPileOnceDuringAnyControlPhase() {
        for (boolean yourTurn : new boolean[]{true, false}) {
            var scn = GetPhase(0, yourTurn, Phase.CONTROL);
            int used = scn.GetDSUsedPileCount();
            scn.DSUseCardAction(scn.GetDSCard("card"), "from hand");
            for (int i = 1; i <= 3; ++i) { scn.DSChooseCard(scn.GetDSFiller(i)); scn.PassAllResponses(); }
            assertEquals(used + 3, scn.GetDSUsedPileCount());
            assertEquals(1, scn.GetDSHandCount());
            scn.LSPass();
            assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        }
    }
}
