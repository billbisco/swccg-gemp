package com.gempukku.swccgo.cards.set225.dark;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Come Here You Big Coward */
public class Card_225_060_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "225_60");
                    put("trooper", "1_194"); // Stormtrooper
                    put("bunker", "8_160"); // Bunker
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ComeHereYouBigCowardSpecialEditionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Come Here You Big Coward", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
            add(Icon.VIRTUAL_DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private boolean ForceDrainIsCanceled(boolean occupyBattleground) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("bunker"));
        scn.MoveCardsToLocation(scn.GetDSCard("bunker"), scn.GetLSCard("luke"));
        if (occupyBattleground)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSCard("bunker"));
        while (scn.IsActiveForceDrain() && !scn.AwaitingDSForceLossPayment())
            scn.PlayerPass(scn.GetDecidingPlayer());
        return !scn.IsActiveForceDrain();
    }

    @Test
    public void ComeHereYouBigCowardSpecialEditionCancelsOpponentsForceDrainAtNonBattlegroundWhileYouOccupyBattleground() {
        assertTrue(ForceDrainIsCanceled(true));
        assertFalse(ForceDrainIsCanceled(false));
    }
}
