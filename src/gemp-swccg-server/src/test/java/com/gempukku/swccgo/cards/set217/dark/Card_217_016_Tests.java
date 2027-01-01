package com.gempukku.swccgo.cards.set217.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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

/** Moment Of Triumph (V) */
public class Card_217_016_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("kessel", "1_288");
                    put("eriadu", "217_9");
                    put("oldEriadu", "102_7");
                    put("rebellion", "9_127");
                    put("arrest", "12_135");
                    put("anakin", "11_70");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                RalltiirOperations,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MomentOfTriumphVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Moment Of Triumph", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST_OR_STARTING, card.getCardSubtype());
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private static final StartingSetup RalltiirOperations = new StartingSetup() {
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("card", "217_16"); // Moment Of Triumph
                put("objective", "7_300"); // Ralltiir Operations
                put("ralltiir", "2_148"); // Ralltiir
            }};
        }

        public void Setup(VirtualTableScenario scn) { }
    };

    @Test
    public void MomentOfTriumphVStartingDeploysInsignificantRebellionAndUpToTwoFreeEffectsAndReturnsToHand() {
        var scn = GetScenario();
        scn.StartGame();
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("rebellion"));
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("arrest"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("anakin"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("arrest"), scn.GetDSCard("anakin"));
        assertInHand(scn.GetDSCard("card"));
    }

    @Test
    public void MomentOfTriumphVLostDeploysKesselOrVirtualEriaduFromReserveDeck() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToBottomOfOwnReserveDeck(scn.GetDSCard("kessel"), scn.GetDSCard("eriadu"), scn.GetDSCard("oldEriadu"), scn.GetDSCard("vader"));
        scn.DSPass();
        scn.PassAllResponses();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("kessel"), scn.GetDSCard("eriadu"), scn.GetDSCard("oldEriadu"), scn.GetDSCard("vader"));
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("kessel"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("kessel"));
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("card")));
    }
}
