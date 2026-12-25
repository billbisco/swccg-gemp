package com.gempukku.swccgo.cards.set1.light;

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

/** A Tremor In The Force */
public class Card_1_042_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_42"); // A Tremor In The Force
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ATremorInTheForceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("A Tremor In The Force", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light Side inserts the Effect, one card below the top of Dark Side's Reserve Deck, and Dark Side activates as much Force as it can. */
    private void InsertAndLetOpponentActivate(VirtualTableScenario scn) {
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("card")));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.DRAW);
        int above = scn.gameState().getReserveDeck(scn.DS, false).indexOf(scn.GetLSCard("card"));
        for (int i = 0; i < above - 1; i++) scn.MoveCardsToBottomOfDSReserveDeck(scn.GetTopOfDSReserveDeck());
        scn.SkipToDSTurn();
        int force = scn.GetDSForcePileCount();
        scn.DSActivateMaxForceAndPass();
        scn.PassAllResponses();
        scn.PassActivateActions();
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(force + 1, scn.GetDSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void ATremorInTheForceIsLostWhenItReachesTopAndOpponentMayNotActivateMoreForceThatTurn() {
        var scn = GetScenario();
        scn.StartGame();
        InsertAndLetOpponentActivate(scn);
    }

    @Test
    public void ATremorInTheForceLetsOpponentActivateForceAgainOnNextTurn() {
        var scn = GetScenario();
        scn.StartGame();
        InsertAndLetOpponentActivate(scn);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.SkipToDSTurn();
        int force = scn.GetDSForcePileCount();
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(force + 3, scn.GetDSForcePileCount());
    }
}
