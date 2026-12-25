package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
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
import static org.junit.Assert.assertTrue;

/** For Luck */
public class Card_200_040_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "200_40"); // For Luck
                    put("encampment", "204_29"); // Reys Encampment
                    put("top1", "1_146"); // X-wing
                    put("top2", "2_3"); // Chewbacca
                    put("top3", "1_11"); // Han Solo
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
    public void ForLuckStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("For Luck", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.PREMIUM);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
    }

    private VirtualTableScenario GetSetUp(boolean occupiesNonBattleground) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("encampment"));
        scn.MoveCardsToLocation(occupiesNonBattleground ? scn.GetLSCard("encampment") : scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("card"));
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void ForLuckMayTakeOneOfTopTwoCardsIntoHandOncePerControlPhaseIfOpponentOccupiesNonBattleground() {
        var scn = GetSetUp(true);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("top3"), scn.GetLSCard("top2"), scn.GetLSCard("top1"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Peek");
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetTopOfLSReserveDeck());
        scn.PassAllResponses();
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void ForLuckMayNotPeekIfOpponentOccupiesOnlyBattlegrounds() {
        var scn = GetSetUp(false);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
