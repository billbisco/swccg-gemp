package com.gempukku.swccgo.cards.set1113.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1113_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("through", "1113_12");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                }},
                10, 10,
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
    public void ThroughTheForceThingsYouWillSeeStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("through").getBlueprint();

        assertEquals("Through The Force Things You Will See", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.OUT_OF_PLAY, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.INTERRUPT);
}});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ThroughTheForcePlacesTopCardOfUsedPileOnTopOfForcePileThenGoesOutOfPlay() {
        var scn = GetScenario();
        var through = scn.GetLSCard("through");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToLSHand(through);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.MoveCardsToTopOfLSUsedPile(luke);
        scn.SkipToPhase(Phase.CONTROL);
        int used = scn.GetLSUsedPileCount();
        scn.LSPlayCard(through, "Place top card of Used Pile on Force Pile");
        scn.PassAllResponses();
        assertEquals(luke, scn.GetTopOfLSForcePile());
        assertEquals(used - 1, scn.GetLSUsedPileCount());
        assertInZone(Zone.OUT_OF_PLAY, through);
    }

    @Test
    public void ThroughTheForceNeedsAUsedPile() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("through"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(0, scn.GetLSUsedPileCount());
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("through")));
    }

    /** Light Side's draw phase with the given Force Pile and Used Pile; both players pass until the turn ends or Light Side may respond. */
    private VirtualTableScenario EndOfTurn(int force, int used) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("through"));
        scn.SkipToLSTurn(Phase.DRAW);
        scn.EnsureLSForcePile(force);
        scn.DrainLSForcePileTo(force);
        while (scn.GetLSUsedPileCount() > used) {
            scn.MoveCardsToBottomOfLSReserveDeck((PhysicalCardImpl) scn.GetTopOfLSUsedPile());
        }
        while (scn.GetLSUsedPileCount() < used) {
            scn.MoveCardsToTopOfLSUsedPile(scn.GetTopOfLSReserveDeck());
        }
        scn.LSPass();
        scn.DSPass();
        while (scn.GetCurrentPhase() == Phase.END_OF_TURN && !(scn.GetDecidingPlayer().equals(scn.LS)
                && scn.LSCardPlayAvailable(scn.GetLSCard("through"), "Place Used Pile under Force Pile"))) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return scn;
    }

    @Test
    public void ThroughTheForcePlacesUsedPileUnderForcePileInsteadOfRecirculating() {
        var scn = EndOfTurn(3, 2);
        var top = scn.GetTopOfLSForcePile();
        int reserve = scn.GetLSReserveDeckCount();
        scn.LSPlayCard(scn.GetLSCard("through"), "Place Used Pile under Force Pile");
        scn.PassAllResponses();
        assertEquals(5, scn.GetLSForcePileCount());
        assertEquals(top, scn.GetTopOfLSForcePile());
        assertEquals(0, scn.GetLSUsedPileCount());
        assertEquals(reserve, scn.GetLSReserveDeckCount());
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("through"));
    }

    @Test
    public void ThroughTheForceCannotReplaceRecirculationWhenUsedPileIsAsLargeAsForcePile() {
        var scn = EndOfTurn(2, 2);
        assertEquals(scn.DS, scn.GetCurrentPlayer());
        assertInHand(scn.GetLSCard("through"));
        assertEquals(0, scn.GetLSUsedPileCount());
        assertEquals(2, scn.GetLSForcePileCount());
    }
}
