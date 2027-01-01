package com.gempukku.swccgo.cards.set1104.dark;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1104_049_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("thrown", "12_49"); // Thrown Back (removes cards at random)
                }},
                new HashMap<>() {{
                    put("stopmotion", "1104_49");
                    put("coldfeet", "3_117");
                }},
                10, 25,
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
    public void StopMotionStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("stopmotion").getBlueprint();

        assertEquals("Stop Motion", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.INTERRUPT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void StopMotionTakesColdFeetIntoHandFromReserveDeck() {
        var scn = GetScenario();
        var stopmotion = scn.GetDSCard("stopmotion");
        var coldfeet = scn.GetDSCard("coldfeet");

        scn.StartGame();
        scn.MoveCardsToDSHand(stopmotion);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(coldfeet);

        assertTrue(scn.DSCardPlayAvailable(stopmotion, "Take a card into hand"));
        scn.DSPlayCard(stopmotion, "Take a card into hand");
        scn.PassAllResponses();
        scn.PassCardAndForceUseResponses();
        scn.DSChooseCard(coldfeet);
        scn.PassAllResponses();
        assertInHand(coldfeet);
        assertInZone(Zone.USED_PILE, stopmotion);
    }

    @Test
    public void StopMotionCancelsRandomRemovalOfCardsFromYourHand() {
        var scn = GetScenario();
        var stopmotion = scn.GetDSCard("stopmotion");
        scn.StartGame();
        scn.MoveCardsToDSHand(stopmotion);
        scn.DrawCardsFromReserve(VirtualTableScenario.DS, 14 - scn.GetDSHandCount());
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("thrown"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.MOVE);
        scn.LSUseCardAction(scn.GetLSCard("thrown"), "opponent's hand");
        for (int i = 0; i < 10 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(stopmotion, "random removal")); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.DSPlayCard(stopmotion, "random removal");
        scn.PassAllResponses();
        assertEquals(13, scn.GetDSHandCount());
    }
}
